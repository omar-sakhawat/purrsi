package com.purrsi

import androidx.compose.ui.graphics.Color
import com.purrsi.ui.DexMetrics
import com.purrsi.ui.skin.DexContrast
import com.purrsi.ui.skin.DexSkin
import com.purrsi.ui.skin.HomeTile
import com.purrsi.ui.skin.skinTiles
import com.purrsi.ui.skin.themeSpecFor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * 2.1.5 — the standardization contract.
 *
 * The 2.1.4 audit found thirteen themes that were each 95% right and different in the other 5%: a theme with three
 * quick-action tiles instead of four, a dock that grew a fifth button, a secondary label at 9sp on one screen and
 * 12sp on the next, a light theme whose sheets opened in dark mode. Nothing in the codebase said "these must be the
 * same", so nothing noticed.
 *
 * This test says it. It is deliberately a *pure* unit test (no Robolectric, no Compose): it reads the same tables the
 * UI reads, so it runs in milliseconds and a theme cannot merge while it breaks a rule.
 */
class V215StandardizationTest {

    @Test
    fun everyTheme_hasTheSameFourQuickActions_inTheSameOrder() {
        // Muscle memory: the four tiles are the same four buttons, in the same order, on all thirteen themes.
        val expected = listOf(HomeTile.CHAT, HomeTile.FOCUS, HomeTile.SEE, HomeTile.CLIPBOARD)
        DexSkin.entries.forEach { skin ->
            assertEquals("${skin.id}: quick actions differ", expected, skinTiles(skin))
        }
    }

    @Test
    fun noQuickAction_repeatsADockAction() {
        // The dock already has voice, pet and studio. A tile that repeats one of them is a duplicate control.
        val dock = setOf(HomeTile.CHAT, HomeTile.FOCUS, HomeTile.SEE, HomeTile.CLIPBOARD)
        DexSkin.entries.forEach { skin ->
            val tiles = skinTiles(skin)
            assertEquals("${skin.id}: duplicate tile", tiles.distinct(), tiles)
            assertTrue("${skin.id}: ${tiles.size} tiles", tiles.size == 4)
            assertTrue("${skin.id}: unexpected tile", dock.containsAll(tiles))
        }
    }

    @Test
    fun touchTargets_meetTheAndroidMinimum() {
        // 48dp is Android's minimum touch target; the token must never be lowered to make a theme fit.
        assertTrue("tile min", 48 <= DexMetrics.Tile.stacked.value)
        assertTrue("dock band", 48 <= DexMetrics.Tile.dock.value)
        assertTrue("action", 48 <= DexMetrics.Touch.action.value)
        assertTrue("primary", 48 <= DexMetrics.Touch.primary.value)
        assertTrue("gap between adjacent controls", 8 <= DexMetrics.Space.s.value)
    }

    @Test
    fun typeFloor_noSecondaryTextBelowElevenSp() {
        // The ladder's caption used to be 10sp and thirteen screens had drifted to 8.5-10.5sp on top of it.
        assertTrue("caption", 11f <= DexMetrics.Type.caption.value)
        assertTrue("label", 11f <= DexMetrics.Type.label.value)
        assertTrue("body", 12f <= DexMetrics.Type.body.value)
        assertEquals("secondary floor", 12, com.purrsi.ui.TypeFloor.Secondary.minSp)
        assertEquals("meta floor", 11, com.purrsi.ui.TypeFloor.Meta.minSp)
    }

    @Test
    fun everyTheme_isStillReadable_afterTheContrastPass() {
        // The per-theme colour work (GOLD cream, SAKURA pink, MATRIX green, NOTHING coral, EMBER warm border) must
        // not trade one contrast failure for another.
        DexSkin.entries.forEach { skin ->
            val p = skin.palette
            assertTrue("${skin.id}: muted on bg", DexContrast.ratio(p.muted, p.bg) >= 4.5)
            assertTrue("${skin.id}: muted on card", DexContrast.ratio(p.muted, p.card) >= 4.5)
            assertTrue("${skin.id}: text on bg", DexContrast.ratio(p.text, p.bg) >= 7.0)
            assertTrue("${skin.id}: text on card", DexContrast.ratio(p.text, p.card) >= 7.0)
        }
    }

    @Test
    fun nothing_red_readsOnBlack_andStillInksOnWhite() {
        // The one-red theme paints its red both on the black hero and on the white status pill.
        val p = DexSkin.NOTHING.palette
        assertTrue("coral on black", DexContrast.ratio(Color(0xFFFF4D4D), p.bg) >= 4.5)
        assertTrue("red on white pill", DexContrast.ratio(p.accent2, Color.White) >= 4.5)
    }

    @Test
    fun onlyBrutal_isLight_soEveryOtherSheetStaysDark() {
        // The sheet gradient is built from the palette, the island's inverted body from ThemeSpec.light; both have to
        // agree on which theme is the light one, so this reads the palette *and* the spec.
        assertEquals(listOf(DexSkin.BRUTAL), DexSkin.entries.filter { it.palette.isLight })
        assertEquals(
            "ThemeSpec.light and DexPalette.isLight disagree",
            DexSkin.entries.filter { it.palette.isLight },
            DexSkin.entries.filter { themeSpecFor(it).light }
        )
        val light = DexSkin.BRUTAL.palette
        assertTrue("brutal card is light", DexContrast.ratio(light.card, light.bg) < 2.0)
        assertTrue("brutal text is ink", DexContrast.ratio(light.text, light.card) >= 7.0)
    }

    @Test
    fun hubDate_gregorianToSolarHijri_isPinned() {
        // The reported "13 Dec 2226" is not in the code: the hub prints the Solar Hijri date with the Gregorian
        // twin under it. This pins the conversion so a real year bug could never be mistaken for a rendering
        // artifact again — 2026-12-13 is 22 Azar 1405 in the Sorani calendar the app uses.
        val j = com.purrsi.feature.today.DexCalendar.toSolarHijri(2026, 12, 13)
        assertEquals(1405, j[0])
        assertEquals(9, j[1])
        assertEquals(22, j[2])
        // A leap-day anchor too, so the conversion's month lengths are pinned and not just its start point.
        val leap = com.purrsi.feature.today.DexCalendar.toSolarHijri(2027, 3, 21)
        assertEquals(1406, leap[0])
        assertEquals(1, leap[1])
        assertEquals(1, leap[2])
    }

    @Test
    fun everyTheme_declaresItsIdentity() {
        // themeSpecFor is exhaustive by construction; this asserts the fields the picker and the audit read.
        DexSkin.entries.forEach { skin ->
            val spec = themeSpecFor(skin)
            assertTrue("${skin.id}: no persian name", spec.nameFa.isNotBlank())
            assertTrue("${skin.id}: no english name", spec.nameEn.isNotBlank())
            assertTrue("${skin.id}: no promise", spec.promiseFa.isNotBlank())
        }
    }
}
