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
data class CallState(
    val key: String,
    val pkg: String,
    val name: String,
    val appLabel: String,
    val answer: Notification.Action?,
    val decline: Notification.Action?,
    /** Wall-clock time the call started ringing — the island shows mm:ss from here. */
    val sinceMs: Long,
    val updatedAtMs: Long = sinceMs
) {
    val canAnswer: Boolean get() = answer != null
    val canDecline: Boolean get() = decline != null

    /** Calls stop ringing on their own; show the card for at most 3 minutes (same rule as DexMessaging). */
    fun alive(now: Long): Boolean = now - sinceMs < 3 * 60_000L

    /** Elapsed seconds since the call started ringing, never negative. */
    fun elapsedSec(now: Long): Int = ((now - sinceMs) / 1000L).coerceAtLeast(0L).toInt()

    companion object {
        private const val MAX_NAME = 60
        private val ANSWER_WORDS = listOf("answer", "accept", "پاسخ", "جواب", "قبول", "پذیرفتن")
        private val DECLINE_WORDS = listOf("decline", "reject", "dismiss", "رد", "نپذیرفتن")
        private val GENERIC = listOf("incoming", "call", "تماس", "ورودی", "calling")
        private val MISSED = listOf("missed", "canceled", "cancelled", "ended", "declined", "from", "تماس از دست", "لغو شد")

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
                words.any { t.contains(it) }
            }

        /**
         * Pure constructor — no StatusBarNotification needed, so the rules are unit-testable on a
         * plain JVM / Robolectric without faking the framework's notification-record type.
         */
        fun fromParts(key: String, pkg: String, n: Notification, appLabel: String, now: Long): CallState? {
            if (!isRinging(n)) return null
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
                sinceMs = now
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
        // a new notification for the same call (e.g. "call ended") must clear the ringing state
        if (current != null && current.key == key && !CallState.isRinging(n)) {
            clear()
            return
        }
        if (CallState.isMissedCall(n)) {
            if (current?.key == key) clear()
            return
        }
        val fresh = CallState.fromParts(key, pkg, n, appLabel, now) ?: return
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
    fun answer(context: Context): Boolean = fire(context, last?.answer)
    fun decline(context: Context): Boolean = fire(context, last?.decline)

    private fun fire(context: Context, action: Notification.Action?): Boolean {
        val pi = action?.actionIntent ?: return false
        val ok = runCatching { pi.send(context, 0, null) }.isSuccess
        if (ok) clear()
        return ok
    }
}
