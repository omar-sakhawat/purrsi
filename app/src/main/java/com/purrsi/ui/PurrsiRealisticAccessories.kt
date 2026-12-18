package com.purrsi.ui

import android.graphics.Canvas as AndroidCanvas
import com.purrsi.data.PurrsiAccessory
import com.purrsi.ui.skin.DexSkin
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Photorealistic Persian Cat Accessories & Collar Ornaments.
 */
internal object PurrsiRealisticAccessories {

    fun drawThemeFurRim(canvas: AndroidCanvas, cx: Float, cy: Float, drawW: Float, skin: DexSkin, fillPaint: android.graphics.Paint) {
        val rimColor = when (skin) {
            DexSkin.CYBER -> 0x33D946EF.toInt()
            DexSkin.HOLO -> 0x3322D3EE.toInt()
            DexSkin.EMBER -> 0x38FB923C.toInt()
            DexSkin.SAKURA -> 0x2DF9A8D4.toInt()
            DexSkin.OCEAN -> 0x2D38BDF8.toInt()
            DexSkin.GOLD -> 0x2DFDE047.toInt()
            DexSkin.MATRIX -> 0x2B22C55E.toInt()
            DexSkin.SYNTHWAVE -> 0x2DF472B6.toInt()
            else -> return
        }
        fillPaint.shader = android.graphics.RadialGradient(
            cx, cy, drawW * 0.42f,
            intArrayOf(0x00000000, rimColor, 0x00000000),
            floatArrayOf(0.55f, 0.85f, 1f),
            android.graphics.Shader.TileMode.CLAMP
        )
        canvas.drawCircle(cx, cy, drawW * 0.42f, fillPaint)
        fillPaint.shader = null
    }

