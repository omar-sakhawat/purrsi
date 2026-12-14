package com.purrsi.ui.state

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.purrsi.core.DexExecutors
import com.purrsi.data.CompanionNotifItem
import com.purrsi.data.CompanionVitality
import com.purrsi.data.PurrsiAccessory
import com.purrsi.data.PurrsiPreferences
import com.purrsi.data.QuickNoteItem

/**
 * 2.1.5 — the screen state MainActivity used to compute synchronously, before its first frame.
 *
 * The 2.1.4 `MainActivity` declared twenty-eight `remember { PurrsiPreferences.get…() }` values at the top of the
 * composable. Several of them are not simple reads:
 *
 *   • `getQuickNotes` / `getRecentNotifications` / `getMemories` each read a JSON blob and parse it with `org.json`
 *     (native-backed) or run it through the vault decoder.
 *   • `getRemainingFocusSeconds` can *write* (it stops a timer whose deadline already passed).
 *   • `getRecentNotifications` can re-seal a value with `DexSecretBox`, i.e. cryptography, on the main thread.
 *
 * Together that is the first frame of the app, on every cold start, before anything is drawn.
 *
 * The split here follows the same rule as [com.purrsi.DexApplication]: a value that is a *cheap scalar* read stays
 * synchronous (a boolean or a String out of an already-open SharedPreferences costs microseconds and deferring it
 * would flash the wrong toggle state); a value that parses, decodes or writes is published asynchronously and the
 * UI draws its default until it lands.
 *
 * These are `mutableStateOf` rather than a view model because MainActivity's whole surface already reads snapshot
 * state; the point of this class is *where the work runs*, not a new state mechanism.
 */
object BootState {

    // ── parsed / decoded / writing values: these arrive after the first frame ─────────────────────────────
    var memories by mutableStateOf<List<String>>(emptyList())
        private set
    var quickNotes by mutableStateOf<List<QuickNoteItem>>(emptyList())
        private set
    var recentNotifs by mutableStateOf<List<CompanionNotifItem>>(emptyList())
        private set
    var focusRemainingSecs by mutableIntStateOf(0)
        private set
    /** Null until the first read lands; the pet reads this and keeps its own default in the meantime. */
    var vitality: CompanionVitality? by mutableStateOf(null)
        private set

    /** True once the asynchronous half has published, so a screen can avoid showing "no notes" before the read. */
    var loaded by mutableStateOf(false)
        private set

    /**
     * Reads the expensive half on IO and publishes it into snapshot state. Idempotent per process; a second call
     * (activity recreated after a configuration change) refreshes instead of returning, because the values can
     * have changed while the activity was gone.
     */
    fun load(context: Context) {
        val app = context.applicationContext
        DexExecutors.ioTask("boot-state") {
            val notes = PurrsiPreferences.getQuickNotes(app)
            val notifs = PurrsiPreferences.getRecentNotifications(app)
            val mems = PurrsiPreferences.getMemories(app)
            val focus = PurrsiPreferences.getRemainingFocusSeconds(app)
            val vit = PurrsiPreferences.getCompanionVitality(app, focus > 0)
            DexExecutors.background("boot-state-publish") {
                quickNotes = notes
                recentNotifs = notifs
                memories = mems
                focusRemainingSecs = focus
                vitality = vit
                loaded = true
            }
        }
    }

    /** Called after the user edits notes/reminders so the screen does not wait for the next process start. */
    fun refreshAsync(context: Context) = load(context)

    internal fun resetForTest() {
        memories = emptyList(); quickNotes = emptyList(); recentNotifs = emptyList()
        focusRemainingSecs = 0; vitality = null; loaded = false
    }
}
