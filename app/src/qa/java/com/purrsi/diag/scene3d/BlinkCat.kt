package com.purrsi.diag.scene3d

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.delay

/** Temporary 2D art study, deliberately QA-only; not a 3D character. */
@Composable
internal fun BlinkCat(animate: Boolean, sleeping: Boolean, previewClip: String? = null) {
    val context = LocalContext.current
    val frames = remember(context) {
        listOf("open", "closed").map { frame ->
            context.assets.open("blink/cat-$frame.png").use { input ->
                requireNotNull(BitmapFactory.decodeStream(input)).asImageBitmap()
            }
        }
    }
    var blink by remember { mutableStateOf(false) }
    LaunchedEffect(animate, sleeping, previewClip) {
        blink = false
        if (animate && !sleeping && previewClip == null) {
            while (true) {
                delay(4200)
                blink = true
                delay(150)
                blink = false
            }
        }
    }
    val closed = when (previewClip) {
        "closed" -> true
        "open" -> false
        else -> sleeping || (animate && blink)
    }
    Image(bitmap = frames[if (closed) 1 else 0], contentDescription = "Purrsi cat",
        modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Fit)
}
