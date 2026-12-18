package com.purrsi.ui.skin

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.StartOffset
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.purrsi.live.LiveState
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private const val MatrixRainGlyphs = "01アイウエオカキクケコサシスセソ<>/=+*پرسی"

@Composable
internal fun HoloBackdrop(fx: Boolean) {
    val t = if (fx) rememberInfiniteTransition(label = "holoRing") else null
    val pulse = t?.animateFloat(0.75f, 1.0f, infiniteRepeatable(tween(2200), RepeatMode.Reverse), label = "hp")
    Spacer(
        Modifier.fillMaxSize().drawWithCache {
            val cyan = Color(0xFF22D3EE)
            val ice = Color(0xFF7DD3FC)
            onDrawBehind {
                drawRect(Brush.verticalGradient(listOf(Color(0xFF020713), Color(0xFF061528), Color(0xFF030A18))))
                // Cockpit bridge windows left & right looking into deep space
                val winLeft = Path().apply {
                    moveTo(0f, size.height * 0.24f)
                    lineTo(size.width * 0.24f, size.height * 0.28f)
                    lineTo(size.width * 0.22f, size.height * 0.56f)
                    lineTo(0f, size.height * 0.60f)
                    close()
                }
                val winRight = Path().apply {
                    moveTo(size.width, size.height * 0.24f)
                    lineTo(size.width * 0.76f, size.height * 0.28f)
                    lineTo(size.width * 0.78f, size.height * 0.56f)
                    lineTo(size.width, size.height * 0.60f)
                    close()
                }
                drawPath(winLeft, Color(0xFF0A1D36))
                drawPath(winRight, Color(0xFF0A1D36))
                drawPath(winLeft, cyan.copy(alpha = 0.28f), style = Stroke(1.5.dp.toPx()))
                drawPath(winRight, cyan.copy(alpha = 0.28f), style = Stroke(1.5.dp.toPx()))

                // Overhead concentric cyan emitter rings + downward beam cone
                val topC = Offset(size.width * 0.50f, size.height * 0.14f)
                drawOval(
                    Brush.radialGradient(listOf(cyan.copy(alpha = 0.28f), Color.Transparent), center = topC, radius = size.width * 0.45f),
                    topLeft = Offset(topC.x - size.width * 0.36f, topC.y - 34.dp.toPx()),
                    size = Size(size.width * 0.72f, 68.dp.toPx())
                )
                for (i in 1..3) {
                    val rx = size.width * (0.14f + i * 0.08f)
                    val ry = 10.dp.toPx() * i
                    drawOval(
                        ice.copy(alpha = 0.65f - i * 0.15f),
                        topLeft = Offset(topC.x - rx, topC.y - ry),
                        size = Size(rx * 2, ry * 2),
                        style = Stroke(1.6.dp.toPx())
                    )
                }

                // Glowing 3D cyan holographic pedestal at hero base
                val platC = Offset(size.width * 0.50f, size.height * 0.655f)
                val pw = size.width * 0.76f
                val ph = 80.dp.toPx()
                drawRect(
                    Brush.verticalGradient(listOf(Color.Transparent, cyan.copy(alpha = 0.15f), cyan.copy(alpha = 0.04f))),
                    topLeft = Offset(platC.x - pw * 0.46f, size.height * 0.18f),
                    size = Size(pw * 0.92f, platC.y - size.height * 0.16f)
                )
                drawRoundRect(
                    Brush.radialGradient(listOf(Color(0xFF67E8F9).copy(alpha = 0.40f), Color(0xFF0E7490).copy(alpha = 0.22f)), center = platC, radius = pw * 0.55f),
                    topLeft = Offset(platC.x - pw / 2f, platC.y - ph / 2f),
                    size = Size(pw, ph),
                    cornerRadius = CornerRadius(24.dp.toPx())
                )
                drawRoundRect(cyan.copy(alpha = 0.85f), topLeft = Offset(platC.x - pw / 2f, platC.y - ph / 2f), size = Size(pw, ph), cornerRadius = CornerRadius(24.dp.toPx()), style = Stroke(2.dp.toPx()))
                drawOval(ice.copy(alpha = 0.55f), topLeft = Offset(platC.x - pw * 0.34f, platC.y - ph * 0.30f), size = Size(pw * 0.68f, ph * 0.60f), style = Stroke(1.5.dp.toPx()))
            }
        }
    )
    // Orbital HUD projection ring around center hero
    Spacer(
        Modifier.fillMaxSize().graphicsLayer { alpha = pulse?.value ?: 0.85f }.drawWithCache {
            val cyan = Color(0xFF67E8F9)
            val cx = size.width * 0.50f
            val cy = size.height * 0.47f
            onDrawBehind {
                drawOval(cyan.copy(alpha = 0.42f), topLeft = Offset(cx - size.width * 0.40f, cy - 26.dp.toPx()), size = Size(size.width * 0.80f, 52.dp.toPx()), style = Stroke(1.4.dp.toPx()))
            }
        }
    )
}

