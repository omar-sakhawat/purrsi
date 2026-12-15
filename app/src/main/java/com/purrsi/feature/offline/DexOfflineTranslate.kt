package com.purrsi.feature.offline

import com.purrsi.diag.DexDiagLog
import com.google.android.gms.tasks.Task
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeout
import kotlin.coroutines.resume

/**
 * v13.14 — free OFFLINE translation with Google ML Kit (on-device, ~30 MB per language, downloaded on demand).
 * Online, Purrsi keeps using Gemini (better quality); this is used when there is no internet or no quota.
 * ML Kit has no Pashto or Uzbek — those stay online-only.
 */
object DexOfflineTranslate {
    /** Purrsi's translator languages that ML Kit can do offline (English is built in). */
    val SUPPORTED = listOf("fa", "en", "ar", "tr", "ur", "ru", "de", "fr", "es", "hi", "zh")

    fun supports(code: String) = code in SUPPORTED

    private val _downloaded = MutableStateFlow<Set<String>>(setOf("en"))
    val downloaded: StateFlow<Set<String>> = _downloaded
    private val _busy = MutableStateFlow<Set<String>>(emptySet())
    /** Languages currently downloading. */
    val busy: StateFlow<Set<String>> = _busy
    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    // ------------------------------------------------------------------ pure helpers (unit-tested)

    /** Guess the language of [text] from its letters (good enough to pick the offline model). */
    fun guessSource(text: String): String {
        var arabicScript = 0; var latin = 0; var cyr = 0; var cjk = 0; var deva = 0
        var persianOnly = 0; var urduOnly = 0; var arabicOnly = 0; var turkish = 0
        for (ch in text) {
            when {
                ch in "پچژگکی" -> { persianOnly++; arabicScript++ }
                ch in "ٹڈڑںےۓھہ" -> { urduOnly++; arabicScript++ }
                ch in "ةىيكأإؤ" -> { arabicOnly++; arabicScript++ }
                ch.code in 0x0600..0x06FF -> arabicScript++
                ch.code in 0x0400..0x04FF -> cyr++
                ch.code in 0x4E00..0x9FFF -> cjk++
                ch.code in 0x0900..0x097F -> deva++
                ch in "ğışçöüĞİŞÇÖÜ" -> { turkish++; latin++ }
                ch.isLetter() && ch.code < 0x250 -> latin++
            }
        }
        val max = maxOf(arabicScript, latin, cyr, cjk, deva)
        return when {
            max == 0 -> "en"
            max == arabicScript -> when {
                urduOnly >= 2 -> "ur" // letters Persian never uses
                arabicOnly > persianOnly -> "ar"
                else -> "fa"
            }
            max == cyr -> "ru"
            max == cjk -> "zh"
            max == deva -> "hi"
            turkish > 0 -> "tr"
            else -> "en"
        }
    }

    /** Both ends ready offline? */
    fun canTranslate(src: String, tgt: String, have: Set<String>): Boolean =
        src != tgt && supports(src) && supports(tgt) && (src == "en" || src in have) && (tgt == "en" || tgt in have)

    /** Split long text at sentence/word boundaries without dropping or duplicating any characters. */
    fun splitForTranslation(text: String, maxChars: Int = 1_800): List<String> {
        if (text.isEmpty() || maxChars < 1) return emptyList()
        if (text.length <= maxChars) return listOf(text)
        val out = ArrayList<String>()
        var start = 0
        while (start < text.length) {
            var end = minOf(start + maxChars, text.length)
            if (end < text.length) {
                val floor = start + maxChars / 2
                var boundary = -1
                for (i in end - 1 downTo floor) {
                    if (text[i] in charArrayOf('.', '!', '?', '؟', '۔', '。', '\\n')) { boundary = i + 1; break }
                }
                if (boundary < 0) {
                    for (i in end - 1 downTo floor) {
                        if (text[i].isWhitespace()) { boundary = i + 1; break }
                    }
                }
                if (boundary > start) end = boundary
                if (end < text.length && end > start && Character.isHighSurrogate(text[end - 1]) && Character.isLowSurrogate(text[end])) end--
            }
            if (end <= start) end = minOf(start + maxChars, text.length)
            out += text.substring(start, end)
            start = end
        }
        return out
    }

    // ------------------------------------------------------------------ ML Kit (guarded)

