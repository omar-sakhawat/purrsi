package com.purrsi.ui.skin

import android.content.Context
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.purrsi.audio.PurrsiSoundEngine
import com.purrsi.data.PurrsiPreferences
import com.purrsi.data.PurrsiPose
import com.purrsi.feature.pet.CareAct
import com.purrsi.feature.pet.DexPetDay
import com.purrsi.feature.pet.DexPetIdentity
import com.purrsi.feature.pet.DexPetMind
import com.purrsi.feature.pet.PetReaction
import com.purrsi.ui.DexIconHeart
import com.purrsi.ui.DexIconPaw
import com.purrsi.ui.Purrsi3DAtlasEngine
import com.purrsi.ui.PurrsiRealisticRenderer
import kotlinx.coroutines.delay
import java.util.Calendar
import java.util.Locale
import kotlin.math.abs
import kotlin.math.sin

fun DexSkin.isShowcaseSkin(): Boolean = true

internal enum class ShowcaseCareAction { FEED, PLAY, GROOM, NAP, PET, SURPRISE }

internal object ShowcaseCareEngine {
    private const val PREF = "purr_showcase_rewards"

    fun perform(
        context: Context,
        action: ShowcaseCareAction,
        isFa: Boolean,
        onReaction: (PurrsiPose, String) -> Unit
    ) {
        val haptics = com.purrsi.ui.DexHaptics.forContext(context, null, PurrsiPreferences.isHapticsEnabled(context))
        when (action) {
            ShowcaseCareAction.FEED -> {
                DexPetIdentity.record(context, CareAct.FED)
                PurrsiPreferences.boostCompanionEnergy(context, 12)
                PurrsiPreferences.addCompanionBond(context, 3)
                DexPetMind.triggerReaction(PetReaction.FEED)
                haptics.play(com.purrsi.ui.HapticKind.FEED)
                com.purrsi.audio.DexPetAudio.playChirp(context, true, 0.5f)
                PurrsiSoundEngine.play(context, PurrsiSoundEngine.Cue.DONE, volume = 0.55f)
                onReaction(
                    PurrsiPose.COFFEE,
                    if (isFa) "به به! ممنون بابت غذای خوشمزه 🥣" else "Yum! Thanks for the tasty treat 🥣"
                )
            }
            ShowcaseCareAction.PLAY -> {
                DexPetIdentity.record(context, CareAct.PLAYED)
                DexPetDay.record(context, com.purrsi.feature.pet.DayTick.Kind.PLAY)
                PurrsiPreferences.boostCompanionEnergy(context, 6)
                PurrsiPreferences.addCompanionBond(context, 5)
                DexPetMind.triggerReaction(PetReaction.PLAY)
                haptics.play(com.purrsi.ui.HapticKind.CELEBRATE)
                com.purrsi.audio.DexPetAudio.playChirp(context, true, 0.6f)
                PurrsiSoundEngine.play(context, PurrsiSoundEngine.Cue.WHOA, volume = 0.50f)
                onReaction(
                    PurrsiPose.WAVE,
                    if (isFa) "آخجون بازی! کلی سرحال شدم ✨" else "Woohoo! Playtime made my day ✨"
                )
            }
            ShowcaseCareAction.GROOM -> {
                DexPetIdentity.record(context, CareAct.PETTED)
                DexPetDay.record(context, com.purrsi.feature.pet.DayTick.Kind.PET)
                PurrsiPreferences.addCompanionBond(context, 6)
                DexPetMind.triggerReaction(PetReaction.GROOM)
                haptics.play(com.purrsi.ui.HapticKind.PURR)
                com.purrsi.audio.DexPetAudio.playPurr(context, 0.55f)
                PurrsiSoundEngine.play(context, PurrsiSoundEngine.Cue.DONE, volume = 0.45f)
                onReaction(
                    PurrsiPose.WAVE,
                    if (isFa) "آخ… شونه‌کردن موهام خیلی حس خوبی می‌ده 💜" else "Purr… brushing feels so cozy 💜"
                )
            }
            ShowcaseCareAction.NAP -> {
                DexPetDay.record(context, com.purrsi.feature.pet.DayTick.Kind.NAP)
                PurrsiPreferences.boostCompanionEnergy(context, 16)
                DexPetMind.triggerReaction(PetReaction.NAP)
                haptics.play(com.purrsi.ui.HapticKind.NAP)
                PurrsiSoundEngine.play(context, PurrsiSoundEngine.Cue.TOGGLE_ON, volume = 0.40f)
                onReaction(
                    PurrsiPose.SLEEP,
                    if (isFa) "یه چرت کوتاه تا انرژی‌ام برگرده 🌙" else "Catching a cozy catnap… 🌙"
                )
            }
            ShowcaseCareAction.PET -> {
                DexPetIdentity.record(context, CareAct.PETTED)
                DexPetDay.record(context, com.purrsi.feature.pet.DayTick.Kind.PET)
                PurrsiPreferences.boostCompanionEnergy(context, 5)
                PurrsiPreferences.addCompanionBond(context, 4)
                DexPetMind.triggerReaction(PetReaction.PET)
                haptics.play(com.purrsi.ui.HapticKind.PURR)
                com.purrsi.audio.DexPetAudio.playPurr(context, 0.65f)
                PurrsiSoundEngine.play(context, PurrsiSoundEngine.Cue.DONE, volume = 0.45f)
                onReaction(
                    PurrsiPose.WAVE,
                    if (isFa) "میو! نوازشت عالی بود 🐾" else "Meow! That pet felt lovely 🐾"
                )
            }
            ShowcaseCareAction.SURPRISE -> {
                val claimed = claimDailyRewardIfReady(context)
                DexPetMind.triggerReaction(PetReaction.SURPRISE)
                haptics.play(com.purrsi.ui.HapticKind.CELEBRATE)
                if (claimed) {
                    PurrsiSoundEngine.play(context, PurrsiSoundEngine.Cue.DONE, force = true)
                    onReaction(
                        PurrsiPose.IDEA,
                        if (isFa) "جایزه امروز باز شد! +۱۵ پیوند و انرژی 🎁" else "Daily gift unlocked! +15 Bond & Energy 🎁"
                    )
                } else {
                    DexPetIdentity.record(context, CareAct.PLAYED)
                    PurrsiSoundEngine.play(context, PurrsiSoundEngine.Cue.WHOA, volume = 0.45f)
                    onReaction(
                        PurrsiPose.IDEA,
                        DexPetIdentity.tripStory(context)
                    )
                }
            }
        }
    }

