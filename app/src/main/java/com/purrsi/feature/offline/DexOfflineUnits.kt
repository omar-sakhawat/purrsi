package com.purrsi.feature.offline

import java.math.BigDecimal
import java.math.RoundingMode

/** Small offline unit converter. Supports common metric/US units; currency and ambiguous units are excluded. */
object DexOfflineUnits {
    data class Conversion(val amount: String, val value: String, val from: String, val to: String)
    private data class Unit(val key: String, val dimension: String, val factor: Double = 1.0)

    private val aliases = buildMap<String, Unit> {
        fun add(unit: Unit, vararg names: String) = names.forEach { put(norm(it), unit) }
        add(Unit("mm", "length", 0.001), "mm", "millimeter", "millimeters", "millimetre", "millimetres", "میلی متر", "میلی‌متر")
        add(Unit("cm", "length", 0.01), "cm", "centimeter", "centimeters", "centimetre", "centimetres", "سانتی متر", "سانتی‌متر")
        add(Unit("m", "length"), "m", "meter", "meters", "metre", "metres", "متر")
        add(Unit("km", "length", 1_000.0), "km", "kilometer", "kilometers", "kilometre", "kilometres", "کیلومتر")
        add(Unit("in", "length", 0.0254), "in", "inch", "inches", "اینچ")
        add(Unit("ft", "length", 0.3048), "ft", "foot", "feet", "فوت")
        add(Unit("mi", "length", 1_609.344), "mi", "mile", "miles", "مایل")

        add(Unit("cm²", "area", 0.0001), "cm2", "cm²", "sq cm", "square centimeter", "square centimeters", "square centimetre", "سانتی متر مربع", "سانتی‌متر مربع")
        add(Unit("m²", "area"), "m2", "m²", "sq m", "sqm", "square meter", "square meters", "square metre", "square metres", "متر مربع")
        add(Unit("ha", "area", 10_000.0), "ha", "hectare", "hectares", "هکتار")
        add(Unit("km²", "area", 1_000_000.0), "km2", "km²", "sq km", "square kilometer", "square kilometers", "square kilometre", "square kilometres", "کیلومتر مربع")
        add(Unit("ft²", "area", 0.09290304), "ft2", "ft²", "sq ft", "square foot", "square feet", "فوت مربع")
        add(Unit("yd²", "area", 0.83612736), "yd2", "yd²", "sq yd", "square yard", "square yards")
        add(Unit("acre", "area", 4_046.8564224), "acre", "acres", "ایکر")

        add(Unit("m/s", "speed"), "m/s", "mps", "meters per second", "meter per second", "متر بر ثانیه", "متر در ثانیه")
        add(Unit("km/h", "speed", 1.0 / 3.6), "km/h", "kph", "kmh", "kilometers per hour", "kilometres per hour", "کیلومتر بر ساعت", "کیلومتر در ساعت")
        add(Unit("mph", "speed", 0.44704), "mph", "miles per hour", "mile per hour")
        add(Unit("kn", "speed", 0.514444444444), "kn", "knot", "knots")

        add(Unit("s", "time"), "s", "sec", "second", "seconds", "ثانیه")
        add(Unit("min", "time", 60.0), "min", "mins", "minute", "minutes", "دقیقه", "دقیقه‌ای")
        add(Unit("h", "time", 3_600.0), "h", "hr", "hour", "hours", "ساعت")
        add(Unit("day", "time", 86_400.0), "day", "days", "روز")
        add(Unit("week", "time", 604_800.0), "week", "weeks", "هفته")
        add(Unit("ms", "time", 0.001), "ms", "millisecond", "milliseconds", "میلی ثانیه", "میلی‌ثانیه")

        add(Unit("mg", "mass", 0.000001), "mg", "milligram", "milligrams", "میلی گرم", "میلی‌گرم")
        add(Unit("g", "mass", 0.001), "g", "gram", "grams", "گرم")
        add(Unit("kg", "mass"), "kg", "kilogram", "kilograms", "کیلو", "کیلوگرم")
        add(Unit("oz", "mass", 0.028349523125), "oz", "ounce", "ounces", "اونس")
        add(Unit("lb", "mass", 0.45359237), "lb", "lbs", "pound", "pounds", "پوند")

        add(Unit("ml", "volume", 0.001), "ml", "milliliter", "milliliters", "millilitre", "millilitres", "میلی لیتر", "میلی‌لیتر")
        add(Unit("l", "volume"), "l", "liter", "liters", "litre", "litres", "لیتر")
        add(Unit("cup", "volume", 0.2365882365), "cup", "cups", "پیمانه")
        add(Unit("pt", "volume", 0.473176473), "pt", "pint", "pints")
        add(Unit("qt", "volume", 0.946352946), "qt", "quart", "quarts")
        add(Unit("fl oz", "volume", 0.0295735295625), "fl oz", "fluid ounce", "fluid ounces")
        add(Unit("gal", "volume", 3.785411784), "gal", "gallon", "gallons", "گالن")

        add(Unit("c", "temperature"), "c", "°c", "celsius", "degree celsius", "degrees celsius", "centigrade", "درجه سلسیوس", "درجه سانتیگراد", "سانتیگراد", "سلسیوس")
        add(Unit("f", "temperature"), "f", "°f", "fahrenheit", "degree fahrenheit", "degrees fahrenheit", "درجه فارنهایت", "فارنهایت")
        add(Unit("k", "temperature"), "k", "kelvin", "کلوین")
    }

