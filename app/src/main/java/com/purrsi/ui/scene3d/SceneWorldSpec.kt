package com.purrsi.ui.scene3d

import com.purrsi.ui.skin.DexSkin

/** Scene construction brief; these identifiers do not imply that 3D assets exist yet. */
data class SceneWorldSpec(val environment: String, val catStyle: String, val lighting: String)

/** Exhaustive so adding a skin requires a deliberate world identity. */
fun worldFor(skin: DexSkin): SceneWorldSpec = when (skin) {
    DexSkin.NOIR -> SceneWorldSpec("dark atelier", "velvet companion", "warm spotlight")
    DexSkin.CYBER -> SceneWorldSpec("rainy neon street", "cyber companion", "magenta cyan signs")
    DexSkin.GLASS -> SceneWorldSpec("floating crystal room", "iridescent companion", "prismatic caustics")
    DexSkin.NOTHING -> SceneWorldSpec("dot matrix studio", "monochrome companion", "white rim red accent")
    DexSkin.ARCADE -> SceneWorldSpec("arcade platform world", "pixel adventurer", "colorful game lights")
    DexSkin.BRUTAL -> SceneWorldSpec("bold pop sculpture park", "playful sticker companion", "bright studio light")
    DexSkin.HOLO -> SceneWorldSpec("orbital holo deck", "holographic companion", "cyan projection")
    DexSkin.SYNTHWAVE -> SceneWorldSpec("retro sunset highway", "chrome retro companion", "neon sunset")
    DexSkin.MATRIX -> SceneWorldSpec("digital code chamber", "terminal companion", "green code glow")
    DexSkin.SAKURA -> SceneWorldSpec("moonlit blossom garden", "sakura companion", "warm lantern moonlight")
    DexSkin.EMBER -> SceneWorldSpec("ember stone refuge", "fireside companion", "soft fire glow")
    DexSkin.OCEAN -> SceneWorldSpec("underwater coral grotto", "ocean explorer", "water caustics")
    DexSkin.GOLD -> SceneWorldSpec("golden gallery", "regal companion", "warm golden reflections")
}
