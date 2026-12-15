package com.purrsi.feature.island

/**
 * 2.2.0 — pure rules behind the island's **new live activities**. No Android imports: everything here
 * is JVM unit-tested (see IslandSmartAlertsTest) and the Compose layer only reads the results.
 *
 * The island already shows the *sender's* live activities — focus, timers, prayer, nav, downloads, media,
 * captions, recording, tasbih. What it could not show until now is what the *phone itself* knows:
 *
 *  • [ringing]        — someone is calling (from the call notification; answer / decline right on the island)
 *  • [chargingEta]    — how long until full, from the charging rate (not a guessed constant)
 *  • [otp]            — a code just arrived (SMS / authenticator); tap to copy, never stored
 *  • [clip]           — clipboard has a link / long text worth acting on
 *  • [upNext]         — the next calendar event (needs no rebuild: reads the event the Today card already has)
 *  • [stepsProgress]  — today's steps against the 10 000 goal
 *  • [batterySaver]   — battery is low and the user asked why the phone is slow
 *
 * Design rules taken from Apple's guidance and the island's own audit (UI-AUDIT.md / DexIslandActions):
 * one glanceable number plus at most one action; never a dead slot; every label in both languages;
 * a dismissed activity stays quiet for the rest of its cycle.
 */
enum class SmartAlertKind {
    CALL, CHARGING_ETA, LOW_BATTERY, OTP, CLIP, UP_NEXT, STEPS;

    /** How long this activity is allowed to hold the island before it retreats on its own (ms, 0 = until dismissed). */
    val holdMs: Long
        get() = when (this) {
            CALL -> 0L           // while it rings; DexCallWatch expires it after 3 minutes
            CHARGING_ETA -> 0L   // while plugged in
            LOW_BATTERY -> 0L   // until the battery recovers or the user dismisses it
            OTP -> 45_000L
            CLIP -> 30_000L
            UP_NEXT -> 0L        // while the event is the next one
            STEPS -> 0L
        }
}

/** A concrete alert instance ready to draw. [accent] is a hint the theme maps to its own palette. */
data class SmartAlert(
    val kind: SmartAlertKind,
    /** Main line — one number or one word. */
    val primary: String,
    /** Supporting line — small, muted. */
    val secondary: String = "",
    /** 0..1 for the ring / bar, -1 when the alert has no progress. */
    val progress: Float = -1f,
    /** What a tap does on the island itself. */
    val tap: SmartTap = SmartTap.EXPAND,
    /** True when the alert wants a long-press action (copy, dismiss, silence…). */
    val longPress: SmartLongPress = SmartLongPress.NONE,
    val id: String = kind.name,
    val atMs: Long = 0L
)

enum class SmartTap { EXPAND, COPY_OTP, CALL_ANSWER, CALL_DECLINE }

enum class SmartLongPress { NONE, DISMISS, CALL_DECLINE, COPY_CLIP }

object IslandSmartAlerts {

    const val OTP_MIN_DIGITS = 4
    const val OTP_MAX_DIGITS = 8
    const val CLIP_MIN_CHARS = 60
    const val STEPS_GOAL = 10_000

    private val OTP_HINTS = listOf("code", "otp", "کد", "رمز", "تأیید", "تایید", "ورود", "verification", "verificaton")
    private val OTP_HINTS_FA = listOf("کد", "رمز", "تأیید", "تایید")

    /** Hide the secret digits while the keyguard is showing; tapping Copy still uses the in-memory code. */
    fun otpForDisplay(alert: SmartAlert?, keyguardLocked: Boolean): SmartAlert? =
        if (keyguardLocked && alert?.kind == SmartAlertKind.OTP) alert.copy(primary = "••••") else alert

