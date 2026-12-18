package com.purrsi.ui.skin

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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.purrsi.ui.DexBidi
import com.purrsi.ui.DexIconBolt
import com.purrsi.ui.DexIconChat
import com.purrsi.ui.DexIconHeart
import com.purrsi.ui.DexIconPaw
import com.purrsi.ui.DexIconSparkle

@Composable
internal fun ColumnScope.NothingShowcaseHome(
    s: DexHomeState,
    a: DexHomeActions,
    sprite: @Composable (Dp) -> Unit,
    onOpenPetCard: () -> Unit,
    scrollableMode: Boolean
) {
    val ctx = LocalContext.current
    var careNonce by remember { mutableIntStateOf(0) }
    val coral = Color(0xFFFF4D4D)
    val clock = rememberClockText()

    // Signature dot-matrix clock widget + monochrome status widget
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Color(0xFF0E0E11).copy(alpha = 0.90f))
            .border(1.dp, Color(0xFF2D2D34), RoundedCornerShape(20.dp))
            .clickable(role = Role.Button, onClick = onOpenPetCard)
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            DotMatrixText(clock, 4.dp, Color.White, Color(0xFF232328))
            Spacer(Modifier.width(8.dp))
            Box(Modifier.size(7.dp).clip(CircleShape).background(coral))
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(
                if (s.isFa) "سطح ${DexBidi.num(s.level, true)} · ${s.energy}٪" else "LV.${s.level} · ${s.energy}%",
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = if (s.isFa) null else DexSkinFonts.mono
            )
            Text(s.mood, color = Color(0xFFA1A1AA), fontSize = 11.sp, maxLines = 1)
        }
    }

    // Center Purrsi over perspective dot grid
    Box(
        contentAlignment = Alignment.BottomCenter,
        modifier = Modifier
            .fillMaxWidth()
            .then(if (scrollableMode) Modifier.height(235.dp) else Modifier.weight(1f))
            .padding(bottom = 4.dp)
    ) {
        sprite(if (scrollableMode) 174.dp else 198.dp)
    }

    // Minimalist white-on-black pill telemetry + red live indicator + Chat
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .weight(1f)
                .defaultMinSize(minHeight = 50.dp)
                .clip(RoundedCornerShape(50))
                .background(Color(0xFF121215).copy(alpha = 0.92f))
                .border(1.dp, Color(0xFF34343B), RoundedCornerShape(50))
                .clickable(role = Role.Button, onClick = a.onStudio)
                .padding(horizontal = 14.dp, vertical = 8.dp)
        ) {
            Box(Modifier.size(8.dp).clip(CircleShape).background(if (s.live) coral else Color.White))
            Spacer(Modifier.width(9.dp))
            Text(
                s.line(),
                color = if (s.statusIsError) coral else Color.White,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier
                .defaultMinSize(minWidth = 88.dp, minHeight = 50.dp)
                .clip(RoundedCornerShape(50))
                .background(Color.White)
                .clickable(role = Role.Button, onClick = a.onChat)
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            DexIconChat(size = 16.dp, tint = Color.Black)
            Spacer(Modifier.width(6.dp))
            Text(if (s.isFa) "گفتگو" else "CHAT", color = Color.Black, fontSize = 12.sp, fontWeight = FontWeight.Black)
        }
    }

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        ShowcaseCareButton(if (s.isFa) "غذا" else "Feed", Color(0xFF141418), Color.White) {
            ShowcaseCareEngine.perform(ctx, ShowcaseCareAction.FEED, s.isFa, a.onTriggerReaction)
            careNonce++
        }
        ShowcaseCareButton(if (s.isFa) "نوازش" else "Pet", Color(0xFF141418), coral) {
            ShowcaseCareEngine.perform(ctx, ShowcaseCareAction.PET, s.isFa, a.onTriggerReaction)
            careNonce++
        }
        ShowcaseCareButton(if (s.isFa) "بازی" else "Play", Color(0xFF141418), Color.White) {
            ShowcaseCareEngine.perform(ctx, ShowcaseCareAction.PLAY, s.isFa, a.onTriggerReaction)
            careNonce++
        }
        ShowcaseCareButton(if (s.isFa) "چرت" else "Nap", Color(0xFF141418), Color(0xFFD4D4D8)) {
            ShowcaseCareEngine.perform(ctx, ShowcaseCareAction.NAP, s.isFa, a.onTriggerReaction)
            careNonce++
        }
    }
}

