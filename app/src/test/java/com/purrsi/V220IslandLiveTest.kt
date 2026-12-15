package com.purrsi

import android.app.Notification
import android.app.PendingIntent
import android.content.Intent
import androidx.test.core.app.ApplicationProvider
import com.purrsi.DexNotificationListenerService
import com.purrsi.feature.island.DexExternalClock
import com.purrsi.feature.island.ExternalClockActivity
import com.purrsi.feature.island.IslandSmartAlerts
import com.purrsi.feature.island.SmartAlertKind
import com.purrsi.feature.island.v22.CallState
import com.purrsi.feature.island.v22.DexCallWatch
import com.purrsi.feature.island.v22.IslandAlertBus
import com.purrsi.ui.DexIslandModel
import com.purrsi.ui.IslandMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * 2.2.0 — the island's new live activities: the call card, the priority ladder they sit in, and the
 * call-watch registry that feeds them. Robolectric only for building a real Notification.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = DexApplication::class)
class V220IslandLiveTest {

    @Before
    fun reset() {
        DexCallWatch.clear()
        DexExternalClock.resetForTest()
        IslandAlertBus.resetForTest()
    }

    private fun ctx() = ApplicationProvider.getApplicationContext<android.content.Context>()

    private fun callNotification(title: String, actions: List<String>): Notification {
        val b = Notification.Builder(ctx(), "test")
            .setContentTitle(title)
            .setContentText("Incoming call")
            .setSmallIcon(android.R.drawable.sym_call_incoming)
            .setCategory(Notification.CATEGORY_CALL)
        actions.forEachIndexed { i, label ->
            val pi = PendingIntent.getBroadcast(
                ctx(), i + 10,
                Intent("com.purrsi.TEST_$i").setPackage("com.purrsi"),
                PendingIntent.FLAG_IMMUTABLE
            )
            b.addAction(Notification.Action.Builder(null, label, pi).build())
        }
        return b.build()
    }

    // ------------------------------------------------------------------ call detection

    @Test
    fun call_isDetectedFromAnswerAction_andOffersBothButtons() {
        val n = callNotification("Ali", listOf("Decline", "Answer"))
        assertTrue(CallState.isRinging(n))
        val c = CallState.fromParts("call-key", "com.android.dialer", n, "Phone", now = 1_000L)
        assertNotNull(c)
        assertEquals("Ali", c!!.name)
        assertTrue(c.canAnswer && c.canDecline)
        assertEquals("call-key", c.key)
        assertEquals("Phone", c.appLabel)
    }

    @Test
    fun persianCaller_actionsAreRecognised() {
        val n = callNotification("سارا", listOf("رد کردن", "پاسخ"))
        val c = CallState.fromParts("k2", "com.android.dialer", n, "تلفن", 1_000L)
        assertNotNull(c)
        assertEquals("سارا", c!!.name)
        assertTrue(c.canAnswer && c.canDecline)
    }

    @Test
    fun call_withoutAnswerAction_isNotRinging_andMissedCallIsRecognised() {
        val n = Notification.Builder(ctx(), "test")
            .setContentTitle("Missed call")
            .setContentText("Ali")
            .setSmallIcon(android.R.drawable.sym_call_incoming)
            .setCategory(Notification.CATEGORY_CALL)
            .build()
        assertFalse(CallState.isRinging(n))
        assertTrue(CallState.isMissedCall(n))
        assertNull(CallState.fromParts("k3", "com.android.dialer", n, "Phone", 1_000L))
    }

