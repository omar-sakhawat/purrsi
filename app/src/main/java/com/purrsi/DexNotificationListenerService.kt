package com.purrsi

import android.app.Notification
import android.app.PendingIntent
import android.app.RemoteInput
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.purrsi.data.PurrsiPreferences
import java.util.concurrent.ConcurrentHashMap

/**
 * Privacy-Safe Local Notification, Direct RemoteInput Quick-Reply & Live Media Companion (v12.0).
 * 1) Captures incoming notifications locally so Purrsi can summarize or draft/send quick replies.
 * 2) Tracks active MediaSession / MediaStyle notifications to power the Live Media Dynamic Island.
 */
class DexNotificationListenerService : NotificationListenerService() {

    private val ignoredPackages = setOf(
        "android",
        "com.android.systemui",
        "com.google.android.gms",
        "com.android.providers.downloads"
    )
    private val mediaHandler = Handler(Looper.getMainLooper())
    private val mediaCallbacks = mutableMapOf<MediaController, MediaController.Callback>()
    private var mediaSessionManager: MediaSessionManager? = null
    private var activeSessionsListener: MediaSessionManager.OnActiveSessionsChangedListener? = null

    override fun onListenerConnected() {
        super.onListenerConnected()
        instanceRef = java.lang.ref.WeakReference(this)
        registerActiveMediaUpdates(applicationContext)
        refreshActiveMediaSessions(applicationContext)
        // v14.2: rebuild the in-memory message cache (messengers / calls) from what is showing now
        runCatching { com.purrsi.feature.control.DexMessaging.rebuild(applicationContext, activeNotifications) }
    }

    override fun onListenerDisconnected() {
        unregisterActiveMediaUpdates()
        if (instanceRef?.get() === this) instanceRef = null
        super.onListenerDisconnected()
    }

    override fun onDestroy() {
        unregisterActiveMediaUpdates()
        if (instanceRef?.get() === this) instanceRef = null
        super.onDestroy()
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        if (sbn == null) return
        val ctx = applicationContext ?: return
        val pkg = sbn.packageName ?: return
        // PackageManager lookups are relatively expensive on this hot callback; resolve at most once,
        // only if one of the consumers actually needs the user-facing app label.
        val appLabel by lazy(LazyThreadSafetyMode.NONE) { resolveAppLabel(ctx, pkg) }
        // v14.2: messenger / incoming-call cache (memory only), driving mode & mutes
        if (pkg != ctx.packageName) runCatching { com.purrsi.feature.control.DexMessaging.onPosted(ctx, sbn) }
        // v13.12: island live activities (downloads incl. the system download manager, Google Maps navigation)
        if (pkg != ctx.packageName) {
            runCatching { com.purrsi.feature.island.DexLiveActivities.onPosted(ctx, sbn) { appLabel } }
            // 2.2.0: the island's incoming-call card + one-time-code alert (memory only, nothing on disk)
            runCatching { com.purrsi.feature.island.v22.DexCallWatch.onPosted(ctx, sbn, appLabel) }
            runCatching { com.purrsi.feature.island.DexExternalClock.onPosted(sbn, appLabel) }
            runCatching {
                com.purrsi.feature.island.v22.IslandAlertBus.onNotification(
                    ctx, sbn, appLabel,
                    com.purrsi.data.PurrsiPreferences.getUiLanguage(ctx) == com.purrsi.data.UiLanguage.FA
                )
            }
        }
        if (pkg == ctx.packageName || pkg in ignoredPackages) return

        val notif = sbn.notification ?: return
        val extras = notif.extras

        // 1) Check if this is a Media Playback notification (Spotify, YouTube Music, Telegram, etc.)
        val isMediaNotif = isMediaNotification(notif)
        if (isMediaNotif) {
            // MediaSession playback state is authoritative. Notification reposts also happen on pause,
            // buffering and metadata changes; treating every repost as PLAYING caused false live state.
            refreshActiveMediaSessions(ctx)
            return
        }

        // Non-media notifications do not change playback sessions; avoid polling MediaSessionManager here.

        // v13.15: notification summary — kept on the phone, grouped by app + sender
        if (!sbn.isOngoing && (notif.flags and Notification.FLAG_FOREGROUND_SERVICE) == 0 &&
            (notif.flags and Notification.FLAG_GROUP_SUMMARY) == 0 && extras != null &&
            notif.category != Notification.CATEGORY_PROGRESS && notif.category != Notification.CATEGORY_SERVICE
        ) {
            runCatching {
                val dt = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString()?.trim().orEmpty()
                val dx = (extras.getCharSequence(Notification.EXTRA_TEXT)
                    ?: extras.getCharSequence(Notification.EXTRA_BIG_TEXT))?.toString()?.trim().orEmpty()
                if (dt.isNotBlank() || dx.isNotBlank()) {
                    com.purrsi.feature.notifs.DexNotifDigest.record(
                        ctx, pkg, appLabel, dt, dx, sbn.key ?: "${pkg}_${sbn.id}"
                    )
                }
            }
        }

        if (!PurrsiPreferences.isNotifReaderEnabled(ctx)) return
        if (sbn.isOngoing) return
        if ((notif.flags and Notification.FLAG_FOREGROUND_SERVICE) != 0) return
        if ((notif.flags and Notification.FLAG_GROUP_SUMMARY) != 0) return
        if (extras == null) return

        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString()?.trim().orEmpty()
        val text = (extras.getCharSequence(Notification.EXTRA_BIG_TEXT)
            ?: extras.getCharSequence(Notification.EXTRA_TEXT))?.toString()?.trim().orEmpty()

        if (title.isBlank() && text.isBlank()) return

        val key = sbn.key ?: "${pkg}_${sbn.id}"

        // 2) Cache direct RemoteInput reply action if present (Telegram, WhatsApp, SMS, Messages, etc.)
        cacheReplyableActionIfPresent(key, notif)

        PurrsiPreferences.pushIncomingNotification(
            context = ctx,
            appName = appLabel,
            title = title,
            text = text,
            notifKey = key
        )
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        super.onNotificationRemoved(sbn)
        val ctx = applicationContext ?: return
        if (sbn != null) runCatching { com.purrsi.feature.island.DexLiveActivities.onRemoved(sbn) }
        if (sbn != null) runCatching { com.purrsi.feature.control.DexMessaging.onRemoved(sbn) }
        if (sbn != null) runCatching { com.purrsi.feature.island.v22.DexCallWatch.onRemoved(sbn) }
        if (sbn != null) runCatching { com.purrsi.feature.island.DexExternalClock.onRemoved(sbn) }
        val key = sbn?.key
        if (!key.isNullOrBlank()) {
            replyActionCache.remove(key)
        }
        val notif = sbn?.notification
        if (notif != null && isMediaNotification(notif)) {
            PurrsiPreferences.clearNowPlaying(ctx)
            refreshActiveMediaSessions(ctx)
        }
    }

