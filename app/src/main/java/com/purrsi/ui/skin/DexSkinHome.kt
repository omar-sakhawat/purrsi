package com.purrsi.ui.skin

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.purrsi.BuildConfig
import com.purrsi.R
import com.purrsi.data.PurrsiPose
import com.purrsi.live.LiveState
import com.purrsi.ui.DexBidi
import com.purrsi.ui.DexIconChat
import com.purrsi.ui.DexIconClock
import com.purrsi.ui.DexIconCopy
import com.purrsi.ui.DexIconCrown
import com.purrsi.ui.DexIconEye
import com.purrsi.ui.DexIconMic
import com.purrsi.ui.DexIconMusicNote
import com.purrsi.ui.DexIconSearch
import com.purrsi.ui.DexIconSparkle
import com.purrsi.ui.DexIconStop
import com.purrsi.ui.dexPress

object DexSkinFonts {
    val orbitron = FontFamily(
        Font(R.font.orbitron_var, FontWeight.Normal),
        Font(R.font.orbitron_var, FontWeight.Bold),
        Font(R.font.orbitron_var, FontWeight.Black)
    )
    val pixel = FontFamily(Font(R.font.press_start_2p, FontWeight.Normal))
    val mono = FontFamily(
        Font(R.font.space_mono_regular, FontWeight.Normal),
        Font(R.font.space_mono_bold, FontWeight.Bold)
    )
}

/** Everything the skinned home needs to draw. */
class DexHomeState(
    val liveState: LiveState,
    val isSpeechDetected: Boolean,
    val statusLabel: String,
    val statusIsError: Boolean,
    val speech: String?,
    val mood: String,
    val energy: Int,
    val level: Int,
    val bondPoints: Int,
    val focusRemainingSecs: Int,
    val styleLabel: String,
    val styleActive: Boolean,
    val catInsideNotch: Boolean,
    val petActive: Boolean,
    val voiceRunning: Boolean,
    val hasOverlayPermission: Boolean,
    val pose: PurrsiPose,
    val isFa: Boolean,
    val moodJoy: Int = ((energy + (bondPoints % 100)) / 2).coerceIn(0, 100),
    val xpProgress: Int = ((bondPoints % 100)).coerceIn(0, 100),
    val amplitude: () -> Float,
    val petCue: Int = 0
) {
    val focusActive: Boolean get() = focusRemainingSecs > 0
    val live: Boolean get() = liveState == LiveState.LISTENING || liveState == LiveState.SPEAKING || liveState == LiveState.THINKING
}

class DexHomeActions(
    val onMic: () -> Unit,
    val onChat: () -> Unit,
    val onFocus: () -> Unit,
    val onStyle: () -> Unit,
    val onClipboard: () -> Unit,
    val onSee: () -> Unit = {},
    val onIsland: () -> Unit,
    val onForceSend: () -> Unit,
    val onOverlayPerm: () -> Unit,
    val onPet: () -> Unit,
    val onStudio: () -> Unit,
    val onHidePanel: () -> Unit = {},
    val onMotion: () -> Unit = { onStudio() },
    val onDance: () -> Unit = { onPet() },
    val onHubTab: (Int) -> Unit = {},
    val onTriggerReaction: (PurrsiPose, String) -> Unit = { _, _ -> }
)

enum class HomeTile(val fa: String, val en: String) {
    VOICE("صدا", "Voice"),
    CHAT("فرمان", "Command"),
    FOCUS("تمرکز", "Focus"),
    STYLE("ظاهر", "Style"),
    CLIPBOARD("کلیپ‌بورد", "Clipboard"),
    ISLAND("جزیره", "Island"),
    HIDE("نشان بده", "Show"),
    MOTION("حرکت", "Motion"),
    DANCE("رقص", "Dance"),
    SEE("ببین", "See")
}

internal class TileInfo(
    val label: String,
    val active: Boolean,
    val onClick: () -> Unit,
    val tile: HomeTile = HomeTile.VOICE,
    val icon: @Composable (Color, Dp) -> Unit
)