    @Test
    fun activeCall_keepsElapsedTimeAndExposesOnlySourceHangupAction() {
        val incoming = callNotification("Ali", listOf("Decline", "Answer"))
        val active = callNotification("Ali", listOf("Mute", "End"))
        assertFalse(DexExternalClock.isClockNotification(active))
        DexCallWatch.onPostedParts("active-call", "com.android.dialer", incoming, "Phone", now = 10_000L)
        DexCallWatch.onPostedParts("active-call", "com.android.dialer", active, "Phone", now = 18_000L)
        val state = DexCallWatch.state.value
        assertNotNull(state)
        assertEquals(com.purrsi.feature.island.v22.CallPhase.ACTIVE, state!!.phase)
        assertEquals(10_000L, state.sinceMs)
        assertEquals(8, state.elapsedSec(18_000L))
        assertFalse(state.canAnswer)
        assertFalse(state.canDecline)
        assertTrue(state.canHangup)

        // The caller label "From Ali" must not be mistaken for a missed-call marker.
        val withFromName = callNotification("From Ali", listOf("Mute", "End"))
        assertFalse(CallState.isMissedCall(withFromName))
        assertTrue(CallState.isActiveCall(withFromName))
    }

    @Test
    fun callerName_prefersTheNonGenericField() {
        assertEquals("Ali", CallState.callerName("Ali", "Incoming call", "Phone"))
        assertEquals("Ali", CallState.callerName("Incoming call", "Ali", "Phone"))
        assertEquals("Phone", CallState.callerName("Incoming call", "calling", "Phone"))
        // both fields generic/blank → the fallback wins; nothing at all stays blank (the card renders "Unknown")
        assertEquals("", CallState.callerName("", "", ""))
    }

    @Test
    fun call_expiresAfterThreeMinutes_andElapsedCountsUp() {
        val n = callNotification("Ali", listOf("Decline", "Answer"))
        val c = CallState.fromParts("k", "p", n, "Phone", now = 1_000L)!!
        assertEquals(0, c.elapsedSec(1_000L))
        assertEquals(65, c.elapsedSec(66_000L))
        assertTrue(c.alive(1_000L + 179_000L))
        assertFalse(c.alive(1_000L + 181_000L))
    }

    @Test
    fun callWatch_publishesClearsAndExpires() {
        val n = callNotification("Ali", listOf("Decline", "Answer"))
        DexCallWatch.onPostedParts("call-key", "com.android.dialer", n, "Phone", now = 5_000L)
        assertNotNull(DexCallWatch.state.value)
        assertEquals("Ali", DexCallWatch.state.value?.name)
        // Sending the answer action must retain the snapshot until the dialer posts its active-call update.
        assertTrue(DexCallWatch.answer(ctx()))
        assertNotNull(DexCallWatch.state.value)

        // a "call ended" notification with the same key clears the ring
        val ended = Notification.Builder(ctx(), "test")
            .setContentTitle("Call ended").setSmallIcon(android.R.drawable.sym_call_incoming)
            .setCategory(Notification.CATEGORY_CALL).build()
        DexCallWatch.onPostedParts("call-key", "com.android.dialer", ended, "Phone", now = 9_000L)
        assertNull(DexCallWatch.state.value)

        // and a stale ring is dropped by expire() after 3 minutes
        DexCallWatch.onPostedParts("call-key", "com.android.dialer", n, "Phone", now = 20_000L)
        DexCallWatch.expire(now = 20_000L + 60_000L)
        assertNotNull(DexCallWatch.state.value)
        DexCallWatch.expire(now = 20_000L + 181_000L)
        assertNull(DexCallWatch.state.value)

        DexCallWatch.onPostedParts("call-key", "com.android.dialer", n, "Phone", now = 300_000L)
        DexCallWatch.onRemovedKey("call-key")
        assertNull(DexCallWatch.state.value)
    }

    // ------------------------------------------------------------------ island priority ladder

    @Test
    fun callOutranksEverythingExceptTheGame() {
        fun mode(call: Boolean, game: Boolean = false, expanded: Boolean = false) = DexIslandModel.primaryMode(
            expanded = expanded, hasEvent = false, liveState = com.purrsi.live.LiveState.LISTENING,
            isLoadingChat = false, focusRemainingSecs = 300, mediaPlaying = true, hasStatus = true,
            catInside = true, callActive = call, gameActive = game
        )
        assertEquals(IslandMode.CALL, mode(call = true))
        assertEquals(IslandMode.CALL, mode(call = true, expanded = true))
        assertEquals(IslandMode.GAME, mode(call = true, game = true))
        assertEquals(IslandMode.LISTENING, mode(call = false))
    }

