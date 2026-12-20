package com.purrsi.cat3d

import android.os.Bundle
import android.content.pm.ApplicationInfo
import android.view.MotionEvent
import android.view.SurfaceView
import android.view.View
import android.view.ViewConfiguration
import kotlin.math.hypot
import android.widget.TextView
import java.util.concurrent.Executors
import androidx.activity.ComponentActivity
import com.purrsi.R

/** Opt-in preview; the existing Compose home remains unchanged. */
class Cat3dActivity : ComponentActivity() {
    private var controller: CatCharacterController? = null
    private val assetExecutor = Executors.newSingleThreadExecutor()
    private var resumed = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        val surface = findViewById<SurfaceView>(R.id.cat_surface)
        val fallback = findViewById<TextView>(R.id.cat_fallback)
        val debug = (applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
        val pilot = debug && intent.getBooleanExtra("purrsi_pilot_preview", false)
        val gray = debug && intent.getBooleanExtra("purrsi_gray_preview", false)
        val trellis = debug && intent.getBooleanExtra("purrsi_trellis_preview", false)
        val combined = debug && trellis && intent.getBooleanExtra("purrsi_combined_preview", false)
        val motionStage = debug && intent.getBooleanExtra("purrsi_motion_stage_preview", false)
        val assetPath = when {
            motionStage -> "models/cat_cyber_motion_stage_experimental.glb"
            combined -> "models/cat_cyber_combined.glb"
            gray -> "cat3d/gray-blockout.glb"
            pilot -> "cat3d/pilot.glb"
            else -> "models/cat_character.glb"
        }
        fallback.visibility = View.VISIBLE
        fallback.text = "Loading 3D character…"
        assetExecutor.execute {
            val result = runCatching { assets.open(assetPath).use { it.readBytes() } }
            runOnUiThread {
                if (isFinishing || isDestroyed) return@runOnUiThread
                try {
                    val model = result.getOrThrow()
            controller = CatCharacterController(surface, model, experimentalVulkan = pilot || gray || trellis || motionStage, experimentalBrightLight = trellis || motionStage, pilotClipAliases = pilot, debugInteractions = pilot || gray || trellis || motionStage, experimentalStage = combined || motionStage, previewBackground = if (debug) intent.getFloatArrayExtra("purrsi_theme_background") else null)
            if ((gray || trellis) && intent.getBooleanExtra("purrsi_gray_hide_glasses", false)) {
                android.util.Log.i("Purrsi3D", "Hidden glasses nodes=${controller?.setGlassesVisible(false)}")
            }
            if (gray && intent.getBooleanExtra("purrsi_gray_warm_fur", false)) {
                android.util.Log.i("Purrsi3D", "Recolored fur materials=${controller?.setFurColor(.55f, .25f, .10f)}")
            }
            if (trellis) android.util.Log.i("Purrsi3D", "Experimental TRELLIS rig candidate loaded")
            if (motionStage) android.util.Log.i("Purrsi3D", "Experimental Cyber motion-stage asset loaded")
            if (pilot || gray) {
                val clip = intent.getStringExtra("purrsi_preview_clip")
                if (clip != null) controller?.play(clip)
                android.util.Log.i("Purrsi3D", "Experimental cat loaded: ${if (gray) "gray blockout" else "CC0 pilot"}; clip=$clip")
            }
            if (resumed) controller?.resume()
            if (trellis || motionStage) intent.getStringExtra("purrsi_preview_clip")?.let { clip ->
                val played = controller?.playPreviewLoop(clip) == true
                val source = if (motionStage) "Cyber motion-stage" else "TRELLIS"
                android.util.Log.i("Purrsi3D", "$source preview clip=$clip played=$played")
            }
            fallback.visibility = View.GONE
            var downX = 0f
            var downY = 0f
            var dragged = false
            val touchSlop = ViewConfiguration.get(this).scaledTouchSlop
            surface.setOnTouchListener { v, event ->
                when (event.actionMasked) {
                    MotionEvent.ACTION_DOWN -> {
                        downX = event.x; downY = event.y; dragged = false
                        controller?.lookAt(event.x / v.width.coerceAtLeast(1), event.y / v.height.coerceAtLeast(1))
                        true
                    }
                    MotionEvent.ACTION_MOVE -> {
                        if (hypot(event.x - downX, event.y - downY) > touchSlop) dragged = true
                        controller?.lookAt(event.x / v.width.coerceAtLeast(1), event.y / v.height.coerceAtLeast(1))
                        true
                    }
                    MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                        controller?.lookAt(.5f, .5f)
                        if (event.actionMasked == MotionEvent.ACTION_UP) {
                            if (!dragged) controller?.tap(event.x / v.width.coerceAtLeast(1), event.y / v.height.coerceAtLeast(1))
                            v.performClick()
                        }
                        true
                    }
                    else -> false
                }
            }
        } catch (e: Exception) {
            surface.visibility = View.GONE
            fallback.visibility = View.VISIBLE
            fallback.text = "3D preview unavailable: a compatible character model is not installed."
            android.util.Log.w("Purrsi3D", "Model unavailable or invalid", e)
                }
            }
        }
    }
    override fun onResume() {
        super.onResume()
        resumed = true
        controller?.resume()
        val debugPreview = (applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0 &&
            (intent.getBooleanExtra("purrsi_pilot_preview", false) ||
                intent.getBooleanExtra("purrsi_gray_preview", false) ||
                intent.getBooleanExtra("purrsi_trellis_preview", false) ||
                intent.getBooleanExtra("purrsi_motion_stage_preview", false))
        if (debugPreview) intent.getStringExtra("purrsi_preview_clip")?.let { clip ->
            if (intent.getBooleanExtra("purrsi_trellis_preview", false) ||
                intent.getBooleanExtra("purrsi_motion_stage_preview", false)) controller?.playPreviewLoop(clip)
            else controller?.play(clip)
        }
    }
    override fun onPause() { resumed = false; controller?.pause(); super.onPause() }
    override fun onDestroy() { assetExecutor.shutdownNow(); controller?.dispose(); controller = null; super.onDestroy() }
}