internal fun tileInfo(t: HomeTile, s: DexHomeState, a: DexHomeActions): TileInfo {
    val fa = s.isFa
    val info = when (t) {
        HomeTile.VOICE -> TileInfo(t.label(fa), s.voiceRunning, a.onMic) { c, d ->
            if (s.voiceRunning) DexIconStop(size = d, tint = c) else DexIconMic(size = d, tint = c)
        }
        HomeTile.CHAT -> TileInfo(t.label(fa), false, a.onChat) { c, d -> DexIconChat(size = d, tint = c) }
        HomeTile.FOCUS -> TileInfo(
            if (s.focusActive) DexBidi.clock(s.focusRemainingSecs / 60, s.focusRemainingSecs % 60, fa) else t.label(fa),
            s.focusActive, a.onFocus
        ) { c, d -> DexIconClock(size = d, tint = c) }
        HomeTile.STYLE -> TileInfo(s.styleLabel, s.styleActive, a.onStyle) { c, d -> DexIconCrown(size = d, tint = c) }
        HomeTile.CLIPBOARD -> TileInfo(t.label(fa), false, a.onClipboard) { c, d -> DexIconCopy(size = d, tint = c) }
        HomeTile.ISLAND -> TileInfo(
            if (s.catInsideNotch) (if (fa) "پایین" else "Drop") else t.label(fa),
            s.catInsideNotch, a.onIsland
        ) { c, d -> PillIcon(c, d) }
        HomeTile.HIDE -> TileInfo(t.label(fa), s.petActive, a.onHidePanel) { c, d -> DexIconEye(size = d, tint = c) }
        HomeTile.MOTION -> TileInfo(t.label(fa), DexSkinState.animatedEffects, a.onMotion) { c, d -> DexIconSparkle(size = d, tint = c) }
        HomeTile.DANCE -> TileInfo(t.label(fa), false, a.onDance) { c, d -> DexIconMusicNote(size = d, tint = c) }
        HomeTile.SEE -> TileInfo(t.label(fa), false, a.onSee) { c, d -> DexIconEye(size = d, tint = c) }
    }
    return TileInfo(info.label, info.active, info.onClick, t, info.icon)
}

internal fun HomeTile.label(fa: Boolean): String = if (fa) this.fa else this.en

fun panelTiles(@Suppress("UNUSED_PARAMETER") skin: DexSkin): List<HomeTile> =
    listOf(HomeTile.ISLAND, HomeTile.HIDE, HomeTile.MOTION, HomeTile.DANCE)

fun skinTiles(@Suppress("UNUSED_PARAMETER") skin: DexSkin): List<HomeTile> =
    listOf(HomeTile.CHAT, HomeTile.FOCUS, HomeTile.SEE, HomeTile.CLIPBOARD)

@Composable
private fun PillIcon(c: Color, d: Dp) {
    Canvas(Modifier.size(d)) {
        val h = size.height * 0.42f
        drawRoundRect(
            c,
            topLeft = Offset(0f, (size.height - h) / 2f),
            size = Size(size.width, h),
            cornerRadius = CornerRadius(h / 2f),
            style = Stroke(1.6.dp.toPx())
        )
        drawCircle(c, radius = h * 0.22f, center = Offset(size.width * 0.72f, size.height / 2f))
    }
}

/** Gregorian -> Jalali conversion kept for compatibility with calendar helpers & tests. */
fun gregorianToJalali(gy: Int, gm: Int, gd: Int): IntArray {
    val gdm = intArrayOf(0, 31, 59, 90, 120, 151, 181, 212, 243, 273, 304, 334)
    val gy2 = if (gm > 2) gy + 1 else gy
    var days = 355666 + 365 * gy + (gy2 + 3) / 4 - (gy2 + 99) / 100 + (gy2 + 399) / 400 + gd + gdm[gm - 1]
    var jy = -1595 + 33 * (days / 12053)
    days %= 12053
    jy += 4 * (days / 1461)
    days %= 1461
    if (days > 365) {
        jy += (days - 1) / 365
        days = (days - 1) % 365
    }
    val jm = if (days < 186) 1 + days / 31 else 7 + (days - 186) / 30
    val jd = 1 + if (days < 186) days % 31 else (days - 186) % 30
    return intArrayOf(jy, jm, jd)
}

