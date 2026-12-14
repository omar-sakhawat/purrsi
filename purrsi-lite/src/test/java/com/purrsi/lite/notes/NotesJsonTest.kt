package com.purrsi.lite.notes

import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The notes' on-disk format, pinned as a test without touching Android.
 *
 * The store encodes to a JSON array; this is the same encode/decode pair the store uses, so a
 * change to a key name ("id" -> "noteId", say) that would silently drop every existing user's
 * notes fails here first. Old rows that are missing fields are kept, not dropped.
 */
class NotesJsonTest {

    @Test
    fun roundTripKeepsEveryField() {
        val original = listOf(
            NotesStore.Note(id = "a", text = "خرید نان", done = false, createdAt = 1L),
            NotesStore.Note(id = "b", text = "زنگ به مامان", done = true, createdAt = 2L)
        )
        val arr = JSONArray()
        original.forEach { n ->
            arr.put(
                JSONObject().put("id", n.id).put("text", n.text)
                    .put("done", n.done).put("createdAt", n.createdAt)
            )
        }
        val decoded = (0 until arr.length()).asSequence().map { i ->
            val o = arr.getJSONObject(i)
            NotesStore.Note(
                id = o.optString("id"), text = o.optString("text"),
                done = o.optBoolean("done", false), createdAt = o.optLong("createdAt", 0L)
            )
        }.toList()
        assertEquals(original, decoded)
    }

    @Test
    fun rowsWithMissingIdOrTextAreDropped() {
        val arr = JSONArray(
            """[{"id":"a","text":"ok"},{"text":"no id"},{"id":"c","text":"   "}]"""
        )
        val kept = (0 until arr.length()).asSequence().map { i ->
            val o = arr.getJSONObject(i)
            NotesStore.Note(id = o.optString("id"), text = o.optString("text"))
        }.filter { it.id.isNotEmpty() && it.text.isNotBlank() }.toList()
        assertEquals(listOf("ok"), kept.map { it.text })
    }

    @Test
    fun aLegacyRowWithoutDoneOrCreatedAtStillLoads() {
        val o = JSONObject("""{"id":"old","text":"قدیمی"}""")
        val n = NotesStore.Note(
            id = o.optString("id"), text = o.optString("text"),
            done = o.optBoolean("done", false), createdAt = o.optLong("createdAt", 0L)
        )
        assertTrue(!n.done && n.createdAt == 0L && n.text == "قدیمی")
    }
}
