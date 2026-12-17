package com.purrsi.diag.scene3d

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.purrsi.ui.skin.DexHomeActions
import com.purrsi.ui.skin.DexHomeState

/** Separate 2D studies for the six reference-backed themes, not final designs. */
@Composable
fun ThemedConceptHome(theme: String, s: DexHomeState, a: DexHomeActions, sprite: @Composable (Dp) -> Unit, onPetCard: () -> Unit) {
    LaunchedEffect(theme) { android.util.Log.i("Purrsi2D", "ConceptHome rendered theme=$theme") }
    if (theme == "ocean") { OceanConceptHome(s, a, sprite, onPetCard); return }
    val context = LocalContext.current
    val bakedScene = theme in setOf("noir", "nothing", "brutal", "holo", "matrix", "ember", "gold")
    val glass = theme == "glass" || theme == "gold"
    val ink = if (glass) Color(0xFF292447) else Color.White
    val panel = if (glass) Color(0xDDE4E2FC) else Color(0xD40B1026)
    val defaultAccent = when (theme) {
        "cyber" -> Color(0xFFCA62F5)
        "sakura" -> Color(0xFFFF98C2)
        "arcade" -> Color(0xFFFF8BC9)
        "glass" -> Color(0xFF8A79E6)
        "noir", "gold" -> Color(0xFFCFAB57)
        "nothing" -> Color(0xFFFF656D)
        "brutal" -> Color(0xFFFFCA38)
        "holo" -> Color(0xFF58DFFF)
        "matrix" -> Color(0xFF38E88C)
        "ember" -> Color(0xFFFF9A56)
        else -> Color(0xFFFF68BA)
    }
    // When the user changed the current theme's stored highlight, respect it;
    // otherwise keep the reference-specific art direction. Body text stays fixed.
    val themeSkin = com.purrsi.ui.skin.DexSkin.fromId(theme)
    val livePalette = com.purrsi.ui.skin.DexSkinState.palette
    val selected = com.purrsi.ui.skin.ThemeAccentStore.get(context, themeSkin)
    val accent = if (selected == com.purrsi.ui.skin.ThemeAccentChoice.DEFAULT) defaultAccent else livePalette.accent
    Column(Modifier.fillMaxSize().padding(horizontal = 4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        when (theme) {
            "arcade" -> Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StudyCard(if (s.isFa) "حال پرسی" else "Mood", s.mood, ink, panel, accent, Modifier.weight(1f), onPetCard)
                StudyCard(if (s.isFa) "انرژی" else "Energy", "${s.energy.coerceIn(0,100)}%", ink, panel, accent, Modifier.weight(1f), onPetCard, s.energy)
            }
            "glass" -> Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                StudyCard(if (s.isFa) "حال پرسی" else "Mood", s.mood, ink, panel, accent, Modifier.fillMaxWidth(.38f), onPetCard)
                StudyCard(if (s.isFa) "انرژی" else "Energy", "${s.energy.coerceIn(0,100)}%", ink, panel, accent, Modifier.fillMaxWidth(.62f), onPetCard, s.energy)
            }
            "sakura" -> StudyCard(if (s.isFa) "پرسی" else "Purrsi", s.mood, ink, panel, accent,
                Modifier.fillMaxWidth(0.75f), onPetCard)
            "cyber", "synthwave" -> Box(Modifier.fillMaxWidth(), contentAlignment = AbsoluteAlignment.CenterLeft) {
                val avatar = remember(context, theme) {
                    context.assets.open("theme2d/cat-$theme.webp").use { requireNotNull(BitmapFactory.decodeStream(it)).asImageBitmap() }
                }
                Row(Modifier.fillMaxWidth(.54f).clip(RoundedCornerShape(22.dp)).background(panel)
                    .border(1.dp, accent.copy(alpha = .7f), RoundedCornerShape(22.dp)).clickable(onClick = onPetCard)
                    .padding(horizontal = 8.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Image(avatar, contentDescription = null, modifier = Modifier.size(48.dp)
                        .clip(androidx.compose.foundation.shape.CircleShape).border(1.dp, accent, androidx.compose.foundation.shape.CircleShape),
                        contentScale = ContentScale.Crop)
                    Spacer(Modifier.width(8.dp))
                    Column(Modifier.weight(1f)) {
                        Text(if (s.isFa) "پرسی" else "Purrsi", color = ink, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                        Text((if (s.isFa) "سطح " else "Level ") + s.level, color = ink.copy(alpha = .8f), fontSize = 11.sp, maxLines = 1)
                    }
                }
            }
        }
        BoxWithConstraints(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.BottomCenter) {
            val catSize = minOf(maxWidth * 0.98f, maxHeight * 1.23f)
            if (bakedScene) {
                Box(Modifier.graphicsLayer { alpha = 0f }) { sprite(catSize) }
            } else {
                sprite(catSize)
            }
            if (theme == "cyber" || theme == "sakura") {
                Column(Modifier.align(AbsoluteAlignment.TopLeft).widthIn(max = 112.dp).padding(top = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    StudyCard(if (s.isFa) "حال" else "Mood", s.mood, ink, panel, accent, Modifier.fillMaxWidth(), onPetCard)
                    StudyCard(if (s.isFa) "انرژی" else "Energy", "${s.energy.coerceIn(0,100)}%", ink, panel, accent,
                        Modifier.fillMaxWidth(), onPetCard, s.energy)
                }
                if (theme == "sakura") {
                    Column(Modifier.align(AbsoluteAlignment.TopRight).padding(top = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(Modifier.size(48.dp).clip(androidx.compose.foundation.shape.CircleShape)
                            .background(panel).border(1.dp, accent.copy(alpha = .7f), androidx.compose.foundation.shape.CircleShape)
                            .clickable(onClick = a.onChat), contentAlignment = Alignment.Center) {
                            com.purrsi.ui.DexIconChat(size = 22.dp, tint = accent)
                        }
                        Text(if (s.isFa) "گفتگو" else "Chat", color = ink, fontSize = 10.sp)
                    }
                }
            }
        }
        if (theme == "cyber") {
            Row(Modifier.fillMaxWidth().padding(bottom = 6.dp), horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically) {
                StudyCard(if (s.isFa) "پرسی" else "Purrsi", s.statusLabel, ink, panel, accent,
                    Modifier.weight(1f), a.onChat)
                Box(Modifier.size(50.dp).clip(RoundedCornerShape(16.dp)).background(panel)
                    .border(1.dp, accent, RoundedCornerShape(16.dp)).clickable(onClick = a.onChat), contentAlignment = Alignment.Center) {
                    com.purrsi.ui.DexIconChat(size = 24.dp, tint = accent)
                }
            }
        }
        if (theme == "synthwave" || bakedScene) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StudyCard(if (s.isFa) "حال پرسی" else "Mood", s.mood, ink, panel, accent, Modifier.weight(1f), onPetCard)
                StudyCard(if (s.isFa) "انرژی" else "Energy", "${s.energy.coerceIn(0,100)}%", ink, panel, accent, Modifier.weight(1f), onPetCard, s.energy)
            }
            Spacer(Modifier.height(6.dp))
        }
        if (theme == "cyber" || theme == "sakura" || theme == "synthwave") {
            ReferenceQuickActions(s.isFa, theme != "synthwave", accent, panel, onPetCard, a.onFocus, a.onStyle, a.onMic, a.onChat)
        } else {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                StudyAction(if (s.isFa) "گفتگو" else "Chat", Modifier.weight(1f), accent, a.onChat, glass, theme == "arcade", false)
                if (theme == "arcade") {
                    Box(Modifier.size(48.dp).clip(androidx.compose.foundation.shape.CircleShape)
                        .background(Color(0xFFB67927)).border(2.dp, Color(0xFFFFD58E), androidx.compose.foundation.shape.CircleShape)
                        .clickable(onClick = onPetCard), contentAlignment = Alignment.Center) {
                        com.purrsi.ui.DexIconPaw(size = 24.dp, tint = Color.White)
                    }
                }
                StudyAction(if (s.isFa) "مراقبت" else "Care", Modifier.weight(1f), accent, onPetCard, glass, theme == "arcade", true)
            }
        }
    }
}

