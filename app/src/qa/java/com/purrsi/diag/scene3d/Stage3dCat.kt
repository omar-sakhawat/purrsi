package com.purrsi.diag.scene3d

import android.content.Context
import android.util.Log
import android.view.Choreographer
import android.view.SurfaceView
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.android.filament.Engine
import com.google.android.filament.android.UiHelper
import com.google.android.filament.utils.ModelViewer
import com.google.android.filament.utils.Utils
import java.nio.ByteBuffer
import kotlinx.coroutines.delay

/** A real glTF animation on the experimental Ocean home stage, in QA builds only. */
@Composable
fun Stage3dCat(animate: Boolean, sleeping: Boolean, touchTicket: Int, world: String = "ocean", previewClip: String? = null) {
    if (world == "blinkcat") {
        BlinkCat(animate = animate, sleeping = sleeping, previewClip = previewClip)
        return
    }
    if (world.startsWith("illustrated-")) {
        val theme = world.removePrefix("illustrated-")
        require(theme in setOf("cyber", "sakura", "arcade", "glass", "synthwave"))
        ThemedCat(theme, animate, sleeping, previewClip)
        return
    }
    if (world.startsWith("scene-")) {
        // The character is baked into the backdrop for these early still studies.
        // The parent touch target remains active; this is not a separately rigged pet.
        androidx.compose.foundation.layout.Box(Modifier.fillMaxSize())
        return
    }
    val context = LocalContext.current
    val owner = LocalLifecycleOwner.current
    var waving by remember { mutableStateOf(false) }
    LaunchedEffect(touchTicket) {
        if (touchTicket > 0) {
            waving = true
            delay(1500)
            waving = false
        }
    }
    val view = remember(context, world) { AnimatedCatView(context, world) }
    DisposableEffect(owner, view) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> view.resumeRendering()
                Lifecycle.Event.ON_PAUSE -> view.pauseRendering()
                else -> Unit
            }
        }
        owner.lifecycle.addObserver(observer)
        if (owner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) view.resumeRendering()
        onDispose {
            owner.lifecycle.removeObserver(observer)
            view.pauseRendering()
        }
    }
    AndroidView(
        factory = { view },
        modifier = Modifier.fillMaxSize(),
        update = {
            val clip = when {
                previewClip != null -> previewClip
                sleeping -> "sleep"
                waving -> "wave"
                else -> "idle"
            }
            it.updateScene(animate, clip)
        }
    )
}

/** The viewer destroys its native resources when this SurfaceView detaches. */
internal class AnimatedCatView(context: Context, world: String) : SurfaceView(context), Choreographer.FrameCallback {
    private val viewer: ModelViewer
    private val uiHelper = UiHelper(UiHelper.ContextErrorPolicy.DONT_CHECK)
    private val clock = Choreographer.getInstance()
    private var running = false
    private var moving = true
    private var clipName = "idle"
    private var startedAt = System.nanoTime()
    private var firstFrameLogged = false
    private var readyFrames = 0