    private fun resolveAppLabel(ctx: Context, pkg: String): String {
        return runCatching {
            val pm = ctx.packageManager
            val ai = pm.getApplicationInfo(pkg, 0)
            pm.getApplicationLabel(ai).toString()
        }.getOrDefault(pkg.substringAfterLast('.'))
    }

    private fun cacheReplyableActionIfPresent(key: String, notif: Notification) {
        val actions = notif.actions ?: return
        for (action in actions) {
            val inputs = action.remoteInputs
            val pi = action.actionIntent
            if (pi != null && !inputs.isNullOrEmpty()) {
                if (replyActionCache.size >= 24) {
                    val firstKey = replyActionCache.keys().nextElement()
                    if (firstKey != null) replyActionCache.remove(firstKey)
                }
                replyActionCache[key] = ReplyableAction(pi, inputs)
                return
            }
        }
    }

    private fun registerActiveMediaUpdates(ctx: Context) {
        val manager = ctx.getSystemService(Context.MEDIA_SESSION_SERVICE) as? MediaSessionManager ?: return
        mediaSessionManager = manager
        val listener = MediaSessionManager.OnActiveSessionsChangedListener {
            refreshActiveMediaSessions(ctx)
        }
        activeSessionsListener = listener
        runCatching {
            manager.addOnActiveSessionsChangedListener(
                listener, ComponentName(ctx, DexNotificationListenerService::class.java), mediaHandler
            )
        }.onFailure {
            activeSessionsListener = null
            mediaSessionManager = null
        }
    }

    private fun unregisterActiveMediaUpdates() {
        val manager = mediaSessionManager
        val listener = activeSessionsListener
        if (manager != null && listener != null) runCatching {
            manager.removeOnActiveSessionsChangedListener(listener)
        }
        mediaCallbacks.toList().forEach { (controller, callback) ->
            runCatching { controller.unregisterCallback(callback) }
        }
        mediaCallbacks.clear()
        activeSessionsListener = null
        mediaSessionManager = null
    }

    private fun updateMediaControllerCallbacks(controllers: List<MediaController>, ctx: Context) {
        val current = controllers.toSet()
        mediaCallbacks.keys.filter { it !in current }.toList().forEach { controller ->
            mediaCallbacks.remove(controller)?.let { callback ->
                runCatching { controller.unregisterCallback(callback) }
            }
        }
        controllers.forEach { controller ->
            if (mediaCallbacks.containsKey(controller)) return@forEach
            val callback = object : MediaController.Callback() {
                override fun onPlaybackStateChanged(state: PlaybackState?) = refreshActiveMediaSessions(ctx)
                override fun onMetadataChanged(metadata: MediaMetadata?) = refreshActiveMediaSessions(ctx)
                override fun onSessionDestroyed() = refreshActiveMediaSessions(ctx)
            }
            mediaCallbacks[controller] = callback
            runCatching { controller.registerCallback(callback, mediaHandler) }
                .onFailure { mediaCallbacks.remove(controller) }
        }
    }

