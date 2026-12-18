package com.purrsi.ui.skin

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.purrsi.feature.pet.DexPetDay
import com.purrsi.feature.pet.DexPetIdentity
import com.purrsi.ui.DexBidi
import com.purrsi.ui.DexIconBolt
import com.purrsi.ui.DexIconChat
import com.purrsi.ui.DexIconHeart
import com.purrsi.ui.DexIconSparkle

@Composable
internal fun ColumnScope.SakuraShowcaseHome(
    s: DexHomeState,
    a: DexHomeActions,
    sprite: @Composable (Dp) -> Unit,
    onOpenPetCard: () -> Unit,
    scrollableMode: Boolean
) {
    val ctx = LocalContext.current
    var careNonce by remember { mutableIntStateOf(0) }
    val id = remember(careNonce, s.bondPoints, s.level) { DexPetIdentity.get(ctx) }
    val rewardReady = remember(careNonce) { ShowcaseCareEngine.isDailyRewardReady(ctx) }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth(0.88f)
            .clip(RoundedCornerShape(20.dp))
            .background(Color(0xFF281633).copy(alpha = 0.82f))
            .border(1.dp, Color(0xFFF9A8D4).copy(alpha = 0.38f), RoundedCornerShape(20.dp))
            .clickable(role = Role.Button, onClick = a.onStudio)
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(8.dp).clip(CircleShape).background(Color(0xFF34D399)))
            Spacer(Modifier.width(8.dp))
            val titleText = if (s.isFa) "پرسی آرام است · در حال لذت بردن از نسیم شکوفه‌ها"
                            else "Purrsi is calm - Enjoying the sakura breeze."
            Text(
                s.speech?.takeIf { it.isNotBlank() } ?: titleText,
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (scrollableMode) Modifier.height(255.dp) else Modifier.weight(1f))
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.align(Alignment.TopStart).widthIn(max = 126.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFF281633).copy(alpha = 0.74f))
                    .border(1.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(16.dp))
                    .clickable(role = Role.Button, onClick = onOpenPetCard)
                    .padding(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    DexIconBolt(size = 13.dp, tint = Color(0xFFFDE047))
                    Spacer(Modifier.width(4.dp))
                    Text(if (s.isFa) "انرژی" else "Energy", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
                Spacer(Modifier.height(5.dp))
                HudProgressBar(s.energy / 100f, Brush.horizontalGradient(listOf(Color(0xFF4ADE80), Color(0xFF34D399))), height = 5.dp)
                Spacer(Modifier.height(3.dp))
                Text(if (s.isFa) "${DexBidi.num(s.energy, true)} / ۱۰۰" else "${s.energy} / 100", color = Color(0xFFFCE7F3), fontSize = 11.sp)
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFF281633).copy(alpha = 0.74f))
                    .border(1.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(16.dp))
                    .clickable(role = Role.Button, onClick = onOpenPetCard)
                    .padding(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    DexIconHeart(size = 13.dp, tint = Color(0xFFF472B6))
                    Spacer(Modifier.width(4.dp))
                    Text(if (s.isFa) "حال و هوا" else "Mood", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
                Spacer(Modifier.height(5.dp))
                HudProgressBar(s.moodJoy / 100f, Brush.horizontalGradient(listOf(Color(0xFFF472B6), Color(0xFFF9A8D4))), height = 5.dp)
                Spacer(Modifier.height(3.dp))
                Text(s.mood, color = Color(0xFFFCE7F3), fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }

        Box(modifier = Modifier.align(Alignment.BottomCenter).padding(top = 16.dp)) {
            sprite(if (DexSkinState.referenceCatArt) (if (scrollableMode) 208.dp else 240.dp) else if (scrollableMode) 172.dp else 196.dp)
        }

        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.align(Alignment.TopEnd)
        ) {
            CircleLabelAction(
                label = if (s.isFa) "گفتگو" else "Chat",
                bg = Color(0xFF2B1839).copy(alpha = 0.80f),
                border = Color(0xFFC084FC).copy(alpha = 0.55f),
                onClick = a.onChat
            ) { DexIconChat(size = 20.dp, tint = Color(0xFFE9D5FF)) }
            CircleLabelAction(
                label = if (s.isFa) "غافلگیری" else "Surprise",
                bg = Color(0xFF2B1839).copy(alpha = 0.80f),
                border = if (rewardReady) Color(0xFFF472B6) else Color(0xFFF472B6).copy(alpha = 0.50f),
                onClick = {
                    ShowcaseCareEngine.perform(ctx, ShowcaseCareAction.SURPRISE, s.isFa, a.onTriggerReaction)
                    careNonce++
                }
            ) { DexIconGift(20.dp, Color(0xFFF9A8D4)) }
        }
    }

    Row(horizontalArrangement = Arrangement.spacedBy(7.dp), modifier = Modifier.fillMaxWidth()) {
        ShowcaseCareButton(if (s.isFa) "نوازش" else "Pet", Color(0xFF2A1936), Color(0xFFF472B6)) {
            ShowcaseCareEngine.perform(ctx, ShowcaseCareAction.PET, s.isFa, a.onTriggerReaction)
            careNonce++
        }
        ShowcaseCareButton(if (s.isFa) "مرتب" else "Groom", Color(0xFF2A1936), Color(0xFFC084FC)) {
            ShowcaseCareEngine.perform(ctx, ShowcaseCareAction.GROOM, s.isFa, a.onTriggerReaction)
            careNonce++
        }
        ShowcaseCareButton(if (s.isFa) "غذا" else "Feed", Color(0xFF3E2252), Color(0xFFE9D5FF), highlighted = true) {
            ShowcaseCareEngine.perform(ctx, ShowcaseCareAction.FEED, s.isFa, a.onTriggerReaction)
            careNonce++
        }
        ShowcaseCareButton(if (s.isFa) "بازی" else "Play", Color(0xFF2A1936), Color(0xFFF9A8D4)) {
            ShowcaseCareEngine.perform(ctx, ShowcaseCareAction.PLAY, s.isFa, a.onTriggerReaction)
            careNonce++
        }
        ShowcaseCareButton(if (s.isFa) "چرت" else "Nap", Color(0xFF2A1936), Color(0xFFA78BFA)) {
            ShowcaseCareEngine.perform(ctx, ShowcaseCareAction.NAP, s.isFa, a.onTriggerReaction)
            careNonce++
        }
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 56.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(Color(0xFF261533).copy(alpha = 0.82f))
            .border(1.dp, Color(0xFFF472B6).copy(alpha = 0.35f), RoundedCornerShape(22.dp))
            .clickable(role = Role.Button, onClick = onOpenPetCard)
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(Brush.radialGradient(listOf(Color(0xFFF9A8D4), Color(0xFFDB2777))))
        ) {
            Text(
                if (s.isFa) " ${DexBidi.num(s.level, true)}" else " ${s.level}",
                color = Color.White,
                fontSize = 11.sp,
                fontWeight = FontWeight.Black
            )
        }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Text(
                    if (s.isFa) "سطح دوستی · ${id.stage.label(true)}" else "Bond Level · ${id.stage.label(false)}",
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f).padding(end = 6.dp)
                )
                Text(
                    if (s.isFa) "${DexBidi.num(id.care, true)} / ${DexBidi.num(((id.care / 100) + 1) * 100, true)}"
                    else "${id.care} / ${((id.care / 100) + 1) * 100}",
                    color = Color(0xFFFBCFE8),
                    fontSize = 11.sp,
                    maxLines = 1
                )
            }
            Spacer(Modifier.height(5.dp))
            HudProgressBar(s.xpProgress / 100f, Brush.horizontalGradient(listOf(Color(0xFFEC4899), Color(0xFFF9A8D4))), height = 6.dp)
        }
        Spacer(Modifier.width(8.dp))
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(22.dp)
                .clip(CircleShape)
                .border(1.dp, Color(0xFFFBCFE8).copy(alpha = 0.5f), CircleShape)
        ) {
            Text("i", color = Color(0xFFFBCFE8), fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
internal fun ColumnScope.OceanShowcaseHome(
    s: DexHomeState,
    a: DexHomeActions,
    sprite: @Composable (Dp) -> Unit,
    onOpenPetCard: () -> Unit,
    scrollableMode: Boolean
) {
    val ctx = LocalContext.current

    if (!s.speech.isNullOrBlank() || s.live || s.statusIsError) {
        Text(
            s.line(),
            color = if (s.statusIsError) Color(0xFFFCA5A5) else Color.White,
            fontSize = 12.sp,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(Color(0xFF06253E).copy(alpha = 0.78f))
                .border(1.dp, Color(0xFF38BDF8).copy(alpha = 0.55f), RoundedCornerShape(50))
                .padding(horizontal = 14.dp, vertical = 6.dp)
        )
    }

    BoxWithConstraints(
        contentAlignment = Alignment.BottomCenter,
        modifier = Modifier
            .fillMaxWidth()
            .then(if (scrollableMode) Modifier.height(240.dp) else Modifier.weight(1f))
            .padding(bottom = 6.dp)
    ) {
        val referenceSize = minOf(maxWidth * .91f, maxHeight * .95f)
        sprite(if (DexSkinState.referenceCatArt) referenceSize else if (scrollableMode) 182.dp else 204.dp)
    }

    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .defaultMinSize(minHeight = 90.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(Color(0xFF072B47).copy(alpha = 0.76f))
                .border(1.dp, Color(0xFF7DD3FC).copy(alpha = 0.40f), RoundedCornerShape(22.dp))
                .clickable(role = Role.Button, onClick = onOpenPetCard)
                .padding(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                DexIconBolt(size = 14.dp, tint = Color(0xFF4ADE80))
                Spacer(Modifier.width(5.dp))
                Text(if (s.isFa) "انرژی" else "Energy", color = Color(0xFFBAE6FD), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
            Spacer(Modifier.height(4.dp))
            Text(
                if (s.isFa) "${DexBidi.num(s.energy, true)}٪" else "${s.energy}%",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Black
            )
            Spacer(Modifier.height(5.dp))
            HudProgressBar(s.energy / 100f, Brush.horizontalGradient(listOf(Color(0xFF22C55E), Color(0xFF86EFAC))), height = 6.dp)
            Spacer(Modifier.height(4.dp))
            Text(
                if (s.isFa) "پرانرژی و آماده!" else "Full of life!",
                color = Color(0xFFBAE6FD).copy(alpha = 0.85f),
                fontSize = 11.sp,
                maxLines = 1
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .defaultMinSize(minHeight = 90.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(Color(0xFF072B47).copy(alpha = 0.76f))
                .border(1.dp, Color(0xFF7DD3FC).copy(alpha = 0.40f), RoundedCornerShape(22.dp))
                .clickable(role = Role.Button, onClick = onOpenPetCard)
                .padding(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                DexIconHeart(size = 14.dp, tint = Color(0xFF60A5FA))
                Spacer(Modifier.width(5.dp))
                Text(if (s.isFa) "حال و هوا" else "Mood", color = Color(0xFFBAE6FD), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
            Spacer(Modifier.height(4.dp))
            Text(
                s.mood,
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Black,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(5.dp))
            HudProgressBar(s.moodJoy / 100f, Brush.horizontalGradient(listOf(Color(0xFF2563EB), Color(0xFF38BDF8))), height = 6.dp)
            Spacer(Modifier.height(4.dp))
            Text(
                if (s.isFa) "خوشحال و خرخرکنان!" else "Purring with joy!",
                color = Color(0xFFBAE6FD).copy(alpha = 0.85f),
                fontSize = 11.sp,
                maxLines = 1
            )
        }
    }

    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
        OceanActionCapsule(
            title = if (s.isFa) "گفتگو" else "Chat",
            subtitle = if (s.isFa) "صحبت با پرسی" else "Talk with Purrsi",
            gradient = listOf(Color(0xFF2563EB), Color(0xFF1D4ED8)),
            border = Color(0xFF93C5FD),
            onClick = a.onChat
        ) { DexIconChat(size = 18.dp, tint = Color.White) }
        OceanActionCapsule(
            title = if (s.isFa) "مراقبت" else "Care",
            subtitle = if (s.isFa) "غذا، بازی و نوازش" else "Feed, play & more",
            gradient = listOf(Color(0xFF06B6D4), Color(0xFF0E7490)),
            border = Color(0xFFA5F3FC),
            onClick = {
                ShowcaseCareEngine.perform(ctx, ShowcaseCareAction.PET, s.isFa, a.onTriggerReaction)
                onOpenPetCard()
            }
        ) { DexIconHeart(size = 18.dp, tint = Color.White) }
    }
}

@Composable
private fun RowScope.OceanActionCapsule(
    title: String,
    subtitle: String,
    gradient: List<Color>,
    border: Color,
    onClick: () -> Unit,
    icon: @Composable () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .weight(1f)
            .defaultMinSize(minHeight = 56.dp)
            .clip(RoundedCornerShape(50))
            .background(Brush.horizontalGradient(gradient))
            .border(1.dp, border.copy(alpha = 0.70f), RoundedCornerShape(50))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(34.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.22f))
        ) { icon() }
        Spacer(Modifier.width(8.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1)
            Text(subtitle, color = Color.White.copy(alpha = 0.85f), fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
internal fun ColumnScope.GlassShowcaseHome(
    s: DexHomeState,
    a: DexHomeActions,
    sprite: @Composable (Dp) -> Unit,
    onOpenPetCard: () -> Unit,
    scrollableMode: Boolean
) {
    val ctx = LocalContext.current
    val day = remember(s.focusRemainingSecs, s.bondPoints) { DexPetDay.today(ctx) }
    val id = remember(s.bondPoints, s.level) { DexPetIdentity.get(ctx) }
    val ink = Color(0xFF2E2A4A)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (scrollableMode) Modifier.height(280.dp) else Modifier.weight(1f))
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.TopStart)
                .widthIn(min = 106.dp, max = 128.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(Color.White.copy(alpha = 0.68f))
                .border(1.5.dp, Color.White.copy(alpha = 0.90f), RoundedCornerShape(20.dp))
                .clickable(role = Role.Button, onClick = onOpenPetCard)
                .padding(10.dp)
        ) {
            Text(if (s.isFa) "حال و هوا" else "Mood", color = ink.copy(alpha = 0.72f), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(3.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                DexIconHeart(size = 14.dp, tint = Color(0xFFEC4899))
                Spacer(Modifier.width(5.dp))
                Text(s.mood, color = ink, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Spacer(Modifier.height(5.dp))
            HudProgressBar(
                s.moodJoy / 100f,
                Brush.horizontalGradient(listOf(Color(0xFF6366F1), Color(0xFFA855F7))),
                track = Color(0xFFCBD5E1).copy(alpha = 0.65f),
                height = 5.dp
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .widthIn(min = 106.dp, max = 128.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(Color.White.copy(alpha = 0.68f))
                .border(1.5.dp, Color.White.copy(alpha = 0.90f), RoundedCornerShape(20.dp))
                .clickable(role = Role.Button, onClick = a.onFocus)
                .padding(10.dp)
        ) {
            Text(if (s.isFa) "انرژی" else "Energy", color = ink.copy(alpha = 0.72f), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(3.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                DexIconBolt(size = 15.dp, tint = Color(0xFFF59E0B))
                Spacer(Modifier.width(4.dp))
                Text(if (s.isFa) "${DexBidi.num(s.energy, true)}٪" else "${s.energy}%", color = ink, fontSize = 15.sp, fontWeight = FontWeight.Black)
            }
            Spacer(Modifier.height(5.dp))
            HudProgressBar(
                s.energy / 100f,
                Brush.horizontalGradient(listOf(Color(0xFF10B981), Color(0xFF2DD4BF))),
                track = Color(0xFFCBD5E1).copy(alpha = 0.65f),
                height = 5.dp
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(top = 8.dp)
                .widthIn(max = 124.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(Color.White.copy(alpha = 0.64f))
                .border(1.2.dp, Color.White.copy(alpha = 0.88f), RoundedCornerShape(18.dp))
                .clickable(role = Role.Button) { a.onHubTab(0) }
                .padding(horizontal = 9.dp, vertical = 7.dp)
        ) {
            DexIconFlame(15.dp, Color(0xFF6366F1))
            Spacer(Modifier.width(5.dp))
            Column {
                Text(if (s.isFa) "زنجیره روزانه" else "Daily Streak", color = ink.copy(alpha = 0.72f), fontSize = 11.sp, maxLines = 1)
                Text(
                    if (s.isFa) "${DexBidi.num(day.streakDays, true)} روز" else "${day.streakDays} days",
                    color = ink,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(top = 8.dp)
                .widthIn(max = 124.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(Color.White.copy(alpha = 0.64f))
                .border(1.2.dp, Color.White.copy(alpha = 0.88f), RoundedCornerShape(18.dp))
                .clickable(role = Role.Button, onClick = onOpenPetCard)
                .padding(horizontal = 9.dp, vertical = 7.dp)
        ) {
            DexIconSparkle(size = 15.dp, tint = Color(0xFFF59E0B))
            Spacer(Modifier.width(5.dp))
            Text(
                if (s.isFa) id.stage.label(true) else "Achievements",
                color = ink,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Box(
            contentAlignment = Alignment.BottomCenter,
            modifier = Modifier.align(Alignment.BottomCenter)
                .offset(y = if (DexSkinState.referenceCatArt && !scrollableMode) (-48).dp else 0.dp)
                .padding(top = 32.dp)
        ) {
            sprite(if (DexSkinState.referenceCatArt) (if (scrollableMode) 210.dp else 240.dp) else if (scrollableMode) 174.dp else 198.dp)
        }
    }

    if (!s.speech.isNullOrBlank() || s.live || s.statusIsError) {
        Text(
            s.line(),
            color = if (s.statusIsError) Color(0xFFB91C1C) else ink,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(Color.White.copy(alpha = 0.78f))
                .border(1.dp, Color.White, RoundedCornerShape(50))
                .padding(horizontal = 14.dp, vertical = 6.dp)
        )
    }

    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier
                .weight(1f)
                .defaultMinSize(minHeight = 56.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.78f), Color(0xFFE0E7FF).copy(alpha = 0.62f))))
                .border(1.5.dp, Color.White.copy(alpha = 0.92f), RoundedCornerShape(24.dp))
                .clickable(role = Role.Button, onClick = a.onChat)
                .padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            DexIconChat(size = 18.dp, tint = Color(0xFF4F46E5))
            Spacer(Modifier.width(7.dp))
            Text(
                if (s.isFa) "گفتگو با پرسی" else "Chat with Purrsi",
                color = ink,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier
                .weight(1f)
                .defaultMinSize(minHeight = 56.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.78f), Color(0xFFE0E7FF).copy(alpha = 0.62f))))
                .border(1.5.dp, Color.White.copy(alpha = 0.92f), RoundedCornerShape(24.dp))
                .clickable(role = Role.Button) {
                    ShowcaseCareEngine.perform(ctx, ShowcaseCareAction.PET, s.isFa, a.onTriggerReaction)
                    onOpenPetCard()
                }
                .padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            DexIconHeart(size = 18.dp, tint = Color(0xFF7C3AED))
            Spacer(Modifier.width(7.dp))
            Text(
                if (s.isFa) "مراقبت و بازی" else "Care & Play",
                color = ink,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