    fun isDailyRewardReady(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREF, Context.MODE_PRIVATE)
        return prefs.getString("reward_day", "") != DexPetDay.dayKey()
    }

    fun claimDailyRewardIfReady(context: Context): Boolean {
        if (!isDailyRewardReady(context)) return false
        context.getSharedPreferences(PREF, Context.MODE_PRIVATE).edit()
            .putString("reward_day", DexPetDay.dayKey())
            .apply()
        DexPetIdentity.record(context, CareAct.FED)
        DexPetIdentity.record(context, CareAct.FOCUSED)
        PurrsiPreferences.boostCompanionEnergy(context, 15)
        PurrsiPreferences.addCompanionBond(context, 15)
        return true
    }
}

@Composable
internal fun ColumnScope.ShowcaseHomeStage(
    skin: DexSkin,
    s: DexHomeState,
    a: DexHomeActions,
    sprite: @Composable (Dp) -> Unit,
    onOpenPetCard: () -> Unit,
    scrollableMode: Boolean = false
) {
    when (skin) {
        DexSkin.CYBER -> CyberShowcaseHome(s, a, sprite, onOpenPetCard, scrollableMode)
        DexSkin.SYNTHWAVE -> SynthwaveShowcaseHome(s, a, sprite, onOpenPetCard, scrollableMode)
        DexSkin.ARCADE -> ArcadeShowcaseHome(s, a, sprite, onOpenPetCard, scrollableMode)
        DexSkin.SAKURA -> SakuraShowcaseHome(s, a, sprite, onOpenPetCard, scrollableMode)
        DexSkin.OCEAN -> OceanShowcaseHome(s, a, sprite, onOpenPetCard, scrollableMode)
        DexSkin.GLASS -> GlassShowcaseHome(s, a, sprite, onOpenPetCard, scrollableMode)
        DexSkin.HOLO -> HoloShowcaseHome(s, a, sprite, onOpenPetCard, scrollableMode)
        DexSkin.EMBER -> EmberShowcaseHome(s, a, sprite, onOpenPetCard, scrollableMode)
        DexSkin.MATRIX -> MatrixShowcaseHome(s, a, sprite, onOpenPetCard, scrollableMode)
        DexSkin.NOTHING -> NothingShowcaseHome(s, a, sprite, onOpenPetCard, scrollableMode)
        DexSkin.BRUTAL -> BrutalShowcaseHome(s, a, sprite, onOpenPetCard, scrollableMode)
        DexSkin.GOLD -> GoldShowcaseHome(s, a, sprite, onOpenPetCard, scrollableMode)
        DexSkin.NOIR -> NoirShowcaseHome(s, a, sprite, onOpenPetCard, scrollableMode)
    }
}

@Composable
internal fun rememberMidnightCountdown(): String {
    var txt by remember { mutableStateOf(computeMidnightCountdown()) }
    LaunchedEffect(Unit) {
        while (true) {
            txt = computeMidnightCountdown()
            delay(1000L)
        }
    }
    return txt
}

private fun computeMidnightCountdown(): String {
    val cal = Calendar.getInstance()
    val secToday = cal.get(Calendar.HOUR_OF_DAY) * 3600 +
        cal.get(Calendar.MINUTE) * 60 +
        cal.get(Calendar.SECOND)
    val left = (86400 - secToday).coerceAtLeast(0)
    return String.format(Locale.US, "%02d:%02d:%02d", left / 3600, (left % 3600) / 60, left % 60)
}