@Composable
internal fun EmberBackdrop(fx: Boolean) {
    val t = if (fx) rememberInfiniteTransition(label = "hearth") else null
    val flicker = t?.animateFloat(0.78f, 1.0f, infiniteRepeatable(tween(420), RepeatMode.Reverse), label = "flk")
    Spacer(
        Modifier.fillMaxSize().drawWithCache {
            onDrawBehind {
                // Stone & oak cabin walls
                drawRect(Brush.verticalGradient(listOf(Color(0xFF150C08), Color(0xFF23130B), Color(0xFF120805))))
                // Warm timber beams framing wall
                drawRect(Color(0xFF2B180E), topLeft = Offset(0f, 0f), size = Size(size.width * 0.08f, size.height * 0.64f))
                drawRect(Color(0xFF2B180E), topLeft = Offset(size.width * 0.46f, 0f), size = Size(size.width * 0.05f, size.height * 0.62f))
                // Right-side cobblestone fireplace hearth
                val fpLeft = size.width * 0.62f
                val fpTop = size.height * 0.25f
                drawRect(Color(0xFF291D17), topLeft = Offset(fpLeft, 0f), size = Size(size.width - fpLeft, size.height * 0.65f))
                drawRoundRect(
                    Color(0xFF3A2215),
                    topLeft = Offset(fpLeft - 14.dp.toPx(), fpTop - 16.dp.toPx()),
                    size = Size(size.width - fpLeft + 24.dp.toPx(), 18.dp.toPx()),
                    cornerRadius = CornerRadius(4.dp.toPx())
                )
                drawRoundRect(
                    Color(0xFF0E0503),
                    topLeft = Offset(fpLeft + 10.dp.toPx(), fpTop + 8.dp.toPx()),
                    size = Size(size.width - fpLeft - 10.dp.toPx(), size.height * 0.24f),
                    cornerRadius = CornerRadius(14.dp.toPx())
                )
                // Oak floorboards + patterned woven rug beneath Purrsi
                drawRect(
                    Brush.verticalGradient(listOf(Color(0xFF24130B), Color(0xFF170B06))),
                    topLeft = Offset(0f, size.height * 0.57f),
                    size = Size(size.width, size.height * 0.43f)
                )
                val rugPath = Path().apply {
                    moveTo(size.width * 0.14f, size.height * 0.58f)
                    lineTo(size.width * 0.86f, size.height * 0.58f)
                    lineTo(size.width * 0.96f, size.height * 0.82f)
                    lineTo(size.width * 0.04f, size.height * 0.82f)
                    close()
                }
                drawPath(rugPath, Brush.verticalGradient(listOf(Color(0xFF6B2410), Color(0xFF8C3616), Color(0xFF4F1A0B))))
                drawPath(rugPath, Color(0xFFF59E0B).copy(alpha = 0.42f), style = Stroke(2.dp.toPx()))
                // Left wall iron lantern + floor lanterns glow
                listOf(
                    Offset(size.width * 0.26f, size.height * 0.21f),
                    Offset(size.width * 0.10f, size.height * 0.50f),
                    Offset(size.width * 0.88f, size.height * 0.72f)
                ).forEach { lp ->
                    drawCircle(
                        Brush.radialGradient(listOf(Color(0xFFFBBF24).copy(alpha = 0.45f), Color(0xFFF97316).copy(alpha = 0.14f), Color.Transparent), center = lp, radius = 48.dp.toPx()),
                        radius = 48.dp.toPx(),
                        center = lp
                    )
                    drawCircle(Color(0xFFFEF3C7), radius = 4.dp.toPx(), center = lp)
                }
            }
        }
    )
    // Flickering fireplace flame core + rising warm sparks
    Spacer(
        Modifier.fillMaxSize()
            .graphicsLayer { alpha = flicker?.value ?: 0.92f }
            .drawWithCache {
                val fireC = Offset(size.width * 0.86f, size.height * 0.44f)
                onDrawBehind {
                    drawCircle(
                        Brush.radialGradient(listOf(Color(0xFFFEF08A).copy(alpha = 0.65f), Color(0xFFF97316).copy(alpha = 0.35f), Color.Transparent), center = fireC, radius = size.width * 0.42f),
                        radius = size.width * 0.42f,
                        center = fireC
                    )
                }
            }
    )
    if (fx) {
        val sparks = remember { val r = Random(23); List(14) { Triple(0.30f + r.nextFloat() * 0.65f, 4600 + r.nextInt(3800), r.nextInt(4000)) } }
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val wPx = with(LocalDensity.current) { maxWidth.toPx() }
            val hPx = with(LocalDensity.current) { maxHeight.toPx() }
            sparks.forEachIndexed { i, (x0, dur, delayMs) ->
                val a = t?.animateFloat(0f, 1f, infiniteRepeatable(tween(dur, easing = LinearEasing), initialStartOffset = StartOffset(delayMs)), label = "es$i")
                Spacer(
                    Modifier.align(Alignment.TopStart).size(3.5.dp)
                        .graphicsLayer {
                            val p = a?.value ?: ((i * 0.14f) % 1f)
                            translationX = x0 * wPx + sin(p * 7f) * 14f * density
                            translationY = hPx * 0.78f - p * (hPx * 0.65f)
                            alpha = (1f - p) * 0.9f
                        }
                        .drawWithCache { onDrawBehind { drawCircle(Color(0xFFFDBA74), radius = size.minDimension / 2f) } }
                )
            }
        }
    }
}

