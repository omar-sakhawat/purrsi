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
fun ReferenceHeader(isFa: Boolean, onSettings: () -> Unit, onStudio: () -> Unit,
                    onSearch: () -> Unit, onClipboard: () -> Unit, onIsland: () -> Unit) {
    var menu by remember { mutableStateOf(false) }
    Row(Modifier.fillMaxWidth().heightIn(min = 52.dp), verticalAlignment = Alignment.CenterVertically) {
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
            }
        }
        Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
            Text(if (isFa) "پرسی" else "Purrsi", color = Color.White, fontSize = 28.sp,
                fontFamily = if (isFa) FontFamily.Default else FontFamily.Cursive, fontWeight = FontWeight.Bold, maxLines = 1)
        }
        Box(Modifier.size(48.dp).clip(CircleShape).background(Color(0x99112236))
            .border(1.dp, Color(0x88D9F4FF), CircleShape)
            .semantics { contentDescription = if (isFa) "تنظیمات" else "Settings" }
            .clickable(role = Role.Button, onClick = onSettings), contentAlignment = Alignment.Center) {
            DexIconSettings(size = 20.dp, tint = Color.White)
        }
    }
}
