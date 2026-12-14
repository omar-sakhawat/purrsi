package com.purrsi.ui.hub

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.purrsi.core.DexExecutors
import com.purrsi.data.CustomRoutineItem
import com.purrsi.data.PurrsiPreferences
import com.purrsi.data.SmartReminderItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * 2.1.5 — the Hub's data, out of the composition and off the main thread.
 *
 * The 2.1.4 Hub read `PurrsiPreferences.getSmartReminders()` and `getCustomRoutines()` **inside composition**
 * (two `remember { }` blocks), and re-read them from four more call sites whenever a list changed. Both calls do
 * a SharedPreferences read plus an `org.json` parse of a JSON array, and `org.json` is native-backed. On a cold
 * Hub open with a few dozen reminders that is a handful of milliseconds inside a frame — invisible on a flagship,
 * a dropped frame on a two-core phone, and it happened on *every* Hub open, not just the first.
 *
 * Shape: state in, state out. The screen reads a [StateFlow] of [HubUiState]; every mutation goes through a
 * function that does its disk work on [DexExecutors.io] and then publishes a new snapshot. Nothing here runs on a
 * frame, and because the view model survives configuration changes the parse does not repeat on a rotation.
 */
class HubViewModel : ViewModel() {

    data class HubUiState(
        val reminders: List<SmartReminderItem> = emptyList(),
        val routines: List<CustomRoutineItem> = emptyList(),
        /** False until the first read lands, so the Hub renders its skeleton rather than an empty state. */
        val loaded: Boolean = false
    ) {
        val openRemindersCount: Int get() = reminders.count { !it.fired }
        val upcoming: List<SmartReminderItem> get() = reminders.filterNot { it.fired }
    }

    private val _state = MutableStateFlow(HubUiState())
    val state: StateFlow<HubUiState> = _state.asStateFlow()

    private var appContext: Context? = null

    /** Must be called once, from composition, before the first read. Returns the same instance for recomposition. */
    fun bind(context: Context): HubViewModel {
        if (appContext == null) {
            appContext = context.applicationContext
            reload()
        }
        return this
    }

    /** Re-reads both lists. Safe to call from composition's effect block and after any mutation. */
    fun reload() {
        val ctx = appContext ?: return
        viewModelScope.launch(DexExecutors.io) {
            val reminders = PurrsiPreferences.getSmartReminders(ctx)
            val routines = PurrsiPreferences.getCustomRoutines(ctx)
            _state.value = HubUiState(reminders = reminders, routines = routines, loaded = true)
        }
    }

    /**
     * Adding a routine keeps the exact signature the preference class already has (it clamps, dedupes by trigger
     * phrase and assigns the id), so behaviour is identical — only the thread changed.
     */
    fun addRoutine(
        triggerPhrase: String,
        title: String,
        focusMins: Int,
        soundscape: com.purrsi.data.AmbientSoundscape,
        accessory: com.purrsi.data.PurrsiAccessory,
        pose: com.purrsi.data.PurrsiPose,
        actionCommand: String
    ) {
        val ctx = appContext ?: return
        viewModelScope.launch(DexExecutors.io) {
            PurrsiPreferences.addCustomRoutine(
                ctx, triggerPhrase, title, focusMins, soundscape, accessory, pose, actionCommand
            )
            publishRoutines(ctx)
        }
    }

    fun removeRoutine(id: Long) {
        val ctx = appContext ?: return
        viewModelScope.launch(DexExecutors.io) {
            PurrsiPreferences.removeCustomRoutine(ctx, id)
            publishRoutines(ctx)
        }
    }

    /**
     * Drops a row the user just cancelled. The schedule entry is already gone; re-reading the whole list from disk
     * to reflect one deletion would be a parse per tap, so the snapshot is filtered instead.
     */
    fun markRemoved(id: Long) {
        _state.value = _state.value.copy(reminders = _state.value.reminders.filterNot { it.id == id })
    }

    private fun publishRoutines(ctx: Context) {
        _state.value = _state.value.copy(routines = PurrsiPreferences.getCustomRoutines(ctx))
    }
}
