package com.purrsi.ui

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas as AndroidCanvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import android.graphics.Path as AndroidPath
import android.graphics.Rect
import android.graphics.RectF
import com.purrsi.R
import com.purrsi.data.PurrsiAccessory
import com.purrsi.data.PurrsiPose
import com.purrsi.feature.pet.PetAct
import com.purrsi.feature.pet.PetReaction
import com.purrsi.live.LiveState
import com.purrsi.physics.SoftBodySnapshot
import com.purrsi.ui.skin.DexSkin
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.hypot
import kotlin.math.sin

/**
 * Photorealistic Silver Persian Cat Renderer (`R.drawable.purrsi_real_persian`).
 * Features multi-pose organic mesh deformation (sleep loaf, playful bounce, alert ear-perk,
 * walking stride, purr ripples), soft-body touch squish, anatomical eye-tracking, blink eyelids,
 * meow mouth & tongue animation, theme collar charms, and reaction particle FX.
 */
object PurrsiRealisticRenderer {

    private const val MESH_DIVS = 8
    private const val EYE_L_X = 0.434f
    private const val EYE_R_X = 0.566f
    private const val EYE_Y = 0.218f
    private const val MOUTH_X = 0.496f
    private const val MOUTH_Y = 0.316f
    private const val COLLAR_X = 0.497f
    private const val COLLAR_Y = 0.451f

    @Volatile
    private var cachedPersianBitmap: Bitmap? = null
    private val bitmapLock = Any()

    private val bmpPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val path = AndroidPath()
    private val srcRect = Rect()
    private val dstRect = RectF()
    private val meshVerts = FloatArray((MESH_DIVS + 1) * (MESH_DIVS + 1) * 2)

    fun isRealisticEligiblePose(pose: PurrsiPose): Boolean = when (pose) {
        PurrsiPose.IDLE, PurrsiPose.SIT, PurrsiPose.SLEEP, PurrsiPose.TALK,
        PurrsiPose.WAVE, PurrsiPose.POINTER, PurrsiPose.COFFEE, PurrsiPose.SIP,
        PurrsiPose.GLASSES, PurrsiPose.IDEA, PurrsiPose.CONFUSED, PurrsiPose.SAD,
        PurrsiPose.ANGRY, PurrsiPose.WALK, PurrsiPose.DANCE, PurrsiPose.BACKFLIP -> true
        else -> false
    }

    fun getBitmap(context: Context): Bitmap? {
        cachedPersianBitmap?.let { if (!it.isRecycled) return it }
        synchronized(bitmapLock) {
            cachedPersianBitmap?.let { if (!it.isRecycled) return it }
            val decoded = runCatching {
                val opts = BitmapFactory.Options().apply {
                    inScaled = false
                    inPreferredConfig = Bitmap.Config.ARGB_8888
                }
                BitmapFactory.decodeResource(context.resources, R.drawable.purrsi_real_persian, opts)
            }.getOrNull()
            if (decoded != null) cachedPersianBitmap = decoded
            return decoded
        }
    }

    fun drawRealisticPortrait(
        context: Context,
        canvas: AndroidCanvas,
        width: Float,
        height: Float
    ) {
        val bmp = getBitmap(context) ?: return
        if (width <= 1f || height <= 1f) return
        val bw = bmp.width
        val bh = bmp.height
        srcRect.set(
            (bw * 0.24f).toInt(),
            (bh * 0.05f).toInt(),
            (bw * 0.76f).toInt(),
            (bh * 0.57f).toInt()
        )
        dstRect.set(0f, 0f, width, height)
        canvas.drawBitmap(bmp, srcRect, dstRect, bmpPaint)
    }

