package com.purrsi

import com.purrsi.cat3d.CatTouchZones
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CatTouchZonesTest {
    @Test fun mapsTouchesAndRejectsOutsideOrNonFiniteValues() {
        assertEquals("tap_head", CatTouchZones.clipFor(.5f, .3f))
        assertEquals("tap_belly", CatTouchZones.clipFor(.5f, .5f))
        assertEquals("tap_paw", CatTouchZones.clipFor(.5f, .8f))
        assertNull(CatTouchZones.clipFor(.1f, .5f))
        assertNull(CatTouchZones.clipFor(Float.NaN, .5f))
    }
}
