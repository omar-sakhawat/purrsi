package com.purrsi.lite.focus

import android.os.SystemClock
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * The focus timer's state holder.
 *
 * Ticks against a monotonic clock rather than counting `delay()` calls: a delayed coroutine is
 * not a clock, it pauses when the process does, and a 25-minute session must still be right
 * after the phone slept. One loop, one `delay(250)`, and every wake compares the deadline — the
 * same shape a stopwatch needs.
 *
 * The clock is injected so a test can advance time by hand; production passes
 * `SystemClock.elapsedRealtime()`, which is the same monotonic source `Handler` uses and does
 * not jump when the user changes the wall clock.
 */
class FocusViewModel(
    private val clock: () -> Long = { SystemClock.elapsedRealtime() }
) : ViewModel() {

    private val _session = MutableStateFlow(FocusSession())
    val session: StateFlow<FocusSession> = _session.asStateFlow()

    private var deadlineAt: Long = 0L

    init {
        viewModelScope.launch {
            while (isActive) {
                delay(250)
                val s = _session.value
                if (!s.running) continue
                val left = ((deadlineAt - clock()) / 1000L).toInt().coerceAtLeast(0)
                if (left != s.remainingSec) {
                    _session.value = s.copy(
                        remainingSec = left,
                        running = left > 0,
                        completed = if (left == 0) s.completed + 1 else s.completed
                    )
                }
            }
        }
    }

    fun toggle() {
        val s = _session.value
        if (s.finished) {
            _session.value = s.reset()
            return
        }
        val next = s.toggle()
        _session.value = next
        if (next.running) deadlineAt = clock() + next.remainingSec * 1000L
    }

    fun reset() {
        _session.value = _session.value.reset()
    }

    fun setMinutes(minutes: Int) {
        _session.value = _session.value.withDuration(minutes)
    }
}