@Composable
internal fun ColumnScope.BrutalShowcaseHome(
    s: DexHomeState,
    a: DexHomeActions,
    sprite: @Composable (Dp) -> Unit,
    onOpenPetCard: () -> Unit,
    scrollableMode: Boolean
) {
    val ctx = LocalContext.current
    var careNonce by remember { mutableIntStateOf(0) }
    val yellow = Color(0xFFFFD23F)
    val pink = Color(0xFFFF6B9D)
    val lime = Color(0xFFB8FF3C)

    // Bold neo-brutalist sticker stat cards (black ink on crisp bright stickers)
    Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxWidth().padding(end = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .brutalBox(yellow, radius = 16.dp, offset = 4.dp)
                .clickable(role = Role.Button, onClick = onOpenPetCard)
                .padding(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                DexIconBolt(size = 14.dp, tint = Ink)
                Spacer(Modifier.width(4.dp))
                Text(if (s.isFa) "انرژی" else "ENERGY", color = Ink, fontSize = 11.sp, fontWeight = FontWeight.Black)
            }
            Text(
                if (s.isFa) "${DexBidi.num(s.energy, true)}٪" else "${s.energy}%",
                color = Ink,
                fontSize = 18.sp,
                fontWeight = FontWeight.Black
            )
            HudProgressBar(s.energy / 100f, Brush.horizontalGradient(listOf(Ink, Color(0xFFDC4832))), track = Color.White, height = 5.dp)
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .brutalBox(pink, radius = 16.dp, offset = 4.dp)
                .clickable(role = Role.Button, onClick = onOpenPetCard)
                .padding(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                DexIconHeart(size = 14.dp, tint = Ink)
                Spacer(Modifier.width(4.dp))
                Text(if (s.isFa) "حال و هوا" else "MOOD", color = Ink, fontSize = 11.sp, fontWeight = FontWeight.Black)
            }
            Text(
                s.mood,
                color = Ink,
                fontSize = 16.sp,
                fontWeight = FontWeight.Black,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                if (s.isFa) "سطح ${DexBidi.num(s.level, true)}" else "LV.${s.level}",
                color = Ink,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }

    // Center Purrsi against geometric Memphis skyline
    Box(
        contentAlignment = Alignment.BottomCenter,
        modifier = Modifier
            .fillMaxWidth()
            .then(if (scrollableMode) Modifier.height(225.dp) else Modifier.weight(1f))
            .padding(bottom = 4.dp)
    ) {
        sprite(if (scrollableMode) 170.dp else 192.dp)
    }

    // Speech sticker + Bold Chat CTA
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxWidth().padding(end = 4.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .weight(1f)
                .defaultMinSize(minHeight = 50.dp)
                .brutalBox(Color.White, radius = 16.dp, offset = 4.dp)
                .clickable(role = Role.Button, onClick = a.onStudio)
                .padding(horizontal = 11.dp, vertical = 8.dp)
        ) {
            DexIconPaw(size = 15.dp, tint = Ink)
            Spacer(Modifier.width(7.dp))
            Text(
                s.line(),
                color = if (s.statusIsError) Color(0xFFB91C1C) else Ink,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier
                .defaultMinSize(minWidth = 88.dp, minHeight = 50.dp)
                .brutalBox(lime, radius = 16.dp, offset = 4.dp)
                .clickable(role = Role.Button, onClick = a.onChat)
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            DexIconChat(size = 17.dp, tint = Ink)
            Spacer(Modifier.width(5.dp))
            Text(if (s.isFa) "گفتگو" else "CHAT!", color = Ink, fontSize = 13.sp, fontWeight = FontWeight.Black)
        }
    }

    // High-contrast neo-brutalist care stickers (dark Ink text on light bright stickers)
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth().padding(end = 4.dp, bottom = 3.dp)
    ) {
        ShowcaseCareButton(if (s.isFa) "غذا" else "Feed", Color.White, Ink, textColor = Ink) {
            ShowcaseCareEngine.perform(ctx, ShowcaseCareAction.FEED, s.isFa, a.onTriggerReaction)
            careNonce++
        }
        ShowcaseCareButton(if (s.isFa) "بازی" else "Play", yellow, Ink, textColor = Ink) {
            ShowcaseCareEngine.perform(ctx, ShowcaseCareAction.PLAY, s.isFa, a.onTriggerReaction)
            careNonce++
        }
        ShowcaseCareButton(if (s.isFa) "نوازش" else "Pet", pink, Ink, textColor = Ink) {
            ShowcaseCareEngine.perform(ctx, ShowcaseCareAction.PET, s.isFa, a.onTriggerReaction)
            careNonce++
        }
        ShowcaseCareButton(if (s.isFa) "چرت" else "Nap", lime, Ink, textColor = Ink) {
            ShowcaseCareEngine.perform(ctx, ShowcaseCareAction.NAP, s.isFa, a.onTriggerReaction)
            careNonce++
        }
    }
}

