package com.purrsi.cat3d

import com.google.android.filament.ColorGrading
import com.google.android.filament.EntityManager
import com.google.android.filament.IndirectLight
import com.google.android.filament.LightManager
import com.google.android.filament.ToneMapper
import com.google.android.filament.View
import com.google.android.filament.utils.ModelViewer

/**
 * Optional studio-lighting study for Filament 1.56. Debug source set only.
 * Call on the Filament/render thread. The caller owns [ibl] and the ground
 * plane; invoke close() before destroying the viewer/engine or that IBL.
 * Values are starting points, not validated physical exposure settings.
 */
class DebugStudioLighting(
    private val viewer: ModelViewer,
    ibl: IndirectLight,
    enableAo: Boolean = true,
) : AutoCloseable {
    private val engine = viewer.engine
    private val oldIbl = viewer.scene.indirectLight
    private val oldGrading = viewer.view.colorGrading
    private val grading = ColorGrading.Builder()
        .toneMapper(ToneMapper.ACES())
        .quality(ColorGrading.QualityLevel.MEDIUM)
        .build(engine)
    private val rim = EntityManager.get().create()

    init {
        viewer.scene.indirectLight = ibl
        viewer.view.setPostProcessingEnabled(true)
        viewer.view.setColorGrading(grading)
        viewer.view.setAmbientOcclusionOptions(View.AmbientOcclusionOptions().apply {
            enabled = enableAo
            radius = 0.12f
            intensity = 0.7f
            resolution = 0.5f
            quality = View.QualityLevel.LOW
        })
        val lm = engine.lightManager
        val key = lm.getInstance(viewer.light)
        if (key != 0) {
            lm.setDirection(key, 0.4f, -0.8f, -0.45f)
            lm.setColor(key, 0.83f, 0.91f, 1.0f) // linear RGB
            lm.setIntensity(key, 65_000f) // lux; tune with camera exposure
            lm.setShadowCaster(key, true)
        }
        LightManager.Builder(LightManager.Type.DIRECTIONAL)
            .direction(-0.5f, -0.35f, 0.8f)
            .color(0.64f, 0.80f, 1.0f)
            .intensity(12_000f)
            .castShadows(false)
            .build(engine, rim)
        viewer.scene.addEntity(rim)
        viewer.view.setShadowingEnabled(true)
        // Grounding requires an actual shadow-receiving plane and a
        // shadow-casting cat; enabling this flag alone creates no plane.
    }

    override fun close() {
        viewer.scene.removeEntity(rim)
        engine.destroyEntity(rim)
        EntityManager.get().destroy(rim)
        viewer.view.setColorGrading(oldGrading)
        engine.destroyColorGrading(grading)
        viewer.scene.indirectLight = oldIbl
    }
}
