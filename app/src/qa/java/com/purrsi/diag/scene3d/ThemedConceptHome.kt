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
    val backdrop = remember(context, theme) {
        context.assets.open("theme2d/$theme.jpg").use { requireNotNull(BitmapFactory.decodeStream(it)).asImageBitmap() }
    }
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
    BoxWithConstraints(Modifier.fillMaxSize().clip(RoundedCornerShape(18.dp)).background(panel)) {
        Image(backdrop, contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        Column(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Transparent, Color(0x99070617)))).padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally) {
            // Unlike a single recoloured template, the cards move per reference: glass
            // floats at the top, Sakura uses a single calm banner, cyber uses an ID card,
            // arcade shows energy and mood at top, and synthwave uses the bottom cards.
            when (theme) {
                "glass", "arcade" -> Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StudyCard(if (s.isFa) "حال پرسی" else "Mood", s.mood, ink, panel, accent, Modifier.weight(1f), onPetCard)
                    StudyCard(if (s.isFa) "انرژی" else "Energy", "${s.energy.coerceIn(0,100)}%", ink, panel, accent, Modifier.weight(1f), onPetCard)
                }
                "sakura" -> StudyCard(if (s.isFa) "پرسی" else "Purrsi", s.statusLabel, ink, panel, accent,
                    Modifier.fillMaxWidth(0.75f), onPetCard)
                "cyber" -> StudyCard(if (s.isFa) "پرسی" else "Purrsi", (if (s.isFa) "سطح " else "Level ") + s.level,
                    ink, panel, accent, Modifier.fillMaxWidth(0.6f).align(Alignment.Start), onPetCard)
            }
            BoxWithConstraints(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.BottomCenter) {
                val catSize = minOf(maxWidth * 0.98f, maxHeight * 1.23f)
                if (bakedScene) {
                    Box(Modifier.graphicsLayer { alpha = 0f }) { sprite(catSize) }
                } else {
                    sprite(catSize)
                }
            }
            if (theme == "cyber" || theme == "synthwave" || bakedScene) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StudyCard(if (s.isFa) "حال پرسی" else "Mood", s.mood, ink, panel, accent, Modifier.weight(1f), onPetCard)
                    StudyCard(if (s.isFa) "انرژی" else "Energy", "${s.energy.coerceIn(0,100)}%", ink, panel, accent, Modifier.weight(1f), onPetCard)
                }
                Spacer(Modifier.height(8.dp))
            }
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StudyAction(if (s.isFa) "گفتگو" else "Chat", Modifier.weight(1f), accent, a.onChat)
                StudyAction(if (s.isFa) "مراقبت" else "Care", Modifier.weight(1f), accent, onPetCard)
            }
        }
    }
}

@Composable
private fun StudyCard(title: String, value: String, ink: Color, panel: Color, accent: Color, modifier: Modifier, action: () -> Unit) {
    Column(modifier.clip(RoundedCornerShape(16.dp)).background(panel)
        .border(1.dp, accent.copy(alpha = .6f), RoundedCornerShape(16.dp)).clickable(onClick = action)
        .padding(horizontal = 12.dp, vertical = 7.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(title, color = ink.copy(alpha = .8f), fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(value, color = ink, fontSize = 16.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun StudyAction(label: String, modifier: Modifier, accent: Color, action: () -> Unit) {
    Box(modifier.heightIn(min = 48.dp).clip(RoundedCornerShape(20.dp)).background(Color(0xDD101328))
        .border(1.dp, accent, RoundedCornerShape(20.dp)).clickable(onClick = action), contentAlignment = Alignment.Center) {
        Text(label, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp, maxLines = 1)
    }
}
