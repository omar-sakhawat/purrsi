package com.purrsi.ui.skin

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp

@Composable
internal fun DexIconHome(size: Dp, tint: Color) {
    Canvas(Modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val roof = Path().apply {
            moveTo(w * 0.5f, h * 0.14f)
            lineTo(w * 0.14f, h * 0.48f)
            lineTo(w * 0.24f, h * 0.48f)
            lineTo(w * 0.24f, h * 0.86f)
            lineTo(w * 0.44f, h * 0.86f)
            lineTo(w * 0.44f, h * 0.62f)
            lineTo(w * 0.56f, h * 0.62f)
            lineTo(w * 0.56f, h * 0.86f)
            lineTo(w * 0.76f, h * 0.86f)
            lineTo(w * 0.76f, h * 0.48f)
            lineTo(w * 0.86f, h * 0.48f)
            close()
        }
        drawPath(roof, tint)
    }
}

@Composable
internal fun DexIconBag(size: Dp, tint: Color) {
    Canvas(Modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val st = Stroke(width = w * 0.11f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        drawRoundRect(
            tint,
            topLeft = Offset(w * 0.20f, h * 0.36f),
            size = Size(w * 0.60f, h * 0.50f),
            cornerRadius = CornerRadius(w * 0.10f),
            style = st
        )
        drawArc(
            tint,
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(w * 0.33f, h * 0.14f),
            size = Size(w * 0.34f, h * 0.36f),
            style = st
        )
    }
}

@Composable
internal fun DexIconOutfit(size: Dp, tint: Color) {
    Canvas(Modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val p = Path().apply {
            moveTo(w * 0.34f, h * 0.18f)
            lineTo(w * 0.14f, h * 0.32f)
            lineTo(w * 0.24f, h * 0.52f)
            lineTo(w * 0.32f, h * 0.46f)
            lineTo(w * 0.32f, h * 0.84f)
            lineTo(w * 0.68f, h * 0.84f)
            lineTo(w * 0.68f, h * 0.46f)
            lineTo(w * 0.76f, h * 0.52f)
            lineTo(w * 0.86f, h * 0.32f)
            lineTo(w * 0.66f, h * 0.18f)
            quadraticTo(w * 0.50f, h * 0.30f, w * 0.34f, h * 0.18f)
            close()
        }
        drawPath(p, tint, style = Stroke(w * 0.10f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
internal fun DexIconCatFace(size: Dp, tint: Color) {
    Canvas(Modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val st = Stroke(w * 0.10f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        val p = Path().apply {
            moveTo(w * 0.22f, h * 0.42f)
            lineTo(w * 0.22f, h * 0.18f)
            lineTo(w * 0.40f, h * 0.32f)
            lineTo(w * 0.60f, h * 0.32f)
            lineTo(w * 0.78f, h * 0.18f)
            lineTo(w * 0.78f, h * 0.42f)
            cubicTo(w * 0.88f, h * 0.64f, w * 0.74f, h * 0.86f, w * 0.50f, h * 0.86f)
            cubicTo(w * 0.26f, h * 0.86f, w * 0.12f, h * 0.64f, w * 0.22f, h * 0.42f)
            close()
        }
        drawPath(p, tint, style = st)
        drawCircle(tint, radius = w * 0.055f, center = Offset(w * 0.38f, h * 0.56f))
        drawCircle(tint, radius = w * 0.055f, center = Offset(w * 0.62f, h * 0.56f))
    }
}

@Composable
internal fun DexIconGamepad(size: Dp, tint: Color) {
    Canvas(Modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        drawRoundRect(
            tint,
            topLeft = Offset(w * 0.12f, h * 0.30f),
            size = Size(w * 0.76f, h * 0.44f),
            cornerRadius = CornerRadius(w * 0.20f),
            style = Stroke(w * 0.10f)
        )
        drawLine(tint, Offset(w * 0.28f, h * 0.52f), Offset(w * 0.42f, h * 0.52f), w * 0.09f, StrokeCap.Round)
        drawLine(tint, Offset(w * 0.35f, h * 0.45f), Offset(w * 0.35f, h * 0.59f), w * 0.09f, StrokeCap.Round)
        drawCircle(tint, w * 0.055f, Offset(w * 0.64f, h * 0.47f))
        drawCircle(tint, w * 0.055f, Offset(w * 0.72f, h * 0.57f))
    }
}

@Composable
internal fun DexIconTree(size: Dp, tint: Color) {
    Canvas(Modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        drawCircle(tint, radius = w * 0.25f, center = Offset(w * 0.50f, h * 0.36f))
        drawCircle(tint.copy(alpha = 0.85f), radius = w * 0.18f, center = Offset(w * 0.34f, h * 0.48f))
        drawCircle(tint.copy(alpha = 0.85f), radius = w * 0.18f, center = Offset(w * 0.66f, h * 0.48f))
        drawLine(tint, Offset(w * 0.50f, h * 0.52f), Offset(w * 0.50f, h * 0.86f), w * 0.11f, StrokeCap.Round)
    }
}

@Composable
internal fun DexIconShell(size: Dp, tint: Color) {
    Canvas(Modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        drawArc(
            tint,
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = true,
            topLeft = Offset(w * 0.12f, h * 0.22f),
            size = Size(w * 0.76f, h * 0.86f)
        )
        drawRoundRect(tint.copy(alpha = 0.75f), Offset(w * 0.30f, h * 0.70f), Size(w * 0.40f, h * 0.12f), CornerRadius(w * 0.06f))
    }
}

@Composable
internal fun DexIconCoin(size: Dp) {
    Canvas(Modifier.size(size)) {
        val r = this.size.minDimension / 2f
        drawCircle(Brush.radialGradient(listOf(Color(0xFFFEF08A), Color(0xFFF59E0B))), r)
        drawCircle(Color(0xFFB45309), r * 0.92f, style = Stroke(r * 0.16f))
        drawCircle(Color(0xFFB45309).copy(alpha = 0.65f), r * 0.22f, center = Offset(r, r * 1.1f))
        drawCircle(Color(0xFFB45309).copy(alpha = 0.65f), r * 0.10f, center = Offset(r * 0.72f, r * 0.74f))
        drawCircle(Color(0xFFB45309).copy(alpha = 0.65f), r * 0.10f, center = Offset(r * 1.28f, r * 0.74f))
    }
}

@Composable
internal fun DexIconBowl(size: Dp, tint: Color) {
    Canvas(Modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val p = Path().apply {
            moveTo(w * 0.16f, h * 0.48f)
            lineTo(w * 0.84f, h * 0.48f)
            lineTo(w * 0.76f, h * 0.82f)
            lineTo(w * 0.24f, h * 0.82f)
            close()
        }
        drawPath(p, tint)
        drawOval(tint.copy(alpha = 0.65f), Offset(w * 0.24f, h * 0.30f), Size(w * 0.52f, h * 0.22f))
    }
}

@Composable
internal fun DexIconBrush(size: Dp, tint: Color) {
    Canvas(Modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        drawLine(tint, Offset(w * 0.20f, h * 0.82f), Offset(w * 0.55f, h * 0.47f), w * 0.12f, StrokeCap.Round)
        drawRoundRect(
            tint,
            topLeft = Offset(w * 0.44f, h * 0.18f),
            size = Size(w * 0.38f, h * 0.32f),
            cornerRadius = CornerRadius(w * 0.12f)
        )
    }
}

@Composable
internal fun DexIconMoon(size: Dp, tint: Color) {
    Canvas(Modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val p = Path().apply {
            moveTo(w * 0.58f, h * 0.16f)
            cubicTo(w * 0.32f, h * 0.24f, w * 0.28f, h * 0.76f, w * 0.68f, h * 0.80f)
            cubicTo(w * 0.40f, h * 0.90f, w * 0.14f, h * 0.66f, w * 0.22f, h * 0.36f)
            cubicTo(w * 0.28f, h * 0.20f, w * 0.42f, h * 0.14f, w * 0.58f, h * 0.16f)
            close()
        }
        drawPath(p, tint)
    }
}

@Composable
internal fun DexIconGift(size: Dp, tint: Color) {
    Canvas(Modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        drawRoundRect(tint, Offset(w * 0.18f, h * 0.38f), Size(w * 0.64f, h * 0.46f), CornerRadius(w * 0.08f))
        drawRoundRect(tint.copy(alpha = 0.85f), Offset(w * 0.14f, h * 0.28f), Size(w * 0.72f, h * 0.14f), CornerRadius(w * 0.06f))
        drawLine(Color.White.copy(alpha = 0.85f), Offset(w * 0.50f, h * 0.28f), Offset(w * 0.50f, h * 0.84f), w * 0.10f)
        drawCircle(tint, w * 0.09f, Offset(w * 0.38f, h * 0.20f))
        drawCircle(tint, w * 0.09f, Offset(w * 0.62f, h * 0.20f))
    }
}

@Composable
internal fun DexIconFlame(size: Dp, tint: Color) {
    Canvas(Modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val p = Path().apply {
            moveTo(w * 0.52f, h * 0.14f)
            cubicTo(w * 0.78f, h * 0.38f, w * 0.82f, h * 0.78f, w * 0.50f, h * 0.86f)
            cubicTo(w * 0.18f, h * 0.78f, w * 0.22f, h * 0.44f, w * 0.42f, h * 0.30f)
            cubicTo(w * 0.40f, h * 0.44f, w * 0.54f, h * 0.42f, w * 0.52f, h * 0.14f)
            close()
        }
        drawPath(p, tint)
    }
}

@Composable
internal fun DexIconDiamond(size: Dp, tint: Color) {
    Canvas(Modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val p = Path().apply {
            moveTo(w * 0.28f, h * 0.22f)
            lineTo(w * 0.72f, h * 0.22f)
            lineTo(w * 0.88f, h * 0.44f)
            lineTo(w * 0.50f, h * 0.84f)
            lineTo(w * 0.12f, h * 0.44f)
            close()
        }
        drawPath(p, tint)
    }
}

@Composable
internal fun DexIconHamburger(size: Dp, tint: Color) {
    Canvas(Modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val barH = (h * 0.11f).coerceAtLeast(2.4f)
        val barR = CornerRadius(barH / 2f)
        drawRoundRect(tint, topLeft = Offset(w * 0.16f, h * 0.24f), size = Size(w * 0.68f, barH), cornerRadius = barR)
        drawRoundRect(tint, topLeft = Offset(w * 0.16f, h * 0.48f), size = Size(w * 0.68f, barH), cornerRadius = barR)
        drawRoundRect(tint, topLeft = Offset(w * 0.16f, h * 0.72f), size = Size(w * 0.68f, barH), cornerRadius = barR)
    }
}

@Composable
internal fun DexIconCamera(size: Dp, tint: Color) {
    Canvas(Modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val st = Stroke(w * 0.09f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        drawRoundRect(tint, topLeft = Offset(w * 0.14f, h * 0.32f), size = Size(w * 0.72f, h * 0.52f), cornerRadius = CornerRadius(w * 0.10f), style = st)
        drawCircle(tint, radius = w * 0.15f, center = Offset(w * 0.50f, h * 0.58f), style = st)
        drawRoundRect(tint, topLeft = Offset(w * 0.34f, h * 0.20f), size = Size(w * 0.32f, h * 0.14f), cornerRadius = CornerRadius(w * 0.05f))
    }
}

@Composable
internal fun DexIconUser(size: Dp, tint: Color) {
    Canvas(Modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        drawCircle(tint, radius = w * 0.21f, center = Offset(w * 0.50f, h * 0.33f))
        val p = Path().apply {
            moveTo(w * 0.20f, h * 0.84f)
            cubicTo(w * 0.20f, h * 0.60f, w * 0.80f, h * 0.60f, w * 0.80f, h * 0.84f)
            close()
        }
        drawPath(p, tint)
    }
}

