package com.purrsi.lite.notes

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Quick notes, as one JSON array in SharedPreferences.
 *
 * Deliberately not a database: the 2.1.5 quick-notes list is what a user jots in a taxi, and it
 * is tens of entries, not thousands. `org.json` is in the platform, so this costs no dependency;
 * and every read/write is `withContext(IO)` so the screen's first frame never waits on disk.
 */
class NotesStore(private val context: Context) {

    data class Note(val id: String, val text: String, val done: Boolean = false, val createdAt: Long = 0L)

    private val prefs get() = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    suspend fun load(): List<Note> = withContext(Dispatchers.IO) {
        val raw = prefs.getString(KEY, null) ?: return@withContext emptyList()
        runCatching {
            val arr = org.json.JSONArray(raw)
            // A Sequence, not three intermediate Lists: one pass over the array, one allocation per note.
            (0 until arr.length()).asSequence().map { i ->
                val o = arr.getJSONObject(i)
                Note(
                    id = o.optString("id"),
                    text = o.optString("text"),
                    done = o.optBoolean("done", false),
                    createdAt = o.optLong("createdAt", 0L)
                )
            }.filter { it.id.isNotEmpty() && it.text.isNotBlank() }.toList()
        }.getOrDefault(emptyList())
    }

    suspend fun save(notes: List<Note>) = withContext(Dispatchers.IO) {
        val arr = org.json.JSONArray()
        notes.asSequence().forEach { n ->
            arr.put(
                org.json.JSONObject()
                    .put("id", n.id).put("text", n.text)
                    .put("done", n.done).put("createdAt", n.createdAt)
            )
        }
        prefs.edit().putString(KEY, arr.toString()).apply()
    }

    private companion object {
        const val PREFS = "purrsi_lite_prefs"
        const val KEY = "quick_notes"
    }
}
