package com.purrsi.diag.scene3d

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext

/** Still 2D characters for evaluating likeness. Blink frames are not available yet. */
@Composable
internal fun ThemedCat(theme: String) {
    val context = LocalContext.current
    val image = remember(context, theme) {
        context.assets.open("theme2d/cat-$theme.webp").use { requireNotNull(BitmapFactory.decodeStream(it)).asImageBitmap() }
    }
    Image(image, contentDescription = "Purrsi", modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Fit)
}
