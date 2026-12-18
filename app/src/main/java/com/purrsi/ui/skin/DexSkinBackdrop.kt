package com.purrsi.ui.skin

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.StartOffset
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.purrsi.R
import com.purrsi.live.LiveState
import kotlin.random.Random

/**
 * Full-screen backdrops for all 13 Purrsi themes.
 * Static art is cached with drawWithCache; dynamic ambient motion uses graphicsLayer.
 */
@Composable
fun DexSkinBackdrop(
    skin: DexSkin,
    modifier: Modifier = Modifier,
    animate: Boolean = DexSkinState.animatedEffects,
    liveState: LiveState = LiveState.IDLE,
    focusActive: Boolean = false
) {
    val fx = animate
    val tilt = rememberDeviceTilt(animate).value
    Box(
        modifier = modifier
            .fillMaxSize()
            .graphicsLayer {
                scaleX = 1.04f
                scaleY = 1.04f
                translationX = -tilt.first * 16.dp.toPx()
                translationY = -tilt.second * 12.dp.toPx()
            }
    ) {
        val referenceBackground = when (skin) {
            DexSkin.OCEAN -> R.drawable.reference_bg_ocean
            DexSkin.CYBER -> R.drawable.reference_bg_cyber
            DexSkin.SAKURA -> R.drawable.reference_bg_sakura
            DexSkin.ARCADE -> R.drawable.reference_bg_arcade
            DexSkin.GLASS -> R.drawable.reference_bg_glass
            DexSkin.SYNTHWAVE -> R.drawable.reference_bg_synthwave
            DexSkin.NOIR -> R.drawable.reference_bg_noir
            DexSkin.NOTHING -> R.drawable.reference_bg_nothing
            DexSkin.BRUTAL -> R.drawable.reference_bg_brutal
            else -> null
        }
        if (DexSkinState.referenceCatArt && referenceBackground != null) {
            Image(painter = painterResource(referenceBackground), contentDescription = null,
                contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
        } else when (skin) {
            DexSkin.CYBER -> CyberBackdrop(fx)
            DexSkin.GLASS -> GlassBackdrop(fx)
            DexSkin.ARCADE -> ArcadeBackdrop(fx)
            DexSkin.SYNTHWAVE -> SynthBackdrop(fx)
            DexSkin.SAKURA -> SakuraBackdrop(fx)
            DexSkin.OCEAN -> OceanBackdrop(fx)
            DexSkin.HOLO -> HoloBackdrop(fx)
            DexSkin.EMBER -> EmberBackdrop(fx)
            DexSkin.NOTHING -> NothingBackdrop(fx)
            DexSkin.BRUTAL -> BrutalBackdrop()
            DexSkin.GOLD -> GoldBackdrop(fx)
            DexSkin.MATRIX -> MatrixBackdrop(fx)
            DexSkin.NOIR -> NoirBackdrop(fx, liveState, focusActive)
        }
    }
}

@Composable
private fun CyberBackdrop(fx: Boolean) {
    Image(
        painter = painterResource(id = R.drawable.img_bg_cyber),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize()
    )
    Spacer(
        Modifier.fillMaxSize().drawWithCache {
            val topScrim = Brush.verticalGradient(
                0.0f to Color(0xFF070512).copy(alpha = 0.72f),
                0.28f to Color(0xFF09061A).copy(alpha = 0.16f),
                0.70f to Color(0xFF09061A).copy(alpha = 0.25f),
                1.0f to Color(0xFF060410).copy(alpha = 0.84f)
            )
            onDrawBehind {
                drawRect(topScrim)
                drawRect(
                    Brush.radialGradient(
                        listOf(Color(0xFFA855F7).copy(alpha = 0.22f), Color(0xFF00F0FF).copy(alpha = 0.08f), Color.Transparent),
                        center = Offset(size.width * 0.5f, size.height * 0.44f),
                        radius = size.width * 0.75f
                    )
                )
            }
        }
    )
    if (fx) {
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val hPx = with(LocalDensity.current) { maxHeight.toPx() }
            val t = rememberInfiniteTransition(label = "cyberScan")
            val y = t.animateFloat(-0.15f, 1.05f, infiniteRepeatable(tween(5200, easing = LinearEasing)), label = "scanY")
            Spacer(
                Modifier.fillMaxWidth().height(90.dp)
                    .graphicsLayer { translationY = y.value * hPx }
                    .drawWithCache {
                        val b = Brush.verticalGradient(listOf(Color.Transparent, Color(0xFF00F0FF).copy(alpha = 0.09f), Color.Transparent))
                        onDrawBehind { drawRect(b) }
                    }
            )
        }
    }
}

