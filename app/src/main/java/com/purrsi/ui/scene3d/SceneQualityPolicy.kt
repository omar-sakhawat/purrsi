package com.purrsi.ui.scene3d

/** Rendering budgets are initial safeguards, not a substitute for real-device profiling. */
enum class SceneQuality { STILL, LOW, BALANCED, HIGH }

data class SceneDeviceConditions(
    val supports3d: Boolean,
    val lowRam: Boolean,
    val memoryClassMb: Int,
    val powerSave: Boolean,
    val reducedMotion: Boolean,
    val effectsEnabled: Boolean,
)

data class SceneBudget(
    val quality: SceneQuality,
    val targetFps: Int,
    val dynamicShadows: Boolean,
    val particles: Boolean,
    val animated: Boolean,
)

/**
 * Pure selection policy. Unsupported 3D returns null so callers must keep a non-3D fallback.
 * User accessibility, motion and power choices always win over hardware capability.
 * Memory class is only a conservative proxy; the final thresholds need device measurements.
 */
object SceneQualityPolicy {
    fun choose(c: SceneDeviceConditions): SceneBudget? {
        if (!c.supports3d) return null
        if (c.reducedMotion || !c.effectsEnabled || c.powerSave) {
            return SceneBudget(SceneQuality.STILL, 0, dynamicShadows = false, particles = false, animated = false)
        }
        if (c.lowRam || c.memoryClassMb <= 0 || c.memoryClassMb < 192) {
            return SceneBudget(SceneQuality.LOW, 24, dynamicShadows = false, particles = false, animated = true)
        }
        if (c.memoryClassMb < 384) {
            return SceneBudget(SceneQuality.BALANCED, 30, dynamicShadows = false, particles = true, animated = true)
        }
        return SceneBudget(SceneQuality.HIGH, 60, dynamicShadows = true, particles = true, animated = true)
    }
}
