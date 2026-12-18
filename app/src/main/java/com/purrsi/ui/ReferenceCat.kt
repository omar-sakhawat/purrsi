package com.purrsi.ui

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext

/** Still reference artwork. Motion and touch are provided by the surrounding DexLivingPet. */
@Composable
internal fun ReferenceCat(theme: String, fallback: @Composable () -> Unit) {
    val context = LocalContext.current
    val image = remember(context, theme) {
        runCatching {
            context.assets.open("referencecats/$theme.webp").use { BitmapFactory.decodeStream(it)?.asImageBitmap() }
        }.getOrNull()
    }
    if (image == null) fallback()
    else Image(image, contentDescription = "Purrsi", modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Fit)
}
