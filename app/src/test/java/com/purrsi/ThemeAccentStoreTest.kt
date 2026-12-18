package com.purrsi

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.purrsi.ui.skin.DexSkin
import com.purrsi.ui.skin.ThemeAccentChoice
import com.purrsi.ui.skin.ThemeAccentStore
import com.purrsi.ui.skin.paletteWithAccent
import com.purrsi.ui.skin.DexContrast
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = DexApplication::class)
class ThemeAccentStoreTest {
    @Test fun choicesPersistSeparatelyAndResetOnlyOneTheme() {
        val c: Context = ApplicationProvider.getApplicationContext()
        try {
            ThemeAccentStore.set(c, DexSkin.OCEAN, ThemeAccentChoice.MINT)
            ThemeAccentStore.set(c, DexSkin.SAKURA, ThemeAccentChoice.ROSE)
            assertEquals(ThemeAccentChoice.MINT, ThemeAccentStore.get(c, DexSkin.OCEAN))
            assertEquals(ThemeAccentChoice.ROSE, ThemeAccentStore.get(c, DexSkin.SAKURA))
            ThemeAccentStore.set(c, DexSkin.OCEAN, ThemeAccentChoice.DEFAULT)
            assertEquals(ThemeAccentChoice.DEFAULT, ThemeAccentStore.get(c, DexSkin.OCEAN))
            assertEquals(ThemeAccentChoice.ROSE, ThemeAccentStore.get(c, DexSkin.SAKURA))
        } finally {
            ThemeAccentStore.set(c, DexSkin.OCEAN, ThemeAccentChoice.DEFAULT)
            ThemeAccentStore.set(c, DexSkin.SAKURA, ThemeAccentChoice.DEFAULT)
        }
    }

    @Test fun selectedHighlightNeverChangesTextOrPrimaryFill() {
        for (skin in DexSkin.entries) for (choice in ThemeAccentChoice.entries) {
            val base = skin.palette
            val result = paletteWithAccent(base, choice)
            assertEquals(base.text, result.text)
            assertEquals(base.primary, result.primary)
            if (choice != ThemeAccentChoice.DEFAULT) {
                for (bg in listOf(base.bg, base.surface, base.card)) {
                    org.junit.Assert.assertTrue("${skin.id}/${choice.id}", DexContrast.ratio(result.accent, bg) >= 4.5)
                }
            }
        }
    }

    @Test fun oceanCharacterChoicePersistsAcrossReload() {
        val c: Context = ApplicationProvider.getApplicationContext()
        try {
            com.purrsi.ui.skin.DexSkinState.setOceanReferenceCat(c, false)
            com.purrsi.ui.skin.DexSkinState.load(c)
            assertEquals(false, com.purrsi.ui.skin.DexSkinState.oceanReferenceCat)
            com.purrsi.ui.skin.DexSkinState.setOceanReferenceCat(c, true)
            com.purrsi.ui.skin.DexSkinState.load(c)
            assertEquals(true, com.purrsi.ui.skin.DexSkinState.oceanReferenceCat)
        } finally {
            com.purrsi.data.PurrsiPreferences.getPrefs(c).edit().remove("purr_ocean_reference_cat_v1").apply()
            com.purrsi.ui.skin.DexSkinState.load(c)
        }
    }

    @Test fun unknownIdsFallbackSafely() {
        assertEquals(ThemeAccentChoice.DEFAULT, ThemeAccentChoice.fromId("unknown"))
        assertEquals(ThemeAccentChoice.DEFAULT, ThemeAccentChoice.fromId(null))
        ThemeAccentChoice.entries.forEach { assertEquals(it, ThemeAccentChoice.fromId(it.id)) }
    }
}