    fun drawThemeCollarOrnament(
        canvas: AndroidCanvas,
        cx: Float,
        cy: Float,
        drawW: Float,
        skin: DexSkin,
        uptimeMs: Long,
        fillPaint: android.graphics.Paint,
        strokePaint: android.graphics.Paint,
        path: android.graphics.Path
    ) {
        val pulse = (sin(uptimeMs / 260.0).toFloat() + 1f) * 0.5f
        when (skin) {
            DexSkin.CYBER -> {
                val r = drawW * 0.038f
                // Metallic collar band
                strokePaint.color = 0xFF475569.toInt()
                strokePaint.strokeWidth = (drawW * 0.012f).coerceAtLeast(2.4f)
                canvas.drawArc(cx - drawW * 0.09f, cy - drawW * 0.035f, cx + drawW * 0.09f, cy + drawW * 0.01f, 15f, 150f, false, strokePaint)

                // Glowing Paw Medallion
                fillPaint.color = 0xFF0F172A.toInt()
                canvas.drawCircle(cx, cy, r, fillPaint)
                strokePaint.color = 0xFF22D3EE.toInt()
                strokePaint.strokeWidth = (drawW * 0.009f).coerceAtLeast(1.8f)
                canvas.drawCircle(cx, cy, r, strokePaint)

                // Glowing cyan paw
                val pawAlpha = (180 + (pulse * 75).toInt()).coerceIn(0, 255)
                fillPaint.color = (pawAlpha shl 24) or 0x67E8F9
                canvas.drawCircle(cx, cy + r * 0.12f, r * 0.32f, fillPaint)
                canvas.drawCircle(cx - r * 0.32f, cy - r * 0.20f, r * 0.14f, fillPaint)
                canvas.drawCircle(cx - r * 0.11f, cy - r * 0.38f, r * 0.14f, fillPaint)
                canvas.drawCircle(cx + r * 0.11f, cy - r * 0.38f, r * 0.14f, fillPaint)
                canvas.drawCircle(cx + r * 0.32f, cy - r * 0.20f, r * 0.14f, fillPaint)
            }
            DexSkin.SAKURA -> {
                val r = drawW * 0.034f
                // Pink collar band
                strokePaint.color = 0xFFF472B6.toInt()
                strokePaint.strokeWidth = (drawW * 0.010f).coerceAtLeast(2.0f)
                canvas.drawArc(cx - drawW * 0.09f, cy - drawW * 0.032f, cx + drawW * 0.09f, cy + drawW * 0.01f, 15f, 150f, false, strokePaint)

                // Cherry blossom charm
                fillPaint.color = 0xFFF9A8D4.toInt()
                for (k in 0 until 5) {
                    val a = (k * 72f) * PI.toFloat() / 180f
                    canvas.drawCircle(cx + cos(a) * r * 0.55f, cy + sin(a) * r * 0.55f, r * 0.45f, fillPaint)
                }
                fillPaint.color = 0xFFFDE047.toInt()
                canvas.drawCircle(cx, cy, r * 0.26f, fillPaint)

                // Small golden bell hanging beneath
                val bellY = cy + r * 0.95f
                fillPaint.color = 0xFFFBBF24.toInt()
                canvas.drawCircle(cx, bellY, r * 0.32f, fillPaint)
            }
            DexSkin.HOLO -> {
                // Futuristic cyber collar with glowing cyan light bar
                strokePaint.color = 0xFF38BDF8.toInt()
                strokePaint.strokeWidth = (drawW * 0.014f).coerceAtLeast(2.4f)
                canvas.drawArc(cx - drawW * 0.10f, cy - drawW * 0.040f, cx + drawW * 0.10f, cy + drawW * 0.012f, 15f, 150f, false, strokePaint)
                fillPaint.color = 0xFF0C1929.toInt()
                canvas.drawRoundRect(cx - drawW * 0.045f, cy - drawW * 0.018f, cx + drawW * 0.045f, cy + drawW * 0.018f, 4f, 4f, fillPaint)
                strokePaint.color = 0xFF00F0FF.toInt()
                strokePaint.strokeWidth = 1.6f
                canvas.drawRoundRect(cx - drawW * 0.045f, cy - drawW * 0.018f, cx + drawW * 0.045f, cy + drawW * 0.018f, 4f, 4f, strokePaint)
                fillPaint.color = 0xFF67E8F9.toInt()
                canvas.drawRoundRect(cx - drawW * 0.030f, cy - drawW * 0.007f, cx + drawW * 0.030f, cy + drawW * 0.007f, 2f, 2f, fillPaint)
            }
            DexSkin.NOIR -> {
                // Black velvet collar with antique golden skeleton key
                strokePaint.color = 0xFF17171C.toInt()
                strokePaint.strokeWidth = (drawW * 0.014f).coerceAtLeast(2.6f)
                canvas.drawArc(cx - drawW * 0.09f, cy - drawW * 0.035f, cx + drawW * 0.09f, cy + drawW * 0.01f, 15f, 150f, false, strokePaint)
                val keyTop = cy + drawW * 0.008f
                val keyR = drawW * 0.016f
                val keyL = drawW * 0.070f
                strokePaint.color = 0xFFD4AF37.toInt()
                strokePaint.strokeWidth = 1.5f
                canvas.drawCircle(cx, keyTop + keyR, keyR, strokePaint)
                canvas.drawLine(cx, keyTop + keyR * 2, cx, keyTop + keyL, strokePaint)
                canvas.drawLine(cx, keyTop + keyL - drawW * 0.012f, cx + drawW * 0.014f, keyTop + keyL - drawW * 0.012f, strokePaint)
                canvas.drawLine(cx, keyTop + keyL, cx + drawW * 0.012f, keyTop + keyL, strokePaint)
            }
            DexSkin.NOTHING -> {
                // Sleek charcoal collar with glowing ruby red gem
                strokePaint.color = 0xFF2A2A30.toInt()
                strokePaint.strokeWidth = (drawW * 0.012f).coerceAtLeast(2.2f)
                canvas.drawArc(cx - drawW * 0.09f, cy - drawW * 0.035f, cx + drawW * 0.09f, cy + drawW * 0.01f, 15f, 150f, false, strokePaint)
                val gemY = cy + drawW * 0.012f
                val gemR = drawW * 0.018f
                fillPaint.color = 0xFFDC2626.toInt()
                canvas.drawCircle(cx, gemY, gemR, fillPaint)
                strokePaint.color = 0xFF991B1B.toInt()
                strokePaint.strokeWidth = 1.2f
                canvas.drawCircle(cx, gemY, gemR, strokePaint)
                fillPaint.color = 0xFFFFFFFF.toInt()
                canvas.drawCircle(cx - gemR * 0.32f, gemY - gemR * 0.32f, gemR * 0.28f, fillPaint)
            }
            DexSkin.GOLD -> {
                // Delicate gold chain with hanging gold heart locket
                strokePaint.color = 0xFFEAB308.toInt()
                strokePaint.strokeWidth = (drawW * 0.009f).coerceAtLeast(1.8f)
                canvas.drawArc(cx - drawW * 0.095f, cy - drawW * 0.035f, cx + drawW * 0.095f, cy + drawW * 0.012f, 15f, 150f, false, strokePaint)
                val r = drawW * 0.034f
                fillPaint.color = 0xFFFBBF24.toInt()
                drawHeartShape(canvas, cx, cy + r * 0.20f, r * 1.15f, fillPaint, path)
                strokePaint.color = 0xFF92400E.toInt()
                strokePaint.strokeWidth = 1.4f
                drawHeartShape(canvas, cx, cy + r * 0.20f, r * 1.15f, strokePaint, path)
            }
            DexSkin.BRUTAL -> {
                // Cobalt blue bandana with golden crowns and paws
                val bw = drawW * 0.16f
                val bh = drawW * 0.14f
                path.reset()
                path.moveTo(cx - bw, cy - bh * 0.20f)
                path.lineTo(cx + bw, cy - bh * 0.20f)
                path.lineTo(cx, cy + bh)
                path.close()
                fillPaint.color = 0xFF2563EB.toInt()
                canvas.drawPath(path, fillPaint)
                strokePaint.color = 0xFF111111.toInt()
                strokePaint.strokeWidth = (drawW * 0.009f).coerceAtLeast(1.8f)
                canvas.drawPath(path, strokePaint)
                fillPaint.color = 0xFFFACC15.toInt()
                canvas.drawCircle(cx, cy + bh * 0.35f, drawW * 0.018f, fillPaint)
                canvas.drawCircle(cx - drawW * 0.045f, cy + bh * 0.18f, drawW * 0.012f, fillPaint)
                canvas.drawCircle(cx + drawW * 0.045f, cy + bh * 0.18f, drawW * 0.012f, fillPaint)
            }
            DexSkin.EMBER -> {
                val r = drawW * 0.034f
                strokePaint.color = 0xFFF472B6.toInt()
                strokePaint.strokeWidth = (drawW * 0.010f).coerceAtLeast(2.0f)
                canvas.drawArc(cx - drawW * 0.09f, cy - drawW * 0.032f, cx + drawW * 0.09f, cy + drawW * 0.01f, 15f, 150f, false, strokePaint)
                fillPaint.color = 0xFFF9A8D4.toInt()
                for (k in 0 until 5) {
                    val a = (k * 72f) * PI.toFloat() / 180f
                    canvas.drawCircle(cx + cos(a) * r * 0.55f, cy + sin(a) * r * 0.55f, r * 0.45f, fillPaint)
                }
                fillPaint.color = 0xFFFDE047.toInt()
                canvas.drawCircle(cx, cy, r * 0.26f, fillPaint)
                val bellY = cy + r * 0.95f
                fillPaint.color = 0xFFFBBF24.toInt()
                canvas.drawCircle(cx, bellY, r * 0.32f, fillPaint)
            }
            DexSkin.MATRIX -> {
                strokePaint.color = 0xFF14532D.toInt()
                strokePaint.strokeWidth = (drawW * 0.013f).coerceAtLeast(2.4f)
                canvas.drawArc(cx - drawW * 0.09f, cy - drawW * 0.035f, cx + drawW * 0.09f, cy + drawW * 0.01f, 15f, 150f, false, strokePaint)
                fillPaint.color = 0xFF22C55E.toInt()
                canvas.drawRoundRect(cx - drawW * 0.035f, cy - drawW * 0.014f, cx + drawW * 0.035f, cy + drawW * 0.014f, 3f, 3f, fillPaint)
            }
            else -> {}
        }
    }

