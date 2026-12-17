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
    BoxWithConstraints(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().padding(4.dp),
            horizontalAlignment = Alignment.CenterHorizontally) {
            BoxWithConstraints(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.BottomCenter) {
                val catSize = minOf(maxWidth * 0.96f, maxHeight * 1.23f)
                Box(Modifier.offset(y = 26.dp)) { sprite(catSize) }
            }
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                InfoCard(if (s.isFa) "انرژی" else "Energy", "${s.energy.coerceIn(0, 100)}%", Modifier.weight(1f), onPetCard, s.energy)
                InfoCard(if (s.isFa) "حال پرسی" else "Mood", s.mood, Modifier.weight(1f), onPetCard)
            }
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ActionPill(if (s.isFa) "گفتگو" else "Chat", if (s.isFa) "با پرسی صحبت کن" else "Talk with Purrsi", Modifier.weight(1f), Color(0xFF1253B0), false, a.onChat)
                ActionPill(if (s.isFa) "مراقبت" else "Care", if (s.isFa) "مراقبت از پرسی" else "Care for Purrsi", Modifier.weight(1f), Color(0xFF078F9B), true, onPetCard)
            }
        }
    }
}

@Composable
private fun InfoCard(title: String, value: String, modifier: Modifier, action: () -> Unit, progress: Int? = null) {
    Column(modifier.clip(RoundedCornerShape(16.dp)).background(Color(0xCF06243B))
        .border(1.dp, Color(0x886FB7DC), RoundedCornerShape(16.dp)).clickable(onClick = action)
        .padding(horizontal = 12.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(title, color = Color(0xFFBDE9F7), fontSize = 12.sp, maxLines = 1)
        Text(value, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold,
            maxLines = 1, overflow = TextOverflow.Ellipsis)
        if (progress != null) {
            Box(Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(50)).background(Color.White.copy(alpha = .15f))) {
                Box(Modifier.fillMaxWidth(progress.coerceIn(0, 100) / 100f).height(5.dp).background(Color(0xFF82EFB2)))
            }
        }
    }
}

@Composable
private fun ActionPill(label: String, detail: String, modifier: Modifier, color: Color, care: Boolean, action: () -> Unit) {
    Box(modifier.heightIn(min = 56.dp).clip(RoundedCornerShape(50)).background(
        androidx.compose.ui.graphics.Brush.verticalGradient(listOf(color.copy(alpha = .82f), color)))
        .border(1.dp, Color(0xAA8BE4FF), RoundedCornerShape(50)).clickable(onClick = action), contentAlignment = Alignment.Center) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
            Box(Modifier.size(34.dp).clip(androidx.compose.foundation.shape.CircleShape)
                .background(Color.White.copy(alpha = .13f)).border(1.dp, Color.White.copy(alpha = .25f), androidx.compose.foundation.shape.CircleShape),
                contentAlignment = Alignment.Center) {
                if (care) com.purrsi.ui.DexIconHeart(size = 20.dp, tint = Color.White)
                else com.purrsi.ui.DexIconChat(size = 20.dp, tint = Color.White)
            }
            Spacer(Modifier.width(7.dp))
            Column {
                Text(label, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp, maxLines = 1)
                Text(detail, color = Color(0xFFCEE8F7), fontSize = 9.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}