@Composable
private fun StudyCard(title: String, value: String, ink: Color, panel: Color, accent: Color, modifier: Modifier, action: () -> Unit, progress: Int? = null) {
    Column(modifier.clip(RoundedCornerShape(16.dp)).background(panel)
        .border(1.dp, accent.copy(alpha = .6f), RoundedCornerShape(16.dp)).clickable(onClick = action)
        .padding(horizontal = 12.dp, vertical = 7.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(title, color = ink.copy(alpha = .8f), fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(value, color = ink, fontSize = 16.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
        if (progress != null) {
            Box(Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(50)).background(ink.copy(alpha = .16f))) {
                Box(Modifier.fillMaxWidth(progress.coerceIn(0, 100) / 100f).height(4.dp).background(accent))
            }
        }
    }
}

@Composable
private fun StudyAction(label: String, modifier: Modifier, accent: Color, action: () -> Unit, light: Boolean, arcade: Boolean, care: Boolean) {
    val bg = if (light) Color(0xE8E6E4FA) else if (arcade && care) Color(0xFFE24D9A) else if (arcade) Color(0xFF384AC2) else Color(0xDD101328)
    val fg = if (light) Color(0xFF292447) else Color.White
    Box(modifier.heightIn(min = 48.dp).clip(RoundedCornerShape(20.dp)).background(bg)
        .border(1.dp, accent, RoundedCornerShape(20.dp)).clickable(onClick = action), contentAlignment = Alignment.Center) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
            if (care) com.purrsi.ui.DexIconHeart(size = 21.dp, tint = fg) else com.purrsi.ui.DexIconChat(size = 21.dp, tint = fg)
            Spacer(Modifier.width(8.dp))
            Text(label, color = fg, fontWeight = FontWeight.Bold, fontSize = 15.sp, maxLines = 1)
        }
    }
}