internal fun DexHomeState.line(): String = speech?.takeIf { it.isNotBlank() } ?: statusLabel

@Composable
fun DexSkinHeader(
    skin: DexSkin,
    isFa: Boolean,
    level: Int,
    @Suppress("UNUSED_PARAMETER") hasKey: Boolean,
    onSettings: () -> Unit,
    onStudio: () -> Unit,
    onOpenPetCard: () -> Unit = {}
) {
    ShowcaseHeader(skin, isFa, level, onSettings, onStudio, onOpenPetCard)
}

@Composable
fun DexSkinTabs(
    skin: DexSkin,
    isFa: Boolean,
    mainTab: Int,
    hubDot: Boolean,
    showIslandButton: Boolean,
    catInsideNotch: Boolean,
    showSwitcher: Boolean = true,
    onTab: (Int) -> Unit,
    onSearch: () -> Unit,
    onClipboard: () -> Unit,
    @Suppress("UNUSED_PARAMETER") onSee: () -> Unit = {},
    onIsland: () -> Unit
) {
    val labels = if (isFa) listOf("صدا", "گفتگو", "میز کار") else listOf("Voice", "Chat", "Hub")
    val cfg = LocalConfiguration.current
    val compact = cfg.screenWidthDp < 380 || LocalDensity.current.fontScale > 1.15f
    val iconTint = skinContent(skin, SkinRole.BUTTON)
    val brutal = skin == DexSkin.BRUTAL
    val actionCount = if (showIslandButton) 3 else 2
    val gap = if (brutal) 10 else 7
    val actionSize = dexActionSize(cfg.screenWidthDp, actionCount, gap, reservedDp = 132)

    if (compact) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(end = if (brutal) 4.dp else 0.dp, bottom = if (brutal) 4.dp else 0.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            if (showSwitcher) SkinTabTrack(skin, labels, mainTab, hubDot, onTab, Modifier.fillMaxWidth())
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp, if (showSwitcher) Alignment.Start else Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                TabIconButton(skin, if (isFa) "جستجو" else "Search", onSearch, size = actionSize) { DexIconSearch(size = 16.dp, tint = iconTint) }
                TabIconButton(skin, if (isFa) "کلیپ‌بورد" else "Clipboard", onClipboard, size = actionSize) { DexIconCopy(size = 16.dp, tint = iconTint) }
                if (showIslandButton) TabIconButton(skin, if (isFa) "جزیره" else "Island", onIsland, active = catInsideNotch, size = actionSize) { PillIcon(iconTint, 17.dp) }
            }
        }
    } else {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = if (showSwitcher) Arrangement.spacedBy(if (brutal) 10.dp else 7.dp) else Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            modifier = Modifier.fillMaxWidth().padding(end = if (brutal) 4.dp else 0.dp, bottom = if (brutal) 4.dp else 0.dp)
        ) {
            if (showSwitcher) SkinTabTrack(skin, labels, mainTab, hubDot, onTab, Modifier.weight(1f))
            TabIconButton(skin, if (isFa) "جستجو" else "Search", onSearch, size = actionSize) { DexIconSearch(size = 16.dp, tint = iconTint) }
            TabIconButton(skin, if (isFa) "کلیپ‌بورد" else "Clipboard", onClipboard, size = actionSize) { DexIconCopy(size = 16.dp, tint = iconTint) }
            if (showIslandButton) TabIconButton(skin, if (isFa) "جزیره" else "Island", onIsland, active = catInsideNotch, size = actionSize) { PillIcon(iconTint, 17.dp) }
        }
    }
}

