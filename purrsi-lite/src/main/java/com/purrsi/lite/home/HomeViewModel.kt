package com.purrsi.lite.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.purrsi.lite.R
import com.purrsi.lite.core.LiteExecutors
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * The home screen's state holder.
 *
 * It exists to make one guarantee: **no action dispatches work on the caller's thread**. `onAction` publishes
 * `busy = true` immediately (a state write, not work), then does whatever the action needs on [LiteExecutors.cpu]
 * or [LiteExecutors.io], then publishes the result. If the user leaves the screen mid-action, [viewModelScope]
 * cancels it — which is why the delay below is cancellable and not a `Thread.sleep`.
 *
 * The state is a single immutable snapshot so the Activity's render function is a pure function of it; there is no
 * way for `busy` and `statusRes` to disagree for a frame.
 */
class HomeViewModel : ViewModel() {

    data class UiState(
        val busy: Boolean = false,
        val statusRes: Int = R.string.status_ready,
        val skin: Skin = Skin.NOIR,
        /** Set when a skin change needs the Activity to recreate itself to pick up its theme overlay. */
        val skinChanged: Boolean = false
    )

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    fun onAction(action: HomeAction) {
        if (_state.value.busy) return
        _state.update { it.copy(busy = true, statusRes = R.string.status_working) }
        viewModelScope.launch(LiteExecutors.cpu) {
            // Stand-in for the real work each action will do. Deliberately on the CPU dispatcher: the shape the
            // screen has to handle (busy → not busy) is the same whether this takes 300 ms or 3 s, and getting the
            // shape wrong is what blocks a frame later.
            val label = when (action) {
                HomeAction.CHAT -> R.string.action_chat
                HomeAction.FOCUS -> R.string.action_focus
                HomeAction.SEE -> R.string.action_see
                HomeAction.CLIPBOARD -> R.string.action_clipboard
            }
            kotlinx.coroutines.delay(WORK_MS)
            _state.update { it.copy(busy = false, statusRes = label) }
        }
    }

    fun cycleSkin() {
        val next = if (_state.value.skin == Skin.NOIR) Skin.BRUTAL else Skin.NOIR
        _state.update { it.copy(skin = next, skinChanged = true) }
    }

    private companion object {
        const val WORK_MS = 600L
    }
}
