package com.purrsi

import com.purrsi.feature.offline.DexLocalBrain
import com.purrsi.feature.offline.DexOfflineMath
import com.purrsi.feature.offline.LocalIntent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class V250OfflineMathTest {
    @Test
    fun arithmeticAndPercentWorkInPersianAndEnglish() {
        assertEquals("14", DexOfflineMath.calculate("calculate 2 + 3 * 4"))
        assertEquals("10", DexOfflineMath.calculate("حاصل ۲ ضربدر ۳ به علاوه ۴"))
        assertEquals("12", DexOfflineMath.calculate("سه ضربدر چهار چند میشه؟"))
        assertEquals("12", DexOfflineMath.calculate("three times four"))
        assertEquals("100", DexOfflineMath.calculate("۲۵ درصد از ۴۰۰"))
        assertEquals("100", DexOfflineMath.calculate("25 percent of 400"))
        assertEquals("0.125", DexOfflineMath.calculate("what is 1 / 8?"))
        assertEquals("1002", DexOfflineMath.calculate("1,000 + 2"))
    }

    @Test
    fun parsesParenthesesAndUnarySigns() {
        assertEquals("-6", DexOfflineMath.calculate("calculate -(2 + 1) * 2"))
        assertEquals("5", DexOfflineMath.calculate("حساب کن ۱۰ منهای (۲ ضربدر ۲٫۵)"))
    }

    @Test
    fun rejectsAmbiguousOrUnsafeText() {
        assertNull(DexOfflineMath.calculate("I have 2 cats"))
        assertNull(DexOfflineMath.calculate("10 / 0"))
        assertNull(DexOfflineMath.calculate("2026-12-11"))
        assertNull(DexOfflineMath.calculate("1 + (2 * 3"))
        assertNull(DexOfflineMath.calculate(""))
    }

    @Test
    fun localBrainRoutesMathWithoutNetwork() {
        assertEquals(LocalIntent.CALCULATE, DexLocalBrain.classify("۱۲ ضربدر ۴ چند میشه؟"))
        assertEquals(LocalIntent.CALCULATE, DexLocalBrain.classify("calculate 42 / 6"))
        assertEquals(LocalIntent.NONE, DexLocalBrain.classify("من ۲ گربه دارم"))
    }
}
