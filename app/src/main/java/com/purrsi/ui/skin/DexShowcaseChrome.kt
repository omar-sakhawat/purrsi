package com.purrsi.ui.skin

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.purrsi.feature.pet.DexPetIdentity
import com.purrsi.ui.DexBidi
import com.purrsi.ui.DexIconBell
import com.purrsi.ui.DexIconBolt
import com.purrsi.ui.DexIconGrid
import com.purrsi.ui.DexIconHeart
import com.purrsi.ui.DexIconPaw
import com.purrsi.ui.DexIconSettings
import com.purrsi.ui.DexIconSparkle
import com.purrsi.ui.DexIconGlobe
import com.purrsi.ui.dexPress

@Composable
internal fun ShowcaseHeader(
    skin: DexSkin,
    isFa: Boolean,
    level: Int,
    onSettings: () -> Unit,
    onStudio: () -> Unit,
    onOpenPetCard: () -> Unit
) {
    val compactW = LocalConfiguration.current.screenWidthDp < 370
    val settingsLabel = if (isFa) "تنظیمات" else "Settings"
    val studioLabel = if (isFa) "استودیو" else "Studio"
    val p = skin.palette

    when (skin) {
        DexSkin.CYBER -> Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 2.dp)
        ) {
            HeaderRoundButton(
                studioLabel,
                Color(0xFF140D2B).copy(alpha = 0.88f),
                Color(0xFF38BDF8).copy(alpha = 0.50f),
                RoundedCornerShape(12.dp),
                onStudio
            ) {
                DexIconPaw(size = 18.dp, tint = Color(0xFF67E8F9))
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.weight(1f)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        if (isFa) "پرسی" else "Purrsi",
                        fontSize = if (compactW) 24.sp else 29.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = if (isFa) null else FontFamily.Serif,
                        maxLines = 1,
                        style = TextStyle(
                            brush = Brush.verticalGradient(listOf(Color.White, Color(0xFFF0ABFC))),
                            shadow = Shadow(Color(0xFFD946EF), Offset.Zero, 22f)
                        )
                    )
                    Spacer(Modifier.width(5.dp))
                    DexIconPaw(size = 15.dp, tint = Color(0xFFF0ABFC))
                }
            }
            HeaderRoundButton(
                settingsLabel,
                Color(0xFF140D2B).copy(alpha = 0.88f),
                Color(0xFFA855F7).copy(alpha = 0.65f),
                RoundedCornerShape(12.dp),
                onSettings
            ) {
                DexIconHamburger(size = 20.dp, tint = Color.White)
            }
        }

        DexSkin.SAKURA -> Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 2.dp)
        ) {
            HeaderRoundButton(
                settingsLabel,
                Color(0xFF281436).copy(alpha = 0.70f),
                Color.White.copy(alpha = 0.25f),
                CircleShape,
                onSettings
            ) {
                DexIconUser(size = 20.dp, tint = Color(0xFFFCE7F3))
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        if (isFa) "پرسی" else "Purrsi",
                        color = Color.White,
                        fontSize = if (compactW) 23.sp else 27.sp,
                        fontWeight = FontWeight.Black,
                        maxLines = 1,
                        style = TextStyle(shadow = Shadow(Color(0xFFF472B6).copy(alpha = 0.85f), Offset.Zero, 18f))
                    )
                    Spacer(Modifier.width(4.dp))
                    DexIconPaw(size = 14.dp, tint = Color(0xFFFBCFE8))
                }
                Text(
                    if (isFa) " شبِ ساکورا " else " SAKURA NIGHT ",
                    color = Color(0xFFFBCFE8),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            HeaderRoundButton(
                studioLabel,
                Color(0xFF281436).copy(alpha = 0.70f),
                Color.White.copy(alpha = 0.25f),
                CircleShape,
                onStudio
            ) {
                DexIconCamera(size = 20.dp, tint = Color(0xFFFCE7F3))
            }
        }

        DexSkin.OCEAN -> Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
            HeaderRoundButton(settingsLabel, Color(0xFF0A2E4D).copy(alpha = 0.72f), Color(0xFF7DD3FC).copy(alpha = 0.45f), CircleShape, onSettings) {
                DexIconSettings(size = 19.dp, tint = Color.White)
            }
            Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(if (isFa) "پرسی" else "Purrsi", color = Color.White, fontSize = if (compactW) 23.sp else 27.sp, fontWeight = FontWeight.Black, maxLines = 1, style = TextStyle(shadow = Shadow(Color(0xFF38BDF8).copy(alpha = 0.85f), Offset.Zero, 18f)))
                    Spacer(Modifier.width(4.dp))
                    DexIconPaw(size = 14.dp, tint = Color(0xFFBAE6FD))
                }
            }
            HeaderRoundButton(studioLabel, Color(0xFF0A2E4D).copy(alpha = 0.72f), Color(0xFF7DD3FC).copy(alpha = 0.45f), CircleShape, onStudio) {
                DexIconPaw(size = 19.dp, tint = Color(0xFFBAE6FD))
            }
        }

        DexSkin.SYNTHWAVE -> Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
            HeaderRoundButton(settingsLabel, Color(0xFF21083A).copy(alpha = 0.80f), Color(0xFFF472B6).copy(alpha = 0.60f), RoundedCornerShape(14.dp), onSettings) {
                DexIconSettings(size = 18.dp, tint = Color(0xFFFBCFE8))
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                Text(if (isFa) "پرسی" else "Purrsi", fontSize = if (compactW) 23.sp else 28.sp, fontFamily = if (isFa) null else DexSkinFonts.orbitron, fontWeight = FontWeight.Black, maxLines = 1, style = TextStyle(brush = Brush.verticalGradient(listOf(Color.White, Color(0xFFF9A8D4), Color(0xFFDB2777))), shadow = Shadow(Color(0xFFEC4899), Offset.Zero, 18f)))
                Text(if (isFa) "همراه دیجیتال پرشین" else "OUTRUN · 1986", color = Color(0xFFFBCFE8).copy(alpha = 0.85f), fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            HeaderRoundButton(studioLabel, Color(0xFF21083A).copy(alpha = 0.80f), Color(0xFFFBBF24).copy(alpha = 0.65f), RoundedCornerShape(14.dp), onStudio) {
                DexIconPaw(size = 18.dp, tint = Color(0xFFFDE047))
            }
        }

        DexSkin.ARCADE -> Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
            HeaderRoundButton(settingsLabel, Color(0xFF28165A).copy(alpha = 0.88f), Color(0xFFFFD23F).copy(alpha = 0.70f), RoundedCornerShape(14.dp), onSettings) {
                DexIconSettings(size = 18.dp, tint = Color(0xFFFFD23F))
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center, modifier = Modifier.weight(1f)) {
                Text(if (isFa) "پرسی" else "Purrsi", color = Color.White, fontSize = if (compactW) 22.sp else 26.sp, fontWeight = FontWeight.Black, maxLines = 1, style = TextStyle(shadow = Shadow(Color(0xFF3B0764), Offset(3f, 4f), 2f)))
                Spacer(Modifier.width(4.dp))
                DexIconPaw(size = 14.dp, tint = Color(0xFFFFD23F))
            }
            HeaderRoundButton(studioLabel, Color(0xFF28165A).copy(alpha = 0.88f), Color(0xFFF472B6).copy(alpha = 0.75f), RoundedCornerShape(14.dp), onStudio) {
                DexIconOutfit(18.dp, Color(0xFFF9A8D4))
            }
        }

        DexSkin.GLASS -> Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
            HeaderRoundButton(settingsLabel, Color.White.copy(alpha = 0.56f), Color.White.copy(alpha = 0.85f), CircleShape, onSettings) {
                DexIconSettings(size = 19.dp, tint = Color(0xFF312E81))
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(if (isFa) "پرسی" else "Purrsi", color = Color.White, fontSize = if (compactW) 24.sp else 29.sp, fontWeight = FontWeight.Black, maxLines = 1, style = TextStyle(shadow = Shadow(Color(0xFF6366F1).copy(alpha = 0.45f), Offset(0f, 3f), 12f)))
                    Spacer(Modifier.width(4.dp))
                    DexIconPaw(size = 14.dp, tint = Color.White)
                }
                DexIconHeart(size = 11.dp, tint = Color.White.copy(alpha = 0.90f))
            }
            HeaderRoundButton(studioLabel, Color.White.copy(alpha = 0.56f), Color.White.copy(alpha = 0.85f), CircleShape, onStudio) {
                DexIconBell(size = 19.dp, tint = Color(0xFF312E81))
            }
        }

        DexSkin.HOLO -> Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
            HeaderRoundButton(settingsLabel, Color(0xFF071B30).copy(alpha = 0.85f), Color(0xFF22D3EE).copy(alpha = 0.70f), RoundedCornerShape(12.dp), onSettings) {
                DexIconSettings(size = 18.dp, tint = Color(0xFF67E8F9))
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                Text(if (isFa) "پرسی · هولو" else "PURRSI // HOLO", color = Color(0xFF67E8F9), fontSize = if (compactW) 19.sp else 22.sp, fontFamily = if (isFa) null else DexSkinFonts.orbitron, fontWeight = FontWeight.Bold, maxLines = 1)
                Text(if (isFa) "پروژکتور فضایی فعال" else "HOLOGRAPHIC BRIDGE", color = Color(0xFFBAE6FD).copy(alpha = 0.75f), fontSize = 11.sp, maxLines = 1)
            }
            HeaderRoundButton(studioLabel, Color(0xFF071B30).copy(alpha = 0.85f), Color(0xFF22D3EE).copy(alpha = 0.70f), RoundedCornerShape(12.dp), onStudio) {
                DexIconGrid(size = 18.dp, tint = Color(0xFF67E8F9))
            }
        }

        DexSkin.EMBER -> Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
            HeaderRoundButton(settingsLabel, Color(0xFF2B160B).copy(alpha = 0.86f), Color(0xFFF59E0B).copy(alpha = 0.55f), RoundedCornerShape(14.dp), onSettings) {
                DexIconSettings(size = 18.dp, tint = Color(0xFFFDE68A))
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                Text(if (isFa) "پرسی" else "Purrsi", color = Color(0xFFFFF7ED), fontSize = if (compactW) 22.sp else 26.sp, fontWeight = FontWeight.Black, maxLines = 1, style = TextStyle(shadow = Shadow(Color(0xFFF97316).copy(alpha = 0.75f), Offset.Zero, 16f)))
                Text(if (isFa) "کلبه گرم شومینه" else "HEARTH CABIN", color = Color(0xFFFDBA74), fontSize = 11.sp, maxLines = 1)
            }
            HeaderRoundButton(studioLabel, Color(0xFF2B160B).copy(alpha = 0.86f), Color(0xFFF59E0B).copy(alpha = 0.55f), RoundedCornerShape(14.dp), onStudio) {
                DexIconPaw(size = 18.dp, tint = Color(0xFFFDE68A))
            }
        }

        DexSkin.NOTHING -> Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
            HeaderRoundButton(settingsLabel, Color(0xFF141416), Color(0xFF3A3A40), CircleShape, onSettings) {
                DexIconSettings(size = 18.dp, tint = Color.White)
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center, modifier = Modifier.weight(1f)) {
                Box(Modifier.size(7.dp).clip(CircleShape).background(Color(0xFFEF4444)))
                Spacer(Modifier.width(7.dp))
                Text(if (isFa) "پرسی // ۱" else "PURRSI (1)", color = Color.White, fontSize = 16.sp, letterSpacing = 2.sp, fontFamily = if (isFa) null else DexSkinFonts.mono, fontWeight = FontWeight.Bold, maxLines = 1)
            }
            HeaderRoundButton(studioLabel, Color(0xFF141416), Color(0xFF3A3A40), CircleShape, onStudio) {
                DexIconPaw(size = 18.dp, tint = Color.White)
            }
        }

        DexSkin.BRUTAL -> Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(end = 4.dp, bottom = 4.dp)) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(48.dp).brutalBox(Color.White, radius = 14.dp, offset = 4.dp).semantics { contentDescription = settingsLabel; role = Role.Button }.clickable(role = Role.Button, onClick = onSettings)
            ) { DexIconSettings(size = 19.dp, tint = Ink) }
            Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                Box(Modifier.brutalBox(Color(0xFFFFD23F), radius = 12.dp, offset = 3.dp).padding(horizontal = 14.dp, vertical = 2.dp)) {
                    Text(if (isFa) "پرسی!" else "PURRSI!", color = Ink, fontSize = if (compactW) 22.sp else 26.sp, fontWeight = FontWeight.Black, maxLines = 1)
                }
            }
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(48.dp).brutalBox(Color(0xFFFFD23F), radius = 14.dp, offset = 4.dp).semantics { contentDescription = studioLabel; role = Role.Button }.clickable(role = Role.Button, onClick = onStudio)
            ) { DexIconPaw(size = 19.dp, tint = Ink) }
        }

        DexSkin.GOLD -> Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
            HeaderRoundButton(settingsLabel, Color(0xFF1F1607).copy(alpha = 0.88f), Color(0xFFE9C46A).copy(alpha = 0.70f), RoundedCornerShape(12.dp), onSettings) {
                DexIconSettings(size = 18.dp, tint = Color(0xFFFDE68A))
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                Text(if (isFa) "پرسی رویال" else "PURRSI ROYAL", color = Color(0xFFFDE68A), fontSize = if (compactW) 20.sp else 24.sp, fontFamily = if (isFa) null else FontFamily.Serif, fontWeight = FontWeight.Bold, maxLines = 1)
                Text(if (isFa) "تالار مرمر و طلا" else "24K ATELIER", color = Color(0xFFE9C46A).copy(alpha = 0.82f), fontSize = 11.sp, maxLines = 1)
            }
            HeaderRoundButton(studioLabel, Color(0xFF1F1607).copy(alpha = 0.88f), Color(0xFFE9C46A).copy(alpha = 0.70f), RoundedCornerShape(12.dp), onStudio) {
                DexIconSparkle(size = 18.dp, tint = Color(0xFFFDE68A))
            }
        }

        DexSkin.MATRIX -> Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
            HeaderRoundButton(settingsLabel, Color(0xFF031408).copy(alpha = 0.90f), Color(0xFF22C55E).copy(alpha = 0.65f), RoundedCornerShape(8.dp), onSettings) {
                DexIconSettings(size = 18.dp, tint = Color(0xFF4ADE80))
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                Text(if (isFa) "> پرسی" else "> PURRSI_SYS", color = Color(0xFF4ADE80), fontSize = if (compactW) 19.sp else 22.sp, fontFamily = if (isFa) null else DexSkinFonts.mono, fontWeight = FontWeight.Bold, maxLines = 1)
                Text("NODE :: LV.$level", color = Color(0xFF86EFAC).copy(alpha = 0.75f), fontSize = 11.sp, fontFamily = DexSkinFonts.mono, maxLines = 1)
            }
            HeaderRoundButton(studioLabel, Color(0xFF031408).copy(alpha = 0.90f), Color(0xFF22C55E).copy(alpha = 0.65f), RoundedCornerShape(8.dp), onStudio) {
                DexIconPaw(size = 18.dp, tint = Color(0xFF4ADE80))
            }
        }

        DexSkin.NOIR -> Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
            HeaderRoundButton(settingsLabel, Color(0xFF141214).copy(alpha = 0.92f), p.primary.copy(alpha = 0.55f), RoundedCornerShape(10.dp), onSettings) {
                DexIconSettings(size = 18.dp, tint = p.primaryGlow)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                Text(if (isFa) "پرسی" else "PURRSI", color = p.text, fontSize = if (compactW) 20.sp else 24.sp, fontFamily = if (isFa) null else FontFamily.Serif, letterSpacing = if (isFa) 1.sp else 5.sp, fontWeight = FontWeight.Medium, maxLines = 1)
                Text(if (isFa) "مطالعه‌گاه شبانه" else "NOIR ATELIER", color = p.primary.copy(alpha = 0.85f), fontSize = 11.sp, maxLines = 1)
            }
            HeaderRoundButton(studioLabel, Color(0xFF141214).copy(alpha = 0.92f), p.primary.copy(alpha = 0.55f), RoundedCornerShape(10.dp), onStudio) {
                DexIconPaw(size = 18.dp, tint = p.primaryGlow)
            }
        }
    }
}

