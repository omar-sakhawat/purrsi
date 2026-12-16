package com.purrsi.ui.scene3d

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SceneQualityPolicyTest {
    private val capable = SceneDeviceConditions(
        supports3d = true, lowRam = false, memoryClassMb = 512, powerSave = false,
        reducedMotion = false, effectsEnabled = true,
    )

    @Test fun unsupportedRendererFallsBackEvenWithHighMemory() {
        assertNull(SceneQualityPolicy.choose(capable.copy(supports3d = false)))
    }

    @Test fun motionAndPowerPreferencesTakePrecedence() {
        for (c in listOf(capable.copy(reducedMotion = true), capable.copy(powerSave = true), capable.copy(effectsEnabled = false))) {
            val result = requireNotNull(SceneQualityPolicy.choose(c))
            assertEquals(SceneQuality.STILL, result.quality)
            assertEquals(0, result.targetFps)
            assertFalse(result.animated)
            assertFalse(result.dynamicShadows)
            assertFalse(result.particles)
        }
    }

    @Test fun lowMemoryOrUnknownMemoryUsesLowBudget() {
        for (c in listOf(capable.copy(lowRam = true), capable.copy(memoryClassMb = 0), capable.copy(memoryClassMb = 191))) {
            val result = requireNotNull(SceneQualityPolicy.choose(c))
            assertEquals(SceneQuality.LOW, result.quality)
            assertFalse(result.dynamicShadows)
            assertFalse(result.particles)
            assertTrue(result.animated)
        }
    }

    @Test fun tierBoundariesAreDeterministic() {
        assertEquals(SceneQuality.BALANCED, SceneQualityPolicy.choose(capable.copy(memoryClassMb = 192))?.quality)
        assertEquals(SceneQuality.BALANCED, SceneQualityPolicy.choose(capable.copy(memoryClassMb = 383))?.quality)
        assertEquals(SceneQuality.HIGH, SceneQualityPolicy.choose(capable.copy(memoryClassMb = 384))?.quality)
    }
}