    init {
        Log.i("Purrsi3D", "Initializing animated cat viewer")
        Utils.init()
        // Experimental QA rendering: put the separate SurfaceView above the opaque
        // Compose window, which may otherwise cover the 3D output on some devices.
        // This needs a compositing/touch review before any production rollout.
        setZOrderOnTop(true)
        // Isolated backend experiment for the skinned candidate: API 30 CI's
        // software OpenGL reports only 256 vertex uniform vectors and aborts
        // compiling Filament's skinned shader. Not a production backend policy.
        val engine = if (world == "riggedcat" || world == "mainecat" || world.endsWith("_rigged")) Engine.create(Engine.Backend.VULKAN) else Engine.create()
        viewer = ModelViewer(this, engine = engine, uiHelper = uiHelper)
        if (world == "riggedcat" || world == "mainecat" || world.endsWith("_rigged")) {
            // A frontal key light for evaluating the textured rigged candidate.
            val lights = engine.lightManager
            lights.setDirection(lights.getInstance(viewer.light), 0f, -0.45f, -1f)
        }
        // Limit costly effects in the experimental QA renderer, especially on
        // software-backed emulators; this is not the final quality policy.
        viewer.view.isPostProcessingEnabled = false
        viewer.view.setShadowingEnabled(false)
        // Ensure the viewer actually clears its output surface; without a clear color an
        // opaque TextureView can expose the window background instead of the 3D frame.
        viewer.renderer.clearOptions = viewer.renderer.clearOptions.apply {
            clear = true
            clearColor = when (world.removeSuffix("_rigged")) {
                "ocean" -> floatArrayOf(0.015f, 0.08f, 0.12f, 1f)
                "sakura" -> floatArrayOf(0.08f, 0.025f, 0.09f, 1f)
                "synthwave" -> floatArrayOf(0.09f, 0.015f, 0.14f, 1f)
                "cyber" -> floatArrayOf(0.018f, 0.025f, 0.08f, 1f)
                "arcade" -> floatArrayOf(0.10f, 0.07f, 0.22f, 1f)
                "holo" -> floatArrayOf(0.01f, 0.06f, 0.11f, 1f)
                "ember" -> floatArrayOf(0.09f, 0.025f, 0.012f, 1f)
                "gold", "noir" -> floatArrayOf(0.04f, 0.03f, 0.02f, 1f)
                "glass" -> floatArrayOf(0.11f, 0.10f, 0.25f, 1f)
                "nothing" -> floatArrayOf(0.015f, 0.015f, 0.015f, 1f)
                "brutal" -> floatArrayOf(0.77f, 0.68f, 0.51f, 1f)
                "matrix" -> floatArrayOf(0.008f, 0.04f, 0.015f, 1f)
                else -> floatArrayOf(0.015f, 0.08f, 0.12f, 1f)
            }
        }
        val bytes = context.assets.open("scene3d/${world}_world.glb").use { it.readBytes() }
        viewer.loadModelGlb(ByteBuffer.wrap(bytes))
        checkNotNull(viewer.asset) { "Cannot parse scene3d/${world}_world.glb" }
        viewer.transformToUnitCube()
        Log.i("Purrsi3D", "Cat model loaded: asset=${viewer.asset != null}, clips=${viewer.animator?.animationCount ?: 0}")
    }

    fun updateScene(animate: Boolean, clip: String) {
        moving = animate
        if (clipName != clip) { clipName = clip; startedAt = System.nanoTime() }
        // Even a still view needs one frame for a pose or lifecycle change.
        if (running) { clock.removeFrameCallback(this); clock.postFrameCallback(this) }
    }

    fun resumeRendering() {
        Log.i("Purrsi3D", "Resuming render loop")
        if (!running) { running = true; clock.postFrameCallback(this) }
    }

    fun pauseRendering() {
        Log.i("Purrsi3D", "Pausing render loop")
        running = false
        clock.removeFrameCallback(this)
    }

    override fun doFrame(frameTimeNanos: Long) {
        if (!running) return
        viewer.animator?.apply {
            val index = (0 until animationCount).firstOrNull { getAnimationName(it) == clipName } ?: 0
            if (animationCount > 0) {
                val duration = getAnimationDuration(index)
                val elapsed = if (moving) ((frameTimeNanos - startedAt).coerceAtLeast(0L) / 1_000_000_000f) else 0f
                applyAnimation(index, if (duration > 0f) elapsed % duration else 0f)
                updateBoneMatrices()
            }
        }
        if (uiHelper.isReadyToRender) {
            if (readyFrames == 0) Log.i("Purrsi3D", "First ready frame starting")
            viewer.render(frameTimeNanos)
            readyFrames++
            if (readyFrames == 1 || readyFrames == 20) Log.i("Purrsi3D", "Ready frame completed: $readyFrames")
        }
        if (!firstFrameLogged) {
            firstFrameLogged = true
            Log.i("Purrsi3D", "First render invoked: width=$width height=$height, attached=$isAttachedToWindow, progress=${viewer.progress}, surfaceReady=${uiHelper.isReadyToRender}")
        }
        // Loading is asynchronous: render until assets are populated even if motion is disabled.
        if (moving || viewer.progress < 1f || !uiHelper.isReadyToRender) clock.postFrameCallbackDelayed(this, 50)
    }
}
