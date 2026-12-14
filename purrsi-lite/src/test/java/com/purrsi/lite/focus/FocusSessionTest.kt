package com.purrsi.lite.focus

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** The timer's arithmetic, on the JVM. No Activity, no clock, no Robolectric. */
class FocusSessionTest {

    @Test
    fun startsPausedAt25Minutes() {
        val s = FocusSession()
        assertEquals(25 * 60, s.remainingSec)
        assertFalse(s.running)
        assertEquals("25:00", FocusFormat.clock(s.remainingSec))
    }

    @Test
    fun tickOnlyMovesWhenRunning() {
        val paused = FocusSession()
        assertEquals(paused, paused.tick())

        val running = paused.toggle()
        assertTrue(running.running)
        assertEquals(25 * 60 - 1, running.tick().remainingSec)
    }

    @Test
    fun reachingZeroCompletesExactlyOnce() {
        var s = FocusSession(remainingSec = 2, running = true)
        s = s.tick()
        assertEquals(1, s.remainingSec)
        assertTrue(s.running)

        s = s.tick()
        assertEquals(0, s.remainingSec)
        assertFalse(s.running)
        assertEquals(1, s.completed)

        // Ticking again after the end must not count the session twice.
        assertEquals(1, s.tick().completed)
        assertEquals(0, s.tick().remainingSec)
    }

    @Test
    fun progressIsZeroAtStartAndOneAtEnd() {
        assertEquals(0f, FocusSession().progress)
        assertEquals(1f, FocusSession(remainingSec = 0).progress)
        assertEquals(0.5f, FocusSession(remainingSec = 12 * 60 + 30).progress, 0.001f)
    }

    @Test
    fun toggleAtZeroRestartsTheFullDuration() {
        val done = FocusSession(remainingSec = 0, running = false)
        val again = done.toggle()
        assertEquals(25 * 60, again.remainingSec)
        assertFalse(again.running)
    }

    @Test
    fun changingMinutesResetsAndPauses() {
        val s = FocusSession().toggle().withDuration(50)
        assertEquals(50 * 60, s.remainingSec)
        assertEquals(50 * 60, s.durationSec)
        assertFalse(s.running)
    }

    @Test
    fun clockFormatPadsAndClamps() {
        assertEquals("00:00", FocusFormat.clock(-5))
        assertEquals("00:07", FocusFormat.clock(7))
        assertEquals("25:00", FocusFormat.clock(1500))
        assertEquals("100:00", FocusFormat.clock(6000))
    }
}