@Composable
private fun HeaderRoundButton(
    label: String,
    bg: Color,
    border: Color,
    shape: Shape,
    onClick: () -> Unit,
    icon: @Composable () -> Unit
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(48.dp)
            .clip(shape)
            .background(bg)
            .border(1.dp, border, shape)
            .semantics { contentDescription = label; role = Role.Button }
            .dexPress(accent = border, role = Role.Button, onClick = onClick)
    ) { icon() }
}

@Composable
internal fun ShowcaseDock(
    skin: DexSkin,
    isFa: Boolean,
    voiceRunning: Boolean,
    petActive: Boolean,
    studioOpen: Boolean,
    onVoice: () -> Unit,
    onChat: () -> Unit,
    onMic: () -> Unit,
    onPet: () -> Unit,
    onStudio: () -> Unit,
    onHubTab: (Int) -> Unit,
    onOpenPetCard: () -> Unit,
    micIcon: @Composable (Color, Boolean) -> Unit
) {
    val isBrutal = skin == DexSkin.BRUTAL
    val dockBg = when (skin) {
        DexSkin.CYBER -> Color(0xFF170C32).copy(alpha = 0.92f)
        DexSkin.SAKURA -> Color(0xFF241330).copy(alpha = 0.86f)
        DexSkin.OCEAN -> Color(0xFF072844).copy(alpha = 0.90f)
        DexSkin.SYNTHWAVE -> Color(0xFF1A072E).copy(alpha = 0.90f)
        DexSkin.ARCADE -> Color(0xFF22134C).copy(alpha = 0.94f)
        DexSkin.GLASS -> Color.White.copy(alpha = 0.72f)
        DexSkin.HOLO -> Color(0xFF041426).copy(alpha = 0.92f)
        DexSkin.EMBER -> Color(0xFF221108).copy(alpha = 0.92f)
        DexSkin.NOTHING -> Color(0xFF0E0E10).copy(alpha = 0.94f)
        DexSkin.BRUTAL -> Color.White
        DexSkin.GOLD -> Color(0xFF181106).copy(alpha = 0.94f)
        DexSkin.MATRIX -> Color(0xFF021106).copy(alpha = 0.94f)
        DexSkin.NOIR -> Color(0xFF110F12).copy(alpha = 0.94f)
    }
    val dockBorder = when (skin) {
        DexSkin.CYBER -> Color(0xFFA855F7).copy(alpha = 0.55f)
        DexSkin.SAKURA -> Color.White.copy(alpha = 0.22f)
        DexSkin.OCEAN -> Color(0xFF38BDF8).copy(alpha = 0.45f)
        DexSkin.SYNTHWAVE -> Color(0xFFF472B6).copy(alpha = 0.45f)
        DexSkin.ARCADE -> Color(0xFF7C3AED).copy(alpha = 0.65f)
        DexSkin.GLASS -> Color.White.copy(alpha = 0.90f)
        DexSkin.HOLO -> Color(0xFF22D3EE).copy(alpha = 0.60f)
        DexSkin.EMBER -> Color(0xFFF59E0B).copy(alpha = 0.50f)
        DexSkin.NOTHING -> Color(0xFF34343A)
        DexSkin.BRUTAL -> Ink
        DexSkin.GOLD -> Color(0xFFE9C46A).copy(alpha = 0.60f)
        DexSkin.MATRIX -> Color(0xFF22C55E).copy(alpha = 0.55f)
        DexSkin.NOIR -> Color(0xFFC9A154).copy(alpha = 0.45f)
    }
    val defaultActiveTint = when (skin) {
        DexSkin.CYBER -> Color(0xFFF0ABFC)
        DexSkin.SAKURA -> Color(0xFFF472B6)
        DexSkin.OCEAN -> Color(0xFF67E8F9)
        DexSkin.SYNTHWAVE -> Color(0xFFFDE047)
        DexSkin.ARCADE -> Color(0xFFF472B6)
        DexSkin.GLASS -> Color(0xFF4F46E5)
        DexSkin.HOLO -> Color(0xFF67E8F9)
        DexSkin.EMBER -> Color(0xFFFDBA74)
        DexSkin.NOTHING -> Color(0xFFEF4444)
        DexSkin.BRUTAL -> Color(0xFFDC4832)
        DexSkin.GOLD -> Color(0xFFFDE68A)
        DexSkin.MATRIX -> Color(0xFF4ADE80)
        DexSkin.NOIR -> Color(0xFFE9C46A)
    }
    // Keep the original artwork direction until the user chooses a per-theme accent.
    // The state palette read makes a saved change recompose immediately.
    val chosenAccent = DexSkinState.palette.accent
    val context = androidx.compose.ui.platform.LocalContext.current
    val activeTint = if (ThemeAccentStore.get(context, skin) == ThemeAccentChoice.DEFAULT) defaultActiveTint
        else if (DexContrast.ratio(chosenAccent, dockBg) >= 4.5) chosenAccent
        else if (skin == DexSkin.GLASS || skin == DexSkin.BRUTAL) Color(0xFF292447) else Color.White
    val idleTint = when (skin) {
        DexSkin.GLASS -> Color(0xFF4B456B)
        DexSkin.BRUTAL -> Ink
        DexSkin.MATRIX -> Color(0xFF86EFAC)
        DexSkin.NOTHING -> Color(0xFFE5E7EB)
        else -> Color.White.copy(alpha = 0.84f)
    }

    val dockMod = if (isBrutal) {
        Modifier.fillMaxWidth().height(64.dp).brutalBox(dockBg, radius = 20.dp, offset = 4.dp).padding(horizontal = 6.dp)
    } else {
        Modifier.fillMaxWidth().height(64.dp).clip(RoundedCornerShape(30.dp)).background(dockBg).border(1.dp, dockBorder, RoundedCornerShape(30.dp)).padding(horizontal = 6.dp)
    }

    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceEvenly, modifier = dockMod) {
        if (skin == DexSkin.SAKURA) {
            DockLabelTab(if (isFa) "خانه" else "Home", true, activeTint, onVoice) {
                DexIconHome(18.dp, activeTint)
            }
            DockLabelTab(if (isFa) "دفترچه" else "Diary", false, idleTint, onOpenPetCard) {
                com.purrsi.ui.DexIconNote(size = 18.dp, tint = idleTint)
            }
            DockLabelTab(if (isFa) "باغ" else "Garden", false, idleTint, { onHubTab(2) }) {
                DexIconTree(18.dp, idleTint)
            }
            DockLabelTab(if (isFa) "کمد لباس" else "Wardrobe", studioOpen, idleTint, onStudio) {
                DexIconOutfit(18.dp, idleTint)
            }
            DockLabelTab(if (isFa) "فروشگاه" else "Shop", false, idleTint, onOpenPetCard) {
                DexIconBag(18.dp, idleTint)
            }
        } else {
            DockLabelTab(if (isFa) "خانه" else "Home", true, activeTint, onVoice) {
                DexIconHome(18.dp, activeTint)
            }
            DockLabelTab(if (isFa) "جهان" else "World", false, idleTint, { onHubTab(2) }) {
                DexIconGlobe(size = 18.dp, tint = idleTint)
            }
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .weight(1.15f)
                    .defaultMinSize(minHeight = 48.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                listOf(Color(0xFFE879F9), Color(0xFFA855F7), Color(0xFF6B21A8))
                            )
                        )
                        .border(
                            2.dp,
                            Brush.sweepGradient(
                                listOf(Color(0xFF00F0FF), Color(0xFFF472B6), Color(0xFF00F0FF))
                            ),
                            CircleShape
                        )
                        .clickable(role = Role.Button, onClick = onMic)
                ) {
                    DexIconPaw(size = 28.dp, tint = Color.White)
                }
            }
            DockLabelTab(if (isFa) "فروشگاه" else "Store", studioOpen, idleTint, onStudio) {
                DexIconBag(18.dp, idleTint)
            }
            DockLabelTab(if (isFa) "من" else "Me", petActive, if (petActive) activeTint else idleTint, onOpenPetCard) {
                DexIconCatFace(18.dp, if (petActive) activeTint else idleTint)
            }
        }
    }
}

@Composable
private fun RowScope.DockLabelTab(
    label: String,
    active: Boolean,
    tint: Color,
    onClick: () -> Unit,
    icon: @Composable () -> Unit
) {
    val bigFont = androidx.compose.ui.platform.LocalDensity.current.fontScale >= 1.5f
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .weight(1f)
            .defaultMinSize(minHeight = 48.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(if (active) tint.copy(alpha = 0.14f) else Color.Transparent)
            .semantics { contentDescription = label; role = Role.Button }
            .clickable(role = Role.Button, onClick = onClick)
            .padding(vertical = 4.dp, horizontal = 2.dp)
    ) {
        icon()
        Spacer(Modifier.height(2.dp))
        Text(label, color = tint, fontSize = if (bigFont) 9.sp else 11.sp, fontWeight = if (active) FontWeight.Bold else FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}