@Composable
internal fun ColumnScope.GoldShowcaseHome(
    s: DexHomeState,
    a: DexHomeActions,
    sprite: @Composable (Dp) -> Unit,
    onOpenPetCard: () -> Unit,
    scrollableMode: Boolean
) {
    val ctx = LocalContext.current
    var careNonce by remember { mutableIntStateOf(0) }
    val gold = Color(0xFFE9C46A)
    val lightGold = Color(0xFFFDE68A)
    val velvetBg = Color(0xFF1C1406).copy(alpha = 0.90f)

    // Royal gilded telemetry cards (dark velvet card for crisp >10:1 readability over bright marble arch)
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(16.dp))
                .background(velvetBg)
                .border(1.dp, gold.copy(alpha = 0.72f), RoundedCornerShape(16.dp))
                .clickable(role = Role.Button, onClick = onOpenPetCard)
                .padding(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                DexIconSparkle(size = 13.dp, tint = lightGold)
                Spacer(Modifier.width(5.dp))
                Text(if (s.isFa) "شکوه و پیوند" else "ROYAL BOND", color = lightGold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(4.dp))
            Text(
                if (s.isFa) "سطح ${DexBidi.num(s.level, true)} · ${DexBidi.num(s.bondPoints, true)}" else "LV.${s.level} · ${s.bondPoints} pts",
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
            Spacer(Modifier.height(5.dp))
            HudProgressBar(s.xpProgress / 100f, Brush.horizontalGradient(listOf(Color(0xFFB08D57), lightGold)), height = 5.dp)
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(16.dp))
                .background(velvetBg)
                .border(1.dp, gold.copy(alpha = 0.72f), RoundedCornerShape(16.dp))
                .clickable(role = Role.Button, onClick = a.onFocus)
                .padding(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                DexIconBolt(size = 13.dp, tint = lightGold)
                Spacer(Modifier.width(5.dp))
                Text(if (s.isFa) "نشاط و انرژی" else "VITALITY", color = lightGold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(4.dp))
            Text(
                if (s.isFa) "${DexBidi.num(s.energy, true)}٪ · ${s.mood}" else "${s.energy}% · ${s.mood}",
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(5.dp))
            HudProgressBar(s.energy / 100f, Brush.horizontalGradient(listOf(gold, Color(0xFFFFF1C1))), height = 5.dp)
        }
    }

    // Center Purrsi perched atop the ivory-gold velvet cushion pedestal
    Box(
        contentAlignment = Alignment.BottomCenter,
        modifier = Modifier
            .fillMaxWidth()
            .then(if (scrollableMode) Modifier.height(235.dp) else Modifier.weight(1f))
            .padding(bottom = 4.dp)
    ) {
        sprite(if (scrollableMode) 174.dp else 198.dp)
    }

    // Gilded speech bar + Chat CTA
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .weight(1f)
                .defaultMinSize(minHeight = 52.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(velvetBg)
                .border(1.dp, gold.copy(alpha = 0.65f), RoundedCornerShape(16.dp))
                .clickable(role = Role.Button, onClick = a.onStudio)
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            DexIconPaw(size = 15.dp, tint = lightGold)
            Spacer(Modifier.width(7.dp))
            Text(
                s.line(),
                color = if (s.statusIsError) Color(0xFFFCA5A5) else Color(0xFFFFF8E7),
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
                .clip(RoundedCornerShape(16.dp))
                .background(Brush.horizontalGradient(listOf(Color(0xFFD4AF37), Color(0xFFF4D58D))))
                .border(1.dp, Color.White.copy(alpha = 0.70f), RoundedCornerShape(16.dp))
                .clickable(role = Role.Button, onClick = a.onChat)
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            DexIconChat(size = 17.dp, tint = Color(0xFF1C1406))
            Spacer(Modifier.width(6.dp))
            Text(if (s.isFa) "گفتگو" else "Chat", color = Color(0xFF1C1406), fontSize = 13.sp, fontWeight = FontWeight.Black)
        }
    }

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        ShowcaseCareButton(if (s.isFa) "غذا" else "Feed", Color(0xFF211708), lightGold) {
            ShowcaseCareEngine.perform(ctx, ShowcaseCareAction.FEED, s.isFa, a.onTriggerReaction)
            careNonce++
        }
        ShowcaseCareButton(if (s.isFa) "مرتب" else "Groom", Color(0xFF211708), gold) {
            ShowcaseCareEngine.perform(ctx, ShowcaseCareAction.GROOM, s.isFa, a.onTriggerReaction)
            careNonce++
        }
        ShowcaseCareButton(if (s.isFa) "نوازش" else "Pet", Color(0xFF211708), lightGold) {
            ShowcaseCareEngine.perform(ctx, ShowcaseCareAction.PET, s.isFa, a.onTriggerReaction)
            careNonce++
        }
        ShowcaseCareButton(if (s.isFa) "چرت" else "Nap", Color(0xFF211708), gold) {
            ShowcaseCareEngine.perform(ctx, ShowcaseCareAction.NAP, s.isFa, a.onTriggerReaction)
            careNonce++
        }
    }
}

