package com.purrsi

import com.purrsi.feature.island.IslandSmartAlerts
import com.purrsi.feature.island.SmartAlertKind
import com.purrsi.feature.island.SmartAlertMemory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * 2.2.0 — rules behind the island's new live activities (call / OTP / clipboard / charging ETA /
 * steps / up-next). Pure JVM: no Robolectric, no Android.
 */
class IslandSmartAlertsTest {

    // ------------------------------------------------------------------ OTP

    @Test
    fun otp_english_sms_is_read() {
        assertEquals("482913", IslandSmartAlerts.otpFrom("Google", "G-482913 is your Google verification code."))
        assertEquals("123456", IslandSmartAlerts.otpFrom("", "Your code is 123-456, valid for 5 minutes"))
    }

    @Test
    fun otp_persian_digits_are_folded() {
        assertEquals("123456", IslandSmartAlerts.otpFrom("کد ورود", "کد ورود شما: ۱۲۳۴۵۶"))
        assertEquals("987654", IslandSmartAlerts.otpFrom("", "رمز تأیید ۹۸۷۶۵۴ است"))
        // Arabic-Indic digits (٠-٩)
        assertEquals("246810", IslandSmartAlerts.otpFrom("", "رمز تأیید ٢٤٦٨١٠"))
    }

    @Test
    fun otp_without_a_keyword_is_not_guessed() {
        assertNull(IslandSmartAlerts.otpFrom("علی", "سفارش 123456 ارسال شد"))
        assertNull(IslandSmartAlerts.otpFrom("Shop", "Order 482913 shipped"))
        assertNull(IslandSmartAlerts.otpFrom("Bank", "Your balance is 482913"))
    }

    @Test
    fun otp_keyword_far_away_does_not_match_a_number() {
        val text = "کد ورود شما ثبت شد. " + ".".repeat(80) + " شماره پیگیری 123456"
        assertNull(IslandSmartAlerts.otpFrom("", text))
    }

    @Test
    fun otpDismissIdentity_isStableForNotificationUpdates_butChangesForANewNotification() {
        val first = IslandSmartAlerts.otpAlert("SMS", "Your code is 123456", "SMS", false, 1_000L, "notif-key")!!
        val updated = IslandSmartAlerts.otpAlert("SMS", "Your code is 123456", "SMS", false, 9_000L, "notif-key")!!
        val next = IslandSmartAlerts.otpAlert("SMS", "Your code is 123456", "SMS", false, 9_000L, "new-notif-key")!!
        assertEquals(first.id, updated.id)
        assertFalse(first.id == next.id)
    }

    @Test
    fun otp_alert_has_copy_tap_and_dismiss_long_press() {
        val a = IslandSmartAlerts.otpAlert("Google", "G-482913 is your Google verification code.", "Google", isFa = false, now = 1_000L)
        assertNotNull(a)
        assertEquals(SmartAlertKind.OTP, a!!.kind)
        assertEquals("482913", a.primary)
        assertEquals(com.purrsi.feature.island.SmartTap.COPY_OTP, a.tap)
        assertEquals(com.purrsi.feature.island.SmartLongPress.DISMISS, a.longPress)
        assertTrue(a.secondary.contains("Google"))
    }

    @Test
    fun otp_digits_are_masked_on_keyguard_but_remain_available_for_explicit_copy() {
        val secret = IslandSmartAlerts.otpAlert("Google", "Your verification code is 482913", "Google", false, 1_000L)!!
        val visible = IslandSmartAlerts.otpForDisplay(secret, keyguardLocked = false)
        val locked = IslandSmartAlerts.otpForDisplay(secret, keyguardLocked = true)
        assertEquals("482913", visible?.primary)
        assertEquals("••••", locked?.primary)
        assertEquals(secret.id, locked?.id)
        assertEquals(secret.tap, locked?.tap)
        assertEquals("482913", secret.primary)
    }

    // ------------------------------------------------------------------ clipboard

    @Test
    fun clip_link_shows_host_only() {
        val a = IslandSmartAlerts.clipAlert("https://www.example.com/a/very/long/path?with=query&more=1", isFa = false, now = 5L)
        assertNotNull(a)
        assertEquals(SmartAlertKind.CLIP, a!!.kind)
        assertEquals("example.com", a.primary)
    }

    @Test
    fun clip_short_word_is_ignored() {
        assertNull(IslandSmartAlerts.clipAlert("hello", isFa = true, now = 5L))
        assertNull(IslandSmartAlerts.clipAlert("   ", isFa = true, now = 5L))
    }

    @Test
    fun clip_long_text_shows_head() {
        val long = "این یک متن طولانی است که در کلیپ‌بورد کاربر قرار گرفته و باید کوتاه نمایش داده شود."
        val a = IslandSmartAlerts.clipAlert(long, isFa = true, now = 5L)
        assertNotNull(a)
        assertTrue(a!!.primary.length <= 30)
        assertTrue(a.primary.endsWith("…"))
    }

    // ------------------------------------------------------------------ charging