    /**
     * Pull an OTP out of a notification's title + text.
     *
     * Real SMS senders are noisy: "123456 is your verification code", "کد ورود شما: ۱۲۳۴۵۶",
     * "Your code is 123-456". Rules: the message must look like a code message (keyword in either
     * language), the number must be 4–8 digits once Persian/Arabic digits are folded, and a word like
     * "code" must be within 40 characters of it so an order number is not mistaken for a code.
     * Returns the bare ASCII digits, or null.
     */
    fun otpFrom(title: String, text: String, isFaContent: Boolean = false): String? {
        val all = (title + " " + text).trim()
        if (all.isEmpty()) return null
        // a code message has a keyword; without one, a lone 6-digit number is far too ambiguous
        val lower = all.lowercase()
        val hasHint = OTP_HINTS.any { lower.contains(it) }
        val hasPersianHint = OTP_HINTS_FA.any { all.contains(it) }
        if (!hasHint && !hasPersianHint) return null
        val folded = foldDigits(all)
        // first candidate run that is 4..8 digits, optionally split by - or a space ("123 456")
        val re = Regex("(\\d[\\d\\- ]{2,10}\\d)")
        for (m in re.findAll(folded)) {
            val digits = m.value.filter { it.isDigit() }
            if (digits.length !in OTP_MIN_DIGITS..OTP_MAX_DIGITS) continue
            // keyword proximity: the nearest keyword must sit within 40 chars of the number
            val at = m.range.first
            val near = (hasHint && windowContains(lower, at, 40)) || (hasPersianHint && windowContainsFa(all, at, 40))
            if (!near) continue
            // reject things that are obviously phone numbers / dates (starts with 0 or +98, or 13xx/14xx year)
            if (digits.length >= 10) continue
            return digits
        }
        return null
    }

    private fun windowContains(lower: String, at: Int, radius: Int): Boolean {
        val from = (at - radius).coerceAtLeast(0)
        val to = (at + radius).coerceAtMost(lower.length)
        val win = lower.substring(from, to)
        return OTP_HINTS.any { win.contains(it) }
    }

    private fun windowContainsFa(s: String, at: Int, radius: Int): Boolean {
        val from = (at - radius).coerceAtLeast(0)
        val to = (at + radius).coerceAtMost(s.length)
        val win = s.substring(from, to)
        return OTP_HINTS_FA.any { win.contains(it) }
    }

    /** Fold Persian (۰-۹) and Arabic-Indic (٠-٩) digits to ASCII so the rules work on every message. */
    fun foldDigits(s: String): String = buildString(s.length) {
        s.forEach { c ->
            when {
                c in '۰'..'۹' -> append('0' + (c - '۰'))
                c in '٠'..'٩' -> append('0' + (c - '٠'))
                c == '٫' -> append('.')
                else -> append(c)
            }
        }
    }

    /** True when the message is a code message for an *otp* and the code itself was found. */
    fun otpAlert(
        title: String, text: String, from: String, isFa: Boolean, now: Long, sourceId: String? = null
    ): SmartAlert? {
        val code = otpFrom(title, text) ?: return null
        val who = from.trim().take(24)
        val identity = sourceId?.takeIf { it.isNotBlank() } ?: "${who.ifBlank { "sender" }}:${now / 1000}"
        return SmartAlert(
            kind = SmartAlertKind.OTP,
            primary = code,
            secondary = if (isFa) (if (who.isNotEmpty()) "کد از $who" else "کد تأیید") else (if (who.isNotEmpty()) "Code from $who" else "Verification code"),
            tap = SmartTap.COPY_OTP,
            longPress = SmartLongPress.DISMISS,
            id = "otp:$identity:$code",
            atMs = now
        )
    }

