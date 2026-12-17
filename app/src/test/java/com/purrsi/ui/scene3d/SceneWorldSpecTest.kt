package com.purrsi.ui.scene3d

import com.purrsi.ui.skin.DexSkin
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SceneWorldSpecTest {
    @Test fun everyWorldHasDistinctEnvironmentAndCatDirection() {
        val worlds = DexSkin.entries.map(::worldFor)
        assertEquals(worlds.size, worlds.map { it.environment }.toSet().size)
        assertEquals(worlds.size, worlds.map { it.catStyle }.toSet().size)
        assertTrue(worlds.all { it.lighting.isNotBlank() })
    }
}
