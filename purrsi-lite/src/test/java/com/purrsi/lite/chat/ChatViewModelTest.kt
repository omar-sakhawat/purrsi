package com.purrsi.lite.chat

import com.purrsi.lite.engine.ChatEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * The chat state machine, on the JVM, in milliseconds.
 *
 * This is the test the 2.1.5 build could not have: every assertion here runs against the same code the screen
 * runs, with no Robolectric, no Activity, no Compose clock and no 2 GB heap. If a change makes the send path block,
 * lose a message, or leave the UI stuck on "sending", one of these fails.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class ChatViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        // The view model launches on `viewModelScope`, which is Main; a test dispatcher makes it deterministic.
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun sending_appendsTheUserBubbleImmediately_beforeAnyWork() = runTest(dispatcher) {
        val vm = ChatViewModel(ChatEngine { "reply" }, dispatcher)
        vm.send("hello")

        // Not advanced yet: the user must already see their own message. This is the "tap is acknowledged in the
        // same frame" guarantee, and it is the one most easily lost in a refactor.
        assertEquals(1, vm.state.value.messages.size)
        assertEquals("hello", vm.state.value.messages[0].text)
        assertTrue(vm.state.value.messages[0].pending)
        assertTrue(vm.state.value.sending)
        assertEquals("", vm.state.value.draft)
    }

    @Test
    fun reply_settlesTheUserBubble_andAppendsTheAnswer() = runTest(dispatcher) {
        val vm = ChatViewModel(ChatEngine { "pong" }, dispatcher)
        vm.send("ping")
        advanceUntilIdle()

        val messages = vm.state.value.messages
        assertEquals(2, messages.size)
        assertFalse("user bubble must not stay pending", messages[0].pending)
        assertEquals("pong", messages[1].text)
        assertFalse(messages[1].fromUser)
        assertFalse(vm.state.value.sending)
    }

    @Test
    fun aFailedSend_keepsTheUsersText_andMarksItFailed() = runTest(dispatcher) {
        val vm = ChatViewModel(ChatEngine { throw java.io.IOException("offline") }, dispatcher)
        vm.send("keep me")
        advanceUntilIdle()

        val messages = vm.state.value.messages
        assertEquals("a failure must never silently drop what was typed", 1, messages.size)
        assertEquals("keep me", messages[0].text)
        assertTrue(messages[0].failed)
        assertFalse(vm.state.value.sending)
    }

    @Test
    fun aThrowingTransport_isTreatedAsFailure_notACash() = runTest(dispatcher) {
        val vm = ChatViewModel(ChatEngine { error("network down") }, dispatcher)
        vm.send("hello")
        advanceUntilIdle()

        assertEquals(1, vm.state.value.messages.size)
        assertTrue(vm.state.value.messages[0].failed)
    }

    @Test
    fun retry_resendsTheFailedText_once() = runTest(dispatcher) {
        var attempts = 0
        val vm = ChatViewModel(ChatEngine { if (attempts++ == 0) throw java.io.IOException("offline") else "ok" }, dispatcher)
        vm.send("again")
        advanceUntilIdle()
        assertTrue(vm.state.value.messages[0].failed)

        vm.retry()
        advanceUntilIdle()

        val messages = vm.state.value.messages
        // The failed bubble is removed and re-sent, so the user does not end up with a duplicate of their own line.
        assertEquals(listOf("again", "ok"), messages.map { it.text })
        assertFalse(messages.any { it.failed })
    }

    @Test
    fun blankInput_isIgnored() = runTest(dispatcher) {
        val vm = ChatViewModel(ChatEngine { "reply" }, dispatcher)
        vm.send("   ")
        advanceUntilIdle()
        assertTrue(vm.state.value.messages.isEmpty())
        assertFalse(vm.state.value.sending)
    }

    @Test
    fun aSecondSendWhileSending_isIgnored_soOrderIsPreserved() = runTest(dispatcher) {
        val vm = ChatViewModel(ChatEngine { "reply" }, dispatcher)
        vm.send("first")
        vm.send("second")
        advanceUntilIdle()

        assertEquals(listOf("first", "reply"), vm.state.value.messages.map { it.text })
    }

    @Test
    fun theDraft_survives_becauseItIsState() = runTest(dispatcher) {
        val vm = ChatViewModel(ChatEngine { "reply" }, dispatcher)
        vm.onDraftChanged("half-typed")
        assertEquals("half-typed", vm.state.value.draft)
    }
}