@Composable
internal fun NothingBackdrop(fx: Boolean) {
    val t = if (fx) rememberInfiniteTransition(label = "nothingPulse") else null
    val wave = t?.animateFloat(0.45f, 0.95f, infiniteRepeatable(tween(2600), RepeatMode.Reverse), label = "nw")
    Spacer(
        Modifier.fillMaxSize().drawWithCache {
            val r = Random(101)
            val cols = 38
            val rows = 26
            val dotCols = List(cols * rows) { r.nextFloat() }
            onDrawBehind {
                drawRect(Color(0xFF040405))
                drawRect(
                    Brush.radialGradient(listOf(Color(0xFF1F2126).copy(alpha = 0.75f), Color.Transparent), center = Offset(size.width * 0.5f, size.height * 0.34f), radius = size.width * 0.65f)
                )
                // Studio curtain dot-matrix constellation
                val cw = size.width / cols
                val ch = (size.height * 0.54f) / rows
                for (row in 0 until rows) {
                    for (col in 0 until cols) {
                        val v = dotCols[row * cols + col]
                        val distCenter = kotlin.math.abs(col / cols.toFloat() - 0.5f) * 2f
                        if (v > (0.58f - distCenter * 0.22f)) {
                            val a = ((v - 0.35f) * (0.35f + distCenter * 0.55f)).coerceIn(0.08f, 0.75f)
                            drawCircle(Color(0xFFE5E7EB).copy(alpha = a), radius = 1.6.dp.toPx(), center = Offset((col + 0.5f) * cw, size.height * 0.10f + (row + 0.5f) * ch))
                        }
                    }
                }
                // Perspective dotted studio floor
                val floorTop = size.height * 0.58f
                val floorH = size.height * 0.28f
                drawRect(Brush.verticalGradient(listOf(Color(0xFF141518), Color(0xFF050506))), topLeft = Offset(0f, floorTop), size = Size(size.width, floorH))
                for (i in 0..8) {
                    val y = floorTop + (i / 8f) * floorH
                    drawLine(Color.White.copy(alpha = 0.14f), Offset(0f, y), Offset(size.width, y), 1f)
                }
                for (i in -4..4) {
                    val topX = size.width * 0.5f + i * (size.width * 0.12f)
                    val botX = size.width * 0.5f + i * (size.width * 0.24f)
                    drawLine(Color.White.copy(alpha = 0.16f), Offset(topX, floorTop), Offset(botX, floorTop + floorH), 1f)
                }
            }
        }
    )
    Spacer(
        Modifier.fillMaxSize()
            .graphicsLayer { alpha = wave?.value ?: 0.75f }
            .drawWithCache {
                onDrawBehind {
                    drawCircle(Color(0xFFEF4444), radius = 3.dp.toPx(), center = Offset(size.width * 0.14f, size.height * 0.12f))
                    drawCircle(Color(0xFFEF4444), radius = 2.5.dp.toPx(), center = Offset(size.width * 0.86f, size.height * 0.12f))
                }
            }
    )
}