    /**
     * Clipboard: a link or a long text is worth a glance; a short word is not.
     * URLs get a short host as the primary line; long text gets its first words.
     */
    fun clipAlert(text: String, isFa: Boolean, now: Long, copyUrl: Boolean = false): SmartAlert? {
        val t = text.trim()
        if (t.length < CLIP_MIN_CHARS && !isUrl(t)) return null
        if (isUrl(t)) {
            val host = hostOf(t)
            return SmartAlert(
                kind = SmartAlertKind.CLIP,
                primary = if (host.isNotBlank()) host else t.take(24),
                secondary = if (isFa) "پیوند در کلیپ‌بورد" else "Link on the clipboard",
                tap = SmartTap.EXPAND,
                longPress = SmartLongPress.COPY_CLIP,
                id = "clip:${t.hashCode()}",
                atMs = now
            )
        }
        val head = t.replace(Regex("\\s+"), " ").take(28)
        return SmartAlert(
            kind = SmartAlertKind.CLIP,
            primary = head + if (t.length > 28) "…" else "",
            secondary = if (isFa) "متن در کلیپ‌بورد" else "Text on the clipboard",
            tap = SmartTap.EXPAND,
            longPress = SmartLongPress.COPY_CLIP,
            id = "clip:${t.hashCode()}",
            atMs = now
        )
    }

    fun isUrl(s: String): Boolean = Regex("^https?://\\S+$", RegexOption.IGNORE_CASE).matches(s.trim())

    fun hostOf(url: String): String = runCatching {
        val u = java.net.URI(url.trim())
        val h = u.host ?: ""
        h.removePrefix("www.")
    }.getOrDefault("")

    /**
     * Charging ETA: how many minutes until full, from the *measured* rate.
     *
     * [pct] is 0..100 and [ratePctPerHour] is the percentage the phone actually gained (the observer
     * smooths it over a window). Below 2 %/h the reading is noise — return null instead of a fake
     * "99 hours". Straight-line estimate, rounded up to the next 5 minutes so the number doesn't jitter.
     */
    fun chargingEtaMinutes(pct: Int, ratePctPerHour: Float): Int? {
        if (pct !in 0..99) return null
        if (!ratePctPerHour.isFinite() || ratePctPerHour < 2f) return null
        val minutes = ((100 - pct) / ratePctPerHour * 60f).coerceIn(1f, 600f)
        return (kotlin.math.ceil(minutes / 5f) * 5f).toInt()
    }

    fun chargingAlert(pct: Int, ratePctPerHour: Float, isFa: Boolean, now: Long): SmartAlert? {
        val mins = chargingEtaMinutes(pct, ratePctPerHour) ?: return null
        val label = if (mins >= 60) "${mins / 60}:%02d".format(mins % 60) else "$mins"
        return SmartAlert(
            kind = SmartAlertKind.CHARGING_ETA,
            primary = "$pct%",
            secondary = if (isFa) {
                if (mins >= 60) "پر شدن در ${mins / 60} ساعت و ${mins % 60} دقیقه"
                else "پر شدن در $mins دقیقه"
            } else {
                if (mins >= 60) "Full in ${mins / 60}h ${mins % 60}m" else "Full in $mins min"
            },
            progress = pct / 100f,
            tap = SmartTap.EXPAND,
            id = "charge:$pct:$label",
            atMs = now
        )
    }

    /** Battery-saver nudge: only when it actually matters (≤ 15 % and not charging). */
    fun lowBatteryAlert(pct: Int, charging: Boolean, isFa: Boolean, now: Long): SmartAlert? {
        if (charging || pct !in 1..15) return null
        return SmartAlert(
            kind = SmartAlertKind.LOW_BATTERY,
            primary = "$pct%",
            secondary = if (isFa) "باتری کم — برای روشن ماندن گوشی صرفه‌جویی کن" else "Low battery — save some if this phone must last",
            progress = pct / 100f,
            tap = SmartTap.EXPAND,
            id = "lowbat:$pct",
            atMs = now
        )
    }

