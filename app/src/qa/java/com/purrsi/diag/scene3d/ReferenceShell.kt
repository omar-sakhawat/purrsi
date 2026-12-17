package com.purrsi.diag.scene3d

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.purrsi.ui.DexIconGrid
import com.purrsi.ui.DexIconSettings

/** Full-bleed illustrated scene, QA-only. Cat is a separate layer in six studies. */
@Composable
fun ReferenceBackdrop(theme: String) {
    val context = LocalContext.current
    val image = remember(context, theme) {
        val path = if (theme == "ocean") "blink/ocean-backdrop.png" else "theme2d/$theme.jpg"
        context.assets.open(path).use { requireNotNull(BitmapFactory.decodeStream(it)).asImageBitmap() }
    }
    Box(Modifier.fillMaxSize().background(Color(0xFF09111B))) {
        Image(image, contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0x99020B15), Color.Transparent, Color(0xDD020813)))))
    }
}

/** The original quick actions remain accessible from the menu. */
@Composable
fun ReferenceHeader(theme: String, isFa: Boolean, hasKey: Boolean, onSettings: () -> Unit, onStudio: () -> Unit,
                    onSearch: () -> Unit, onClipboard: () -> Unit, onIsland: () -> Unit, onFloating: () -> Unit) {
    var menu by remember { mutableStateOf(false) }
    val brandColor = when (theme) {
        "cyber" -> Color(0xFFF2A0FF)
        "sakura" -> Color(0xFFFFDBEB)
        "synthwave" -> Color(0xFFFF77C9)
        "arcade" -> Color(0xFFFFD6F2)
        else -> Color.White
    }
    Row(Modifier.fillMaxWidth().heightIn(min = 68.dp), verticalAlignment = Alignment.CenterVertically) {
        Box {
            Box(Modifier.size(48.dp).clip(CircleShape).background(Color(0x99112236))
                .border(1.dp, Color(0x88D9F4FF), CircleShape)
                .semantics { contentDescription = if (isFa) "منو" else "Menu" }
                .clickable(role = Role.Button) { menu = true }, contentAlignment = Alignment.Center) {
                DexIconGrid(size = 20.dp, tint = Color.White)
            }
            DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                DropdownMenuItem(text = { Text(if (isFa) "استودیو و تم‌ها" else "Studio and themes") }, onClick = { menu = false; onStudio() })
                DropdownMenuItem(text = { Text(if (isFa) "جستجو" else "Search") }, onClick = { menu = false; onSearch() })
                DropdownMenuItem(text = { Text(if (isFa) "کلیپ‌بورد" else "Clipboard") }, onClick = { menu = false; onClipboard() })
                DropdownMenuItem(text = { Text(if (isFa) "جزیره" else "Island") }, onClick = { menu = false; onIsland() })
                DropdownMenuItem(text = { Text(if (isFa) "پرسی روی صفحه" else "Floating Purrsi") }, onClick = { menu = false; onFloating() })
            }
        }
        Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Purrsi", color = brandColor, fontSize = 38.sp,
                    fontFamily = FontFamily.Cursive, fontWeight = FontWeight.Bold, maxLines = 1,
                    style = androidx.compose.ui.text.TextStyle(shadow = androidx.compose.ui.graphics.Shadow(
                        color = brandColor.copy(alpha = .75f), blurRadius = if (theme == "cyber" || theme == "synthwave") 16f else 4f)))
                if (theme == "sakura") Text("✿  SAKURA NIGHT  ✿", color = brandColor, fontSize = 9.sp,
                    fontWeight = FontWeight.Bold, maxLines = 1)
                if (theme == "synthwave") Text(if (isFa) "همراه مجازی تو" else "your virtual companion",
                    color = Color.White, fontSize = 9.sp, maxLines = 1)
            }
        }
        Box(Modifier.size(48.dp).clip(CircleShape).background(Color(0x99112236))
            .border(1.dp, Color(0x88D9F4FF), CircleShape)
            .semantics { contentDescription = if (isFa) "تنظیمات" else "Settings" }
            .clickable(role = Role.Button, onClick = onSettings), contentAlignment = Alignment.Center) {
            DexIconSettings(size = 20.dp, tint = Color.White)
            if (!hasKey) Box(Modifier.align(Alignment.TopEnd).size(9.dp).clip(CircleShape).background(Color(0xFFFF698C))
                .semantics { contentDescription = if (isFa) "کلید گفتگو تنظیم نشده؛ تنظیمات را باز کنید" else "Chat key not configured; open settings" })
        }
    }
}