@Composable
private fun ReferenceQuickActions(isFa: Boolean, fiveActions: Boolean, accent: Color, panel: Color, care: () -> Unit,
                                  focus: () -> Unit, style: () -> Unit, voice: () -> Unit, chat: () -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        if (fiveActions) CompactAction(if (isFa) "گفتگو" else "Chat", accent, panel, chat, Modifier.weight(1f)) { com.purrsi.ui.DexIconChat(size = 20.dp, tint = it) }
        CompactAction(if (isFa) "مراقبت" else "Care", accent, panel, care, Modifier.weight(1f)) { com.purrsi.ui.DexIconHeart(size = 20.dp, tint = it) }
        CompactAction(if (isFa) "تمرکز" else "Focus", accent, panel, focus, Modifier.weight(1f)) { com.purrsi.ui.DexIconClock(size = 20.dp, tint = it) }
        CompactAction(if (isFa) "ظاهر" else "Style", accent, panel, style, Modifier.weight(1f)) { com.purrsi.ui.DexIconSparkle(size = 20.dp, tint = it) }
        CompactAction(if (isFa) "صدا" else "Voice", accent, panel, voice, Modifier.weight(1f)) { com.purrsi.ui.DexIconMic(size = 20.dp, tint = it) }
    }
}

@Composable
private fun CompactAction(label: String, accent: Color, panel: Color, action: () -> Unit,
                          modifier: Modifier, icon: @Composable (Color) -> Unit) {
    Column(modifier.heightIn(min = 55.dp).clip(RoundedCornerShape(16.dp)).background(panel)
        .border(1.dp, accent.copy(alpha = .7f), RoundedCornerShape(16.dp)).clickable(onClick = action)
        .padding(vertical = 4.dp), horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center) {
        icon(accent)
        Text(label, color = Color.White, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}
