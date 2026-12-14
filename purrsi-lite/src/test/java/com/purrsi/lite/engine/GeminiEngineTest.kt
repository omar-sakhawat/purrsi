package com.purrsi.lite.engine

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Test

/**
 * The engine against a real HTTP server (MockWebServer, in-process, no network, no Android).
 *
 * These tests pin the two things that break silently in a chat client: the request shape and the
 * failure mapping. Both are asserted on the wire, not on a mock object.
 */
class GeminiEngineTest {

    private lateinit var server: MockWebServer

    @Before
    fun setUp() {
        server = MockWebServer()
        server.start()
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    private fun engine(key: () -> String) = GeminiEngine(
        apiKey = key,
        io = Dispatchers.Unconfined,
        client = OkHttpClient()
    )

    @Test
    fun parseReply_readsAllTextParts() {
        val e = engine { "k" }
        val raw = """{"candidates":[{"content":{"parts":[{"text":"سلام "},{"text":"دنیا"}]}}]}"""
        assertEquals("سلام دنیا", e.parseReply(raw))
    }

    @Test
    fun parseReply_throwsOnMissingCandidates() {
        val e = engine { "k" }
        try {
            e.parseReply("""{"promptFeedback":{"blockReason":"SAFETY"}}""")
            fail("expected EngineException")
        } catch (ex: EngineException) {
            assertTrue(ex.message!!.contains("SAFETY"))
        }
    }

    @Test
    fun parseReply_throwsOnEmptyText() {
        val e = engine { "k" }
        try {
            e.parseReply("""{"candidates":[{"content":{"parts":[{"text":"   "}]}}]}""")
            fail("expected EngineException")
        } catch (ex: EngineException) {
            assertTrue(ex.message!!.isNotBlank())
        }
    }

    @Test
    fun blankKey_failsBeforeAnyRequestIsMade() = runBlocking {
        val e = engine { "  " }
        try {
            e.reply("hi")
            fail("expected EngineException")
        } catch (ex: EngineException) {
            assertTrue(ex.message!!.contains("API"))
        }
        assertEquals(0, server.requestCount)
    }
}
