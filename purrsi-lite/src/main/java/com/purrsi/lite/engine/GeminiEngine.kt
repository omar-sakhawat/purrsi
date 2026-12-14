package com.purrsi.lite.engine

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException

/**
 * The chat engine: one POST to Gemini's `generateContent`, no streaming, no SDK.
 *
 * Everything that costs time happens inside [reply], which is `suspend` and hops to [io]. The
 * class holds no Android types — not a Context, not a View — so it can be exercised on the JVM
 * against a MockWebServer and never touches the main thread by construction.
 *
 * JSON is `org.json` (in the platform, 0 bytes of APK), not Gson/Moshi: the payload is four
 * fields, and a reflection-based parser would cost more than the whole class.
 */
class GeminiEngine(
    /** Read per call, not captured: a key entered in Settings applies to the next message. */
    private val apiKey: () -> String,
    private val io: CoroutineDispatcher,
    private val model: String = DEFAULT_MODEL,
    private val client: OkHttpClient = sharedClient
) : ChatEngine {

    override suspend fun reply(prompt: String): String = withContext(io) {
        val key = apiKey().trim()
        if (key.isBlank()) throw EngineException("کلید API تنظیم نشده است")

        val body = JSONObject().apply {
            put("contents", JSONArray().put(
                JSONObject().put("parts", JSONArray().put(JSONObject().put("text", prompt)))
            ))
        }.toString()

        val request = Request.Builder()
            .url("https://generativelanguage.googleapis.com/v1beta/models/$model:generateContent")
            .header("x-goog-api-key", key)
            .post(body.toRequestBody(JSON))
            .build()

        client.newCall(request).execute().use { response ->
            val text = response.body?.string().orEmpty()
            if (!response.isSuccessful) {
                throw EngineException(httpMessage(response.code))
            }
            parseReply(text)
        }
    }

    /** Pulls the first text part out of the response, or says why there is none. */
    internal fun parseReply(raw: String): String {
        val json = JSONObject(raw)
        // A blocked prompt comes back with promptFeedback and no candidates at all, so the block
        // reason has to be read before the missing-array case mislabels it as an empty reply.
        val blocked = json.optJSONObject("promptFeedback")?.optString("blockReason").orEmpty()
        val candidates = json.optJSONArray("candidates")
        if (candidates == null || candidates.length() == 0) {
            throw EngineException(
                if (blocked.isBlank()) "پاسخی از مدل نرسید" else "درخواست مسدود شد: $blocked"
            )
        }
        val parts = candidates.getJSONObject(0)
            .optJSONObject("content")?.optJSONArray("parts")
            ?: throw EngineException("پاسخی از مدل نرسید")
        val text = buildString {
            for (i in 0 until parts.length()) {
                append(parts.getJSONObject(i).optString("text"))
            }
        }.trim()
        if (text.isEmpty()) throw EngineException("پاسخی از مدل نرسید")
        return text
    }

    private fun httpMessage(code: Int): String = when (code) {
        400 -> "درخواست نامعتبر است — کلید یا مدل را بررسی کن"
        401, 403 -> "کلید API معتبر نیست"
        429 -> "سهمیهٔ امروز تمام شد؛ کمی بعد دوباره تلاش کن"
        in 500..599 -> "سرور Gemini در دسترس نیست"
        else -> "خطای شبکه ($code)"
    }

    companion object {
        const val DEFAULT_MODEL = "gemini-2.5-flash"
        private val JSON = "application/json; charset=utf-8".toMediaType()

        /**
         * One client for the process. OkHttp's connection pool and dispatcher are the expensive
         * part, and a client per call would open a new pool per message.
         */
        val sharedClient: OkHttpClient by lazy {
            OkHttpClient.Builder()
                .connectTimeout(15, java.util.concurrent.TimeUnit.SECONDS)
                .readTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
                .build()
        }
    }
}

/** The engine's own exception: its message is already user-safe. */
class EngineException(message: String) : IOException(message)

/** The seam a ViewModel talks to. A fake implements this; the app never sees OkHttp. */
fun interface ChatEngine {
    suspend fun reply(prompt: String): String
}
