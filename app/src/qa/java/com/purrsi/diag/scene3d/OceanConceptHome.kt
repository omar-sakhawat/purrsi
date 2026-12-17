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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.purrsi.ui.skin.DexHomeActions
import com.purrsi.ui.skin.DexHomeState

/** Reference-inspired, offline 2D prototype; QA build only, not the final 3D scene. */
@Composable
fun OceanConceptHome(s: DexHomeState, a: DexHomeActions, sprite: @Composable (Dp) -> Unit, onPetCard: () -> Unit) {
    val context = LocalContext.current
    val backdrop = remember(context) {
        context.assets.open("blink/ocean-backdrop.png").use { requireNotNull(BitmapFactory.decodeStream(it)).asImageBitmap() }
    }
    BoxWithConstraints(Modifier.fillMaxSize().clip(RoundedCornerShape(22.dp)).background(Color(0xFF031829))) {
        Image(backdrop, contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        Column(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Transparent, Color(0x99001425)))).padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally) {
            BoxWithConstraints(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.BottomCenter) {
                val catSize = minOf(maxWidth * 0.96f, maxHeight * 1.23f)
                sprite(catSize)
            }
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                InfoCard(if (s.isFa) "انرژی" else "Energy", "${s.energy.coerceIn(0, 100)}%", Modifier.weight(1f), onPetCard)
                InfoCard(if (s.isFa) "حال پرسی" else "Mood", s.mood, Modifier.weight(1f), onPetCard)
            }
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ActionPill(if (s.isFa) "گفتگو" else "Chat", Modifier.weight(1f), Color(0xFF1253B0), a.onChat)
                ActionPill(if (s.isFa) "مراقبت" else "Care", Modifier.weight(1f), Color(0xFF078F9B), onPetCard)
            }
        }
    }
}

@Composable
private fun InfoCard(title: String, value: String, modifier: Modifier, action: () -> Unit) {
    Column(modifier.clip(RoundedCornerShape(16.dp)).background(Color(0xCF06243B))
        .border(1.dp, Color(0x886FB7DC), RoundedCornerShape(16.dp)).clickable(onClick = action)
        .padding(horizontal = 12.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(title, color = Color(0xFFBDE9F7), fontSize = 12.sp, maxLines = 1)
        Text(value, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold,
            maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun ActionPill(label: String, modifier: Modifier, color: Color, action: () -> Unit) {
    Box(modifier.heightIn(min = 48.dp).clip(RoundedCornerShape(50)).background(color)
        .border(1.dp, Color(0xAA8BE4FF), RoundedCornerShape(50)).clickable(onClick = action), contentAlignment = Alignment.Center) {
        Text(label, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp, maxLines = 1)
    }
}
