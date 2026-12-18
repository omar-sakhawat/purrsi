package com.purrsi.ui

import android.graphics.Canvas as AndroidCanvas
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Photorealistic Persian Cat Reaction FX & Purr Chest Ripples.
 */
internal object PurrsiRealisticFx {

    fun drawFloatingHearts(canvas: AndroidCanvas, w: Float, h: Float, phase: Float, fillPaint: android.graphics.Paint, path: android.graphics.Path) {
        val alpha = ((1f - phase) * 245f).toInt().coerceIn(0, 255)
        fillPaint.color = (alpha shl 24) or 0xF472B6
        for (i in 0 until 3) {
            val offset = (phase + i * 0.22f).coerceIn(0f, 1f)
            val hx = w * (0.34f + i * 0.16f) + sin(offset * 7f + i) * w * 0.04f
            val hy = h * (0.28f - offset * 0.22f)
            drawHeartShape(canvas, hx, hy, w * (0.032f + (i % 2) * 0.01f), fillPaint, path)
        }
    }

    fun drawGroomSparkles(canvas: AndroidCanvas, w: Float, h: Float, phase: Float, fillPaint: android.graphics.Paint, path: android.graphics.Path) {
        val alpha = ((1f - phase) * 240f).toInt().coerceIn(0, 255)
        fillPaint.color = (alpha shl 24) or 0xE9D5FF
        for (i in 0 until 4) {
            val sx = w * (0.26f + i * 0.16f)
            val sy = h * (0.24f + (i % 2) * 0.18f - phase * 0.12f)
            drawFourPointSpark(canvas, sx, sy, w * 0.032f * (1f - phase * 0.3f), fillPaint, path)
        }
    }

    fun drawFeedTreats(canvas: AndroidCanvas, w: Float, h: Float, phase: Float, fillPaint: android.graphics.Paint) {
        val alpha = ((1f - phase) * 240f).toInt().coerceIn(0, 255)
        fillPaint.color = (alpha shl 24) or 0xFBBF24
        for (i in 0 until 4) {
            val px = w * (0.36f + i * 0.09f)
            val py = h * (0.34f - phase * 0.14f + (i % 2) * 0.04f)
            canvas.drawCircle(px, py, w * 0.016f, fillPaint)
        }
    }

    fun drawJoyStars(canvas: AndroidCanvas, w: Float, h: Float, phase: Float, fillPaint: android.graphics.Paint, path: android.graphics.Path) {
        val alpha = ((1f - phase * 0.8f) * 245f).toInt().coerceIn(0, 255)
        fillPaint.color = (alpha shl 24) or 0xFDE047
        for (i in 0 until 4) {
            val a = i * (PI.toFloat() / 2f) + phase * 3.1f
            val r = w * (0.22f + phase * 0.14f)
            drawFourPointSpark(canvas, w * 0.50f + cos(a) * r, h * 0.24f + sin(a) * r * 0.55f, w * 0.036f, fillPaint, path)
        }
    }

    fun drawSleepZzz(canvas: AndroidCanvas, w: Float, h: Float, uptimeMs: Long, strokePaint: android.graphics.Paint, path: android.graphics.Path) {
        val p = ((uptimeMs % 2400L) / 2400f)
        strokePaint.strokeWidth = (w * 0.014f).coerceAtLeast(1.8f)
        for (i in 0 until 2) {
            val t = (p + i * 0.45f) % 1f
            val alpha = (sin(t * PI) * 235).toInt().coerceIn(0, 235)
            strokePaint.color = (alpha shl 24) or 0xBAE6FD
            val zx = w * (0.64f + t * 0.12f)
            val zy = h * (0.22f - t * 0.16f)
            val zs = w * (0.042f + i * 0.012f)
            path.reset()
            path.moveTo(zx - zs * 0.5f, zy - zs * 0.5f)
            path.lineTo(zx + zs * 0.5f, zy - zs * 0.5f)
            path.lineTo(zx - zs * 0.5f, zy + zs * 0.5f)
            path.lineTo(zx + zs * 0.5f, zy + zs * 0.5f)
            canvas.drawPath(path, strokePaint)
        }
    }

    fun drawPurrRipples(canvas: AndroidCanvas, cx: Float, cy: Float, maxR: Float, uptimeMs: Long, strokePaint: android.graphics.Paint) {
        val p = ((uptimeMs % 1200L) / 1200f)
        for (i in 0..1) {
            val t = (p + i * 0.5f) % 1f
            val alpha = ((1f - t) * 180f).toInt().coerceIn(0, 180)
            strokePaint.color = (alpha shl 24) or 0xF472B6
            strokePaint.strokeWidth = 2.2f
            canvas.drawCircle(cx, cy, maxR * t, strokePaint)
        }
    }

    private fun drawHeartShape(canvas: AndroidCanvas, cx: Float, cy: Float, r: Float, paint: android.graphics.Paint, path: android.graphics.Path) {
        path.reset()
        path.moveTo(cx, cy + r * 0.85f)
        path.cubicTo(cx - r * 1.15f, cy + r * 0.15f, cx - r * 0.95f, cy - r * 0.75f, cx, cy - r * 0.25f)
        path.cubicTo(cx + r * 0.95f, cy - r * 0.75f, cx + r * 1.15f, cy + r * 0.15f, cx, cy + r * 0.85f)
        path.close()
        canvas.drawPath(path, paint)
    }

    private fun drawFourPointSpark(canvas: AndroidCanvas, cx: Float, cy: Float, r: Float, paint: android.graphics.Paint, path: android.graphics.Path) {
        path.reset()
        path.moveTo(cx, cy - r)
        path.lineTo(cx + r * 0.26f, cy - r * 0.26f)
        path.lineTo(cx + r, cy)
        path.lineTo(cx + r * 0.26f, cy + r * 0.26f)
        path.lineTo(cx, cy + r)
        path.lineTo(cx - r * 0.26f, cy + r * 0.26f)
        path.lineTo(cx - r, cy)
        path.lineTo(cx - r * 0.26f, cy - r * 0.26f)
        path.close()
        canvas.drawPath(path, paint)
    }
}