    fun drawRealisticCat(
        context: Context,
        canvas: AndroidCanvas,
        width: Float,
        height: Float,
        nowMs: Long,
        uptimeMs: Long,
        pose: PurrsiPose,
        liveState: LiveState,
        amplitude: Float,
        blinkAmount: Float,
        lookAt: Pair<Float, Float>,
        reaction: PetReaction,
        reactionAtMs: Long,
        petAct: PetAct?,
        softBody: SoftBodySnapshot,
        accessory: PurrsiAccessory,
        skin: DexSkin,
        facingLeft: Boolean
    ) {
        val bmp = getBitmap(context) ?: return
        if (width <= 4f || height <= 4f) return

        val reactionAge = if (reaction != PetReaction.NONE && reactionAtMs > 0L) {
            (nowMs - reactionAtMs).coerceAtLeast(0L)
        } else Long.MAX_VALUE
        val reactionActive = reactionAge in 0L..2800L
        val reactionPhase = (reactionAge.coerceAtMost(2800L) / 2800f)

        val inset = width * 0.045f
        val drawW = (width - inset * 2f).coerceAtLeast(8f)
        val drawH = (height - inset * 2f).coerceAtLeast(8f)

        val isSleeping = pose == PurrsiPose.SLEEP || reaction == PetReaction.NAP || petAct == PetAct.NAP
        val isHappy = (reactionActive && (reaction == PetReaction.PET || reaction == PetReaction.GROOM || reaction == PetReaction.PLAY)) ||
            pose == PurrsiPose.WAVE
        val isFeeding = (reactionActive && reaction == PetReaction.FEED) || pose == PurrsiPose.COFFEE || pose == PurrsiPose.SIP
        val isSpeaking = liveState == LiveState.SPEAKING || pose == PurrsiPose.TALK
        val isListening = liveState == LiveState.LISTENING
        val isSurprised = (reactionActive && reaction == PetReaction.SURPRISE) || pose == PurrsiPose.IDEA

        canvas.save()
        if (facingLeft) canvas.scale(-1f, 1f, width * 0.5f, height * 0.5f)

        // Theme tint filter
        bmpPaint.colorFilter = when (skin) {
            DexSkin.EMBER -> ColorMatrixColorFilter(ColorMatrix().apply { setScale(1.04f, 0.98f, 0.91f, 1f) })
            DexSkin.GOLD -> ColorMatrixColorFilter(ColorMatrix().apply { setScale(1.03f, 1.00f, 0.94f, 1f) })
            DexSkin.HOLO, DexSkin.OCEAN -> ColorMatrixColorFilter(ColorMatrix().apply { setScale(0.95f, 1.01f, 1.05f, 1f) })
            DexSkin.MATRIX -> ColorMatrixColorFilter(ColorMatrix().apply { setScale(0.94f, 1.03f, 0.96f, 1f) })
            else -> null
        }

        // Multi-pose organic mesh deformations & touch soft-body warp
        val impX = inset + (if (facingLeft) 1f - softBody.impactNormX else softBody.impactNormX) * drawW
        val impY = inset + softBody.impactNormY * drawH
        val radPx = (softBody.impactRadius * drawW).coerceAtLeast(8f)

        var idx = 0
        for (iy in 0..MESH_DIVS) {
            val ny = iy.toFloat() / MESH_DIVS
            val baseY = inset + ny * drawH
            for (ix in 0..MESH_DIVS) {
                val nx = ix.toFloat() / MESH_DIVS
                val baseX = inset + nx * drawW

                // Pose-specific organic deformations
                val poseBreath = if (isSleeping) sin(uptimeMs / 600.0).toFloat() * 0.022f * ny else 0f
                val poseBounce = if (pose == PurrsiPose.DANCE || pose == PurrsiPose.BACKFLIP) abs(sin(uptimeMs / 180.0)).toFloat() * 0.025f * (1f - ny) else 0f
                val poseWalk = if (pose == PurrsiPose.WALK) sin(uptimeMs / 140.0 + nx * 3.14f).toFloat() * 0.015f * ny else 0f

                // Touch soft-body dent/bulge falloff
                val dx = baseX - impX
                val dy = baseY - impY
                val dist = hypot(dx, dy)
                val falloff = exp(-(dist * dist) / (2f * radPx * radPx))
                val pull = softBody.dentAmount * falloff

                meshVerts[idx++] = baseX - dx * pull + (nx - 0.5f) * drawW * (softBody.bulgeAmount * falloff + poseWalk)
                meshVerts[idx++] = baseY - dy * pull * 0.75f + drawH * (0.03f * softBody.dentAmount * falloff - poseBreath - poseBounce)
            }
        }
        canvas.drawBitmapMesh(bmp, MESH_DIVS, MESH_DIVS, meshVerts, 0, null, 0, bmpPaint)
        bmpPaint.colorFilter = null

        // Theme Fur Rim & Accessories
        PurrsiRealisticAccessories.drawThemeFurRim(canvas, inset + 0.50f * drawW, inset + 0.32f * drawH, drawW, skin, fillPaint)

        // Eyes & Expressions
        val eyeRadius = drawW * 0.035f
        val lookDx = ((lookAt.first - 0.5f) * 2f).coerceIn(-1f, 1f) * eyeRadius * 0.24f * (if (facingLeft) -1f else 1f)
        val lookDy = ((lookAt.second - 0.5f) * 2f).coerceIn(-1f, 1f) * eyeRadius * 0.20f
        val eyes = listOf((inset + EYE_L_X * drawW) to (inset + EYE_Y * drawH), (inset + EYE_R_X * drawW) to (inset + EYE_Y * drawH))

        if (isSleeping) {
            eyes.forEach { (ex, ey) -> drawSleepingLid(canvas, ex, ey, eyeRadius) }
        } else if (isHappy && reactionAge < 1700L) {
            eyes.forEach { (ex, ey) -> drawHappySquint(canvas, ex, ey, eyeRadius) }
            fillPaint.color = 0x4DF472B6
            canvas.drawOval(inset + 0.355f * drawW, inset + 0.245f * drawH, inset + 0.415f * drawW, inset + 0.278f * drawH, fillPaint)
            canvas.drawOval(inset + 0.585f * drawW, inset + 0.245f * drawH, inset + 0.645f * drawW, inset + 0.278f * drawH, fillPaint)
        } else {
            eyes.forEach { (ex, ey) ->
                if (blinkAmount < 0.80f) {
                    val irisR = eyeRadius * (if (isListening || isSurprised) 0.56f else 0.44f) * (1f - blinkAmount * 0.35f)
                    fillPaint.color = 0xAA0C1018.toInt()
                    canvas.drawCircle(ex + lookDx, ey + lookDy, irisR, fillPaint)
                    fillPaint.color = 0xE6FFFFFF.toInt()
                    canvas.drawCircle(ex + lookDx - irisR * 0.36f, ey + lookDy - irisR * 0.36f, (irisR * 0.34f).coerceAtLeast(1.4f), fillPaint)
                }
                if (blinkAmount > 0.04f) {
                    drawBlinkOverlay(canvas, ex, ey, eyeRadius, blinkAmount)
                }
            }
        }

        // Mouth & Meow/Chew
        val mouthOpen = when {
            isSpeaking -> (0.28f + amplitude.coerceIn(0f, 1f) * 0.72f)
            isFeeding -> abs(sin(uptimeMs / 115.0)).toFloat() * 0.68f
            else -> 0f
        }
        if (mouthOpen > 0.06f) {
            val mx = inset + MOUTH_X * drawW
            val my = inset + MOUTH_Y * drawH
            val mw = drawW * 0.036f
            val mh = drawH * (0.018f + 0.024f * mouthOpen)
            fillPaint.color = 0xE6281219.toInt()
            canvas.drawOval(mx - mw, my - mh * 0.2f, mx + mw, my + mh, fillPaint)
            fillPaint.color = 0xFFF472B6.toInt()
            canvas.drawOval(mx - mw * 0.56f, my + mh * 0.34f, mx + mw * 0.56f, my + mh * 0.96f, fillPaint)
        }

        // Collar & Accessories
        PurrsiRealisticAccessories.drawThemeCollarOrnament(
            canvas, inset + COLLAR_X * drawW, inset + COLLAR_Y * drawH, drawW, skin, uptimeMs, fillPaint, strokePaint, path
        )
        val activeAcc = if (accessory == PurrsiAccessory.NONE && skin == DexSkin.CYBER) {
            PurrsiAccessory.CYBER_VISOR
        } else accessory
        if (activeAcc != PurrsiAccessory.NONE) {
            PurrsiRealisticAccessories.drawAlignedAccessory(canvas, width, height, drawW, drawH, inset, uptimeMs, activeAcc, fillPaint, strokePaint, path)
        }

        // Purr Throat Ripples when petted
        if (reaction == PetReaction.PET && reactionActive) {
            PurrsiRealisticFx.drawPurrRipples(canvas, inset + COLLAR_X * drawW, inset + (COLLAR_Y - 0.06f) * drawH, drawW * 0.22f, uptimeMs, strokePaint)
        }

        canvas.restore()

        // Reaction FX
        if (isSleeping) {
            PurrsiRealisticFx.drawSleepZzz(canvas, width, height, uptimeMs, strokePaint, path)
        }
        if (reactionActive) {
            when (reaction) {
                PetReaction.PET -> PurrsiRealisticFx.drawFloatingHearts(canvas, width, height, reactionPhase, fillPaint, path)
                PetReaction.GROOM -> PurrsiRealisticFx.drawGroomSparkles(canvas, width, height, reactionPhase, fillPaint, path)
                PetReaction.FEED -> PurrsiRealisticFx.drawFeedTreats(canvas, width, height, reactionPhase, fillPaint)
                PetReaction.PLAY, PetReaction.SURPRISE -> PurrsiRealisticFx.drawJoyStars(canvas, width, height, reactionPhase, fillPaint, path)
                else -> {}
            }
        }
    }