    @Test
    fun chargingEta_is_rounded_up_to_five_minutes() {
        // 50 % at 25 %/h → 2 h → 120 min
        assertEquals(120, IslandSmartAlerts.chargingEtaMinutes(50, 25f))
        // 90 % at 30 %/h → 20 min
        assertEquals(20, IslandSmartAlerts.chargingEtaMinutes(90, 30f))
        // 97 % at 20 %/h → 9 min → rounded to 10
        assertEquals(10, IslandSmartAlerts.chargingEtaMinutes(97, 20f))
    }

    @Test
    fun chargingEta_rejects_noise_and_bad_levels() {
        assertNull(IslandSmartAlerts.chargingEtaMinutes(50, 1.9f))
        assertNull(IslandSmartAlerts.chargingEtaMinutes(50, 0f))
        assertNull(IslandSmartAlerts.chargingEtaMinutes(50, Float.NaN))
        assertNull(IslandSmartAlerts.chargingEtaMinutes(50, Float.POSITIVE_INFINITY))
        assertNull(IslandSmartAlerts.chargingEtaMinutes(100, 30f))
        assertNull(IslandSmartAlerts.chargingEtaMinutes(0, -5f))
        assertNull(IslandSmartAlerts.chargingEtaMinutes(-1, 30f))
    }

    @Test
    fun chargingAlert_has_the_level_and_estimate() {
        val a = IslandSmartAlerts.chargingAlert(50, 25f, isFa = false, now = 1L)
        assertNotNull(a)
        assertEquals("50%", a!!.primary)
        assertTrue(a.secondary.contains("2h"))
        assertEquals(0.5f, a.progress, 0.001f)
    }

    @Test
    fun lowBatteryOnlyWhenNotCharging() {
        val warning = IslandSmartAlerts.lowBatteryAlert(9, charging = false, isFa = true, now = 1L)
        assertNotNull(warning)
        assertEquals(SmartAlertKind.LOW_BATTERY, warning!!.kind)
        assertNull(IslandSmartAlerts.lowBatteryAlert(9, charging = true, isFa = true, now = 1L))
        assertNull(IslandSmartAlerts.lowBatteryAlert(20, charging = false, isFa = true, now = 1L))
    }

    @Test
    fun formatSteps_usesPersianDigitsWhenRequested() {
        assertEquals("۴٫۲k", IslandSmartAlerts.formatSteps(4200, isFa = true))
        assertEquals("4.2k", IslandSmartAlerts.formatSteps(4200, isFa = false))
    }

    // ------------------------------------------------------------------ steps

    @Test
    fun steps_appear_only_after_a_fifth_of_the_goal() {
        assertNull(IslandSmartAlerts.stepsAlert(1500, 10_000, isFa = false, now = 1L))
        val a = IslandSmartAlerts.stepsAlert(4200, 10_000, isFa = false, now = 1L)
        assertNotNull(a)
        assertEquals("4.2k", a!!.primary)
        assertTrue(a.secondary.contains("5.8k"))
        assertEquals(0.42f, a.progress, 0.001f)
    }

    // ------------------------------------------------------------------ up next

    @Test
    fun upNextOnlyWithin_two_hours() {
        val now = 1_000_000L
        assertNull(IslandSmartAlerts.upNextAlert("Standup", now + 3 * 3_600_000L, now, false))
        assertNull(IslandSmartAlerts.upNextAlert("Standup", now - 60_000L, now, false))
        assertNull(IslandSmartAlerts.upNextAlert("  ", now + 600_000L, now, false))
        val a = IslandSmartAlerts.upNextAlert("Standup", now + 25 * 60_000L, now, false)
        assertNotNull(a)
        assertEquals("Standup", a!!.primary)
        assertTrue(a.secondary.contains("25"))
    }

    // ------------------------------------------------------------------ candidates + dismiss memory

    @Test
    fun candidates_drop_expired_otp_and_keep_priority_order() {
        val now = 100_000L
        val freshOtp = IslandSmartAlerts.otpAlert("G", "your code is 123456", "G", false, now - 5_000L)!!
        val staleOtp = IslandSmartAlerts.otpAlert("G", "your code is 123456", "G", false, now - 60_000L)!!
        val up = IslandSmartAlerts.upNextAlert("Standup", now + 600_000L, now, false)!!
        assertTrue(IslandSmartAlerts.candidates(now, otp = freshOtp, upNext = up).first().kind == SmartAlertKind.OTP)
        val staleList = IslandSmartAlerts.candidates(now, otp = staleOtp, upNext = up)
        assertEquals(1, staleList.size)
        assertEquals(SmartAlertKind.UP_NEXT, staleList.first().kind)
    }

    @Test
    fun dismissMemory_hides_the_same_id_until_it_changes() {
        val now = 100_000L
        val a = IslandSmartAlerts.otpAlert("G", "your code is 123456", "G", false, now)!!
        val mem = SmartAlertMemory()
        assertEquals(a.id, mem.firstVisible(listOf(a))?.id)
        mem.dismiss(a.id)
        assertNull(mem.firstVisible(listOf(a)))
        // a different code is a different id → visible again
        val b = IslandSmartAlerts.otpAlert("G", "your code is 654321", "G", false, now)!!
        assertEquals(b.id, mem.firstVisible(listOf(a, b))?.id)
        assertFalse(a.id == b.id)
    }
}