    fun drawAlignedAccessory(
        canvas: AndroidCanvas,
        w: Float,
        h: Float,
        drawW: Float,
        drawH: Float,
        inset: Float,
        uptimeMs: Long,
        accessory: PurrsiAccessory,
        fillPaint: android.graphics.Paint,
        strokePaint: android.graphics.Paint,
        path: android.graphics.Path
    ) {
        val cx = inset + 0.50f * drawW
        val pulse = (sin(uptimeMs / 210.0).toFloat() + 1f) * 0.5f
        when (accessory) {
            PurrsiAccessory.CYBER_VISOR -> {
                val vy = inset + 0.218f * drawH
                val vw = drawW * 0.30f
                val vh = drawH * 0.080f
                path.reset()
                path.moveTo(cx - vw * 0.52f, vy - vh * 0.44f)
                path.lineTo(cx + vw * 0.52f, vy - vh * 0.44f)
                path.lineTo(cx + vw * 0.46f, vy + vh * 0.52f)
                path.lineTo(cx + vw * 0.08f, vy + vh * 0.26f)
                path.lineTo(cx - vw * 0.08f, vy + vh * 0.26f)
                path.lineTo(cx - vw * 0.46f, vy + vh * 0.52f)
                path.close()
                fillPaint.shader = android.graphics.LinearGradient(
                    cx - vw * 0.5f, vy, cx + vw * 0.5f, vy,
                    intArrayOf(0xB800F5FF.toInt(), 0xB89850C2.toInt(), 0xB8FF2E93.toInt()),
                    floatArrayOf(0f, 0.5f, 1f),
                    android.graphics.Shader.TileMode.CLAMP
                )
                canvas.drawPath(path, fillPaint)
                fillPaint.shader = null
                strokePaint.color = 0xFF7DF9FF.toInt()
                strokePaint.strokeWidth = (w * 0.012f).coerceAtLeast(1.8f)
                canvas.drawPath(path, strokePaint)
            }
            PurrsiAccessory.ROYAL_CROWN -> {
                val baseY = inset + 0.098f * drawH
                val cw = drawW * 0.20f
                val ch = drawH * 0.088f
                path.reset()
                path.moveTo(cx - cw * 0.5f, baseY)
                path.lineTo(cx - cw * 0.56f, baseY - ch * 0.85f)
                path.lineTo(cx - cw * 0.22f, baseY - ch * 0.38f)
                path.lineTo(cx, baseY - ch)
                path.lineTo(cx + cw * 0.22f, baseY - ch * 0.38f)
                path.lineTo(cx + cw * 0.56f, baseY - ch * 0.85f)
                path.lineTo(cx + cw * 0.5f, baseY)
                path.close()
                fillPaint.color = 0xFFFACC15.toInt()
                canvas.drawPath(path, fillPaint)
                strokePaint.color = 0xFF78350F.toInt()
                strokePaint.strokeWidth = 2f
                canvas.drawPath(path, strokePaint)
            }
            PurrsiAccessory.SPACE_HELMET -> {
                val hCy = inset + 0.24f * drawH
                val hr = drawW * 0.24f
                fillPaint.color = 0x247DD3FC
                canvas.drawCircle(cx, hCy, hr, fillPaint)
                strokePaint.color = 0xCCBAE6FD.toInt()
                strokePaint.strokeWidth = (w * 0.018f).coerceAtLeast(2f)
                canvas.drawCircle(cx, hCy, hr, strokePaint)
            }
            PurrsiAccessory.DEV_HEADSET -> {
                val bandCy = inset + 0.22f * drawH
                val rx = drawW * 0.205f
                val ry = drawH * 0.145f
                strokePaint.color = 0xFFB469E6.toInt()
                strokePaint.strokeWidth = (w * 0.022f).coerceAtLeast(2.4f)
                canvas.drawArc(cx - rx, bandCy - ry, cx + rx, bandCy + ry, 188f, 164f, false, strokePaint)
                val cupW = drawW * 0.052f
                val cupH = drawH * 0.092f
                fillPaint.color = 0xFF1E1B2E.toInt()
                canvas.drawOval(cx - rx - cupW * 0.5f, bandCy - cupH * 0.3f, cx - rx + cupW * 0.5f, bandCy + cupH * 0.7f, fillPaint)
                canvas.drawOval(cx + rx - cupW * 0.5f, bandCy - cupH * 0.3f, cx + rx + cupW * 0.5f, bandCy + cupH * 0.7f, fillPaint)
            }
            else -> Purrsi3DAtlasEngine.draw3DAccessory(canvas, w, h, uptimeMs, accessory, false)
        }
        if (accessory == PurrsiAccessory.SUPER_AURA) {
            strokePaint.color = (((140 + (pulse * 85).toInt()).coerceIn(0, 255)) shl 24) or 0xFACC15
            strokePaint.strokeWidth = 2.4f
            canvas.drawOval(cx - drawW * 0.36f, h * 0.12f, cx + drawW * 0.36f, h * 0.92f, strokePaint)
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
}