@Composable
private fun GlassBackdrop(fx: Boolean) {
    val t = if (fx) rememberInfiniteTransition(label = "glassDrift") else null
    val p1 = t?.animateFloat(0f, 1f, infiniteRepeatable(tween(9000), RepeatMode.Reverse), label = "gd1")
    val p2 = t?.animateFloat(0f, 1f, infiniteRepeatable(tween(11500), RepeatMode.Reverse, StartOffset(1500)), label = "gd2")
    Spacer(
        Modifier.fillMaxSize().drawWithCache {
            val bgGrad = Brush.linearGradient(
                colors = listOf(Color(0xFFD9D5F7), Color(0xFFEBD9F8), Color(0xFFC5CEF6), Color(0xFFAEBCEB)),
                start = Offset(0f, 0f),
                end = Offset(size.width, size.height)
            )
            onDrawBehind {
                drawRect(bgGrad)
                drawCircle(
                    Brush.radialGradient(listOf(Color(0xFFFFFFFF).copy(alpha = 0.72f), Color(0xFFE0D4FC).copy(alpha = 0.25f), Color.Transparent)),
                    radius = size.width * 0.65f,
                    center = Offset(size.width * 0.14f, size.height * 0.14f)
                )
                drawCircle(
                    Brush.radialGradient(listOf(Color(0xFFF5D0FE).copy(alpha = 0.55f), Color.Transparent)),
                    radius = size.width * 0.62f,
                    center = Offset(size.width * 0.90f, size.height * 0.24f)
                )
                val archW = size.width * 0.68f
                val archH = size.height * 0.52f
                val archLeft = (size.width - archW) / 2f
                val archTop = size.height * 0.17f
                val archPath = Path().apply {
                    addRoundRect(
                        RoundRect(
                            left = archLeft,
                            top = archTop,
                            right = archLeft + archW,
                            bottom = archTop + archH,
                            topLeftCornerRadius = CornerRadius(archW / 2f, archW / 2f),
                            topRightCornerRadius = CornerRadius(archW / 2f, archW / 2f),
                            bottomLeftCornerRadius = CornerRadius(24.dp.toPx()),
                            bottomRightCornerRadius = CornerRadius(24.dp.toPx())
                        )
                    )
                }
                clipPath(archPath) {
                    drawRect(
                        Brush.verticalGradient(listOf(Color(0xFF5FA5F9), Color(0xFF8CC5FF), Color(0xFFDCEBFF))),
                        topLeft = Offset(archLeft, archTop),
                        size = Size(archW, archH)
                    )
                    val clouds = listOf(
                        Triple(archLeft + archW * 0.22f, archTop + archH * 0.34f, archW * 0.22f),
                        Triple(archLeft + archW * 0.42f, archTop + archH * 0.31f, archW * 0.26f),
                        Triple(archLeft + archW * 0.72f, archTop + archH * 0.44f, archW * 0.28f),
                        Triple(archLeft + archW * 0.55f, archTop + archH * 0.48f, archW * 0.22f),
                        Triple(archLeft + archW * 0.18f, archTop + archH * 0.55f, archW * 0.24f)
                    )
                    clouds.forEach { (cx, cy, cr) ->
                        drawCircle(
                            Brush.radialGradient(listOf(Color.White.copy(alpha = 0.88f), Color.White.copy(alpha = 0.32f), Color.Transparent), center = Offset(cx, cy), radius = cr),
                            radius = cr,
                            center = Offset(cx, cy)
                        )
                    }
                }
                drawPath(
                    archPath,
                    Brush.linearGradient(listOf(Color.White.copy(alpha = 0.85f), Color(0xFFC4B5FD).copy(alpha = 0.45f), Color.White.copy(alpha = 0.65f))),
                    style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round)
                )
                val pedTop = size.height * 0.675f
                val pedW = size.width * 0.72f
                val pedH = 54.dp.toPx()
                val pedLeft = (size.width - pedW) / 2f
                drawOval(
                    Brush.radialGradient(listOf(Color.White.copy(alpha = 0.85f), Color(0xFFDCE4FF).copy(alpha = 0.55f), Color(0xFFA5B4FC).copy(alpha = 0.25f))),
                    topLeft = Offset(pedLeft, pedTop),
                    size = Size(pedW, pedH)
                )
                drawOval(
                    Brush.linearGradient(listOf(Color.White.copy(alpha = 0.96f), Color(0xFF93C5FD).copy(alpha = 0.55f))),
                    topLeft = Offset(pedLeft, pedTop),
                    size = Size(pedW, pedH),
                    style = Stroke(width = 2.5.dp.toPx())
                )
            }
        }
    )
    if (fx) {
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val w = maxWidth
            val h = maxHeight
            AuroraBlob(Color(0xFFFFFFFF).copy(alpha = 0.45f), w * 0.55f, Modifier.offset(x = -w * 0.1f, y = h * 0.04f)) { p1?.value ?: 0.5f }
            AuroraBlob(Color(0xFFC4B5FD).copy(alpha = 0.40f), w * 0.60f, Modifier.offset(x = w * 0.55f, y = h * 0.58f)) { p2?.value ?: 0.5f }
        }
    }
}