@Composable
private fun SkinTabTrack(
    skin: DexSkin,
    labels: List<String>,
    mainTab: Int,
    hubDot: Boolean,
    onTab: (Int) -> Unit,
    modifier: Modifier
) {
    val fg = skinContent(skin, SkinRole.CHIP)
    val brutal = skin == DexSkin.BRUTAL
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier.height(if (brutal) 58.dp else 54.dp)
            .tabTrack(skin).selectableGroup().padding(if (brutal) 5.dp else 3.dp)
    ) {
        labels.forEachIndexed { i, label ->
            val selected = i == mainTab
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.weight(1f).fillMaxHeight()
                    .then(if (selected) Modifier.tabThumb(skin) else Modifier)
                    .selectable(selected = selected, role = Role.Tab) { onTab(i) }
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        label,
                        color = if (selected) tabThumbContent(skin) else fg.copy(alpha = 0.65f),
                        fontSize = 12.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (i == 2 && hubDot) {
                        Spacer(Modifier.width(4.dp))
                        Box(Modifier.size(5.dp).clip(CircleShape).background(skin.palette.accent2))
                    }
                }
            }
        }
    }
}

@Composable
private fun TabIconButton(
    skin: DexSkin,
    label: String,
    onClick: () -> Unit,
    active: Boolean = false,
    size: Dp = 48.dp,
    content: @Composable () -> Unit
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.size(size).skinSurface(skin, SkinRole.BUTTON, active)
            .dexPress(accent = skin.palette.accent, role = Role.Button, onClick = onClick)
            .semantics(mergeDescendants = true) { contentDescription = label; role = Role.Button }
    ) { content() }
}

private fun Modifier.tabTrack(skin: DexSkin): Modifier {
    val p = skin.palette
    return when (skin) {
        DexSkin.CYBER -> this.clip(CyberCut).background(p.accent.copy(alpha = 0.06f)).border(1.dp, p.accent.copy(alpha = 0.45f), CyberCut)
        DexSkin.GLASS -> this.glassBox(RoundedCornerShape(50))
        DexSkin.NOTHING -> this.clip(RoundedCornerShape(50)).border(1.dp, Color(0xFF2C2C2C), RoundedCornerShape(50))
        DexSkin.ARCADE -> this.pixelBox(Color(0xFF2B2A6B))
        DexSkin.BRUTAL -> this.brutalBox(Color.White, radius = 16.dp, offset = 4.dp)
        DexSkin.HOLO -> this.clip(RoundedCornerShape(12.dp)).background(p.primaryBright.copy(alpha = 0.04f)).border(1.dp, p.primaryBright.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
        DexSkin.MATRIX -> this.clip(RoundedCornerShape(3.dp)).background(Color.Black).border(1.dp, p.primaryBright.copy(alpha = 0.55f), RoundedCornerShape(3.dp))
        else -> this.skinSurface(skin, SkinRole.CHIP)
    }
}

private fun Modifier.tabThumb(skin: DexSkin): Modifier {
    val p = skin.palette
    return when (skin) {
        DexSkin.CYBER -> this.clip(CyberSlant).background(p.accent2)
        DexSkin.GLASS -> this.clip(RoundedCornerShape(50)).background(Brush.horizontalGradient(listOf(Color(0xFF8B5CF6), Color(0xFFEC4899))))
        DexSkin.NOTHING -> this.clip(RoundedCornerShape(50)).background(Color.White)
        DexSkin.ARCADE -> this.background(p.accent2)
        DexSkin.BRUTAL -> this.clip(RoundedCornerShape(11.dp)).background(Ink)
        DexSkin.HOLO -> this.clip(RoundedCornerShape(9.dp)).background(p.primaryBright.copy(alpha = 0.22f)).border(1.dp, p.primaryBright, RoundedCornerShape(9.dp))
        DexSkin.SYNTHWAVE -> this.clip(RoundedCornerShape(50)).background(Brush.horizontalGradient(listOf(Color(0xFFDB2777), Color(0xFFF97316))))
        DexSkin.MATRIX -> this.background(p.primary.copy(alpha = 0.45f))
        DexSkin.SAKURA -> this.clip(RoundedCornerShape(50)).background(Brush.horizontalGradient(listOf(Color(0xFFDB2777), Color(0xFFF472B6))))
        DexSkin.EMBER -> this.clip(RoundedCornerShape(14.dp)).background(Brush.horizontalGradient(listOf(Color(0xFFC2410C), Color(0xFFEF4444))))
        DexSkin.OCEAN -> this.clip(RoundedCornerShape(50)).background(Brush.horizontalGradient(listOf(Color(0xFF0E7490), Color(0xFF22D3EE))))
        DexSkin.GOLD -> this.clip(RoundedCornerShape(10.dp)).background(Brush.horizontalGradient(listOf(Color(0xFFB08D57), Color(0xFFF4D58D))))
        else -> this.clip(RoundedCornerShape(9.dp)).background(p.primary)
    }
}

private fun tabThumbContent(skin: DexSkin): Color = when (skin) {
    DexSkin.CYBER, DexSkin.NOTHING, DexSkin.ARCADE -> Color.Black
    DexSkin.BRUTAL -> Color(0xFFFFD23F)
    DexSkin.MATRIX -> skin.palette.primaryGlow
    DexSkin.HOLO -> skin.palette.text
    DexSkin.OCEAN, DexSkin.GOLD -> Color(0xFF0A0803)
    else -> Color.White
}

@Composable
fun DexSkinHome(
    skin: DexSkin,
    s: DexHomeState,
    a: DexHomeActions,
    sprite: @Composable (Dp) -> Unit,
    onOpenPetCard: () -> Unit = {}
) {
    if (com.purrsi.BuildConfig.DEX_REFERENCE_STUDY) {
        com.purrsi.diag.scene3d.ThemedConceptHome(skin.id, s, a, sprite, onOpenPetCard)
        return
    }
    BoxWithConstraints(Modifier.fillMaxSize()) {
        LaunchedEffect(skin) {
            DexSkinState.keepAwake()
            if (com.purrsi.BuildConfig.DEX_QA_ENABLED) android.util.Log.i("PurrsiShowcase", "ShowcaseHome rendered theme=${skin.id}")
        }
        val motion = DexSkinState.animatedEffects
        val enter = remember { Animatable(if (motion) 0f else 1f) }
        LaunchedEffect(skin, motion) {
            if (motion) {
                enter.snapTo(0f)
                enter.animateTo(1f, spring(dampingRatio = 0.75f, stiffness = 380f))
            } else {
                enter.snapTo(1f)
            }
        }
        val f = enter.value
        val scrollMode = LocalDensity.current.fontScale >= 1.35f || maxHeight < 470.dp
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(if (scrollMode) 6.dp else 8.dp),
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 620.dp)
                .align(Alignment.TopCenter)
                .then(if (scrollMode) Modifier.verticalScroll(rememberScrollState()) else Modifier)
                .graphicsLayer {
                    alpha = f
                    translationY = (1f - f) * 18.dp.toPx()
                }
        ) {
            ShowcaseHomeStage(
                skin = skin,
                s = s,
                a = a,
                sprite = sprite,
                onOpenPetCard = onOpenPetCard,
                scrollableMode = scrollMode
            )
        }
    }
}