@Composable
internal fun PurrsiMiniAvatar(size: Dp, borderColor: Color) {
    val ctx = LocalContext.current
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(Color(0xFF1F1638))
            .border(1.5.dp, borderColor, CircleShape)
    ) {
        Canvas(Modifier.fillMaxSize().padding(2.dp)) {
            drawIntoCanvas { c ->
                runCatching {
                    if (PurrsiRealisticRenderer.getBitmap(ctx) != null) {
                        PurrsiRealisticRenderer.drawRealisticPortrait(ctx, c.nativeCanvas, this.size.width, this.size.height)
                    } else {
                        Purrsi3DAtlasEngine.drawNotchHeadPortrait(ctx, c.nativeCanvas, false, 0, this.size.width, this.size.height)
                    }
                }
            }
        }
    }
}

@Composable
internal fun HudProgressBar(progress: Float, brush: Brush, track: Color = Color.White.copy(alpha = 0.16f), height: Dp = 6.dp) {
    Box(modifier = Modifier.fillMaxWidth().height(height).clip(RoundedCornerShape(50)).background(track)) {
        Box(
            modifier = Modifier
                .fillMaxWidth(progress.coerceIn(0.06f, 1f))
                .height(height)
                .clip(RoundedCornerShape(50))
                .background(brush)
        )
    }
}

@Composable
internal fun CyberWaveStrip(amplitude: () -> Float, live: Boolean) {
    val phase = rememberSpin(DexSkinState.animatedEffects, 2400)
    Canvas(Modifier.fillMaxWidth().height(12.dp)) {
        val n = 22
        val gap = 3.dp.toPx()
        val w = (size.width - gap * (n - 1)) / n
        val amp = amplitude().coerceIn(0f, 1f)
        val ph = phase() / 360f * 6.28f
        for (i in 0 until n) {
            val env = 1f - abs(i - n / 2f) / (n / 2f) * 0.65f
            val h = size.height * (0.28f + 0.55f * env * ((sin(i * 0.7f + ph) + 1f) / 2f) + if (live) amp * 0.45f else 0f).coerceIn(0.15f, 1f)
            drawRoundRect(
                color = if (i % 2 == 0) Color(0xFF38BDF8) else Color(0xFFE879F9),
                topLeft = Offset(i * (w + gap), (size.height - h) / 2f),
                size = Size(w, h),
                cornerRadius = CornerRadius(w / 2f)
            )
        }
    }
}

@Composable
internal fun CurrencyChip(
    value: String,
    borderColor: Color,
    bg: Color = Color(0xFF140C2B).copy(alpha = 0.80f),
    textColor: Color = Color.White,
    showPlus: Boolean = false,
    onClick: () -> Unit,
    icon: @Composable () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .defaultMinSize(minHeight = 32.dp)
            .clip(RoundedCornerShape(50))
            .background(bg)
            .border(1.dp, borderColor, RoundedCornerShape(50))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 9.dp, vertical = 4.dp)
    ) {
        icon()
        Spacer(Modifier.width(5.dp))
        Text(value, color = textColor, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1)
        if (showPlus) {
            Spacer(Modifier.width(6.dp))
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.22f))
            ) {
                Text("+", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, lineHeight = 11.sp)
            }
        }
    }
}


@Composable
internal fun CircleLabelAction(
    label: String,
    bg: Color,
    border: Color,
    labelColor: Color = Color.White,
    onClick: () -> Unit,
    icon: @Composable () -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(bg)
                .border(1.dp, border, CircleShape)
                .semantics { contentDescription = label; role = Role.Button }
                .clickable(role = Role.Button, onClick = onClick)
        ) { icon() }
        Spacer(Modifier.height(2.dp))
        Text(label, color = labelColor, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
    }
}

@Composable
internal fun RowScope.ShowcaseCareButton(
    label: String,
    bg: Color,
    accent: Color,
    highlighted: Boolean = false,
    textColor: Color = Color.White,
    customIcon: (@Composable () -> Unit)? = null,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .weight(1f)
            .defaultMinSize(minHeight = 56.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(bg.copy(alpha = if (highlighted) 0.94f else 0.85f))
            .border(if (highlighted) 1.5.dp else 1.dp, accent.copy(alpha = if (highlighted) 0.90f else 0.50f), RoundedCornerShape(16.dp))
            .semantics { contentDescription = label; role = Role.Button }
            .clickable(role = Role.Button, onClick = onClick)
            .padding(vertical = 6.dp, horizontal = 3.dp)
    ) {
        if (customIcon != null) {
            customIcon()
        } else {
            when (label) {
                "غذا", "Feed" -> DexIconBowl(18.dp, accent)
                "بازی", "Play" -> DexIconGamepad(18.dp, accent)
                "مرتب", "Groom" -> DexIconBrush(18.dp, accent)
                "خواب", "چرت", "Sleep", "Nap" -> DexIconMoon(18.dp, accent)
                "نوازش", "Pet" -> DexIconHeart(size = 18.dp, tint = accent)
                else -> DexIconPaw(size = 18.dp, tint = accent)
            }
        }
        Spacer(Modifier.height(3.dp))
        Text(label, color = textColor, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}