@Composable
private fun AuroraBlob(color: Color, size: androidx.compose.ui.unit.Dp, modifier: Modifier, phase: () -> Float) {
    Spacer(
        modifier.size(size)
            .graphicsLayer {
                val p = phase()
                translationX = (p - 0.5f) * 65f * density
                translationY = (p - 0.5f) * 50f * density
                scaleX = 0.94f + p * 0.14f
                scaleY = 0.94f + p * 0.14f
            }
            .drawWithCache {
                val br = Brush.radialGradient(listOf(color.copy(alpha = 0.55f), color.copy(alpha = 0.16f), Color.Transparent))
                onDrawBehind { drawCircle(br) }
            }
    )
}

@Composable
private fun ArcadeBackdrop(fx: Boolean) {
    val stars = remember { val r = Random(7); List(22) { Triple(r.nextFloat(), r.nextFloat() * 0.72f, r.nextInt(2)) } }
    Image(
        painter = painterResource(id = R.drawable.img_bg_arcade),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize()
    )
    Spacer(
        Modifier.fillMaxSize().drawWithCache {
            val scrim = Brush.verticalGradient(
                0.0f to Color(0xFF10072B).copy(alpha = 0.76f),
                0.28f to Color(0xFF190C3D).copy(alpha = 0.18f),
                0.72f to Color(0xFF160B35).copy(alpha = 0.28f),
                1.0f to Color(0xFF0E0624).copy(alpha = 0.85f)
            )
            onDrawBehind { drawRect(scrim) }
        }
    )
    if (fx) {
        val t = rememberInfiniteTransition(label = "twinkle")
        val tw = t.animateFloat(0.25f, 1f, infiniteRepeatable(tween(950), RepeatMode.Reverse), label = "tw")
        Spacer(
            Modifier.fillMaxSize().graphicsLayer { alpha = tw.value }.drawWithCache {
                val r = 2.6.dp.toPx()
                onDrawBehind {
                    stars.filter { it.third == 1 }.forEach {
                        drawCircle(Color(0xFFFFD23F).copy(alpha = 0.82f), r, Offset(it.first * size.width, it.second * size.height))
                    }
                }
            }
        )
    }
}

@Composable
private fun SynthBackdrop(fx: Boolean) {
    Image(
        painter = painterResource(id = R.drawable.img_bg_synthwave),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize()
    )
    Spacer(
        Modifier.fillMaxSize().drawWithCache {
            val scrim = Brush.verticalGradient(
                0.0f to Color(0xFF140424).copy(alpha = 0.72f),
                0.28f to Color(0xFF1E0836).copy(alpha = 0.14f),
                0.70f to Color(0xFF18052E).copy(alpha = 0.25f),
                1.0f to Color(0xFF10031F).copy(alpha = 0.84f)
            )
            onDrawBehind { drawRect(scrim) }
        }
    )
    if (fx) {
        val t = rememberInfiniteTransition(label = "synthPulse")
        val a = t.animateFloat(0.05f, 0.16f, infiniteRepeatable(tween(2400), RepeatMode.Reverse), label = "sp")
        Spacer(
            Modifier.fillMaxSize().drawWithCache {
                onDrawBehind {
                    drawRect(
                        Brush.radialGradient(
                            listOf(Color(0xFFF472B6).copy(alpha = a.value), Color.Transparent),
                            center = Offset(size.width * 0.5f, size.height * 0.36f),
                            radius = size.width * 0.75f
                        )
                    )
                }
            }
        )
    }
}