@Composable
fun DexSkinDock(
    skin: DexSkin,
    isFa: Boolean,
    voiceRunning: Boolean,
    petActive: Boolean,
    studioOpen: Boolean,
    onMic: () -> Unit,
    onPet: () -> Unit,
    onStudio: () -> Unit,
    onChat: () -> Unit = {},
    onVoice: () -> Unit = {},
    onHubTab: (Int) -> Unit = {},
    onOpenPetCard: () -> Unit = {},
    micIcon: @Composable (Color, Boolean) -> Unit,
    @Suppress("UNUSED_PARAMETER") pawIcon: @Composable (Color) -> Unit,
    @Suppress("UNUSED_PARAMETER") markIcon: @Composable (Color) -> Unit
) {
    ShowcaseDock(
        skin = skin,
        isFa = isFa,
        voiceRunning = voiceRunning,
        petActive = petActive,
        studioOpen = studioOpen,
        onVoice = onVoice,
        onChat = onChat,
        onMic = onMic,
        onPet = onPet,
        onStudio = onStudio,
        onHubTab = onHubTab,
        onOpenPetCard = onOpenPetCard,
        micIcon = micIcon
    )
}

internal fun dexShortVersion(name: String = BuildConfig.VERSION_NAME): String =
    name.split('.').take(2).joinToString(".").ifBlank { name }