    private suspend fun <T> Task<T>.await(): T = suspendCancellableCoroutine { cont ->
        addOnSuccessListener { cont.resume(it) }
        addOnFailureListener { e -> cont.cancel(e) }
    }

    private fun tag(code: String): String? =
        runCatching { com.google.mlkit.nl.translate.TranslateLanguage.fromLanguageTag(code) }.getOrNull()

    fun refresh() {
        runCatching {
            com.google.mlkit.common.model.RemoteModelManager.getInstance()
                .getDownloadedModels(com.google.mlkit.nl.translate.TranslateRemoteModel::class.java)
                .addOnSuccessListener { set -> _downloaded.value = set.map { it.language }.toSet() + "en" }
                .addOnFailureListener { DexDiagLog.record("MLKIT", "list failed: ${it.javaClass.simpleName}") }
        }.onFailure { DexDiagLog.record("MLKIT", "unavailable: ${it.javaClass.simpleName}") }
    }

    fun download(code: String, isFa: Boolean) {
        val t = tag(code) ?: return
        if (code == "en" || code in _busy.value) return
        _error.value = null
        _busy.value = _busy.value + code
        runCatching {
            val model = com.google.mlkit.nl.translate.TranslateRemoteModel.Builder(t).build()
            com.google.mlkit.common.model.RemoteModelManager.getInstance()
                .download(model, com.google.mlkit.common.model.DownloadConditions.Builder().build())
                .addOnSuccessListener {
                    _busy.value = _busy.value - code
                    _downloaded.value = _downloaded.value + code
                    DexDiagLog.record("MLKIT", "downloaded $code")
                }
                .addOnFailureListener { e ->
                    _busy.value = _busy.value - code
                    _error.value = if (isFa) "بستهٔ ترجمه دانلود نشد؛ اینترنت را بررسی کنید." else "Couldn't download the language — check the connection."
                    DexDiagLog.record("MLKIT", "download $code failed: ${e.javaClass.simpleName}")
                }
        }.onFailure {
            _busy.value = _busy.value - code
            _error.value = if (isFa) "ترجمهٔ آفلاین روی این گوشی در دسترس نیست." else "Offline translation isn't available on this phone."
        }
    }

    fun delete(code: String) {
        val t = tag(code) ?: return
        if (code == "en") return
        runCatching {
            val model = com.google.mlkit.nl.translate.TranslateRemoteModel.Builder(t).build()
            com.google.mlkit.common.model.RemoteModelManager.getInstance().deleteDownloadedModel(model)
                .addOnCompleteListener { _downloaded.value = _downloaded.value - code }
        }
    }

    /** Offline translation, or failure (OFFLINE_MISSING when a language pack is not downloaded). */
    suspend fun translate(text: String, target: String, source: String? = null): Result<String> {
        if (text.length > 30_000) return Result.failure(IllegalArgumentException("TEXT_TOO_LONG"))
        val src = source ?: guessSource(text)
        val tgt = target
        if (src == tgt || text.isBlank()) return Result.success(text)
        if (!canTranslate(src, tgt, _downloaded.value)) return Result.failure(IllegalStateException("OFFLINE_MISSING"))
        val s = tag(src) ?: return Result.failure(IllegalStateException("OFFLINE_MISSING"))
        val t = tag(tgt) ?: return Result.failure(IllegalStateException("OFFLINE_MISSING"))
        return runCatching {
            val opts = com.google.mlkit.nl.translate.TranslatorOptions.Builder().setSourceLanguage(s).setTargetLanguage(t).build()
            val tr = com.google.mlkit.nl.translate.Translation.getClient(opts)
            try {
                withTimeout(120_000L) {
                    buildString {
                        for (part in splitForTranslation(text)) {
                            val leading = part.takeWhile { it.isWhitespace() }
                            val trailing = part.takeLastWhile { it.isWhitespace() }
                            val bodyEnd = maxOf(leading.length, part.length - trailing.length)
                            val body = part.substring(leading.length, bodyEnd)
                            if (body.isEmpty()) append(part) else {
                                append(leading)
                                append(tr.translate(body).await().trim())
                                append(trailing)
                            }
                        }
                    }
                }
            } finally {
                runCatching { tr.close() }
            }
        }.onFailure { DexDiagLog.record("MLKIT", "translate $src→$tgt failed: ${it.javaClass.simpleName}") }
    }
}
