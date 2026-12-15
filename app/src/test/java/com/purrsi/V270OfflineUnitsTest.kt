package com.purrsi

import com.purrsi.feature.offline.DexLocalBrain
import com.purrsi.feature.offline.DexOfflineUnits
import com.purrsi.feature.offline.LocalIntent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class V270OfflineUnitsTest {
    @Test
    fun convertsMetricImperialAndTemperatureOffline() {
        assertEquals("3.106856", DexOfflineUnits.convert("convert 5 km to miles")?.value)
        assertEquals("3.106856", DexOfflineUnits.convert("پنج کیلومتر به مایل")?.value)
        assertEquals("5000", DexOfflineUnits.convert("five kilograms to grams")?.value)
        assertEquals("1", DexOfflineUnits.convert("۱۰۰۰ گرم به کیلوگرم")?.value)
        assertEquals("32", DexOfflineUnits.convert("تبدیل کن ۰ سلسیوس به فارنهایت")?.value)
        assertEquals("77", DexOfflineUnits.convert("25 degrees celsius to fahrenheit")?.value)
        assertEquals("2.54", DexOfflineUnits.convert("1 inch to cm")?.value)
        assertEquals("300", DexOfflineUnits.convert("five minutes to seconds")?.value)
        assertEquals("20", DexOfflineUnits.convert("72 km/h to m/s")?.value)
        assertEquals("5000000", DexOfflineUnits.convert("۵ کیلومتر مربع به متر مربع")?.value)
        assertEquals("50000", DexOfflineUnits.convert("5 hectares to square meters")?.value)
        assertEquals("14", DexOfflineUnits.convert("2 weeks to days")?.value)
        assertEquals("473.176473", DexOfflineUnits.convert("1 pint to ml")?.value)
    }

    @Test
    fun rejectsMismatchedOrUnknownConversions() {
        assertNull(DexOfflineUnits.convert("5 km to kg"))
        assertNull(DexOfflineUnits.convert("5 AFN to USD"))
        assertNull(DexOfflineUnits.convert("five things to miles"))
    }

    @Test
    fun localBrainRoutesConversionsOffline() {
        assertEquals(LocalIntent.CONVERT, DexLocalBrain.classify("۵ کیلومتر به مایل"))
        assertEquals(LocalIntent.CONVERT, DexLocalBrain.classify("convert 10 kg to pounds"))
        assertEquals(LocalIntent.NONE, DexLocalBrain.classify("I drove 5 km to work"))
    }
}
