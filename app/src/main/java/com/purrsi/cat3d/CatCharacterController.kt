package com.purrsi.cat3d

import android.opengl.Matrix
import android.os.Handler
import android.os.Looper
import kotlin.random.Random
import android.view.Choreographer
import android.view.SurfaceView
import com.google.android.filament.Engine
import com.google.android.filament.IndirectLight
import com.google.android.filament.android.UiHelper
import com.google.android.filament.utils.ModelViewer
import com.google.android.filament.utils.KTX1Loader
import com.google.android.filament.utils.Utils
import java.nio.ByteBuffer
import kotlin.math.sqrt

/** Main-thread-only Filament controller. The GLB must be self-contained. */
class CatCharacterController(
    surface: SurfaceView,
    glb: ByteArray,
    experimentalVulkan: Boolean = false,
    experimentalBrightLight: Boolean = false,
    private val pilotClipAliases: Boolean = false,
    private val debugInteractions: Boolean = false,
    private val experimentalStage: Boolean = false,
    previewBackground: FloatArray? = null
) : Choreographer.FrameCallback {
    private val helper = UiHelper(UiHelper.ContextErrorPolicy.DONT_CHECK)
    private val viewer: ModelViewer
    private val clock = Choreographer.getInstance()
    private var previewFill: IndirectLight? = null
    private var running = false
    private var hideGlassesAfterRender = false
    private val handler = Handler(Looper.getMainLooper())
    private val returnToIdle = Runnable { playIdle(); scheduleMicroBehavior() }
    private val microBehavior = Runnable {
        if (running) {
            val clip = if (Random.nextBoolean()) "blink" else "purr"
            if (!playOnce(clip)) scheduleMicroBehavior()
        }
    }

    private var current = 0
    private var previous = -1
    private var start = 0L
    private var previousStart = 0L
    private var fadeStart = 0L
    private var targetYaw = 0f
    private var targetPitch = 0f
    private var yaw = 0f
    private var pitch = 0f
    @Volatile private var targetMouth = 0f
    private var mouth = 0f
    private var lastFrame = 0L
    private val initialTransforms = mutableMapOf<Int, FloatArray>()

    init {
        Utils.init()
        // QA-only backend experiment for emulators with OpenGL uniform limits.
        viewer = if (experimentalVulkan) ModelViewer(surface, engine = Engine.create(Engine.Backend.VULKAN), uiHelper = helper)
            else ModelViewer(surface, uiHelper = helper)
        if (experimentalVulkan) {
            val light = viewer.engine.lightManager
            light.setDirection(light.getInstance(viewer.light), 0f, -0.45f, -1f)
            if (experimentalBrightLight) {
                light.setIntensity(light.getInstance(viewer.light), 160_000f)
                // Use a prefiltered environment for natural diffuse fill and
                // roughness-dependent reflections; retain a safe fallback.
                previewFill = try {
                    val bytes = surface.context.assets.open("envs/studio_ibl.ktx").use { it.readBytes() }
                    KTX1Loader.createIndirectLight(viewer.engine, ByteBuffer.wrap(bytes)).apply {
                        intensity = 45_000f
                    }
                } catch (e: Exception) {
                    android.util.Log.w("Purrsi3D", "Studio environment unavailable; using diffuse fill", e)
                    IndirectLight.Builder()
                        .irradiance(1, floatArrayOf(0.75f, 0.78f, 0.82f))
                        .intensity(40_000f)
                        .build(viewer.engine)
                }
                viewer.scene.indirectLight = previewFill
            }
            viewer.renderer.clearOptions = viewer.renderer.clearOptions.apply {
                clear = true
                clearColor = previewBackground?.takeIf { it.size == 4 } ?: floatArrayOf(0.025f, 0.045f, 0.065f, 1f)
            }
        }
        viewer.view.isPostProcessingEnabled = experimentalBrightLight
        viewer.view.setShadowingEnabled(false)
        viewer.loadModelGlb(ByteBuffer.wrap(glb))
        requireNotNull(viewer.asset) { "Unable to load GLB" }
        viewer.transformToUnitCube()
        if (experimentalStage) viewer.cameraFocalLength = 65f
        viewer.asset?.entities?.forEach { entity ->
            val tm = viewer.engine.transformManager
            val i = tm.getInstance(entity)
            if (i != 0) initialTransforms[entity] = tm.getTransform(i, FloatArray(16))
        }
        playIdle()
    }

    private fun playIdle() {
        if (!play("idle")) play("DefaultAnim")
    }

    /** Missing clip names are ignored instead of switching to an unrelated animation. */
    fun play(name: String): Boolean {
        val animator = viewer.animator ?: return false
        val next = (0 until animator.animationCount).firstOrNull {
            animator.getAnimationName(it).equals(name, ignoreCase = true)
        } ?: return false
        if (next != current || start == 0L) {
            previous = if (start == 0L) -1 else current
            previousStart = start
            current = next
            start = System.nanoTime()
            fadeStart = start
        }
        return true
    }

    /** Debug-only caller can loop a requested clip without idle interruptions. */
    fun playPreviewLoop(name: String): Boolean {
        handler.removeCallbacks(returnToIdle)
        handler.removeCallbacks(microBehavior)
        return play(name)
    }

    /** Plays only a clip actually present in the model, then returns to idle. */
    fun playOnce(name: String): Boolean {
        if (!play(name)) return false
        handler.removeCallbacks(returnToIdle)
        handler.removeCallbacks(microBehavior)
        val duration = viewer.animator?.getAnimationDuration(current) ?: 0f
        handler.postDelayed(returnToIdle, (duration * 1000f).toLong().coerceIn(250L, 10_000L))
        return true
    }

    private fun scheduleMicroBehavior() {
        handler.removeCallbacks(microBehavior)
        if (running) handler.postDelayed(microBehavior, Random.nextLong(4000L, 9000L))
    }

    /** Normalized screen zones are a temporary approximation, not 3D mesh hit-testing. */
    fun tap(x: Float, y: Float): Boolean {
        val zoneClip = CatTouchZones.clipFor(x, y) ?: return false
        // The CC0 pilot has no custom touch clips; these aliases are a debug-only
        // interaction experiment, not a substitute for final cat animations.
        val name = if (pilotClipAliases) when (zoneClip) {
            "tap_head" -> "PutOnGoggles"
            "tap_belly" -> "Cheer"
            "tap_paw" -> "Walk"
            else -> return false
        } else zoneClip
        val played = playOnce(name)
        if (debugInteractions) android.util.Log.i("Purrsi3D", "Debug touch zone=$zoneClip clip=$name played=$played")
        return played
    }

    /** Debug experiment: switch the existing accessory nodes, without deleting them. */
    fun setGlassesVisible(visible: Boolean): Int {
        hideGlassesAfterRender = !visible
        return applyGlassesVisibility(visible)
    }

    private fun applyGlassesVisibility(visible: Boolean): Int {
        val asset = viewer.asset ?: return 0
        val names = listOf("Sunglasses", "Glasses bridge") + listOf("L", "R").flatMap { side ->
            listOf("Sunglasses arm.$side", "Sunglasses lens.$side", "Sunglasses rim.$side", "Lens glint.$side")
        }
        var count = 0
        for (name in names) for (entity in asset.getEntitiesByName(name)) {
            if (visible) viewer.scene.addEntity(entity) else viewer.scene.removeEntity(entity)
            count++
        }
        return count
    }

    /** Colour override for models that expose the matching glTF materials. */
    fun setFurColor(r: Float, g: Float, b: Float): Int {
        val asset = viewer.asset ?: return 0
        var count = 0
        val rm = viewer.engine.renderableManager
        for (entity in asset.entities) {
            val renderable = rm.getInstance(entity)
            if (renderable == 0) continue
            for (primitive in 0 until rm.getPrimitiveCount(renderable)) {
                val material = rm.getMaterialInstanceAt(renderable, primitive)
                if (!(material.name.equals("Fur_Body", ignoreCase = true) || material.name.startsWith("Fur -")) || !material.material.hasParameter("baseColorFactor")) continue
                material.setParameter("baseColorFactor", r.coerceIn(0f, 1f), g.coerceIn(0f, 1f), b.coerceIn(0f, 1f), 1f)
                count++
            }
        }
        return count
    }

    fun lookAt(x: Float, y: Float) {
        targetYaw = (x.coerceIn(0f, 1f) - .5f) * 40f
        targetPitch = (y.coerceIn(0f, 1f) - .5f) * 24f
    }

    /** Call with PCM already acquired by the app. This does not open the microphone. */
    fun submitPcm(samples: ShortArray, count: Int = samples.size) {
        val n = count.coerceIn(0, samples.size)
        if (n == 0) { targetMouth = 0f; return }
        var sum = 0.0
        for (i in 0 until n) { val v = samples[i] / 32768.0; sum += v * v }
        targetMouth = (sqrt(sum / n).toFloat() * 5f).coerceIn(0f, 1f)
    }

    fun dispose() {
        pause()
        previewFill?.let {
            viewer.scene.indirectLight = null
            viewer.engine.destroyIndirectLight(it)
        }
        previewFill = null
    }

    fun resume() { if (!running) { running = true; lastFrame = 0L; playIdle(); scheduleMicroBehavior(); clock.postFrameCallback(this) } }
    fun pause() { running = false; clock.removeFrameCallback(this); handler.removeCallbacks(returnToIdle); handler.removeCallbacks(microBehavior); targetMouth = 0f; targetYaw = 0f; targetPitch = 0f }

    override fun doFrame(frameTimeNanos: Long) {
        if (!running) return
        val dt = if (lastFrame == 0L) 0f else ((frameTimeNanos - lastFrame) / 1e9f).coerceIn(0f, .1f)
        lastFrame = frameTimeNanos
        val a = viewer.animator
        if (a != null && a.animationCount > 0) {
            val duration = a.getAnimationDuration(current)
            val t = ((frameTimeNanos - start).coerceAtLeast(0L) / 1e9f)
            a.applyAnimation(current, if (duration > 0f) t % duration else 0f)
            if (previous >= 0) {
                val alpha = ((frameTimeNanos - fadeStart) / 250_000_000f).coerceIn(0f, 1f)
                val oldDuration = a.getAnimationDuration(previous)
                val oldTime = (frameTimeNanos - previousStart).coerceAtLeast(0L) / 1e9f
                a.applyCrossFade(previous, if (oldDuration > 0f) oldTime % oldDuration else 0f, alpha)
                if (alpha >= 1f) previous = -1
            }
        }
        val smoothing = (dt * 8f).coerceIn(0f, 1f)
        yaw += (targetYaw - yaw) * smoothing
        pitch += (targetPitch - pitch) * smoothing
        mouth += (targetMouth - mouth) * smoothing
        updateHead(a != null && a.animationCount > 0)
        updateMouth()
        // Stage and character affect different nodes; play the ambient track
        // alongside the character clip only for this debug-only experiment.
        if (experimentalStage && a != null) {
            val ambient = (0 until a.animationCount).firstOrNull { a.getAnimationName(it) == "ambient_motion" }
            if (ambient != null) {
                val duration = a.getAnimationDuration(ambient)
                val seconds = (frameTimeNanos % 60_000_000_000L) / 1e9f
                a.applyAnimation(ambient, if (duration > 0f) seconds % duration else 0f)
            }
        }
        a?.updateBoneMatrices()
        if (helper.isReadyToRender) {
            viewer.render(frameTimeNanos)
            // ModelViewer can add resources asynchronously on its first render;
            // enforce the user's hidden choice after it populates the scene.
            if (hideGlassesAfterRender) applyGlassesVisibility(false)
        }
        clock.postFrameCallback(this)
    }

    private fun updateHead(animated: Boolean) {
        val asset = viewer.asset ?: return
        val tm = viewer.engine.transformManager
        for (name in listOf("Head", "Neck")) {
            val entity = asset.getEntitiesByName(name).firstOrNull() ?: continue
            val instance = tm.getInstance(entity)
            if (instance == 0) continue
            val base = if (animated) tm.getTransform(instance, FloatArray(16)) else initialTransforms[entity]?.copyOf() ?: continue
            val rotation = FloatArray(16); Matrix.setIdentityM(rotation, 0)
            val scale = if (name == "Neck") .3f else .7f
            Matrix.rotateM(rotation, 0, yaw * scale, 0f, 1f, 0f)
            Matrix.rotateM(rotation, 0, pitch * scale, 1f, 0f, 0f)
            val out = FloatArray(16); Matrix.multiplyMM(out, 0, base, 0, rotation, 0)
            tm.setTransform(instance, out)
        }
    }

    private fun updateMouth() {
        val asset = viewer.asset ?: return
        val rm = viewer.engine.renderableManager
        for (entity in asset.entities) {
            val instance = rm.getInstance(entity)
            if (instance == 0) continue
            val names = asset.getMorphTargetNames(entity)
            val index = names.indexOfFirst { it.equals("mouthOpen", true) || it.equals("jawOpen", true) }
            if (index < 0 || index >= rm.getMorphTargetCount(instance)) continue
            rm.setMorphWeights(instance, floatArrayOf(mouth), index)
        }
    }
}
