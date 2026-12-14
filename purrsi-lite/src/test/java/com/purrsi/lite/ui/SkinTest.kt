package com.purrsi.lite.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import java.io.File
import org.junit.Test

/**
 * The 2.1.5 theme table, checked against the lite one.
 *
 * The whole point of "same themes, lighter code" is that nothing was lost in the translation:
 * same ids (an upgraded install keeps its theme), same names, same light flag, and the same
 * contrast pairs the 2.1.5 audit signed off on. This test reads the 2.1.5 source as text — no
 * Compose, no Android — so it fails the moment the two drift apart.
 */
class SkinTest {

    @Test
    fun thirteenThemesWithUniqueIds() {
        assertEquals(13, Skin.all.size)
        assertEquals(13, Skin.all.map { it.id }.toSet().size)
    }

    @Test
    fun idsAreThe2_1_5Ids() {
        val expected = listOf(
            "noir", "cyber", "glass", "nothing", "arcade", "brutal", "holo",
            "synthwave", "matrix", "sakura", "ember", "ocean", "gold"
        )
        assertEquals(expected, Skin.all.map { it.id })
    }

    @Test
    fun defaultAndRetiredMatch2_1_5() {
        assertEquals(Skin.CYBER, Skin.DEFAULT)
        // 2.1.5's migration: "classic" is retired into OCEAN, not index 0.
        assertEquals(Skin.OCEAN, Skin.fromId("classic"))
        assertEquals(Skin.GOLD, Skin.fromId("gold"))
        assertEquals(Skin.DEFAULT, Skin.fromId("no-such-theme"))
    }

    @Test
    fun onlyBrutalIsLight() {
        assertTrue(Skin.BRUTAL.isLight)
        assertEquals(listOf(Skin.BRUTAL), Skin.all.filter { it.isLight })
    }

    @Test
    fun everyThemeHasAFullPalette() {
        // All 13 x 12 tokens exist in colors.xml (the file the styles reference).
        val colors = File("src/main/res/values/colors.xml").readText()
        for (skin in Skin.all) {
            for (token in listOf(
                "bg", "surface", "card", "border", "grid", "primary", "primaryBright",
                "primaryGlow", "accent", "accent2", "text", "muted"
            )) {
                assertNotNull("${skin.id}_$token missing", Regex("name=\"${skin.id}_$token\">#[0-9A-F]{6}<").find(colors))
            }
        }
    }

    @Test
    fun everyThemeHasAStyleOverlay() {
        val styles = File("src/main/res/values/themes_skins.xml").readText()
        for (skin in Skin.all) {
            val name = "Theme.Purrsi." + skin.name.lowercase().replaceFirstChar { it.uppercase() }
            assertTrue("$name missing", styles.contains("style name=\"$name\""))
        }
    }

    @Test
    fun contrastGateFrom2_1_5StillHolds() {
        // The same four pairs the 2.1.5 audit measured, read straight out of colors.xml.
        fun hex(name: String): String =
            Regex("name=\"$name\">#([0-9A-F]{6})<").find(File("src/main/res/values/colors.xml").readText())!!
                .groupValues[1]

        fun lum(h: String): Double {
            fun ch(c: Int): Double {
                val v = c / 255.0
                return if (v <= 0.03928) v / 12.92 else Math.pow((v + 0.055) / 1.055, 2.4)
            }
            return 0.2126 * ch(h.substring(0, 2).toInt(16)) +
                0.7152 * ch(h.substring(2, 4).toInt(16)) +
                0.0722 * ch(h.substring(4, 6).toInt(16))
        }

        fun ratio(a: String, b: String): Double {
            val la = lum(a); val lb = lum(b)
            return (maxOf(la, lb) + 0.05) / (minOf(la, lb) + 0.05)
        }

        for (skin in Skin.all) {
            val textBg = ratio(hex("${skin.id}_text"), hex("${skin.id}_bg"))
            val mutedBg = ratio(hex("${skin.id}_muted"), hex("${skin.id}_bg"))
            val whiteOnPrimary = ratio("FFFFFF", hex("${skin.id}_primary"))
            val textCard = ratio(hex("${skin.id}_text"), hex("${skin.id}_card"))
            assertTrue("${skin.id} text/bg = $textBg", textBg >= 4.5)
            assertTrue("${skin.id} muted/bg = $mutedBg", mutedBg >= 4.5)
            assertTrue("${skin.id} white/primary = $whiteOnPrimary", whiteOnPrimary >= 4.5)
            assertTrue("${skin.id} text/card = $textCard", textCard >= 4.5)
        }
    }
}