@Composable
internal fun BrutalBackdrop() {
    Spacer(
        Modifier.fillMaxSize().drawWithCache {
            val ink = Color(0xFF111111)
            val yellow = Color(0xFFFACC15)
            val red = Color(0xFFDC4832)
            val blue = Color(0xFF2563EB)
            val sky = Color(0xFF81B9ED)
            val st = Stroke(width = 2.4.dp.toPx())
            onDrawBehind {
                // Bright sky-blue wall top + concrete studio floor
                drawRect(Brush.verticalGradient(listOf(sky, Color(0xFFB5D6F6), Color(0xFFF6E7CC))))
                drawRect(
                    Brush.verticalGradient(listOf(Color(0xFFE7D8C3), Color(0xFFCBBBA4))),
                    topLeft = Offset(0f, size.height * 0.62f),
                    size = Size(size.width, size.height * 0.38f)
                )
                // Pop-art rayed sun framing upper stage below header
                val sunC = Offset(size.width * 0.50f, size.height * 0.165f)
                val sunR = size.width * 0.095f
                for (i in 0 until 12) {
                    val ang = (i * 30f) * PI.toFloat() / 180f
                    val p0 = Offset(sunC.x + cos(ang) * (sunR + 4.dp.toPx()), sunC.y + sin(ang) * (sunR + 4.dp.toPx()))
                    val p1 = Offset(sunC.x + cos(ang) * (sunR + 15.dp.toPx()), sunC.y + sin(ang) * (sunR + 15.dp.toPx()))
                    drawLine(ink, p0, p1, 4.5.dp.toPx(), StrokeCap.Butt)
                    drawLine(yellow, p0, p1, 2.2.dp.toPx(), StrokeCap.Butt)
                }
                drawCircle(yellow, sunR, sunC)
                drawCircle(ink, sunR, sunC, style = st)

                // Architectural 3D geometric monoliths flanking center stage
                fun block(left: Float, top: Float, w: Float, h: Float, col: Color) {
                    drawRect(col, Offset(left, top), Size(w, h))
                    drawRect(ink, Offset(left, top), Size(w, h), style = st)
                }
                block(-4f, size.height * 0.14f, size.width * 0.14f, size.height * 0.50f, yellow)
                block(size.width * 0.16f, size.height * 0.22f, size.width * 0.16f, size.height * 0.40f, red)
                block(size.width * 0.64f, size.height * 0.20f, size.width * 0.16f, size.height * 0.44f, red)
                block(size.width * 0.80f, size.height * 0.14f, size.width * 0.22f, size.height * 0.52f, yellow)
                block(-4f, size.height * 0.58f, size.width * 0.26f, size.height * 0.14f, red)

                // Iconic cobalt spheres on the right
                val sp1 = Offset(size.width * 0.88f, size.height * 0.36f)
                drawCircle(blue, 24.dp.toPx(), sp1)
                drawCircle(ink, 24.dp.toPx(), sp1, style = st)
                val sp2 = Offset(size.width * 0.92f, size.height * 0.58f)
                drawCircle(blue, 30.dp.toPx(), sp2)
                drawCircle(ink, 30.dp.toPx(), sp2, style = st)
            }
        }
    )
}