    private fun norm(s: String) = s.lowercase().replace('\u200c', ' ').replace('ي', 'ی').replace('ك', 'ک')
        .replace('٫', '.').replace(Regex("\\s+"), " ").trim()

    /** Null for unknown units, dimension mismatches, malformed requests, or values outside a sensible range. */
    fun convert(raw: String): Conversion? {
        if (raw.isBlank() || raw.length > 140) return null
        var s = norm(raw).map { ch -> when (ch) {
            in '۰'..'۹' -> '0' + (ch - '۰')
            in '٠'..'٩' -> '0' + (ch - '٠')
            else -> ch
        } }.joinToString("")
        s = s.replace(Regex("^(?:لطفا |لطفاً )?(?:convert|تبدیل کن|تبدیل)\\s*"), "")
            .replace(Regex("\\s*(?:چند میشه|چند می شود|چند می‌شود|میشه|می شود|می‌شود|برابر است با|است)$"), "")
            .trim()
        val spokenNumbers = listOf(
            "بیست و پنج" to "25", "بیست و چهار" to "24", "بیست و سه" to "23", "بیست و دو" to "22", "بیست و یک" to "21",
            "پانزده" to "15", "پونزده" to "15", "چهارده" to "14", "سیزده" to "13", "دوازده" to "12", "یازده" to "11",
            "ده" to "10", "نه" to "9", "هشت" to "8", "هفت" to "7", "شش" to "6", "شیش" to "6", "پنج" to "5",
            "چهار" to "4", "سه" to "3", "دو" to "2", "یه" to "1", "یک" to "1",
            "twenty five" to "25", "twenty four" to "24", "twenty three" to "23", "twenty two" to "22", "twenty one" to "21",
            "fifteen" to "15", "fourteen" to "14", "thirteen" to "13", "twelve" to "12", "eleven" to "11", "ten" to "10",
            "nine" to "9", "eight" to "8", "seven" to "7", "six" to "6", "five" to "5", "four" to "4", "three" to "3", "two" to "2", "one" to "1"
        )
        spokenNumbers.sortedByDescending { it.first.length }.firstOrNull { (word, _) -> s == word || s.startsWith("$word ") }
            ?.let { (word, value) -> s = value + s.removePrefix(word) }
        val m = Regex("^(-?\\d+(?:\\.\\d+)?)\\s*(.+?)\\s+(?:to|به|برابر با|چند)\\s+(.+)$").matchEntire(s) ?: return null
        val amount = m.groupValues[1].toDoubleOrNull()?.takeIf { it.isFinite() && kotlin.math.abs(it) < 1e15 } ?: return null
        val from = aliases[norm(m.groupValues[2])] ?: return null
        val to = aliases[norm(m.groupValues[3])] ?: return null
        if (from.dimension != to.dimension) return null

        val result = if (from.dimension == "temperature") {
            val c = when (from.key) {
                "c" -> amount
                "f" -> (amount - 32.0) * 5.0 / 9.0
                else -> amount - 273.15
            }
            when (to.key) {
                "c" -> c
                "f" -> c * 9.0 / 5.0 + 32.0
                else -> c + 273.15
            }
        } else amount * from.factor / to.factor
        if (!result.isFinite() || kotlin.math.abs(result) > 1e15) return null
        val formatted = BigDecimal.valueOf(result).setScale(6, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString()
        val amountText = BigDecimal.valueOf(amount).stripTrailingZeros().toPlainString()
        return Conversion(amountText, formatted, from.key, to.key)
    }
}
