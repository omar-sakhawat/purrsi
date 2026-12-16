package com.purrsi

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.purrsi.data.PurrsiPreferences
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = DexApplication::class)
class V230IslandCustomizationTest {
    private val app: Application by lazy { ApplicationProvider.getApplicationContext() }

    @Before
    fun resetPreferences() {
        PurrsiPreferences.resetIslandAppearance(app)
    }

    @Test
    fun customizationDefaultsPreserveExistingIslandLayout() {
        assertEquals(1f, PurrsiPreferences.getIslandWidthScale(app), 0f)
        assertEquals(1f, PurrsiPreferences.getIslandHeightScale(app), 0f)
        assertEquals(0f, PurrsiPreferences.getIslandXPosition(app), 0f)
        assertEquals(0, PurrsiPreferences.getIslandYOffsetDp(app))
    }

    @Test
    fun customizationValuesArePersistedAndClamped() {
        PurrsiPreferences.setIslandWidthScale(app, 2f)
        PurrsiPreferences.setIslandHeightScale(app, 0f)
        PurrsiPreferences.setIslandXPosition(app, -2f)
        PurrsiPreferences.setIslandYOffsetDp(app, 999)

        assertEquals(1.35f, PurrsiPreferences.getIslandWidthScale(app), 0f)
        assertEquals(0.70f, PurrsiPreferences.getIslandHeightScale(app), 0f)
        assertEquals(-1f, PurrsiPreferences.getIslandXPosition(app), 0f)
        assertEquals(160, PurrsiPreferences.getIslandYOffsetDp(app))

        PurrsiPreferences.resetIslandAppearance(app)
        assertEquals(1f, PurrsiPreferences.getIslandWidthScale(app), 0f)
        assertEquals(1f, PurrsiPreferences.getIslandHeightScale(app), 0f)
        assertEquals(0f, PurrsiPreferences.getIslandXPosition(app), 0f)
        assertEquals(0, PurrsiPreferences.getIslandYOffsetDp(app))
    }
}
