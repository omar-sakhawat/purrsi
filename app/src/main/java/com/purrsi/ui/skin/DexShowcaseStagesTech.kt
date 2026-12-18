package com.purrsi.ui.skin

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.purrsi.feature.pet.DexPetDay
import com.purrsi.feature.pet.DexPetIdentity
import com.purrsi.ui.DexBidi
import com.purrsi.ui.DexIconBolt
import com.purrsi.ui.DexIconChat
import com.purrsi.ui.DexIconClock
import com.purrsi.ui.DexIconHeart
import com.purrsi.ui.DexIconPaw
import com.purrsi.ui.DexIconSparkle
import kotlin.math.abs
import kotlin.math.sin

@Composable
internal fun ColumnScope.HoloShowcaseHome(
    s: DexHomeState,
    a: DexHomeActions,
    sprite: @Composable (Dp) -> Unit,
    onOpenPetCard: () -> Unit,
    scrollableMode: Boolean
) {
    val ctx = LocalContext.current
    var careNonce by remember { mutableIntStateOf(0) }
    val id = remember(careNonce, s.bondPoints, s.level) { DexPetIdentity.get(ctx) }
    val cyan = Color(0xFF22D3EE)
    val ice = Color(0xFFBAE6FD)

    // Upper holographic telemetry bridge cards
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .clip(CutCornerShape(topStart = 14.dp, bottomEnd = 14.dp))
                .background(Color(0xFF06162A).copy(alpha = 0.84f))
                .border(1.dp, cyan.copy(alpha = 0.52f), CutCornerShape(topStart = 14.dp, bottomEnd = 14.dp))
                .clickable(role = Role.Button, onClick = onOpenPetCard)
                .padding(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                DexIconBolt(size = 13.dp, tint = cyan)
                Spacer(Modifier.width(5.dp))
                Text(if (s.isFa) "انرژی سیستم" else "BIO ENERGY", color = ice, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(4.dp))
            Text(
                if (s.isFa) "${DexBidi.num(s.energy, true)}٪" else "${s.energy}%",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Black,
                fontFamily = if (s.isFa) null else DexSkinFonts.orbitron
            )
            Spacer(Modifier.height(4.dp))
            HudProgressBar(s.energy / 100f, Brush.horizontalGradient(listOf(Color(0xFF06B6D4), Color(0xFF67E8F9))), height = 5.dp)
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .clip(CutCornerShape(topEnd = 14.dp, bottomStart = 14.dp))
                .background(Color(0xFF06162A).copy(alpha = 0.84f))
                .border(1.dp, Color(0xFF38BDF8).copy(alpha = 0.52f), CutCornerShape(topEnd = 14.dp, bottomStart = 14.dp))
                .clickable(role = Role.Button, onClick = onOpenPetCard)
                .padding(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                DexIconSparkle(size = 13.dp, tint = Color(0xFF67E8F9))
                Spacer(Modifier.width(5.dp))
                Text(if (s.isFa) "پیوند عصبی" else "BOND LINK", color = ice, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(4.dp))
            Text(
                if (s.isFa) "سطح ${DexBidi.num(s.level, true)} · ${s.mood}" else "LV.${s.level} · ${s.mood}",
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(6.dp))
            HudProgressBar(s.xpProgress / 100f, Brush.horizontalGradient(listOf(Color(0xFF38BDF8), Color(0xFFA5F3FC))), height = 5.dp)
        }
    }

    // Center Purrsi projected on luminous cyan holographic plinth
    Box(
        contentAlignment = Alignment.BottomCenter,
        modifier = Modifier
            .fillMaxWidth()
            .then(if (scrollableMode) Modifier.height(235.dp) else Modifier.weight(1f))
            .padding(bottom = 4.dp)
    ) {
        sprite(if (scrollableMode) 172.dp else 196.dp)
    }

    // Voice wave telemetry + Chat button
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFF06162A).copy(alpha = 0.86f))
                .border(1.dp, cyan.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                .clickable(role = Role.Button, onClick = a.onStudio)
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Text(
                s.line(),
                color = if (s.statusIsError) Color(0xFFFCA5A5) else Color.White,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(5.dp))
            HoloWaveStrip(s.amplitude, s.live)
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier
                .defaultMinSize(minWidth = 88.dp, minHeight = 54.dp)
                .clip(CutCornerShape(topStart = 14.dp, bottomEnd = 14.dp))
                .background(Brush.horizontalGradient(listOf(Color(0xFF0891B2), Color(0xFF06B6D4))))
                .border(1.dp, Color(0xFFA5F3FC), CutCornerShape(topStart = 14.dp, bottomEnd = 14.dp))
                .clickable(role = Role.Button, onClick = a.onChat)
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            DexIconChat(size = 17.dp, tint = Color(0xFF041426))
            Spacer(Modifier.width(6.dp))
            Text(if (s.isFa) "گفتگو" else "Chat", color = Color(0xFF041426), fontSize = 13.sp, fontWeight = FontWeight.Black)
        }
    }

    // 4 hologram care actions
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        ShowcaseCareButton(if (s.isFa) "غذا" else "Feed", Color(0xFF071B30), Color(0xFF22D3EE)) {
            ShowcaseCareEngine.perform(ctx, ShowcaseCareAction.FEED, s.isFa, a.onTriggerReaction)
            careNonce++
        }
        ShowcaseCareButton(if (s.isFa) "بازی" else "Play", Color(0xFF071B30), Color(0xFF67E8F9)) {
            ShowcaseCareEngine.perform(ctx, ShowcaseCareAction.PLAY, s.isFa, a.onTriggerReaction)
            careNonce++
        }
        ShowcaseCareButton(if (s.isFa) "مرتب" else "Groom", Color(0xFF071B30), Color(0xFF38BDF8)) {
            ShowcaseCareEngine.perform(ctx, ShowcaseCareAction.GROOM, s.isFa, a.onTriggerReaction)
            careNonce++
        }
        ShowcaseCareButton(if (s.isFa) "چرت" else "Nap", Color(0xFF071B30), Color(0xFFA5F3FC)) {
            ShowcaseCareEngine.perform(ctx, ShowcaseCareAction.NAP, s.isFa, a.onTriggerReaction)
            careNonce++
        }
    }
}