    private fun drawSleepingLid(canvas: AndroidCanvas, ex: Float, ey: Float, r: Float) {
        fillPaint.color = 0xFFD2D6DC.toInt()
        canvas.drawOval(ex - r * 1.12f, ey - r * 1.02f, ex + r * 1.12f, ey + r * 0.92f, fillPaint)
        strokePaint.color = 0xFF343840.toInt()
        strokePaint.strokeWidth = (r * 0.19f).coerceAtLeast(1.8f)
        canvas.drawArc(ex - r * 0.95f, ey - r * 0.35f, ex + r * 0.95f, ey + r * 0.55f, 15f, 150f, false, strokePaint)
    }

    private fun drawHappySquint(canvas: AndroidCanvas, ex: Float, ey: Float, r: Float) {
        fillPaint.color = 0xFFD5D9DF.toInt()
        canvas.drawOval(ex - r * 1.12f, ey - r * 0.98f, ex + r * 1.12f, ey + r * 0.96f, fillPaint)
        strokePaint.color = 0xFF282C34.toInt()
        strokePaint.strokeWidth = (r * 0.22f).coerceAtLeast(2.0f)
        canvas.drawArc(ex - r * 0.92f, ey - r * 0.35f, ex + r * 0.92f, ey + r * 0.65f, 198f, 144f, false, strokePaint)
    }

    private fun drawBlinkOverlay(canvas: AndroidCanvas, ex: Float, ey: Float, r: Float, amount: Float) {
        val hSpan = (amount.coerceIn(0f, 1f) * 2.0f * r)
        fillPaint.color = 0xFFC8CCD2.toInt()
        canvas.save()
        path.reset()
        path.addOval(ex - r * 1.08f, ey - r * 1.05f, ex + r * 1.08f, ey + r * 1.05f, AndroidPath.Direction.CW)
        canvas.clipPath(path)
        canvas.drawRect(ex - r * 1.15f, ey - r * 1.1f, ex + r * 1.15f, ey - r * 1.05f + hSpan, fillPaint)
        strokePaint.color = 0xFF343840.toInt()
        strokePaint.strokeWidth = (r * 0.14f).coerceAtLeast(1.4f)
        val lashY = ey - r * 1.05f + hSpan
        canvas.drawLine(ex - r * 0.9f, lashY, ex + r * 0.9f, lashY, strokePaint)
        canvas.restore()
    }
}
