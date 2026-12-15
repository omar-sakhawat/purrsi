package com.purrsi.feature.island

import android.app.Notification
import android.content.Context
import android.service.notification.StatusBarNotification
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Mirrors timers/stopwatches already posted by Android clock apps. This only consumes notification
 * metadata and the source notification's own PendingIntents; it never starts an alarm or requests
 * phone/calendar permissions. Parsing is deliberately conservative to avoid treating ordinary
 * alarm/reminder notifications as a running timer.
 */
data class ExternalClockActivity(
    val key: String,
    val packageName: String,
    val appLabel: String,
    val title: String,
    val kind: Kind,
    val endAtMs: Long = 0L,
    val startAtMs: Long = 0L,
    val remainingMs: Long = 0L,
    val elapsedMs: Long = 0L,
    val paused: Boolean = false,
    val pauseAction: Notification.Action? = null,
    val resumeAction: Notification.Action? = null,
    val stopAction: Notification.Action? = null,
    val openAction: android.app.PendingIntent? = null,
    val updatedAtMs: Long
) {
    enum class Kind { TIMER, STOPWATCH }
    val active: Boolean get() = remainingMs > 0L || elapsedMs > 0L || endAtMs > 0L || startAtMs > 0L

    fun toClockState(now: Long): ClockState? {
        if (!active) return null
        return when (kind) {
            Kind.TIMER -> {
                val left = if (!paused && endAtMs > now) endAtMs - now else remainingMs
                if (left <= 0L) null else {
                    val total = if (endAtMs > 0L && startAtMs > 0L) endAtMs - startAtMs else (left + elapsedMs).coerceAtLeast(left)
                    ClockState(timer = TimerState(
                        totalMs = total.coerceAtLeast(left),
                        endAtMs = if (paused) 0L else (endAtMs.takeIf { it > now } ?: now + left),
                        pausedLeftMs = if (paused) left else -1L,
                        label = title.ifBlank { appLabel }
                    ))
                }
            }
            Kind.STOPWATCH -> {
                val elapsed = if (paused) elapsedMs else (elapsedMs + (now - updatedAtMs).coerceAtLeast(0L))
                ClockState(stopwatch = StopwatchState(
                    startAtMs = if (paused) 0L else now - elapsed,
                    accMs = if (paused) elapsed else 0L,
                    running = !paused
                ))
            }
        }
    }
}

object DexExternalClock {
    private val _activity = MutableStateFlow<ExternalClockActivity?>(null)
    val activity: StateFlow<ExternalClockActivity?> = _activity.asStateFlow()

    private val timerWords = listOf("timer", "countdown", "تایمر", "زمان‌سنج")
    private val stopwatchWords = listOf("stopwatch", "stop watch", "کرنومتر", "استاپ‌واچ")
    private val pauseWords = listOf("pause", "مکث", "توقف موقت")
    private val resumeWords = listOf("resume", "start", "ادامه", "شروع")
    private val stopWords = listOf("stop", "cancel", "reset", "لغو", "توقف", "بازنشانی")
    private val lapWords = listOf("lap", "دور")
    private val timeRx = Regex("(?<!\\d)(?:(\\d{1,2}):)?([0-5]?\\d):([0-5]\\d)(?!\\d)")
    private val minuteRx = Regex("(?i)(\\d{1,3})\\s*(?:min(?:ute)?s?|دقیقه)")

    /** A pure notification classifier, also used to keep timers out of the download parser. */
    fun isClockNotification(n: Notification): Boolean = parse("", "", n, 0L) != null

