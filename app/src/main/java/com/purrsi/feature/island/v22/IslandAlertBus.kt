package com.purrsi.feature.island.v22

import android.content.ClipDescription
import android.content.ClipboardManager
import android.content.Context
import android.os.Build
import android.service.notification.StatusBarNotification
import com.purrsi.feature.island.IslandSmartAlerts
import com.purrsi.feature.island.SmartAlert
import com.purrsi.feature.island.SmartAlertKind
import com.purrsi.feature.island.SmartAlertMemory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * 2.2.0 — the in-memory bus that feeds the island's new smart live activities.
 *
 * Three sources, all already available to Purrsi (no new permission, nothing written to disk):
 *
 *  • **OTP** — for every posted notification the *text* is looked at in memory and, if it is a code
 *    message, the code is published for 45 s. The code itself is never stored; the only thing that
 *    survives is the digits being on the clipboard when the user taps "copy".
 *  • **Clipboard** — a link or long text copied by the user shows up while it is fresh (the system
 *    only lets a background app read the clipboard when it is in the foreground, which is exactly
 *    when the island matters; the caller handles the exception).
 *  • **Charging** — reads Android's battery-history time-to-full estimate when available; no percentage-slope
 *    extrapolation is used, and unavailable estimates stay hidden rather than guessed.
 *
 * Each alert is dismissed for the rest of its cycle by [SmartAlertMemory], so the same code/link
 * never re-pops after the user swipes it away.
 */
object IslandAlertBus {
    private val _otp = MutableStateFlow<SmartAlert?>(null)
    val otp: StateFlow<SmartAlert?> = _otp.asStateFlow()

    private val _clip = MutableStateFlow<SmartAlert?>(null)
    val clip: StateFlow<SmartAlert?> = _clip.asStateFlow()

    private val _charging = MutableStateFlow<SmartAlert?>(null)
    val charging: StateFlow<SmartAlert?> = _charging.asStateFlow()

    private val memory = SmartAlertMemory()

    // ---------------------------------------------------------------- charging rate

    private var chargingSessionId: Long? = null
    private var lowBatterySessionId: Long? = null

    // ---------------------------------------------------------------- notifications

    /**
     * Called from the notification listener for every posted notification. Cheap: a keyword scan
     * and a digit scan on the title+text strings the listener already parsed.
     */
    fun onNotification(context: Context, sbn: StatusBarNotification, appLabel: String, isFa: Boolean) {
        val n = sbn.notification ?: return
        if (sbn.isOngoing) return
        val ex = n.extras ?: return
        val title = ex.getCharSequence(android.app.Notification.EXTRA_TITLE)?.toString()?.trim().orEmpty()
        val text = (ex.getCharSequence(android.app.Notification.EXTRA_BIG_TEXT)
            ?: ex.getCharSequence(android.app.Notification.EXTRA_TEXT))?.toString()?.trim().orEmpty()
        if (title.isBlank() && text.isBlank()) return
        val now = System.currentTimeMillis()
        val alert = IslandSmartAlerts.otpAlert(
            title, text, appLabel, isFa, now, sourceId = sbn.key ?: "${sbn.packageName}:${sbn.id}"
        ) ?: return
        if (memory.isDismissed(alert.id)) return
        _otp.value = alert
    }

    // ---------------------------------------------------------------- clipboard

    /** Reads the clipboard once (foreground only) and publishes a link / long text alert. */
    fun readClipboard(context: Context, isFa: Boolean) {
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
        val text = runCatching {
            val clip = cm.primaryClip ?: return@runCatching null
            if (clip.itemCount == 0 || isSensitiveClip(clip.description)) return@runCatching null
            clip.getItemAt(0).coerceToText(context)?.toString()
        }.getOrNull()
        if (text.isNullOrBlank()) {
            clearClip()
            return
        }
        refreshClipboardText(text, isFa)
    }

    /** Avoid surfacing clipboard items explicitly marked sensitive by password/finance apps (API 33+). */
    internal fun isSensitiveClip(description: ClipDescription?): Boolean =
        Build.VERSION.SDK_INT >= 33 && runCatching {
            description?.extras?.getBoolean(ClipDescription.EXTRA_IS_SENSITIVE, false) == true
        }.getOrDefault(false)

    /** Same as [readClipboard] but from a text the caller already has (unit tests, paste events). */
    fun refreshClipboardText(text: String, isFa: Boolean) {
        val now = System.currentTimeMillis()
        val alert = IslandSmartAlerts.clipAlert(text, isFa, now) ?: run {
            _clip.value = null
            return
        }
        if (memory.isDismissed(alert.id)) return
        _clip.value = alert
    }

    fun clearClip() { _clip.value = null }
    fun clearOtp() { _otp.value = null }

    /** Clear only the exact transient alert whose expiry job fired; never erase a newer replacement. */
    fun expireTransient(id: String, atMs: Long) {
        if (id.isBlank()) return
        if (_otp.value?.let { it.id == id && it.atMs == atMs } == true) _otp.value = null
        if (_clip.value?.let { it.id == id && it.atMs == atMs } == true) _clip.value = null
    }

    // ---------------------------------------------------------------- charging

    /** Feed a battery reading and Android's remaining-charge estimate. No percentage-slope guess is used. */
    fun onBattery(
        pct: Int,
        charging: Boolean,
        isFa: Boolean,
        etaMillis: Long? = null,
        now: Long = System.currentTimeMillis()
    ) {
        if (pct !in 0..100) {
            chargingSessionId = null
            lowBatterySessionId = null
            _charging.value = null
            return
        }
        if (!charging) {
            chargingSessionId = null
            if (pct in 1..15) {
                if (lowBatterySessionId == null) lowBatterySessionId = now
                val lowBattery = IslandSmartAlerts.lowBatteryAlert(pct, charging = false, isFa = isFa, now = now)
                    ?.copy(id = "lowbat:$lowBatterySessionId")
                _charging.value = lowBattery?.takeIf { !memory.isDismissed(it.id) }
            } else {
                lowBatterySessionId = null
                _charging.value = null
            }
            return
        }
        lowBatterySessionId = null
        if (chargingSessionId == null) chargingSessionId = now
        val alert = IslandSmartAlerts.chargingAlertFromEta(pct, etaMillis, isFa, now)
            ?: IslandSmartAlerts.lowBatteryAlert(pct, charging, isFa, now)
        val sessionAlert = alert?.let {
            if (it.kind == com.purrsi.feature.island.SmartAlertKind.CHARGING_ETA) it.copy(id = "charge:$chargingSessionId") else it
        }
        _charging.value = sessionAlert?.takeIf { !memory.isDismissed(it.id) }
    }

    // ---------------------------------------------------------------- dismiss

    fun dismiss(id: String) {
        if (id.isBlank()) return
        memory.dismiss(id)
        if (_otp.value?.id == id) _otp.value = null
        if (_clip.value?.id == id) _clip.value = null
        if (_charging.value?.id == id) _charging.value = null
    }

    fun clearAll() {
        _otp.value = null
        _clip.value = null
        _charging.value = null
        memory.clear()
        chargingSessionId = null
        lowBatterySessionId = null
    }

    /** Tests only — reset the smoothing state between cases. */
    internal fun resetForTest() = clearAll()
}
