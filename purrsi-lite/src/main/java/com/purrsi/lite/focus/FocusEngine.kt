package com.purrsi.lite.focus

/**
 * The focus timer's arithmetic, with no clock and no Android in it.
 *
 * The screen (and its ViewModel) ticks once a second and asks this: "given these facts, what
 * should the display show?" — which is what makes a 25-minute timer testable in a millisecond
 * and immune to the drift a `Handler.postDelayed(1000)` accumulates over a long session.
 */
data class FocusSession(
    val durationSec: Int = DEFAULT_MINUTES * 60,
    val remainingSec: Int = durationSec,
    val running: Boolean = false,
    val completed: Int = 0
) {
    val finished: Boolean get() = remainingSec <= 0
    val progress: Float get() = if (durationSec <= 0) 0f else 1f - remainingSec.toFloat() / durationSec

    fun tick(seconds: Int = 1): FocusSession {
        if (!running || finished) return this
        val next = (remainingSec - seconds).coerceAtLeast(0)
        return copy(remainingSec = next, running = next > 0, completed = if (next == 0) completed + 1 else completed)
    }

    fun toggle(): FocusSession = if (finished) reset() else copy(running = !running)

    fun reset(): FocusSession = copy(remainingSec = durationSec, running = false)

    fun withDuration(minutes: Int): FocusSession =
        copy(durationSec = minutes * 60, remainingSec = minutes * 60, running = false)

    companion object {
        const val DEFAULT_MINUTES = 25
    }
}

object FocusFormat {
    /** mm:ss, the only format the timer ever shows. */
    fun clock(seconds: Int): String {
        val s = seconds.coerceAtLeast(0)
        return "%02d:%02d".format(s / 60, s % 60)
    }
}
