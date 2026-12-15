package com.purrsi.feature.offline

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode

/** A small, deterministic calculator for voice/chat commands; it never evaluates code or uses the network. */
object DexOfflineMath {
    private val context = MathContext(20, RoundingMode.HALF_UP)

    /** Returns a plain decimal result, or null when the input is not a safe, unambiguous arithmetic request. */
    fun calculate(raw: String): String? {
        if (raw.isBlank() || raw.length > 160) return null
        var s = raw.lowercase()
            .replace('\u200c', ' ').replace('ي', 'ی').replace('ك', 'ک')
            .map { ch -> when (ch) {
                in '۰'..'۹' -> '0' + (ch - '۰')
                in '٠'..'٩' -> '0' + (ch - '٠')
                '×', '✕' -> '*'
                '÷' -> '/'
                '−', '–' -> '-'
                else -> ch
            } }.joinToString("")
            .replace('٫', '.')
            .replace(Regex("(?<=\\d),(?=\\d{3}(?:\\D|$))"), "")
            .replace(',', '.')
            .replace(Regex("[؟?!؛:]"), " ")
            .replace(Regex("\\s+"), " ").trim()
        if (Regex("^\\d{4}[-/]\\d{1,2}[-/]\\d{1,2}$").matches(s)) return null // don't mistake a date for subtraction/division

        // Percent questions are common and can be answered without a general-purpose AI model.
        val percent = Regex("^(?:حساب کن |محاسبه کن |calculate )?(\\d+(?:\\.\\d+)?)\\s*(?:درصد|percent|%)\\s*(?:از|of)\\s*(\\d+(?:\\.\\d+)?)$").matchEntire(s)
        if (percent != null) {
            val p = percent.groupValues[1].toBigDecimalOrNull() ?: return null
            val n = percent.groupValues[2].toBigDecimalOrNull() ?: return null
            return format(n.multiply(p, context).divide(BigDecimal("100"), context))
        }

        s = s.replace(Regex("^(?:لطفا |لطفاً )?(?:حساب کن|حسابش کن|محاسبه کن|حاصل(?:ش)?|calculate|what is|what's|how much is)\\s*"), "")
            .replace(Regex("\\s*(?:چند میشه|چند می شود|چند می‌شود|برابر است با|equals?)$"), "")
            .replace(Regex("\\s+"), " ").trim()
        val numberWords = listOf(
            "بیست و پنج" to "25", "بیست و چهار" to "24", "بیست و سه" to "23", "بیست و دو" to "22",
            "بیست و یک" to "21", "چهل و پنج" to "45", "چهل و چهار" to "44", "چهل و سه" to "43",
            "چهل و دو" to "42", "چهل و یک" to "41", "سی و پنج" to "35", "سی و چهار" to "34",
            "سی و سه" to "33", "سی و دو" to "32", "سی و یک" to "31", "پانزده" to "15", "پونزده" to "15",
            "چهارده" to "14", "سیزده" to "13", "دوازده" to "12", "یازده" to "11", "ده" to "10",
            "نه" to "9", "هشت" to "8", "هفت" to "7", "شیش" to "6", "شش" to "6", "پنج" to "5",
            "چهار" to "4", "سه" to "3", "دو" to "2", "یک" to "1", "یه" to "1", "صفر" to "0",
            "twenty five" to "25", "twenty four" to "24", "twenty three" to "23", "twenty two" to "22",
            "twenty one" to "21", "fifteen" to "15", "fourteen" to "14", "thirteen" to "13", "twelve" to "12",
            "eleven" to "11", "ten" to "10", "nine" to "9", "eight" to "8", "seven" to "7", "six" to "6",
            "five" to "5", "four" to "4", "three" to "3", "two" to "2", "one" to "1", "zero" to "0"
        )
        numberWords.sortedByDescending { it.first.length }.forEach { (word, value) ->
            s = s.replace(Regex("(?<![\\p{L}\\p{N}])${Regex.escape(word)}(?![\\p{L}\\p{N}])"), value)
        }
        val replacements = listOf(
            "تقسیم بر" to "/", "divided by" to "/", "تقسیم" to "/", "divide by" to "/",
            "ضربدر" to "*", "ضرب در" to "*", "ضرب" to "*", "times" to "*", "multiplied by" to "*", "multiply by" to "*",
            "به علاوه" to "+", "بعلاوه" to "+", "جمع" to "+", "plus" to "+",
            "منهای" to "-", "منها" to "-", "minus" to "-"
        )
        replacements.forEach { (word, op) -> s = s.replace(word, op) }
        if (!s.any { it in "+-*/" } || s.length > 100) return null
        val parser = Parser(s)
        val result = parser.parse() ?: return null
        return format(result)
    }

    private fun format(value: BigDecimal): String? {
        val rounded = value.round(context).stripTrailingZeros()
        if (rounded.precision() > 20 || rounded.scale() > 12) return null
        return if (rounded.compareTo(BigDecimal.ZERO) == 0) "0" else rounded.toPlainString()
    }

    private class Parser(private val source: String) {
        private val tokens = ArrayList<String>()
        private var at = 0
        private var valid = true

        init {
            var i = 0
            while (i < source.length && valid) {
                if (source[i].isWhitespace()) { i++; continue }
                val ch = source[i]
                if (ch in "+-*/()") { tokens += ch.toString(); i++; continue }
                if (ch.isDigit() || ch == '.') {
                    val start = i
                    var dots = 0
                    while (i < source.length && (source[i].isDigit() || source[i] == '.')) {
                        if (source[i] == '.') dots++
                        if (dots > 1) { valid = false; break }
                        i++
                    }
                    val token = source.substring(start, i)
                    if (token.length > 24 || token.toBigDecimalOrNull() == null) valid = false else tokens += token
                    continue
                }
                valid = false
            }
        }

        fun parse(): BigDecimal? {
            if (!valid || tokens.isEmpty() || tokens.size > 50) return null
            return runCatching {
                val out = expression()
                check(at == tokens.size)
                out
            }.getOrNull()
        }

        private fun expression(): BigDecimal {
            var value = term()
            while (peek("+") || peek("-")) {
                val op = tokens[at++]
                val rhs = term()
                value = if (op == "+") value.add(rhs, context) else value.subtract(rhs, context)
                check(value.precision() <= 40)
            }
            return value
        }

        private fun term(): BigDecimal {
            var value = unary()
            while (peek("*") || peek("/")) {
                val op = tokens[at++]
                val rhs = unary()
                value = if (op == "*") value.multiply(rhs, context) else value.divide(rhs, 12, RoundingMode.HALF_UP)
                check(value.precision() <= 40)
            }
            return value
        }

        private fun unary(): BigDecimal {
            if (peek("+")) { at++; return unary() }
            if (peek("-")) { at++; return unary().negate(context) }
            if (peek("(")) {
                at++
                val value = expression()
                check(peek(")"))
                at++
                return value
            }
            val token = tokens.getOrNull(at++) ?: error("missing number")
            check(token !in setOf("+", "-", "*", "/", "(", ")"))
            return token.toBigDecimal()
        }

        private fun peek(token: String) = tokens.getOrNull(at) == token
    }
}