    private fun refreshActiveMediaSessions(ctx: Context) {
        runCatching {
            val msm = ctx.getSystemService(Context.MEDIA_SESSION_SERVICE) as? MediaSessionManager ?: return
            val cn = ComponentName(ctx, DexNotificationListenerService::class.java)
            val controllers = msm.getActiveSessions(cn)
            updateMediaControllerCallbacks(controllers, ctx)
            // Only actual PLAYING sessions belong in the island. Paused, stopped or stale controllers
            // must clear their cached title so another app cannot masquerade as current media.
            val active = controllers.firstOrNull { ctrl -> isPlaybackActive(ctrl.playbackState?.state) }
            if (active == null) {
                PurrsiPreferences.clearNowPlaying(ctx)
                return
            }
            val meta = active.metadata
            val title = (meta?.getString(MediaMetadata.METADATA_KEY_TITLE)
                ?: meta?.getString(MediaMetadata.METADATA_KEY_DISPLAY_TITLE)).orEmpty().trim()
            if (title.isBlank()) {
                PurrsiPreferences.clearNowPlaying(ctx)
                return
            }
            val artist = (meta?.getString(MediaMetadata.METADATA_KEY_ARTIST)
                ?: meta?.getString(MediaMetadata.METADATA_KEY_ALBUM_ARTIST)).orEmpty().trim()
            val appName = resolveAppLabel(ctx, active.packageName ?: "")
            PurrsiPreferences.setNowPlaying(ctx, true, title, artist, appName)
        }
    }

    private data class ReplyableAction(
        val actionIntent: PendingIntent,
        val remoteInputs: Array<RemoteInput>
    )

    companion object {
        @Volatile private var instanceRef: java.lang.ref.WeakReference<DexNotificationListenerService>? = null

        internal fun isPlaybackPlaying(state: Int?): Boolean = state == PlaybackState.STATE_PLAYING
        /** Paused/buffering/stopped sessions must not keep a stale "now playing" item on the island. */
        internal fun isPlaybackActive(state: Int?): Boolean = state == PlaybackState.STATE_PLAYING

        /** Only transport/media-session notifications can invalidate the cached playback snapshot. */
        internal fun isMediaNotification(notification: Notification): Boolean =
            notification.category == Notification.CATEGORY_TRANSPORT ||
                notification.extras?.containsKey(Notification.EXTRA_MEDIA_SESSION) == true

        /** v14.2 — the connected listener (to clear / snooze notifications), or null when access is off. */
        fun instance(): DexNotificationListenerService? = instanceRef?.get()

        private val replyActionCache = ConcurrentHashMap<String, ReplyableAction>()
        private val testReplyInterceptors = ConcurrentHashMap<String, (String) -> Unit>()

        fun canReplyDirect(notifKey: String): Boolean {
            if (notifKey.isBlank()) return false
            return replyActionCache.containsKey(notifKey) || testReplyInterceptors.containsKey(notifKey)
        }

        fun registerMockReplyTargetForTest(notifKey: String, onReply: (String) -> Unit) {
            testReplyInterceptors[notifKey] = onReply
        }

        fun clearMockReplyTargetsForTest() {
            testReplyInterceptors.clear()
        }

        fun sendDirectReply(context: Context, notifKey: String, replyMessage: String): Boolean {
            val clean = replyMessage.trim()
            if (notifKey.isBlank() || clean.isBlank()) return false

            val mock = testReplyInterceptors[notifKey]
            if (mock != null) {
                mock.invoke(clean)
                return true
            }

            val cached = replyActionCache[notifKey] ?: return false
            return runCatching {
                val fillIn = Intent().addFlags(Intent.FLAG_RECEIVER_FOREGROUND)
                val resultsBundle = Bundle()
                for (ri in cached.remoteInputs) {
                    resultsBundle.putCharSequence(ri.resultKey, clean)
                }
                RemoteInput.addResultsToIntent(cached.remoteInputs, fillIn, resultsBundle)
                cached.actionIntent.send(context, 0, fillIn)
                replyActionCache.remove(notifKey)
                true
            }.getOrDefault(false)
        }

        fun isNotificationAccessGranted(context: Context): Boolean {
            return runCatching {
                val flat = Settings.Secure.getString(
                    context.contentResolver,
                    "enabled_notification_listeners"
                ).orEmpty()
                val cn = ComponentName(context, DexNotificationListenerService::class.java).flattenToString()
                flat.contains(cn) || flat.contains(context.packageName)
            }.getOrDefault(false)
        }

        fun openNotificationAccessSettings(context: Context) {
            runCatching {
                val intent = Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
            }
        }
    }
}