    @Test
    fun otpBeatsRecording_butLosesToVoice() {
        fun mode(live: com.purrsi.live.LiveState, otp: Boolean) = DexIslandModel.primaryMode(
            expanded = false, hasEvent = false, liveState = live, isLoadingChat = false,
            focusRemainingSecs = 0, mediaPlaying = false, hasStatus = false, catInside = false,
            recordingActive = true, otpActive = otp
        )
        assertEquals(IslandMode.OTP, mode(com.purrsi.live.LiveState.IDLE, otp = true))
        assertEquals(IslandMode.LISTENING, mode(com.purrsi.live.LiveState.LISTENING, otp = true))
        assertEquals(IslandMode.RECORDING, mode(com.purrsi.live.LiveState.IDLE, otp = false))
    }

    @Test
    fun chargingOutranksMedia_butYieldsToEverythingAboveIt() {
        fun mode(charging: Boolean, media: Boolean = false) = DexIslandModel.primaryMode(
            expanded = false, hasEvent = false, liveState = com.purrsi.live.LiveState.IDLE,
            isLoadingChat = false, focusRemainingSecs = 0, mediaPlaying = media, hasStatus = false,
            catInside = true, chargingActive = charging
        )
        assertEquals(IslandMode.CHARGING, mode(charging = true, media = false))
        // 2.2.0 ladder: charging sits above media, so the pill shows the charge while a track plays
        assertEquals(IslandMode.CHARGING, mode(charging = true, media = true))
        assertEquals(IslandMode.MEDIA, mode(charging = false, media = true))
        assertEquals(IslandMode.CAT, mode(charging = false))
    }

    @Test
    fun clipIsASplitBubble_whenSomethingElseHoldsThePill() {
        val secondary = DexIslandModel.secondaryMode(
            IslandMode.LISTENING, 0, mediaPlaying = false, clipActive = true
        )
        assertEquals(IslandMode.CLIP, secondary)
        assertTrue(IslandMode.CLIP.isCompactActivity)
        assertTrue(IslandMode.OTP.isCompactActivity)
        assertTrue(IslandMode.CHARGING.isCompactActivity)
        assertTrue(IslandMode.CALL.isCompactActivity)
    }

    @Test
    fun newModes_haveSizesAndLabels() {
        val otp = DexIslandModel.sizeFor(IslandMode.OTP, false, false)
        val call = DexIslandModel.sizeFor(IslandMode.CALL, false, false)
        assertTrue(call.widthDp > otp.widthDp)
        assertTrue(call.heightDp >= 44f)
        listOf(IslandMode.CALL, IslandMode.OTP, IslandMode.CLIP, IslandMode.CHARGING).forEach { m ->
            assertTrue(com.purrsi.ui.islandAccessibilityLabel(m, true).isNotBlank())
            assertTrue(com.purrsi.ui.islandAccessibilityLabel(m, false).isNotBlank())
        }
    }

    // ------------------------------------------------------------------ alert plumbing

    @Test
    fun batteryBusPublishesLowBatteryOnlyWhileUnplugged() {
        IslandAlertBus.onBattery(12, charging = false, isFa = true, now = 10_000L)
        assertEquals(SmartAlertKind.LOW_BATTERY, IslandAlertBus.charging.value?.kind)
        assertEquals("12%", IslandAlertBus.charging.value?.primary)
        val dismissedId = IslandAlertBus.charging.value!!.id
        IslandAlertBus.dismiss(dismissedId)
        IslandAlertBus.onBattery(11, charging = false, isFa = true, now = 10_500L)
        assertNull(IslandAlertBus.charging.value) // percentage changes do not resurrect a dismissed warning

        IslandAlertBus.onBattery(16, charging = false, isFa = true, now = 11_000L)
        assertNull(IslandAlertBus.charging.value)
        IslandAlertBus.onBattery(12, charging = false, isFa = true, now = 12_000L)
        assertNotNull(IslandAlertBus.charging.value) // a new low-battery episode may notify again
        assertTrue(IslandAlertBus.charging.value!!.id != dismissedId)

        IslandAlertBus.onBattery(12, charging = true, isFa = true, now = 13_000L)
        assertNull(IslandAlertBus.charging.value) // no measured rate yet; not a low-battery warning while plugged
    }

