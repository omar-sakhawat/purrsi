package com.purrsi.feature.island.v22

import android.app.Notification
import android.content.Context
import android.service.notification.StatusBarNotification
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * 2.2.0 — incoming-call state for the Dynamic Island, read entirely from the notification access Purrsi
 * already holds (no CALL_LOG, no dialer hooks, no extra permission).
 *
 * A ringing call (`category=CATEGORY_CALL` + answer/decline actions or a full-screen intent) becomes a
 * [CallState]; when the call notification is removed or the actions vanish the state clears. Answer /
 * decline reuse the notification's own `PendingIntent`s (`Notification.Action.actionIntent`), exactly the
 * same mechanism `DexMessaging` uses, so it works with any dialer or VoIP app.
 *
 * Texts stay in memory only; nothing about a call is written to disk.
 */
enum class CallPhase { RINGING, ACTIVE }

data class CallState(
    val key: String,
    val pkg: String,
    val name: String,
    val appLabel: String,
    val answer: Notification.Action?,
    val decline: Notification.Action?,
    val hangup: Notification.Action? = null,
    val mute: Notification.Action? = null,
    val phase: CallPhase = CallPhase.RINGING,
    /** Wall-clock time this call started ringing; preserved when its notification becomes an active call. */
    val sinceMs: Long,
    val updatedAtMs: Long = sinceMs
) {
    val canAnswer: Boolean get() = phase == CallPhase.RINGING && answer != null
    val canDecline: Boolean get() = phase == CallPhase.RINGING && decline != null
    val canHangup: Boolean get() = phase == CallPhase.ACTIVE && hangup != null

    /** Ringing notifications expire quickly; active calls remain until the source removes/ends them. */
    fun alive(now: Long): Boolean = when (phase) {
        CallPhase.RINGING -> now - sinceMs < 3 * 60_000L
        CallPhase.ACTIVE -> now - updatedAtMs < 4 * 60 * 60_000L
    }

    /** Elapsed seconds since the call started ringing, never negative. */
    fun elapsedSec(now: Long): Int = ((now - sinceMs) / 1000L).coerceAtLeast(0L).toInt()

    companion object {
        private const val MAX_NAME = 60
        private val ANSWER_WORDS = listOf("answer", "accept", "پاسخ", "جواب", "قبول", "پذیرفتن")
        private val DECLINE_WORDS = listOf("decline", "reject", "dismiss", "رد", "نپذیرفتن")
        private val HANGUP_WORDS = listOf("hang up", "end call", "end", "disconnect", "پایان تماس", "قطع تماس")
        private val MUTE_WORDS = listOf("mute", "بی‌صدا", "ساکت")
        private val ACTIVE_HINTS = listOf("ongoing call", "in call", "call in progress", "تماس فعال", "در حال مکالمه", "تماس در جریان")
        private val GENERIC = listOf("incoming", "call", "تماس", "ورودی", "calling")
        private val MISSED = listOf("missed call", "missed", "canceled", "cancelled", "ended", "declined", "تماس از دست", "از دست رفت", "لغو شد")

        /** True when the notification is a ringing call: a full-screen call, or a call with an answer/decline action. */
        fun isRinging(n: Notification): Boolean {
            if (n.category != Notification.CATEGORY_CALL) return false
            val labels = n.actions?.map { it.title?.toString()?.lowercase().orEmpty() }.orEmpty()
            if (n.fullScreenIntent != null && labels.isNotEmpty()) {
                // a full-screen call always rings unless it only offers "call back" style actions
                if (labels.any { l -> DECLINE_WORDS.any { l.contains(it) } || ANSWER_WORDS.any { l.contains(it) } }) return true
            }
            return labels.any { l -> ANSWER_WORDS.any { l.contains(it) } }
        }

        /** Active call phase: detect explicit hang-up action or a recognized in-call status. */
        fun isActiveCall(n: Notification): Boolean {
            if (n.category != Notification.CATEGORY_CALL || isRinging(n) || isMissedCall(n)) return false
            val labels = n.actions?.map { it.title?.toString()?.lowercase().orEmpty() }.orEmpty()
            if (labels.any { l -> HANGUP_WORDS.any { l.contains(it) } }) return true
            val body = buildString {
                append(n.extras?.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty())
                append(' ')
                append(n.extras?.getCharSequence(Notification.EXTRA_TEXT)?.toString().orEmpty())
                append(' ')
                append(n.extras?.getCharSequence(Notification.EXTRA_SUB_TEXT)?.toString().orEmpty())
            }.lowercase()
            return ACTIVE_HINTS.any { body.contains(it) }
        }

        /** True when a call notification became a "missed call" after the fact (should not ring the island). */
        fun isMissedCall(n: Notification): Boolean {
            if (n.category != Notification.CATEGORY_CALL) return false
            val title = n.extras?.getCharSequence(Notification.EXTRA_TITLE)?.toString()?.lowercase().orEmpty()
            val text = n.extras?.getCharSequence(Notification.EXTRA_TEXT)?.toString()?.lowercase().orEmpty()
            if (isRinging(n)) return false
            return MISSED.any { title.contains(it) || text.contains(it) }
        }

        /**
         * Pick a human caller name from the notification extras. Dialers are inconsistent: some put the
         * contact in TITLE and "incoming call" in TEXT, some the other way round.
         */
        fun callerName(title: String, text: String, fallback: String): String {
            fun generic(s: String) = s.isBlank() || GENERIC.any { s.lowercase().contains(it) }
            val raw = when {
                !generic(title) -> title
                !generic(text) -> text
                else -> fallback
            }
            return raw.trim().take(MAX_NAME).ifBlank { fallback }
        }

        fun actionFor(n: Notification, words: List<String>): Notification.Action? =
            n.actions?.firstOrNull { a ->
                val t = a.title?.toString()?.lowercase().orEmpty()
                words.any { word -> if (word == "end") t.trim() == word else t.contains(word) }
            }

        /**
         * Pure constructor — no StatusBarNotification needed, so the rules are unit-testable on a
         * plain JVM / Robolectric without faking the framework's notification-record type.
         */
        fun fromParts(
            key: String, pkg: String, n: Notification, appLabel: String, now: Long,
            previousSinceMs: Long? = null
        ): CallState? {
            val ringing = isRinging(n)
            val active = !ringing && isActiveCall(n)
            if (!ringing && !active) return null
            val ex = n.extras
            val title = ex?.getCharSequence(Notification.EXTRA_TITLE)?.toString()?.trim().orEmpty()
            val text = (ex?.getCharSequence(Notification.EXTRA_TEXT)
                ?: ex?.getCharSequence(Notification.EXTRA_SUB_TEXT))?.toString()?.trim().orEmpty()
            return CallState(
                key = key,
                pkg = pkg,
                name = callerName(title, text, appLabel.ifBlank { "?" }),
                appLabel = appLabel,
                answer = actionFor(n, ANSWER_WORDS),
                decline = actionFor(n, DECLINE_WORDS),
                hangup = actionFor(n, HANGUP_WORDS),
                mute = actionFor(n, MUTE_WORDS),
                phase = if (ringing) CallPhase.RINGING else CallPhase.ACTIVE,
                sinceMs = previousSinceMs ?: now,
                updatedAtMs = now
            )
        }

        fun fromNotification(sbn: StatusBarNotification, appLabel: String, now: Long): CallState? {
            val n = sbn.notification ?: return null
            return fromParts(
                key = sbn.key ?: "${sbn.packageName}_${sbn.id}",
                pkg = sbn.packageName ?: "",
                n = n, appLabel = appLabel, now = now
            )
        }
    }
}

