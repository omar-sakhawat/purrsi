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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
import com.purrsi.data.PurrsiPreferences
import com.purrsi.feature.pet.DexPetDay
import com.purrsi.feature.pet.DexPetIdentity
import com.purrsi.ui.DexBidi
import com.purrsi.ui.DexIconBolt
import com.purrsi.ui.DexIconChat
import com.purrsi.ui.DexIconCheck
import com.purrsi.ui.DexIconHeart
import com.purrsi.ui.DexIconPaw

@Composable
internal fun ColumnScope.CyberShowcaseHome(
    s: DexHomeState,
    a: DexHomeActions,
    sprite: @Composable (Dp) -> Unit,
    onOpenPetCard: () -> Unit,
    scrollableMode: Boolean
) {
    val ctx = LocalContext.current
    var careNonce by remember { mutableIntStateOf(0) }
    val id = remember(careNonce, s.bondPoints, s.level) { DexPetIdentity.get(ctx) }
    val day = remember(careNonce, s.focusRemainingSecs) { DexPetDay.today(ctx) }
    val notes = remember(careNonce) { runCatching { PurrsiPreferences.getQuickNotes(ctx) }.getOrDefault(emptyList()) }
    val rewardReady = remember(careNonce) { ShowcaseCareEngine.isDailyRewardReady(ctx) }
    val countdown = rememberMidnightCountdown()

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .weight(1f)
                .defaultMinSize(minHeight = 56.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFF120C29).copy(alpha = 0.82f))
                .border(1.dp, Color(0xFF38BDF8).copy(alpha = 0.50f), RoundedCornerShape(16.dp))
                .clickable(role = Role.Button, onClick = onOpenPetCard)
                .padding(horizontal = 10.dp, vertical = 7.dp)
        ) {
            PurrsiMiniAvatar(38.dp, Color(0xFF38BDF8))
            Spacer(Modifier.width(9.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        if (s.isFa) "پرسی " else "Purrsi ",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        if (s.isFa) "سطح ${DexBidi.num(s.level, true)}" else "Level ${s.level}",
                        color = Color(0xFF67E8F9),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Spacer(Modifier.height(4.dp))
                HudProgressBar(
                    progress = (id.care % 100) / 100f,
                    brush = Brush.horizontalGradient(listOf(Color(0xFF22D3EE), Color(0xFFD946EF))),
                    height = 5.dp
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    if (s.isFa) "${DexBidi.num(id.care, true)} / ${DexBidi.num(((id.care / 100) + 1) * 100, true)} XP"
                    else "${id.care} / ${((id.care / 100) + 1) * 100} XP",
                    color = Color(0xFFC4B5FD),
                    fontSize = 11.sp,
                    maxLines = 1
                )
            }
        }
        Spacer(Modifier.width(8.dp))
        Column(verticalArrangement = Arrangement.spacedBy(5.dp), horizontalAlignment = Alignment.End) {
            CurrencyChip(
                value = if (s.isFa) DexBidi.num(id.coins, true) else "${id.coins}",
                borderColor = Color(0xFFA855F7).copy(alpha = 0.65f),
                showPlus = true,
                onClick = onOpenPetCard
            ) { DexIconDiamond(14.dp, Color(0xFFE879F9)) }
            CurrencyChip(
                value = if (s.isFa) DexBidi.num(s.bondPoints, true) else "${s.bondPoints}",
                borderColor = Color(0xFF38BDF8).copy(alpha = 0.65f),
                showPlus = true,
                onClick = onOpenPetCard
            ) { DexIconBolt(size = 14.dp, tint = Color(0xFF38BDF8)) }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (scrollableMode) Modifier.height(265.dp) else Modifier.weight(1f))
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.align(Alignment.TopStart).widthIn(max = 136.dp)
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(5.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(CutCornerShape(topEnd = 14.dp, bottomStart = 14.dp))
                    .background(Color(0xFF0E132B).copy(alpha = 0.78f))
                    .border(1.dp, Color(0xFF38BDF8).copy(alpha = 0.45f), CutCornerShape(topEnd = 14.dp, bottomStart = 14.dp))
                    .clickable(role = Role.Button, onClick = onOpenPetCard)
                    .padding(9.dp)
            ) {
                Text(
                    if (s.isFa) "حالت: ${s.mood}" else "Mood · ${s.mood}",
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                HudProgressBar(s.moodJoy / 100f, Brush.horizontalGradient(listOf(Color(0xFF4ADE80), Color(0xFF22D3EE))), height = 5.dp)
                Text(
                    if (s.isFa) "انرژی ${DexBidi.num(s.energy, true)}٪" else "Energy ${s.energy}%",
                    color = Color(0xFFBAE6FD),
                    fontSize = 11.sp,
                    maxLines = 1
                )
                HudProgressBar(s.energy / 100f, Brush.horizontalGradient(listOf(Color(0xFF38BDF8), Color(0xFFA855F7))), height = 5.dp)
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(3.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF0D0B22).copy(alpha = 0.78f))
                    .border(1.dp, Color(0xFFA855F7).copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                    .clickable(role = Role.Button) { a.onHubTab(0) }
                    .padding(8.dp)
            ) {
                Text(
                    if (s.isFa) "برنامه امروز" else "Today's Agenda",
                    color = Color(0xFFF0ABFC),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
                val rows = if (notes.isNotEmpty()) {
                    notes.take(3).map { it.text to it.done }
                } else {
                    listOf(
                        (if (s.isFa) "نوازش پرسی" else "Pet Purrsi") to (day.petsToday > 0),
                        (if (s.isFa) "گفتگوی صوتی" else "Voice Chat") to (day.voiceTurnsToday > 0),
                        (if (s.isFa) "تمرکز روزانه" else "Focus Run") to (day.focusMinutesToday > 0)
                    )
                }
                rows.forEach { (title, done) ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "› $title",
                            color = Color.White.copy(alpha = if (done) 0.72f else 0.92f),
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        if (done) DexIconCheck(size = 11.dp, tint = Color(0xFF34D399))
                    }
                }
            }
        }

        Box(modifier = Modifier.align(Alignment.BottomCenter).padding(top = 18.dp)) {
            sprite(if (DexSkinState.referenceCatArt) (if (scrollableMode) 205.dp else 236.dp) else if (scrollableMode) 168.dp else 190.dp)
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(bottom = 12.dp)
                .widthIn(min = 86.dp, max = 104.dp)
                .defaultMinSize(minHeight = 48.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xFF1A0F36).copy(alpha = 0.84f))
                .border(1.dp, if (rewardReady) Color(0xFFF0ABFC) else Color(0xFFA855F7).copy(alpha = 0.55f), RoundedCornerShape(14.dp))
                .clickable(role = Role.Button) {
                    ShowcaseCareEngine.perform(ctx, ShowcaseCareAction.SURPRISE, s.isFa, a.onTriggerReaction)
                    careNonce++
                }
                .padding(horizontal = 8.dp, vertical = 8.dp)
        ) {
            Text(
                if (s.isFa) "جایزه روزانه" else "Daily Gift",
                color = Color(0xFFF5D0FE),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
            Spacer(Modifier.height(4.dp))
            DexIconGift(24.dp, if (rewardReady) Color(0xFF38BDF8) else Color(0xFFC084FC))
            Spacer(Modifier.height(4.dp))
            Text(
                if (rewardReady) (if (s.isFa) "دریافت کن!" else "Claim!") else countdown,
                color = if (rewardReady) Color(0xFF67E8F9) else Color.White,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
        }
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(18.dp))
                .background(Color(0xFF100C28).copy(alpha = 0.84f))
                .border(1.dp, Color(0xFF38BDF8).copy(alpha = 0.45f), RoundedCornerShape(18.dp))
                .clickable(role = Role.Button, onClick = a.onStudio)
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(24.dp).clip(CircleShape).background(Color(0xFFA855F7))
                ) { DexIconPaw(size = 13.dp, tint = Color.White) }
                Spacer(Modifier.width(8.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        if (s.isFa) "پرسی" else "Purrsi",
                        color = Color(0xFFF0ABFC),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    val greeting = if (s.isFa) "سلام دوست من! آماده‌ای برای یه ماجراجویی باحال؟ "
                                   else "Hey there, human! Ready for some fun adventures? "
                    val line = s.speech?.takeIf { it.isNotBlank() } ?: greeting
                    Text(
                        line,
                        color = if (s.statusIsError) Color(0xFFFCA5A5) else Color.White,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Spacer(Modifier.height(5.dp))
            CyberWaveStrip(s.amplitude, s.live)
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier
                .defaultMinSize(minWidth = 88.dp, minHeight = 56.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(Brush.horizontalGradient(listOf(Color(0xFF9333EA), Color(0xFF6366F1))))
                .border(1.dp, Color(0xFFF0ABFC).copy(alpha = 0.65f), RoundedCornerShape(18.dp))
                .clickable(role = Role.Button, onClick = a.onChat)
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            DexIconChat(size = 18.dp, tint = Color.White)
            Spacer(Modifier.width(6.dp))
            Text(if (s.isFa) "گفتگو" else "Chat", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        }
    }

    Row(horizontalArrangement = Arrangement.spacedBy(7.dp), modifier = Modifier.fillMaxWidth()) {
        ShowcaseCareButton(if (s.isFa) "غذا" else "Feed", Color(0xFF14112E), Color(0xFF38BDF8)) {
            ShowcaseCareEngine.perform(ctx, ShowcaseCareAction.FEED, s.isFa, a.onTriggerReaction)
            careNonce++
        }
        ShowcaseCareButton(if (s.isFa) "بازی" else "Play", Color(0xFF14112E), Color(0xFFF472B6)) {
            ShowcaseCareEngine.perform(ctx, ShowcaseCareAction.PLAY, s.isFa, a.onTriggerReaction)
            careNonce++
        }
        ShowcaseCareButton(if (s.isFa) "مرتب" else "Groom", Color(0xFF14112E), Color(0xFFC084FC)) {
            ShowcaseCareEngine.perform(ctx, ShowcaseCareAction.GROOM, s.isFa, a.onTriggerReaction)
            careNonce++
        }
        ShowcaseCareButton(
            if (s.isFa) "لباس" else "Outfit",
            Color(0xFF14112E),
            Color(0xFF67E8F9),
            customIcon = { DexIconOutfit(18.dp, Color(0xFF67E8F9)) },
            onClick = a.onStudio
        )
        ShowcaseCareButton(if (s.isFa) "خواب" else "Sleep", Color(0xFF14112E), Color(0xFFA78BFA)) {
            ShowcaseCareEngine.perform(ctx, ShowcaseCareAction.NAP, s.isFa, a.onTriggerReaction)
            careNonce++
        }
    }
}

@Composable
internal fun ColumnScope.SynthwaveShowcaseHome(
    s: DexHomeState,
    a: DexHomeActions,
    sprite: @Composable (Dp) -> Unit,
    onOpenPetCard: () -> Unit,
    scrollableMode: Boolean
) {
    val ctx = LocalContext.current
    var careNonce by remember { mutableIntStateOf(0) }
    val id = remember(careNonce, s.bondPoints, s.level) { DexPetIdentity.get(ctx) }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .defaultMinSize(minHeight = 48.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(Color(0xFF1F0838).copy(alpha = 0.80f))
                .border(1.dp, Color(0xFFF472B6).copy(alpha = 0.55f), RoundedCornerShape(22.dp))
                .clickable(role = Role.Button, onClick = onOpenPetCard)
                .padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
            PurrsiMiniAvatar(32.dp, Color(0xFFF472B6))
            Spacer(Modifier.width(8.dp))
            Column {
                Text(
                    if (s.isFa) "سطح ${DexBidi.num(s.level, true)}" else "Level ${s.level}",
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
                Text("${id.care} XP", color = Color(0xFFF9A8D4), fontSize = 11.sp)
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(5.dp), horizontalAlignment = Alignment.End) {
            CurrencyChip(
                value = if (s.isFa) DexBidi.num(id.coins, true) else "${id.coins}",
                borderColor = Color(0xFF38BDF8).copy(alpha = 0.65f),
                onClick = onOpenPetCard
            ) { DexIconDiamond(13.dp, Color(0xFF38BDF8)) }
            CurrencyChip(
                value = if (s.isFa) "${DexBidi.num(s.energy, true)}٪" else "${s.energy}%",
                borderColor = Color(0xFFFBBF24).copy(alpha = 0.65f),
                onClick = onOpenPetCard
            ) { DexIconBolt(size = 13.dp, tint = Color(0xFFFBBF24)) }
        }
    }

    BoxWithConstraints(
        contentAlignment = Alignment.BottomCenter,
        modifier = Modifier
            .fillMaxWidth()
            .then(if (scrollableMode) Modifier.height(235.dp) else Modifier.weight(1f))
            .padding(bottom = 4.dp)
    ) {
        // Fit the artwork into the available stage without covering the cards on small screens.
        val referenceSize = minOf(maxWidth * 0.80f, maxHeight * 0.98f)
        sprite(if (DexSkinState.referenceCatArt) referenceSize else if (scrollableMode) 174.dp else 196.dp)
    }

    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .defaultMinSize(minHeight = 84.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(Color(0xFF1A0630).copy(alpha = 0.84f))
                .border(1.dp, Color(0xFFEC4899).copy(alpha = 0.60f), RoundedCornerShape(18.dp))
                .clickable(role = Role.Button, onClick = onOpenPetCard)
                .padding(11.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(if (s.isFa) "حال و هوا" else "Mood", color = Color(0xFFF9A8D4), fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                DexIconCatFace(18.dp, Color(0xFFF472B6))
            }
            Spacer(Modifier.height(3.dp))
            Text(s.mood, color = Color(0xFFF472B6), fontSize = 17.sp, fontWeight = FontWeight.Black, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(
                s.speech?.takeIf { it.isNotBlank() } ?: if (s.isFa) "پرسی سرحال و آماده بازیه!" else "Feeling joyful & playful!",
                color = Color.White.copy(alpha = 0.82f),
                fontSize = 11.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .defaultMinSize(minHeight = 84.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(Color(0xFF1A0630).copy(alpha = 0.84f))
                .border(1.dp, Color(0xFFF59E0B).copy(alpha = 0.60f), RoundedCornerShape(18.dp))
                .clickable(role = Role.Button, onClick = a.onFocus)
                .padding(11.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(if (s.isFa) "انرژی" else "Energy", color = Color(0xFFFDE68A), fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                DexIconBolt(size = 16.dp, tint = Color(0xFFFBBF24))
            }
            Spacer(Modifier.height(3.dp))
            Text(
                if (s.isFa) "${DexBidi.num(s.energy, true)}٪" else if (s.energy >= 70) "High" else "${s.energy}%",
                color = Color(0xFFFBBF24),
                fontSize = 17.sp,
                fontWeight = FontWeight.Black,
                maxLines = 1
            )
            Text(
                if (s.isFa) "آماده ماجراجویی نئونی!" else "Ready for fun & adventure!",
                color = Color.White.copy(alpha = 0.82f),
                fontSize = 11.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }

    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Color(0xFF18062D).copy(alpha = 0.88f))
            .border(1.dp, Color(0xFFEC4899).copy(alpha = 0.45f), RoundedCornerShape(20.dp))
            .padding(6.dp)
    ) {
        ShowcaseCareButton(
            if (s.isFa) "گفتگو" else "Chat",
            Color(0xFF280B46),
            Color(0xFFF472B6),
            customIcon = { DexIconChat(size = 18.dp, tint = Color(0xFFF472B6)) },
            onClick = a.onChat
        )
        ShowcaseCareButton(if (s.isFa) "بازی" else "Play", Color(0xFF280B46), Color(0xFFC084FC)) {
            ShowcaseCareEngine.perform(ctx, ShowcaseCareAction.PLAY, s.isFa, a.onTriggerReaction)
            careNonce++
        }
        ShowcaseCareButton(if (s.isFa) "مرتب" else "Groom", Color(0xFF280B46), Color(0xFF38BDF8)) {
            ShowcaseCareEngine.perform(ctx, ShowcaseCareAction.GROOM, s.isFa, a.onTriggerReaction)
            careNonce++
        }
        ShowcaseCareButton(if (s.isFa) "غذا" else "Feed", Color(0xFF280B46), Color(0xFFFBBF24)) {
            ShowcaseCareEngine.perform(ctx, ShowcaseCareAction.FEED, s.isFa, a.onTriggerReaction)
            careNonce++
        }
    }
}

@Composable
internal fun ColumnScope.ArcadeShowcaseHome(
    s: DexHomeState,
    a: DexHomeActions,
    sprite: @Composable (Dp) -> Unit,
    onOpenPetCard: () -> Unit,
    scrollableMode: Boolean
) {
    val ctx = LocalContext.current
    var careNonce by remember { mutableIntStateOf(0) }
    val id = remember(careNonce, s.bondPoints, s.level) { DexPetIdentity.get(ctx) }

    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
        Column(
            verticalArrangement = Arrangement.spacedBy(5.dp),
            modifier = Modifier
                .weight(1.15f)
                .clip(RoundedCornerShape(18.dp))
                .background(Color(0xFF1D1044).copy(alpha = 0.86f))
                .border(1.5.dp, Color(0xFF7C3AED).copy(alpha = 0.65f), RoundedCornerShape(18.dp))
                .clickable(role = Role.Button, onClick = onOpenPetCard)
                .padding(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    DexIconBolt(size = 13.dp, tint = Color(0xFFFDE047))
                    Spacer(Modifier.width(4.dp))
                    Text(if (s.isFa) "انرژی" else "Energy", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
                Text("${s.energy}/100", color = Color(0xFF7DD3FC), fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
            HudProgressBar(s.energy / 100f, Brush.horizontalGradient(listOf(Color(0xFF38BDF8), Color(0xFF60A5FA))), height = 6.dp)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Text(
                    if (s.isFa) "XP سطح ${DexBidi.num(s.level, true)}" else "XP Lvl ${s.level}",
                    color = Color(0xFFC4B5FD),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
                Text("${id.care % 100}/100", color = Color(0xFFF9A8D4), fontSize = 11.sp)
            }
            HudProgressBar(s.xpProgress / 100f, Brush.horizontalGradient(listOf(Color(0xFFEC4899), Color(0xFFF472B6))), height = 6.dp)
        }

        Column(
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .weight(0.95f)
                .clip(RoundedCornerShape(18.dp))
                .background(Color(0xFF1D1044).copy(alpha = 0.86f))
                .border(1.5.dp, Color(0xFFF472B6).copy(alpha = 0.65f), RoundedCornerShape(18.dp))
                .clickable(role = Role.Button, onClick = onOpenPetCard)
                .padding(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(28.dp).clip(CircleShape).background(Color(0xFFEC4899).copy(alpha = 0.25f))
                ) { DexIconHeart(size = 16.dp, tint = Color(0xFFF472B6)) }
                Spacer(Modifier.width(7.dp))
                Column {
                    Text(if (s.isFa) "حال و هوا" else "Mood", color = Color(0xFFC4B5FD), fontSize = 11.sp)
                    Text(s.mood, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth()) {
                val filled = ((s.moodJoy * 5 + 50) / 100).coerceIn(1, 5)
                for (i in 0 until 5) {
                    Box(
                        Modifier
                            .weight(1f)
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(
                                if (i < filled) {
                                    if (i < 3) Color(0xFFF472B6) else Color(0xFFFBBF24)
                                } else Color.White.copy(alpha = 0.16f)
                            )
                    )
                }
            }
        }
    }

    Box(
        contentAlignment = Alignment.BottomCenter,
        modifier = Modifier
            .fillMaxWidth()
            .then(if (scrollableMode) Modifier.height(240.dp) else Modifier.weight(1f))
            .padding(bottom = 6.dp)
    ) {
        Box(Modifier.offset(y = if (DexSkinState.referenceCatArt && !scrollableMode) (-24).dp else 0.dp)) {
            sprite(if (DexSkinState.referenceCatArt) (if (scrollableMode) 210.dp else 240.dp) else if (scrollableMode) 176.dp else 202.dp)
        }
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .weight(1f)
                .defaultMinSize(minHeight = 56.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(Brush.verticalGradient(listOf(Color(0xFF3B82F6), Color(0xFF1D4ED8))))
                .border(1.5.dp, Color(0xFF93C5FD), RoundedCornerShape(18.dp))
                .clickable(role = Role.Button, onClick = a.onChat)
                .padding(horizontal = 10.dp, vertical = 8.dp)
        ) {
            DexIconChat(size = 18.dp, tint = Color.White)
            Spacer(Modifier.width(7.dp))
            Column {
                Text(if (s.isFa) "گفتگو" else "Chat", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Black, maxLines = 1)
                Text(if (s.isFa) "چت با پرسی" else "Talk now", color = Color(0xFFDBEAFE), fontSize = 11.sp, maxLines = 1)
            }
        }

        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        if (s.voiceRunning) listOf(Color(0xFF34D399), Color(0xFF059669))
                        else listOf(Color(0xFFFDE047), Color(0xFFD97706))
                    )
                )
                .border(3.dp, Color.White.copy(alpha = 0.75f), CircleShape)
                .semantics { contentDescription = if (s.isFa) "صحبت و بازی" else "Voice & Play"; role = Role.Button }
                .clickable(role = Role.Button) {
                    ShowcaseCareEngine.perform(ctx, ShowcaseCareAction.PLAY, s.isFa, a.onTriggerReaction)
                    careNonce++
                    a.onMic()
                }
        ) {
            DexIconPaw(size = 26.dp, tint = Color(0xFF451A03))
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .weight(1f)
                .defaultMinSize(minHeight = 56.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(Brush.verticalGradient(listOf(Color(0xFFEC4899), Color(0xFFBE185D))))
                .border(1.5.dp, Color(0xFFFBCFE8), RoundedCornerShape(18.dp))
                .clickable(role = Role.Button) {
                    ShowcaseCareEngine.perform(ctx, ShowcaseCareAction.FEED, s.isFa, a.onTriggerReaction)
                    careNonce++
                    onOpenPetCard()
                }
                .padding(horizontal = 10.dp, vertical = 8.dp)
        ) {
            DexIconHeart(size = 18.dp, tint = Color.White)
            Spacer(Modifier.width(7.dp))
            Column {
                Text(if (s.isFa) "مراقبت" else "Care", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Black, maxLines = 1)
                Text(if (s.isFa) "غذا و بازی" else "Feed & Play", color = Color(0xFFFCE7F3), fontSize = 11.sp, maxLines = 1)
            }
        }
    }
}