@Composable
private fun OceanBackdrop(fx: Boolean) {
    Image(
        painter = painterResource(id = R.drawable.img_bg_ocean),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize()
    )
    Spacer(
        Modifier.fillMaxSize().drawWithCache {
            val scrim = Brush.verticalGradient(
                0.0f to Color(0xFF021627).copy(alpha = 0.62f),
                0.28f to Color(0xFF042238).copy(alpha = 0.12f),
                0.68f to Color(0xFF03192B).copy(alpha = 0.30f),
                1.0f to Color(0xFF020D18).copy(alpha = 0.85f)
            )
            onDrawBehind { drawRect(scrim) }
        }
    )
    if (fx) {
        val bubbles = remember { val r = Random(19); List(10) { Triple(r.nextFloat(), 5500 + r.nextInt(4500), r.nextInt(4000)) } }
        val t = rememberInfiniteTransition(label = "bubbles")
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val wPx = with(LocalDensity.current) { maxWidth.toPx() }
            val hPx = with(LocalDensity.current) { maxHeight.toPx() }
            bubbles.forEachIndexed { i, (x0, dur, delayMs) ->
                val a = t.animateFloat(0f, 1f, infiniteRepeatable(tween(dur, easing = LinearEasing), initialStartOffset = StartOffset(delayMs)), label = "b$i")
                Spacer(
                    Modifier.align(Alignment.TopStart).size((5 + (i % 4) * 2).dp)
                        .graphicsLayer {
                            val p = a.value
                            translationX = x0 * wPx + kotlin.math.sin(p * 6.28f) * 12f * density
                            translationY = hPx * 0.92f - p * (hPx * 0.92f)
                            alpha = (1f - p) * 0.65f
                        }
                        .drawWithCache {
                            onDrawBehind { drawCircle(Color(0xFF7DD3FC).copy(alpha = 0.35f), style = Stroke(1.2f * density)) }
                        }
                )
            }
        }
    }
}

@Composable
private fun SakuraBackdrop(fx: Boolean) {
    Image(
        painter = painterResource(id = R.drawable.img_bg_sakura),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize()
    )
    Spacer(
        Modifier.fillMaxSize().drawWithCache {
            val scrim = Brush.verticalGradient(
                0.0f to Color(0xFF140820).copy(alpha = 0.65f),
                0.28f to Color(0xFF1A0B24).copy(alpha = 0.14f),
                0.70f to Color(0xFF1A0B24).copy(alpha = 0.28f),
                1.0f to Color(0xFF100718).copy(alpha = 0.85f)
            )
            onDrawBehind { drawRect(scrim) }
        }
    )
    val petals = remember { val r = Random(3); List(9) { Triple(r.nextFloat(), 7000 + r.nextInt(6000), r.nextInt(6000)) } }
    val t = if (fx) rememberInfiniteTransition(label = "petals") else null
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val wPx = with(LocalDensity.current) { maxWidth.toPx() }
        val hPx = with(LocalDensity.current) { maxHeight.toPx() }
        petals.forEachIndexed { i, (x0, dur, delayMs) ->
            val a = t?.animateFloat(0f, 1f, infiniteRepeatable(tween(dur, easing = LinearEasing), initialStartOffset = StartOffset(delayMs)), label = "p$i")
            Spacer(
                Modifier.align(Alignment.TopStart).size(14.dp)
                    .graphicsLayer {
                        val p = a?.value ?: ((i * 0.11f) % 1f)
                        translationX = x0 * wPx + kotlin.math.sin(p * 6.28f * 2f) * 24f * density - p * 60f * density
                        translationY = -20f * density + p * (hPx + 40f * density)
                        rotationZ = p * 540f
                        alpha = 0.85f
                    }
                    .drawWithCache {
                        val path = Path().apply {
                            moveTo(size.width / 2, 0f)
                            cubicTo(size.width, size.height * 0.3f, size.width * 0.8f, size.height, size.width / 2, size.height)
                            cubicTo(size.width * 0.2f, size.height, 0f, size.height * 0.3f, size.width / 2, 0f)
                            close()
                        }
                        onDrawBehind { drawPath(path, Brush.verticalGradient(listOf(Color(0xFFFBCFE8), Color(0xFFF472B6)))) }
                    }
            )
        }
    }
}
