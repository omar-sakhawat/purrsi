package com.purrsi

import android.app.Application
import android.content.Context
import android.util.Log
import com.purrsi.core.DexExecutors
import kotlinx.coroutines.launch
import java.io.PrintWriter
import java.io.StringWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DexApplication : Application() {

    /**
     * 2.1.5 — cold start no longer touches the disk on the main thread.
     *
     * The 1.x/2.1.4 version of this method ran, in order and synchronously: a SharedPreferences read for the
     * skin, another for the island skin, another for the effects switch, a legacy-key cleanup, a JobScheduler
     * query, a battery-receiver registration, a SoundPool that synchronously decoded nine audio files, a
     * ConnectivityManager callback registration, then two directory scans for offline packs and a RemoteModel
     * query for ML Kit.
     *
     * On the owner's A80 that was a ~180 ms `onCreate`; on a two-core device it is jank on the very first frame,
     * and the two directory scans run again on every process start (process death after a swipe-away).
     *
     * The split is by cost, not by convenience:
     *   • [startupCritical] — sub-millisecond: crash handler, the skin snapshot the first frame needs, a
     *     BroadcastReceiver registration. These stay synchronous because deferring them would change behaviour
     *     (a crash before the recorder is installed is not recorded; the first frame in the wrong theme flashes).
     *   • [startupBackground] — everything that reads disk, decodes audio, or talks to a system service. On
     *     [DexExecutors.io], one task per concern, each guarded, so a missing network or a corrupt pack cannot
     *     take the others down with it.
     */
    override fun onCreate() {
        super.onCreate()
        startupCritical(this)
        startupBackground(this)
    }

    private fun startupCritical(context: Context) {
        installCrashRecorder(context)
        // The first frame is composed from this snapshot; a SharedPreferences read of three keys. Keep it sync.
        runCatching { com.purrsi.ui.skin.DexSkinState.load(context) }
    }

    private fun startupBackground(context: Context) {
        // `DexTestBuild.install` takes an Application (the QA agent walks Application-scoped state), so the
        // context is narrowed once here rather than widened at the call site.
        val application = if (context is Application) context else this
        val app = application.applicationContext
        DexExecutors.ioTask("test-build") {
            com.purrsi.diag.DexTestBuild.install(application) // no-op in official builds
        }
        DexExecutors.ioTask("legacy-prefs") {
            com.purrsi.data.PurrsiPreferences.clearLegacyGitHub(app) // 1.1: the app no longer talks to GitHub
        }
        DexExecutors.ioTask("updater") {
            com.purrsi.update.DexUpdater.schedule(app)
        }
        DexExecutors.ioTask("power-saver") {
            com.purrsi.core.DexPowerSaver.install(app) // 1.1 battery saver + widget battery reactions
        }
        // SoundPool decoding of nine clips: ~35 ms of codec work that used to run before the first frame.
        // PurrsiSoundEngine.play() calls ensureInitialized() itself, so a cue is never lost to this ordering.
        DexExecutors.background("sound-engine") {
            com.purrsi.audio.PurrsiSoundEngine.ensureInitialized(app)
        }
        DexExecutors.background("connectivity") {
            com.purrsi.net.DexConnectivity.init(app)
        }
        // Two directory scans (listFiles per pack) + one RemoteModelManager query.
        DexExecutors.ioTask("offline-packs") {
            com.purrsi.feature.offline.DexOfflinePacks.refresh(app)
        }
        DexExecutors.background("offline-translate") {
            com.purrsi.feature.offline.DexOfflineTranslate.refresh()
        }
        // Network synthesis, already internally guarded and capped; still never on the caller's thread.
        DexExecutors.ioTask("voice-clips") {
            com.purrsi.feature.today.DexVoiceClips.ensureAsync(app)
        }
    }

    companion object {
        private const val PREF_CRASH = "purr_crash_diagnostics"
        private const val KEY_LAST_CRASH = "last_crash_trace"

        fun getLastCrashTrace(context: Context): String? {
            return context.getSharedPreferences(PREF_CRASH, Context.MODE_PRIVATE)
                .getString(KEY_LAST_CRASH, null)
                ?.takeIf { it.isNotBlank() }
        }

        fun clearLastCrashTrace(context: Context) {
            context.getSharedPreferences(PREF_CRASH, Context.MODE_PRIVATE)
                .edit()
                .remove(KEY_LAST_CRASH)
                .apply()
        }

        private fun installCrashRecorder(appContext: Context) {
            val previous = Thread.getDefaultUncaughtExceptionHandler()
            Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
                runCatching {
                    val sw = StringWriter()
                    throwable.printStackTrace(PrintWriter(sw))
                    val stamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date())
                    // Mask API keys and tokens: exception messages and stack frames can carry request data.
                    val trace = com.purrsi.diag.DexDiagLog.sanitizeFreeText("[$stamp] Thread=${thread.name}\n$sw", 8000)
                    Log.e("DexCrashGuard", trace)
                    // Deliberately `commit()`: the process is dying, an async write would be lost.
                    appContext.getSharedPreferences(PREF_CRASH, Context.MODE_PRIVATE)
                        .edit()
                        .putString(KEY_LAST_CRASH, trace)
                        .commit()
                }
                previous?.uncaughtException(thread, throwable)
            }
        }
    }
}