    @Test
    fun transientClipboardAlertsExpireAndOldExpiryCannotClearReplacement() {
        IslandAlertBus.refreshClipboardText("This copied paragraph is long enough to appear as a clipboard alert number one.", false)
        val first = IslandAlertBus.clip.value!!
        IslandAlertBus.refreshClipboardText("This copied paragraph is long enough to appear as a clipboard alert number two.", false)
        val second = IslandAlertBus.clip.value!!
        IslandAlertBus.expireTransient(first.id, first.atMs)
        assertEquals(second.id, IslandAlertBus.clip.value?.id)
        IslandAlertBus.expireTransient(second.id, second.atMs)
        assertNull(IslandAlertBus.clip.value)
    }

    @Test
    fun dismissedChargingEstimateDoesNotReappearForEveryPercentageChange() {
        IslandAlertBus.onBattery(50, charging = true, isFa = false, etaMillis = 2 * 60 * 60_000L, now = 1_000L)
        IslandAlertBus.onBattery(55, charging = true, isFa = false, etaMillis = 2 * 60 * 60_000L, now = 3_601_000L)
        val id = IslandAlertBus.charging.value?.id
        assertNotNull(id)
        IslandAlertBus.dismiss(id!!)
        IslandAlertBus.onBattery(56, charging = true, isFa = false, etaMillis = 90 * 60_000L, now = 7_201_000L)
        assertNull(IslandAlertBus.charging.value)

        // Unplugging starts a new charge cycle; its later estimate can be surfaced again.
        IslandAlertBus.onBattery(55, charging = false, isFa = false, now = 7_202_000L)
        IslandAlertBus.onBattery(55, charging = true, isFa = false, now = 7_203_000L)
        IslandAlertBus.onBattery(60, charging = true, isFa = false, etaMillis = 60 * 60_000L, now = 10_803_000L)
        assertNotNull(IslandAlertBus.charging.value)
        assertTrue(IslandAlertBus.charging.value!!.id != id)
    }

    @Test
    fun explicitlySensitiveClipboardItemsAreNeverSurfaced() {
        val description = android.content.ClipDescription("secret", arrayOf("text/plain"))
        description.extras = android.os.PersistableBundle().apply {
            putBoolean(android.content.ClipDescription.EXTRA_IS_SENSITIVE, true)
        }
        assertTrue(IslandAlertBus.isSensitiveClip(description))
        assertFalse(IslandAlertBus.isSensitiveClip(android.content.ClipDescription("plain", arrayOf("text/plain"))))
    }

    @Test
    fun mediaNotificationStateDoesNotConfusePausedWithPlaying() {
        val plain = Notification.Builder(ctx(), "test").setSmallIcon(android.R.drawable.sym_def_app_icon).build()
        val transport = Notification.Builder(ctx(), "test").setSmallIcon(android.R.drawable.sym_def_app_icon)
            .setCategory(Notification.CATEGORY_TRANSPORT).build()
        assertFalse(DexNotificationListenerService.isMediaNotification(plain))
        assertTrue(DexNotificationListenerService.isMediaNotification(transport))
        assertTrue(DexNotificationListenerService.isPlaybackPlaying(android.media.session.PlaybackState.STATE_PLAYING))
        assertFalse(DexNotificationListenerService.isPlaybackPlaying(android.media.session.PlaybackState.STATE_PAUSED))
        assertFalse(DexNotificationListenerService.isPlaybackActive(android.media.session.PlaybackState.STATE_BUFFERING))
        assertFalse(DexNotificationListenerService.isPlaybackActive(android.media.session.PlaybackState.STATE_PAUSED))
        assertFalse(DexNotificationListenerService.isPlaybackActive(android.media.session.PlaybackState.STATE_STOPPED))
    }