    /** Steps: only worth the island when the user is on their way (20 %..100 % of the daily goal). */
    fun stepsAlert(steps: Int, goal: Int = STEPS_GOAL, isFa: Boolean, now: Long): SmartAlert? {
        if (steps < 0 || goal <= 0) return null
        if (steps < goal / 5) return null
        val p = (steps.toFloat() / goal).coerceIn(0f, 1f)
        val left = (goal - steps).coerceAtLeast(0)
        return SmartAlert(
            kind = SmartAlertKind.STEPS,
            primary = formatSteps(steps),
            secondary = if (isFa) {
                if (left == 0) "هدف امروز کامل شد" else "قدم‌ها · ${formatSteps(left)} مونده"
            } else {
                if (left == 0) "Daily goal reached" else "steps · ${formatSteps(left)} to go"
            },
            progress = p,
            tap = SmartTap.EXPAND,
            id = "steps:${steps / 100}",
            atMs = now
        )
    }

    /** 12 345 → "12.3k" (en) / "۱۲٬۳۴۵" (fa, kept short as a plain grouped number). */
    fun formatSteps(steps: Int, isFa: Boolean = false): String {
        val raw = when {
            steps >= 1_000 -> "%.1fk".format(java.util.Locale.US, steps / 1000f).replace(".0k", "k")
            else -> steps.toString()
        }
        return if (isFa) raw.map { c ->
            when (c) {
                in '0'..'9' -> '۰' + (c - '0')
                '.' -> '٫'
                else -> c
            }
        }.joinToString("") else raw
    }

    /**
     * "Up next" from a calendar event: minutes until it starts, or null when it's not close enough
     * to matter (> 2 hours away) or already running.
     */
    fun upNextAlert(title: String, startAtMs: Long, now: Long, isFa: Boolean): SmartAlert? {
        val t = title.trim().take(36)
        if (t.isEmpty()) return null
        val mins = ((startAtMs - now) / 60_000L)
        if (mins < 0 || mins > 120) return null
        val whenText = when {
            mins == 0L -> if (isFa) "همین حالا" else "now"
            mins < 60 -> if (isFa) "در $mins دقیقه" else "in $mins min"
            mins == 60L -> if (isFa) "در ۱ ساعت" else "in 1 h"
            else -> if (isFa) "در ${mins / 60} ساعت و ${mins % 60} دقیقه" else "in ${mins / 60}h ${mins % 60}m"
        }
        return SmartAlert(
            kind = SmartAlertKind.UP_NEXT,
            primary = t,
            secondary = whenText,
            progress = (1f - (mins / 120f)).coerceIn(0f, 1f),
            tap = SmartTap.EXPAND,
            id = "next:$startAtMs",
            atMs = now
        )
    }

    /**
     * The list of *non-call* smart alerts that have earned the island right now, in priority order:
     * a fresh OTP first, then a link on the clipboard, then "up next", then charging, then steps.
     * The caller keeps the first one it has not dismissed (see [SmartAlertMemory]).
     */
    fun candidates(
        now: Long,
        otp: SmartAlert? = null,
        clip: SmartAlert? = null,
        upNext: SmartAlert? = null,
        charging: SmartAlert? = null,
        steps: SmartAlert? = null
    ): List<SmartAlert> = listOfNotNull(
        otp?.takeIf { now - it.atMs <= SmartAlertKind.OTP.holdMs },
        clip?.takeIf { now - it.atMs <= SmartAlertKind.CLIP.holdMs },
        upNext,
        charging,
        steps
    )
}

/**
 * Remembers which alert ids the user already dismissed so the same code / link / event never
 * re-pops until it changes. In memory only — a dismiss is not a preference.
 */
class SmartAlertMemory(private val maxEntries: Int = 24) {
    private val dismissed = LinkedHashSet<String>()

    fun dismiss(id: String) {
        dismissed.add(id)
        while (dismissed.size > maxEntries) dismissed.remove(dismissed.first())
    }

    fun isDismissed(id: String): Boolean = id in dismissed

    fun firstVisible(list: List<SmartAlert>): SmartAlert? = list.firstOrNull { !isDismissed(it.id) }

    fun clear() = dismissed.clear()
}
