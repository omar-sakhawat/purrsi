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

/** 2D character studies; three have experimental blink frames. */
@Composable
internal fun ThemedCat(theme: String, animate: Boolean, sleeping: Boolean, previewClip: String?) {
    val context = LocalContext.current
    val hasBlink = theme in setOf("sakura", "arcade", "glass")
    val frames = remember(context, theme) {
        listOf("", "-closed").take(if (hasBlink) 2 else 1).map { suffix ->
            context.assets.open("theme2d/cat-$theme$suffix.webp").use { requireNotNull(BitmapFactory.decodeStream(it)).asImageBitmap() }
        }
    }
    var blink by remember(theme) { mutableStateOf(false) }
    LaunchedEffect(animate, sleeping, previewClip, theme) {
        blink = false
        if (hasBlink && animate && !sleeping && previewClip == null) {
            while (true) {
                delay(4200)
                blink = true
                delay(150)
                blink = false
            }
        }
    }
    val isClosed = hasBlink && when (previewClip) {
        "closed" -> true
        "open" -> false
        else -> sleeping || (animate && blink)
    }
    Image(frames[if (isClosed) 1 else 0], contentDescription = "Purrsi", modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Fit)
}
