package com.purrsi.diag.scene3d

import android.opengl.GLSurfaceView
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner

/** Experimental actual home-stage integration, available in QA builds only. */
@Composable
fun Stage3dCat(animate: Boolean) {
    val context = LocalContext.current
    val owner = LocalLifecycleOwner.current
    val surface = remember(context) {
        GLSurfaceView(context).apply {
            setEGLContextClientVersion(2)
            setRenderer(ProbeRenderer(context.assets.open("scene3d/cat_mesh.bin").use { it.readBytes() }))
            renderMode = GLSurfaceView.RENDERMODE_WHEN_DIRTY
        }
    }
    DisposableEffect(owner, surface) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> surface.onResume()
                Lifecycle.Event.ON_PAUSE -> surface.onPause()
                else -> Unit
            }
        }
        owner.lifecycle.addObserver(observer)
        if (owner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) surface.onResume()
        onDispose {
            owner.lifecycle.removeObserver(observer)
            surface.onPause()
        }
    }
    AndroidView(
        factory = { surface },
        modifier = Modifier.fillMaxSize(),
        update = {
            it.renderMode = if (animate) GLSurfaceView.RENDERMODE_CONTINUOUSLY else GLSurfaceView.RENDERMODE_WHEN_DIRTY
            it.requestRender()
        },
    )
}