    @Test
    fun externalClockTimerNotificationBecomesIslandClockAndKeepsSourceActions() {
        val now = 1_000_000L
        val pause = PendingIntent.getBroadcast(ctx(), 81, Intent("test.PAUSE").setPackage(ctx().packageName), PendingIntent.FLAG_IMMUTABLE)
        val stop = PendingIntent.getBroadcast(ctx(), 82, Intent("test.STOP").setPackage(ctx().packageName), PendingIntent.FLAG_IMMUTABLE)
        val notification = Notification.Builder(ctx(), "test")
            .setContentTitle("Kitchen timer")
            .setContentText("05:30 remaining")
            .setCategory(Notification.CATEGORY_ALARM)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .addAction(Notification.Action.Builder(null, "Pause", pause).build())
            .addAction(Notification.Action.Builder(null, "Cancel", stop).build())
            .build()
        val activity = DexExternalClock.parse("clock-key", "com.google.android.deskclock", notification, now, "Clock")
        assertNotNull(activity)
        assertEquals(ExternalClockActivity.Kind.TIMER, activity!!.kind)
        assertEquals(330_000L, activity.remainingMs)
        assertNotNull(activity.pauseAction)
        assertNotNull(activity.stopAction)
        val clock = activity.toClockState(now)!!
        assertEquals(330_000L, clock.timer.leftMs(now))
        assertEquals(300_000L, clock.timer.leftMs(now + 30_000L))
    }

    @Test
    fun genericDownloadWithTimeLeftAndStopActionIsNotStolenAsAClock() {
        val stop = PendingIntent.getBroadcast(ctx(), 85, Intent("test.DOWNLOAD_STOP").setPackage(ctx().packageName), PendingIntent.FLAG_IMMUTABLE)
        val notification = Notification.Builder(ctx(), "test")
            .setContentTitle("Archive download")
            .setContentText("8 minutes left")
            .setCategory(Notification.CATEGORY_PROGRESS)
            .setProgress(100, 40, false)
            .setSmallIcon(android.R.drawable.stat_sys_download)
            .addAction(Notification.Action.Builder(null, "Stop", stop).build())
            .build()
        assertFalse(DexExternalClock.isClockNotification(notification))
    }

    @Test
    fun externalStopwatchNotificationUsesChronometerElapsedTime() {
        val now = 1_000_000L
        val lap = PendingIntent.getBroadcast(ctx(), 83, Intent("test.LAP").setPackage(ctx().packageName), PendingIntent.FLAG_IMMUTABLE)
        val reset = PendingIntent.getBroadcast(ctx(), 84, Intent("test.RESET").setPackage(ctx().packageName), PendingIntent.FLAG_IMMUTABLE)
        val notification = Notification.Builder(ctx(), "test")
            .setContentTitle("Stopwatch")
            .setContentText("02:15")
            .setWhen(now - 135_000L)
            .setUsesChronometer(true)
            .setCategory(Notification.CATEGORY_ALARM)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .addAction(Notification.Action.Builder(null, "Lap", lap).build())
            .addAction(Notification.Action.Builder(null, "Reset", reset).build())
            .build()
        val activity = DexExternalClock.parse("stopwatch-key", "com.android.deskclock", notification, now, "Clock")
        assertNotNull(activity)
        assertEquals(ExternalClockActivity.Kind.STOPWATCH, activity!!.kind)
        assertEquals(135_000L, activity.elapsedMs)
        assertTrue(activity.toClockState(now)!!.stopwatch.running)
    }

    @Test
    fun otpAlertFromRealNotificationText() {
        val a = IslandSmartAlerts.otpAlert("Telegram", "Your login code: 551204", "Telegram", false, now = 1L)
        assertNotNull(a)
        assertEquals(SmartAlertKind.OTP, a!!.kind)
        assertEquals("551204", a.primary)
    }
}