    fun parse(
        key: String, packageName: String, n: Notification, now: Long, appLabel: String = packageName
    ): ExternalClockActivity? {
        val ex = n.extras ?: return null
        val title = ex.getCharSequence(Notification.EXTRA_TITLE)?.toString()?.trim().orEmpty()
        val text = (ex.getCharSequence(Notification.EXTRA_TEXT)
            ?: ex.getCharSequence(Notification.EXTRA_BIG_TEXT)
            ?: ex.getCharSequence(Notification.EXTRA_SUB_TEXT))?.toString()?.trim().orEmpty()
        val body = "$title $text".lowercase()
        val actions = n.actions?.toList().orEmpty()
        fun action(words: List<String>): Notification.Action? = actions.firstOrNull { a ->
            val label = a.title?.toString()?.trim()?.lowercase().orEmpty()
            words.any { label.contains(it) }
        }
        val pause = action(pauseWords)
        val resume = action(resumeWords)
        val stop = action(stopWords)
        val isChronometer = ex.getBoolean(Notification.EXTRA_SHOW_CHRONOMETER, false)
        val isCountDown = ex.getBoolean(Notification.EXTRA_CHRONOMETER_COUNT_DOWN, false)
        val isStopwatch = stopwatchWords.any { body.contains(it) } || action(lapWords) != null ||
            (isChronometer && !isCountDown && pause != null && stop != null && timerWords.none { body.contains(it) })
        val hasClockActions = pause != null || resume != null || stop != null || action(lapWords) != null
        val hasClockText = timerWords.any { body.contains(it) } || stopwatchWords.any { body.contains(it) }
        val isAlarmCategory = n.category == Notification.CATEGORY_ALARM
        // Avoid swallowing ordinary download/upload notifications that happen to say "minutes left" or offer Stop.
        if (!isAlarmCategory && !hasClockText && !(isChronometer && hasClockActions)) return null
        if (!hasClockActions && !hasClockText && !(isAlarmCategory && isChronometer)) return null

        val whenMs = n.`when`.takeIf { it > 0L } ?: ex.getLong("android.when", 0L)
        val parsedMs = parseTimeMs(text.ifBlank { title })
        val remaining = when {
            !isStopwatch && isChronometer && isCountDown && whenMs > now -> whenMs - now
            !isStopwatch && parsedMs > 0L -> parsedMs
            else -> 0L
        }
        val elapsed = when {
            isStopwatch && isChronometer && whenMs in 1L..now -> now - whenMs
            isStopwatch && parsedMs > 0L -> parsedMs
            else -> 0L
        }
        // Only mark paused when the source exposes a Resume/Continue action; missing controls are not proof of pause.
        val paused = resume != null
        if (!isStopwatch && remaining <= 0L) return null
        if (isStopwatch && elapsed <= 0L && !hasClockActions && whenMs <= 0L) return null

        val label = title.ifBlank { if (isStopwatch) "Stopwatch" else appLabel }
        return ExternalClockActivity(
            key = key,
            packageName = packageName,
            appLabel = appLabel,
            title = label.take(60),
            kind = if (isStopwatch) ExternalClockActivity.Kind.STOPWATCH else ExternalClockActivity.Kind.TIMER,
            endAtMs = whenMs.takeIf { !isStopwatch && isChronometer && isCountDown && it > now } ?: 0L,
            startAtMs = whenMs.takeIf { (isStopwatch && it > 0L) || (!isStopwatch && it > 0L && it < now) } ?: 0L,
            remainingMs = remaining,
            elapsedMs = elapsed,
            paused = paused,
            pauseAction = pause,
            resumeAction = resume,
            stopAction = stop,
            openAction = n.contentIntent,
            updatedAtMs = now
        )
    }

    fun onPosted(sbn: StatusBarNotification, appLabel: String) {
        val n = sbn.notification ?: return
        val key = sbn.key ?: "${sbn.packageName}_${sbn.id}"
        val fresh = parse(key, sbn.packageName.orEmpty(), n, System.currentTimeMillis(), appLabel)
        val old = _activity.value
        if (fresh != null) {
            _activity.value = fresh
        } else if (old?.key == key) {
            _activity.value = null
        }
    }

    fun onRemoved(sbn: StatusBarNotification) {
        if (_activity.value?.key == sbn.key) _activity.value = null
    }

    fun toggle(context: Context): Boolean {
        val a = _activity.value ?: return false
        val action = if (a.paused) a.resumeAction else a.pauseAction
        return sendOrOpen(context, action?.actionIntent, a.openAction)
    }

    fun stop(context: Context): Boolean {
        val a = _activity.value ?: return false
        return sendOrOpen(context, a.stopAction?.actionIntent, a.openAction)
    }

    private fun sendOrOpen(context: Context, action: android.app.PendingIntent?, fallback: android.app.PendingIntent?): Boolean {
        val pi = action ?: fallback ?: return false
        return runCatching { pi.send(context); true }.getOrDefault(false)
    }

    private fun parseTimeMs(text: String): Long {
        val m = timeRx.find(text)
        if (m != null) {
            val h = m.groupValues[1].takeIf { it.isNotBlank() }?.toLongOrNull() ?: 0L
            val min = m.groupValues[2].toLongOrNull() ?: 0L
            val sec = m.groupValues[3].toLongOrNull() ?: 0L
            return ((h * 3600L + min * 60L + sec) * 1000L).coerceAtMost(DexTimers.MAX_MS)
        }
        val mins = minuteRx.find(text)?.groupValues?.getOrNull(1)?.toLongOrNull() ?: return 0L
        return (mins * 60_000L).coerceAtMost(DexTimers.MAX_MS)
    }

    internal fun resetForTest() { _activity.value = null }
}
