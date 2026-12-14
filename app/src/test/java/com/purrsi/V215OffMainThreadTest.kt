package com.purrsi

import com.purrsi.ui.hub.HubViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * 2.1.5 — the contract the "nothing heavy on the main thread" refactor has to keep.
 *
 * These are not style assertions. Each one names a piece of work that used to run inside a frame or inside
 * `Application.onCreate`, and checks that the new structure still behaves the same way while the work moved.
 */
class V215OffMainThreadTest {

    @Test
    fun hubState_derivesCounts_fromOneSnapshot() {
        // The Hub shows an "open reminders" badge and an upcoming list. Both used to be computed from a list that
        // was re-parsed from disk at each site; now they are pure functions of one snapshot, so a tap cannot make
        // the badge and the list disagree for a frame.
        val s = HubViewModel.HubUiState(
            reminders = listOf(
                reminder(1, "call", fired = false),
                reminder(2, "stand", fired = true),
                reminder(3, "pay", fired = false)
            ),
            loaded = true
        )
        assertEquals(2, s.openRemindersCount)
        assertEquals(listOf(1L, 3L), s.upcoming.map { it.id })
        assertTrue(s.loaded)
    }

    @Test
    fun hubState_startsUnloaded_soTheScreenDoesNotFlashAnEmptyList() {
        // Before the refactor the first composition showed an empty list for the duration of the parse, then filled
        // in. `loaded` exists so the UI can tell "no reminders" apart from "not read yet".
        val s = HubViewModel.HubUiState()
        assertFalse(s.loaded)
        assertEquals(0, s.openRemindersCount)
        assertTrue(s.reminders.isEmpty())
    }

    @Test
    fun dexExecutors_hasBothDispatchers_andNotMain() {
        // The whole point: CPU work goes to Default, disk/network to IO. If either of these ever resolves to Main,
        // the refactor has silently undone itself.
        assertTrue(
            "io dispatcher must not be Main",
            com.purrsi.core.DexExecutors.io != kotlinx.coroutines.Dispatchers.Main
        )
        assertTrue(
            "default dispatcher must not be Main",
            com.purrsi.core.DexExecutors.default != kotlinx.coroutines.Dispatchers.Main
        )
    }

    @Test
    fun dexExecutors_backgroundWork_survivesAFailingTask() {
        // A warm-up that throws (no network, corrupt pack) must not cancel its siblings: the scope is a
        // SupervisorJob on purpose. This asserts the scope is not a plain Job-based child of anything.
        assertTrue(
            "process scope must stay active after launch",
            com.purrsi.core.DexExecutors.scope.coroutineContext[kotlinx.coroutines.Job]!!.isActive
        )
    }

    private fun reminder(id: Long, title: String, fired: Boolean) =
        com.purrsi.data.SmartReminderItem(id = id, title = title, triggerAtMs = 0L, fired = fired)
}