/** Mutable registry of the ringing call. Mirrors the StateFlow pattern the island already reads from. */
object DexCallWatch {
    private val _state = kotlinx.coroutines.flow.MutableStateFlow<CallState?>(null)
    val state: kotlinx.coroutines.flow.StateFlow<CallState?> = _state.asStateFlow()

    @Volatile var last: CallState? = null
        private set

    /** Called from the notification listener for every posted notification (never writes to disk). */
    fun onPosted(context: Context, sbn: StatusBarNotification, appLabel: String, now: Long = System.currentTimeMillis()) {
        val n = sbn.notification ?: return
        onPostedParts(sbn.key ?: "${sbn.packageName}_${sbn.id}", sbn.packageName ?: "", n, appLabel, now)
    }

    /** Same as [onPosted] without the framework record type (unit tests). */
    fun onPostedParts(key: String, pkg: String, n: Notification, appLabel: String, now: Long = System.currentTimeMillis()) {
        val current = last
        if (CallState.isMissedCall(n)) {
            if (current?.key == key) clear()
            return
        }
        val fresh = CallState.fromParts(
            key, pkg, n, appLabel, now,
            previousSinceMs = current?.takeIf { it.key == key }?.sinceMs
        )
        if (fresh == null) {
            if (current?.key == key) clear()
            return
        }
        last = fresh
        _state.value = fresh
    }

    fun onRemoved(sbn: StatusBarNotification) {
        if (last?.key == sbn.key) clear()
    }

    fun onRemovedKey(key: String?) {
        if (key != null && last?.key == key) clear()
    }

    fun clear() {
        last = null
        _state.value = null
    }

    /** Drop a stale ringing state (the call app did not remove its notification). */
    fun expire(now: Long = System.currentTimeMillis()) {
        val c = last ?: return
        if (!c.alive(now)) clear()
    }

    /** Answer / decline through the notification's own PendingIntent. Returns true when the intent fired. */
    // Keep the ringing snapshot after answering so the dialer's next active-call notification can
    // inherit its start time; decline/end actions clear immediately because the call is leaving.
    fun answer(context: Context): Boolean = fire(context, last?.answer, clearAfterSend = false)
    fun decline(context: Context): Boolean = fire(context, last?.decline)
    fun hangup(context: Context): Boolean = fire(context, last?.hangup)

    private fun fire(context: Context, action: Notification.Action?, clearAfterSend: Boolean = true): Boolean {
        val pi = action?.actionIntent ?: return false
        val ok = runCatching { pi.send(context, 0, null) }.isSuccess
        if (ok && clearAfterSend) clear()
        return ok
    }
}