@Composable
internal fun ColumnScope.NoirShowcaseHome(
    s: DexHomeState,
    a: DexHomeActions,
    sprite: @Composable (Dp) -> Unit,
    onOpenPetCard: () -> Unit,
    scrollableMode: Boolean
) {
    val ctx = LocalContext.current
    var careNonce by remember { mutableIntStateOf(0) }
    val brass = Color(0xFFC9A154)
    val cream = Color(0xFFF3EFE6)
    val slateCard = Color(0xFF110F12).copy(alpha = 0.90f)

    // Quiet editorial black-and-brass study cards
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(14.dp))
                .background(slateCard)
                .border(1.dp, brass.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                .clickable(role = Role.Button, onClick = onOpenPetCard)
                .padding(11.dp)
        ) {
            Text(
                if (s.isFa) "حالت" else "TEMPERAMENT",
                color = brass,
                fontSize = 11.sp,
                fontFamily = if (s.isFa) null else FontFamily.Serif
            )
            Spacer(Modifier.height(3.dp))
            Text(s.mood, color = cream, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(5.dp))
            HudProgressBar(s.moodJoy / 100f, Brush.horizontalGradient(listOf(brass, Color(0xFFE9C46A))), height = 4.dp)
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(14.dp))
                .background(slateCard)
                .border(1.dp, brass.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                .clickable(role = Role.Button, onClick = onOpenPetCard)
                .padding(11.dp)
        ) {
            Text(
                if (s.isFa) "انرژی و سطح" else "VITALITY",
                color = brass,
                fontSize = 11.sp,
                fontFamily = if (s.isFa) null else FontFamily.Serif
            )
            Spacer(Modifier.height(3.dp))
            Text(
                if (s.isFa) "${DexBidi.num(s.energy, true)}٪ · سطح ${DexBidi.num(s.level, true)}" else "${s.energy}% · Lv.${s.level}",
                color = cream,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
            Spacer(Modifier.height(5.dp))
            HudProgressBar(s.energy / 100f, Brush.horizontalGradient(listOf(Color(0xFFA78B54), brass)), height = 4.dp)
        }
    }

    // Center Purrsi beside warm brass study lamp
    Box(
        contentAlignment = Alignment.BottomCenter,
        modifier = Modifier
            .fillMaxWidth()
            .then(if (scrollableMode) Modifier.height(235.dp) else Modifier.weight(1f))
            .padding(bottom = 4.dp)
    ) {
        sprite(if (scrollableMode) 174.dp else 198.dp)
    }

    // Refined quote pill + Chat button
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .weight(1f)
                .defaultMinSize(minHeight = 52.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(slateCard)
                .border(1.dp, brass.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                .clickable(role = Role.Button, onClick = a.onStudio)
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Text(
                s.line(),
                color = if (s.statusIsError) Color(0xFFFCA5A5) else cream,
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
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xFF1F1B22))
                .border(1.dp, Color(0xFFE9C46A).copy(alpha = 0.70f), RoundedCornerShape(14.dp))
                .clickable(role = Role.Button, onClick = a.onChat)
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            DexIconChat(size = 17.dp, tint = Color(0xFFE9C46A))
            Spacer(Modifier.width(6.dp))
            Text(if (s.isFa) "گفتگو" else "Chat", color = cream, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        }
    }

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        ShowcaseCareButton(if (s.isFa) "نوازش" else "Pet", Color(0xFF141216), Color(0xFFE9C46A), textColor = cream) {
            ShowcaseCareEngine.perform(ctx, ShowcaseCareAction.PET, s.isFa, a.onTriggerReaction)
            careNonce++
        }
        ShowcaseCareButton(if (s.isFa) "غذا" else "Feed", Color(0xFF141216), brass, textColor = cream) {
            ShowcaseCareEngine.perform(ctx, ShowcaseCareAction.FEED, s.isFa, a.onTriggerReaction)
            careNonce++
        }
        ShowcaseCareButton(if (s.isFa) "بازی" else "Play", Color(0xFF141216), Color(0xFFE9C46A), textColor = cream) {
            ShowcaseCareEngine.perform(ctx, ShowcaseCareAction.PLAY, s.isFa, a.onTriggerReaction)
            careNonce++
        }
        ShowcaseCareButton(if (s.isFa) "چرت" else "Nap", Color(0xFF141216), brass, textColor = cream) {
            ShowcaseCareEngine.perform(ctx, ShowcaseCareAction.NAP, s.isFa, a.onTriggerReaction)
            careNonce++
        }
    }
}