@Composable
private fun HoloWaveStrip(amplitude: () -> Float, live: Boolean) {
    val phase = rememberSpin(DexSkinState.animatedEffects, 2200)
    Canvas(Modifier.fillMaxWidth().height(12.dp)) {
        val n = 22
        val gap = 3.dp.toPx()
        val w = (size.width - gap * (n - 1)) / n
        val amp = amplitude().coerceIn(0f, 1f)
        val ph = phase() / 360f * 6.28f
        for (i in 0 until n) {
            val env = 1f - abs(i - n / 2f) / (n / 2f) * 0.6f
            val h = size.height * (0.26f + 0.55f * env * ((sin(i * 0.65f + ph) + 1f) / 2f) + if (live) amp * 0.45f else 0f).coerceIn(0.16f, 1f)
            drawRoundRect(
                color = if (i % 2 == 0) Color(0xFF22D3EE) else Color(0xFFA5F3FC),
                topLeft = Offset(i * (w + gap), (size.height - h) / 2f),
                size = Size(w, h),
                cornerRadius = CornerRadius(w / 2f)
            )
        }
    }
}

@Composable
internal fun ColumnScope.EmberShowcaseHome(
    s: DexHomeState,
    a: DexHomeActions,
    sprite: @Composable (Dp) -> Unit,
    onOpenPetCard: () -> Unit,
    scrollableMode: Boolean
) {
    val ctx = LocalContext.current
    var careNonce by remember { mutableIntStateOf(0) }
    val day = remember(careNonce, s.bondPoints) { DexPetDay.today(ctx) }
    val amber = Color(0xFFF59E0B)
    val warmCream = Color(0xFFFFEDD5)

    // Warm oak & stone hearth badges
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(18.dp))
                .background(Color(0xFF28140A).copy(alpha = 0.84f))
                .border(1.dp, amber.copy(alpha = 0.50f), RoundedCornerShape(18.dp))
                .clickable(role = Role.Button, onClick = onOpenPetCard)
                .padding(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                DexIconBolt(size = 14.dp, tint = Color(0xFFFBBF24))
                Spacer(Modifier.width(5.dp))
                Text(if (s.isFa) "گرمای انرژی" else "Energy", color = warmCream, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            }
            Spacer(Modifier.height(4.dp))
            HudProgressBar(s.energy / 100f, Brush.horizontalGradient(listOf(Color(0xFFF59E0B), Color(0xFFFDE047))), height = 6.dp)
            Spacer(Modifier.height(3.dp))
            Text(if (s.isFa) "${DexBidi.num(s.energy, true)}٪ · ${s.mood}" else "${s.energy}% · ${s.mood}", color = Color(0xFFFDBA74), fontSize = 11.sp, maxLines = 1)
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(18.dp))
                .background(Color(0xFF28140A).copy(alpha = 0.84f))
                .border(1.dp, Color(0xFFFB923C).copy(alpha = 0.50f), RoundedCornerShape(18.dp))
                .clickable(role = Role.Button) { a.onHubTab(0) }
                .padding(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                DexIconFlame(14.dp, Color(0xFFFB923C))
                Spacer(Modifier.width(5.dp))
                Text(if (s.isFa) "شومینه روزانه" else "Hearth Streak", color = warmCream, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            }
            Spacer(Modifier.height(4.dp))
            Text(
                if (s.isFa) "${DexBidi.num(day.streakDays, true)} روز متوالی" else "${day.streakDays} day streak",
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
            Text(
                if (s.isFa) "سطح ${DexBidi.num(s.level, true)} · پیوند ${DexBidi.num(s.bondPoints, true)}" else "Lv.${s.level} · Bond ${s.bondPoints}",
                color = Color(0xFFFDBA74),
                fontSize = 11.sp,
                maxLines = 1
            )
        }
    }

    // Center Purrsi resting on the woven Kilim rug by the fireplace
    Box(
        contentAlignment = Alignment.BottomCenter,
        modifier = Modifier
            .fillMaxWidth()
            .then(if (scrollableMode) Modifier.height(235.dp) else Modifier.weight(1f))
            .padding(bottom = 4.dp)
    ) {
        sprite(if (scrollableMode) 174.dp else 198.dp)
    }

    // Hearth message strip + Chat button
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .weight(1f)
                .defaultMinSize(minHeight = 52.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(Color(0xFF28140A).copy(alpha = 0.86f))
                .border(1.dp, amber.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
                .clickable(role = Role.Button, onClick = a.onStudio)
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            DexIconPaw(size = 15.dp, tint = Color(0xFFFDBA74))
            Spacer(Modifier.width(8.dp))
            Text(
                s.line(),
                color = if (s.statusIsError) Color(0xFFFCA5A5) else warmCream,
                fontSize = 12.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier
                .defaultMinSize(minWidth = 88.dp, minHeight = 52.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(Brush.horizontalGradient(listOf(Color(0xFFC2410C), Color(0xFFEA580C))))
                .border(1.dp, Color(0xFFFDBA74), RoundedCornerShape(18.dp))
                .clickable(role = Role.Button, onClick = a.onChat)
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            DexIconChat(size = 17.dp, tint = Color.White)
            Spacer(Modifier.width(6.dp))
            Text(if (s.isFa) "گفتگو" else "Chat", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        }
    }

    // 4 cozy care actions
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        ShowcaseCareButton(if (s.isFa) "غذا" else "Feed", Color(0xFF2B160B), Color(0xFFFBBF24)) {
            ShowcaseCareEngine.perform(ctx, ShowcaseCareAction.FEED, s.isFa, a.onTriggerReaction)
            careNonce++
        }
        ShowcaseCareButton(if (s.isFa) "نوازش" else "Pet", Color(0xFF2B160B), Color(0xFFF472B6)) {
            ShowcaseCareEngine.perform(ctx, ShowcaseCareAction.PET, s.isFa, a.onTriggerReaction)
            careNonce++
        }
        ShowcaseCareButton(if (s.isFa) "بازی" else "Play", Color(0xFF2B160B), Color(0xFFFB923C)) {
            ShowcaseCareEngine.perform(ctx, ShowcaseCareAction.PLAY, s.isFa, a.onTriggerReaction)
            careNonce++
        }
        ShowcaseCareButton(if (s.isFa) "چرت" else "Nap", Color(0xFF2B160B), Color(0xFFFDBA74)) {
            ShowcaseCareEngine.perform(ctx, ShowcaseCareAction.NAP, s.isFa, a.onTriggerReaction)
            careNonce++
        }
    }
}

@Composable
internal fun ColumnScope.MatrixShowcaseHome(
    s: DexHomeState,
    a: DexHomeActions,
    sprite: @Composable (Dp) -> Unit,
    onOpenPetCard: () -> Unit,
    scrollableMode: Boolean
) {
    val ctx = LocalContext.current
    var careNonce by remember { mutableIntStateOf(0) }
    val green = Color(0xFF22C55E)
    val glow = Color(0xFF4ADE80)
    val softGreen = Color(0xFF86EFAC)

    // Terminal telemetry header bar
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xFF031408).copy(alpha = 0.88f))
                .border(1.dp, green.copy(alpha = 0.55f), RoundedCornerShape(8.dp))
                .clickable(role = Role.Button, onClick = onOpenPetCard)
                .padding(10.dp)
        ) {
            Text(
                if (s.isFa) "> وضعیت: ${s.mood}" else "> STATUS :: ${s.mood.uppercase()}",
                color = glow,
                fontSize = 11.sp,
                fontFamily = if (s.isFa) null else DexSkinFonts.mono,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(4.dp))
            HudProgressBar(s.energy / 100f, Brush.horizontalGradient(listOf(green, glow)), track = Color(0xFF052E16), height = 5.dp)
            Spacer(Modifier.height(3.dp))
            Text(
                if (s.isFa) "انرژی ${DexBidi.num(s.energy, true)}٪ · سطح ${DexBidi.num(s.level, true)}" else "PWR ${s.energy}% · LV.${s.level}",
                color = softGreen,
                fontSize = 11.sp,
                fontFamily = if (s.isFa) null else DexSkinFonts.mono,
                maxLines = 1
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .widthIn(min = 104.dp)
                .defaultMinSize(minHeight = 62.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xFF031408).copy(alpha = 0.88f))
                .border(1.dp, if (s.focusActive) glow else green.copy(alpha = 0.50f), RoundedCornerShape(8.dp))
                .clickable(role = Role.Button, onClick = a.onFocus)
                .padding(horizontal = 10.dp, vertical = 8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                DexIconClock(size = 13.dp, tint = glow)
                Spacer(Modifier.width(4.dp))
                Text(if (s.isFa) "تمرکز" else "FOCUS", color = softGreen, fontSize = 11.sp, fontFamily = if (s.isFa) null else DexSkinFonts.mono)
            }
            Spacer(Modifier.height(3.dp))
            Text(
                if (s.focusActive) DexBidi.clock(s.focusRemainingSecs / 60, s.focusRemainingSecs % 60, s.isFa)
                else if (s.isFa) "شروع" else "READY",
                color = glow,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = if (s.isFa) null else DexSkinFonts.mono
            )
        }
    }

    // Center Purrsi standing on rain-slicked neon cyber grid
    Box(
        contentAlignment = Alignment.BottomCenter,
        modifier = Modifier
            .fillMaxWidth()
            .then(if (scrollableMode) Modifier.height(235.dp) else Modifier.weight(1f))
            .padding(bottom = 4.dp)
    ) {
        sprite(if (scrollableMode) 174.dp else 198.dp)
    }

    // Command prompt line + Chat CTA
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .weight(1f)
                .defaultMinSize(minHeight = 50.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xFF020F06).copy(alpha = 0.90f))
                .border(1.dp, green.copy(alpha = 0.50f), RoundedCornerShape(8.dp))
                .clickable(role = Role.Button, onClick = a.onStudio)
                .padding(horizontal = 11.dp, vertical = 8.dp)
        ) {
            Text(
                "> ${s.line()}",
                color = if (s.statusIsError) Color(0xFFFCA5A5) else glow,
                fontSize = 12.sp,
                fontFamily = if (s.isFa) null else DexSkinFonts.mono,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier
                .defaultMinSize(minWidth = 88.dp, minHeight = 50.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xFF062C12))
                .border(1.5.dp, glow, RoundedCornerShape(8.dp))
                .clickable(role = Role.Button, onClick = a.onChat)
                .padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            DexIconChat(size = 16.dp, tint = glow)
            Spacer(Modifier.width(6.dp))
            Text(if (s.isFa) "فرمان" else "CMD", color = glow, fontSize = 12.sp, fontWeight = FontWeight.Bold, fontFamily = if (s.isFa) null else DexSkinFonts.mono)
        }
    }

    // Matrix 4 terminal actions
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        ShowcaseCareButton(if (s.isFa) "غذا" else "Feed", Color(0xFF031408), glow, textColor = softGreen) {
            ShowcaseCareEngine.perform(ctx, ShowcaseCareAction.FEED, s.isFa, a.onTriggerReaction)
            careNonce++
        }
        ShowcaseCareButton(if (s.isFa) "بازی" else "Play", Color(0xFF031408), green, textColor = softGreen) {
            ShowcaseCareEngine.perform(ctx, ShowcaseCareAction.PLAY, s.isFa, a.onTriggerReaction)
            careNonce++
        }
        ShowcaseCareButton(if (s.isFa) "مرتب" else "Groom", Color(0xFF031408), glow, textColor = softGreen) {
            ShowcaseCareEngine.perform(ctx, ShowcaseCareAction.GROOM, s.isFa, a.onTriggerReaction)
            careNonce++
        }
        ShowcaseCareButton(if (s.isFa) "خواب" else "Nap", Color(0xFF031408), softGreen, textColor = softGreen) {
            ShowcaseCareEngine.perform(ctx, ShowcaseCareAction.NAP, s.isFa, a.onTriggerReaction)
            careNonce++
        }
    }
}