@Composable
internal fun GoldBackdrop(fx: Boolean) {
    Spacer(
        Modifier.fillMaxSize().drawWithCache {
            val gold = Color(0xFFD4AF37)
            val champ = Color(0xFFF3E2B3)
            onDrawBehind {
                // Dark gilded dome overhead transitioning into neoclassical marble arches
                drawRect(Brush.verticalGradient(listOf(Color(0xFF1A1205), Color(0xFF3E2D12), Color(0xFF9C7E44), Color(0xFFDEC896))))
                val archW = size.width * 0.72f
                val archL = (size.width - archW) / 2f
                for (i in 0..2) {
                    val pad = i * 18.dp.toPx()
                    val t = size.height * 0.15f + pad * 0.7f
                    drawRoundRect(gold.copy(alpha = 0.65f - i * 0.15f), topLeft = Offset(archL + pad, t), size = Size(archW - pad * 2, size.height * 0.45f), cornerRadius = CornerRadius(archW / 2f), style = Stroke(2.dp.toPx()))
                }
                // Illuminated cream sanctuary center
                drawCircle(Brush.radialGradient(listOf(champ.copy(alpha = 0.52f), gold.copy(alpha = 0.14f), Color.Transparent), center = Offset(size.width * 0.5f, size.height * 0.36f), radius = size.width * 0.52f), radius = size.width * 0.52f, center = Offset(size.width * 0.5f, size.height * 0.36f))
                // Marble floor + dark bottom vignette behind/below tufted ivory cushion
                drawRect(Brush.verticalGradient(listOf(Color(0xFFCBB17D), Color(0xFF3D2E14), Color(0xFF130E05))), topLeft = Offset(0f, size.height * 0.60f), size = Size(size.width, size.height * 0.40f))
                drawRect(Brush.verticalGradient(listOf(Color.Transparent, Color(0xFF120C04).copy(alpha = 0.88f))), topLeft = Offset(0f, size.height * 0.71f), size = Size(size.width, size.height * 0.29f))
                // Royal tufted ivory cushion pedestal positioned directly under Purrsi's paws
                val cushW = size.width * 0.76f
                val cushH = 66.dp.toPx()
                val cushTop = size.height * 0.64f
                val cushLeft = (size.width - cushW) / 2f
                drawOval(Brush.radialGradient(listOf(Color(0xFFFFF8E7), Color(0xFFE7D09B), Color(0xFFB38F46)), center = Offset(size.width * 0.5f, cushTop + cushH * 0.4f), radius = cushW * 0.55f), topLeft = Offset(cushLeft, cushTop), size = Size(cushW, cushH))
                drawOval(gold, topLeft = Offset(cushLeft, cushTop), size = Size(cushW, cushH), style = Stroke(2.dp.toPx()))
            }
        }
    )
    if (fx) {
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val wPx = with(LocalDensity.current) { maxWidth.toPx() }
            val t = rememberInfiniteTransition(label = "goldSheen")
            val x = t.animateFloat(-0.4f, 1.2f, infiniteRepeatable(tween(9500, easing = LinearEasing)), label = "sx")
            Spacer(
                Modifier.fillMaxHeight().width(130.dp)
                    .graphicsLayer { translationX = x.value * wPx; rotationZ = 18f }
                    .drawWithCache {
                        val b = Brush.horizontalGradient(listOf(Color.Transparent, Color(0xFFFDE68A).copy(alpha = 0.08f), Color.Transparent))
                        onDrawBehind { drawRect(b) }
                    }
            )
        }
    }
}

