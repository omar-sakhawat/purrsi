package com.purrsi.cat3d

import android.os.Bundle
import android.view.MotionEvent
import android.view.SurfaceView
import android.view.View
import android.widget.TextView
import androidx.activity.ComponentActivity
import com.purrsi.R

/** Opt-in preview; the existing Compose home remains unchanged. */
class Cat3dActivity : ComponentActivity() {
    private var controller: CatCharacterController? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        val surface = findViewById<SurfaceView>(R.id.cat_surface)
        val fallback = findViewById<TextView>(R.id.cat_fallback)
        try {
            val model = assets.open("cat3d/cat.glb").use { it.readBytes() }
            controller = CatCharacterController(surface, model)
            fallback.visibility = View.GONE
            surface.setOnTouchListener { v, event ->
                when (event.actionMasked) {
                    MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE -> {
                        controller?.lookAt(event.x / v.width.coerceAtLeast(1), event.y / v.height.coerceAtLeast(1))
                        true
                    }
                    MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                        controller?.lookAt(.5f, .5f)
                        if (event.actionMasked == MotionEvent.ACTION_UP) v.performClick()
                        true
                    }
                    else -> false
                }
            }
        } catch (e: Exception) {
            surface.visibility = View.GONE
            fallback.visibility = View.VISIBLE
            fallback.text = "3D preview unavailable: add a valid cat3d/cat.glb to app assets."
            android.util.Log.w("Purrsi3D", "Model unavailable or invalid", e)
        }
    }
    override fun onResume() { super.onResume(); controller?.resume() }
    override fun onPause() { controller?.pause(); super.onPause() }
    override fun onDestroy() { controller?.pause(); controller = null; super.onDestroy() }
}
