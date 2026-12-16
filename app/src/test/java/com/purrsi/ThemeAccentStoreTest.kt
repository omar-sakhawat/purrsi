package com.purrsi

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.purrsi.ui.skin.DexSkin
import com.purrsi.ui.skin.ThemeAccentChoice
import com.purrsi.ui.skin.ThemeAccentStore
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

    @Test fun unknownIdsFallbackSafely() {
        assertEquals(ThemeAccentChoice.DEFAULT, ThemeAccentChoice.fromId("unknown"))
        assertEquals(ThemeAccentChoice.DEFAULT, ThemeAccentChoice.fromId(null))
        ThemeAccentChoice.entries.forEach { assertEquals(it, ThemeAccentChoice.fromId(it.id)) }
    }
}