@Composable
internal fun MatrixBackdrop(fx: Boolean) {
    Spacer(
        Modifier.fillMaxSize().drawWithCache {
            val neon = Color(0xFF22C55E)
            onDrawBehind {
                drawRect(Brush.verticalGradient(listOf(Color(0xFF010803), Color(0xFF021608), Color(0xFF010803))))
                // Perspective cyber server corridor + emerald wet floor grid
                val floorY = size.height * 0.56f
                drawRect(Brush.verticalGradient(listOf(Color(0xFF03230E), Color(0xFF010703))), topLeft = Offset(0f, floorY), size = Size(size.width, size.height - floorY))
                for (i in 0..8) {
                    val y = floorY + (i / 8f) * (size.height * 0.34f)
                    drawLine(neon.copy(alpha = 0.24f), Offset(0f, y), Offset(size.width, y), 1.2f)
                }
                for (i in -5..5) {
                    val topX = size.width * 0.5f + i * (size.width * 0.08f)
                    val botX = size.width * 0.5f + i * (size.width * 0.24f)
                    drawLine(neon.copy(alpha = 0.26f), Offset(topX, floorY), Offset(botX, size.height * 0.90f), 1.2f)
                }
                drawCircle(
                    Brush.radialGradient(listOf(neon.copy(alpha = 0.22f), Color.Transparent), center = Offset(size.width * 0.5f, floorY), radius = size.width * 0.65f),
                    radius = size.width * 0.65f,
                    center = Offset(size.width * 0.5f, floorY)
                )
            }
        }
    )
    val cols = 12
    val seeds = remember { val r = Random(42); List(cols) { Triple(r.nextFloat(), 4200 + r.nextInt(5200), r.nextInt(3000)) } }
    val t = if (fx) rememberInfiniteTransition(label = "rain") else null
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val hPx = with(LocalDensity.current) { maxHeight.toPx() }
        val colW = maxWidth / cols
        seeds.forEachIndexed { i, (seed, dur, delayMs) ->
            val anim = t?.animateFloat(-0.6f, 1.05f, infiniteRepeatable(tween(dur, easing = LinearEasing), initialStartOffset = StartOffset(delayMs)), label = "col$i")
            Spacer(
                Modifier.offset(x = colW * i).width(colW).height(maxHeight * 0.55f)
                    .graphicsLayer { translationY = (anim?.value ?: seed) * hPx; alpha = 0.52f + seed * 0.35f }
                    .drawWithCache {
                        val r = Random(i * 31 + 7)
                        val glyphH = 16.dp.toPx()
                        val n = (size.height / glyphH).toInt().coerceAtLeast(1)
                        val chars = List(n) { MatrixRainGlyphs[r.nextInt(MatrixRainGlyphs.length)].toString() }
                        val paint = android.graphics.Paint().apply {
                            isAntiAlias = true
                            textSize = 13.dp.toPx()
                            typeface = android.graphics.Typeface.MONOSPACE
                            textAlign = android.graphics.Paint.Align.CENTER
                        }
                        onDrawBehind {
                            drawIntoCanvas { c ->
                                chars.forEachIndexed { k, ch ->
                                    val head = k == n - 1
                                    val alpha = ((k + 1f) / n)
                                    paint.color = (if (head) Color(0xFFD1FAE5) else Color(0xFF22C55E)).copy(alpha = alpha).toArgb()
                                    c.nativeCanvas.drawText(ch, size.width / 2, (k + 1) * glyphH, paint)
                                }
                            }
                        }
                    }
            )
        }
    }
}