/** Five real destinations; labels never imply unavailable game or shop features. */
@Composable
fun ReferenceDock(theme: String, isFa: Boolean, voiceRunning: Boolean,
                  onHome: () -> Unit, onChat: () -> Unit, onMic: () -> Unit,
                  onCare: () -> Unit, onStudio: () -> Unit) {
    val accent = when (theme) {
        "cyber", "synthwave" -> Color(0xFFF18BFD)
        "sakura" -> Color(0xFFFFAFD1)
        "arcade" -> Color(0xFFFFC261)
        "glass" -> Color(0xFFC9C0FF)
        "gold", "noir" -> Color(0xFFF1D27C)
        "matrix" -> Color(0xFF7CF9A8)
        "ember" -> Color(0xFFFFB77D)
        "brutal" -> Color(0xFFFFD54F)
        "nothing" -> Color(0xFFFF9297)
        else -> Color(0xFF8FEFFF)
    }
    val glassDock = theme == "glass"
    val dockInk = if (glassDock) Color(0xFF4A427A) else Color.White
    val dockAccent = if (glassDock) Color(0xFF7255D3) else accent
    Row(Modifier.fillMaxWidth().clip(androidx.compose.foundation.shape.RoundedCornerShape(28.dp))
        .background(if (glassDock) Color(0xEADDD9F8) else Color(0xD5091229)).border(1.dp, accent.copy(alpha = .5f), androidx.compose.foundation.shape.RoundedCornerShape(28.dp))
        .padding(horizontal = 3.dp, vertical = 4.dp), horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically) {
        DockItem(if (isFa) "خانه" else "Home", dockAccent, onHome, Modifier.weight(1f)) { com.purrsi.ui.DexIconGrid(size = 20.dp, tint = it) }
        DockItem(if (isFa) "گفتگو" else "Chat", dockInk, onChat, Modifier.weight(1f)) { com.purrsi.ui.DexIconChat(size = 20.dp, tint = it) }
        DockItem(if (voiceRunning) (if (isFa) "توقف" else "Stop") else (if (isFa) "صدا" else "Voice"), dockAccent, onMic, Modifier.weight(1f)) {
            if (voiceRunning) com.purrsi.ui.DexIconStop(size = 24.dp, tint = it) else com.purrsi.ui.DexIconMic(size = 24.dp, tint = it)
        }
        DockItem(if (isFa) "مراقبت" else "Care", dockInk, onCare, Modifier.weight(1f)) { com.purrsi.ui.DexIconHeart(size = 20.dp, tint = it) }
        DockItem(if (isFa) "ظاهر" else "Style", dockInk, onStudio, Modifier.weight(1f)) { com.purrsi.ui.DexIconSparkle(size = 20.dp, tint = it) }
    }
}

@Composable
private fun DockItem(label: String, color: Color, action: () -> Unit, modifier: Modifier, icon: @Composable (Color) -> Unit) {
    Column(modifier.heightIn(min = 50.dp).clip(androidx.compose.foundation.shape.RoundedCornerShape(20.dp))
        .clickable(role = Role.Button, onClick = action), horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center) {
        icon(color)
        Spacer(Modifier.height(2.dp))
        Text(label, color = color, fontSize = 10.sp, maxLines = 1, fontWeight = FontWeight.Medium)
    }
}