@Composable
internal fun NoirBackdrop(fx: Boolean, liveState: LiveState, focusActive: Boolean) {
    val p = DexSkin.NOIR.palette
    val glowTarget = when {
        liveState == LiveState.ERROR -> Color(0xFF8E2F2F).copy(alpha = 0.24f)
        liveState == LiveState.LISTENING -> Color(0xFF2F6E52).copy(alpha = 0.22f)
        liveState == LiveState.SPEAKING -> p.primaryBright.copy(alpha = 0.24f)
        focusActive -> p.primaryGlow.copy(alpha = 0.20f)
        else -> p.primary.copy(alpha = 0.14f)
    }
    val glow by animateColorAsState(glowTarget, tween(900), label = "noirGlow")
    Spacer(
        Modifier.fillMaxSize().drawWithCache {
            val gilt = Color(0xFFC9A154)
            onDrawBehind {
                drawRect(Brush.verticalGradient(listOf(Color(0xFF0A090B), Color(0xFF121014), Color(0xFF070709))))
                // Gilded study wall moldings left & right
                val framePad = 14.dp.toPx()
                drawRect(
                    gilt.copy(alpha = 0.22f),
                    topLeft = Offset(framePad, size.height * 0.12f),
                    size = Size(size.width * 0.22f, size.height * 0.44f),
                    style = Stroke(1.3.dp.toPx())
                )
                drawRect(
                    gilt.copy(alpha = 0.22f),
                    topLeft = Offset(size.width * 0.78f - framePad, size.height * 0.12f),
                    size = Size(size.width * 0.22f, size.height * 0.44f),
                    style = Stroke(1.3.dp.toPx())
                )
                // Warm brass study lamp glow on left + vintage rangefinder camera accent on right
                val lampPos = Offset(size.width * 0.14f, size.height * 0.44f)
                drawCircle(
                    Brush.radialGradient(listOf(Color(0xFFFDE68A).copy(alpha = 0.34f), gilt.copy(alpha = 0.12f), Color.Transparent), center = lampPos, radius = 90.dp.toPx()),
                    radius = 90.dp.toPx(),
                    center = lampPos
                )
                drawRect(Color(0xFF1A1614), topLeft = Offset(size.width * 0.76f, size.height * 0.50f), size = Size(size.width * 0.14f, 18.dp.toPx()))
                drawCircle(gilt.copy(alpha = 0.65f), radius = 6.dp.toPx(), center = Offset(size.width * 0.83f, size.height * 0.53f), style = Stroke(1.5.dp.toPx()))
                // Noir veined dark marble desk surface
                drawRect(
                    Brush.verticalGradient(listOf(Color(0xFF171412), Color(0xFF0A0908))),
                    topLeft = Offset(0f, size.height * 0.57f),
                    size = Size(size.width, size.height * 0.43f)
                )
                drawLine(gilt.copy(alpha = 0.38f), Offset(0f, size.height * 0.57f), Offset(size.width, size.height * 0.57f), 1.5.dp.toPx())
                val halo = Offset(size.width * 0.5f, size.height * 0.36f)
                drawCircle(Brush.radialGradient(listOf(glow, Color.Transparent), center = halo, radius = size.width * 0.78f), radius = size.width * 0.78f, center = halo)
            }
        }
    )
    if (fx) com.purrsi.ui.DexStarfieldLayer(accent = DexSkin.NOIR.palette.primaryGlow.copy(alpha = 0.25f))
}
