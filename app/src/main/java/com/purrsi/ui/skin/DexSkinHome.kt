package com.purrsi.ui.skin

import android.content.Context
import android.os.BatteryManager
import android.view.KeyEvent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import com.purrsi.ui.dexPress
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.purrsi.R
import com.purrsi.live.LiveState
import com.purrsi.ui.DexBidi
import com.purrsi.ui.rememberStagger
import com.purrsi.ui.DexMetrics
import com.purrsi.ui.LocalDexWindow
import com.purrsi.ui.DexIconBolt
import com.purrsi.ui.DexIconChat
import com.purrsi.ui.DexIconClock
import com.purrsi.ui.DexIconCopy
import com.purrsi.ui.DexIconEye
import com.purrsi.ui.DexIconMusicNote
import com.purrsi.ui.DexIconSparkle
import com.purrsi.ui.DexIconCrown
import com.purrsi.ui.DexIconGrid
import com.purrsi.ui.DexIconMic
import com.purrsi.ui.DexIconPause
import com.purrsi.ui.DexIconPaw
import com.purrsi.ui.DexIconPlay
import com.purrsi.ui.DexIconSearch
import com.purrsi.ui.DexIconSend
import com.purrsi.ui.DexIconSettings
import com.purrsi.ui.DexIconStop
import com.purrsi.data.PurrsiPose
import kotlinx.coroutines.delay
import java.util.Calendar

/*
 * v13.7.1 "skin fidelity": every skin now owns its header, tab bar, home layout and dock, built 1:1 from the
 * approved mockups (Purrsi-UI-Concepts.html). Latin display text uses the mockup fonts (Orbitron, Press Start 2P,
 * Space Mono); Persian always stays in Vazirmatn.
 */

/**
 * 2.1.5 — NOTHING's "one red". The theme is a dot matrix of black, white and a single red accent, so the red is a
 * named token instead of a hex literal repeated in three composables: #FF4D4D is the coral that reads on black
 * (6.4:1). The darker `palette.accent2` stays for the one place a red has to sit on white (the status pill).
 */
private val NothingCoral = Color(0xFFFF4D4D)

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
    /**
     * 2.1.0: two honest meters for the pixel theme. They used to be computed from `bondPoints` with
     * arithmetic that had no meaning ("JOY = 40 + bond % 60", "XP = bond * 7 % 100"), so a bar could fall
     * while the pet got happier. `moodJoy` is energy blended with bond, `xpProgress` is progress toward
     * the next level with the level itself taken out.
     */
    val moodJoy: Int = ((energy + (bondPoints % 100)) / 2).coerceIn(0, 100),
    val xpProgress: Int = ((bondPoints % 100)).coerceIn(0, 100),
    val amplitude: () -> Float,
    // v1.7.0: what Purrsi is doing on its own right now (watching you, napping, playing) and a
    // one-shot cue ticket for a particle beat. Both are optional so every existing call site compiles.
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
    /** v1.8.0: opens the see-and-ask sheet. Falls back to clipboard so no call site is ever dead. */
    val onSee: () -> Unit = {},
    val onIsland: () -> Unit,
    val onForceSend: () -> Unit,
    val onOverlayPerm: () -> Unit,
    val onPet: () -> Unit,
    val onStudio: () -> Unit,
    // v1.6.1: the overlay panel's real controls. The home tiles are shortcuts; without these the
    // panel showed "show", "motion" and "dance" as cards whose taps did nothing.
    // Every default falls back to a control the caller already has, so no wiring is dead again.
    val onHidePanel: () -> Unit = {},
    val onMotion: () -> Unit = { onStudio() },
    val onDance: () -> Unit = { onPet() }
)

enum class HomeTile(val fa: String, val en: String) {
    VOICE("صدا", "Voice"),
    CHAT("فرمان", "Command"),
    FOCUS("تمرکز", "Focus"),
    STYLE("ظاهر", "Style"),
    CLIPBOARD("کلیپ‌بورد", "Clipboard"),
    ISLAND("جزیره", "Island"),
    // panel-only actions; they exist so the overlay and the home speak the same vocabulary
    HIDE("نشان بده", "Show"),
    MOTION("حرکت", "Motion"),
    DANCE("رقص", "Dance"),
    /** v1.8.0 — «ببین و بپرس»: one tap to ask about what is on screen. */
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
    return tagged(t, info)
}

internal fun HomeTile.label(fa: Boolean): String = if (fa) this.fa else this.en

/** Tags every tile with its own [HomeTile] so surface renderers can branch per tile without re-deriving it. */
private fun tagged(t: HomeTile, info: TileInfo): TileInfo =
    TileInfo(info.label, info.active, info.onClick, t, info.icon)

/** Which quick tiles a skin shows (exactly as in its mockup). */
/**
 * Tiles the floating overlay panel shows. Found on the device: the panel rendered «نشان بده», «حرکت»,
 * «رقص» and ten timer clock slots as cards, but none of them was connected to an action. The three
 * toggles are now real, and the timer row is exposed through [HomeTile.FOCUS] instead of nine dead cells.
 */
fun panelTiles(skin: DexSkin): List<HomeTile> = listOf(HomeTile.ISLAND, HomeTile.HIDE, HomeTile.MOTION, HomeTile.DANCE)

/**
 * The four controls under the hero — **one set, on all thirteen themes** (2.1.3).
 *
 * The set used to change per theme, and every variant repeated something the dock already does: `VOICE` is
 * the dock's microphone, `ISLAND` is the dock's «نمایش روی صفحه» button, and on GLASS the clipboard tile sat
 * next to a `SEE` tile that opens the same screen. So the block offered four buttons of which one or two did
 * nothing new. The rule now: a tile must be an action the dock does **not** have.
 *
 *   CHAT      — the command/chat screen (dock: chat icon *is* on some themes, but it is the destination of
 *               the tab bar, not of the dock; kept because it is the primary text entry).
 *   FOCUS     — start the focus timer.
 *   SEE       — «ببین و بپرس» on the current screen.
 *   CLIPBOARD — the clipboard panel (the only action that had no other entry point).
 *
 * `skin` is a parameter only so call sites keep passing the theme; if a theme ever needs a different *order*
 * that is a design change to argue for, not a per-theme list to quietly add.
 */
@Suppress("UNUSED_PARAMETER")
fun skinTiles(skin: DexSkin): List<HomeTile> =
    listOf(HomeTile.CHAT, HomeTile.FOCUS, HomeTile.SEE, HomeTile.CLIPBOARD)

@Composable
private fun PillIcon(c: Color, d: Dp) {
    Canvas(Modifier.size(d)) {
        val h = size.height * 0.42f
        drawRoundRect(c, topLeft = Offset(0f, (size.height - h) / 2), size = Size(size.width, h), cornerRadius = CornerRadius(h / 2), style = Stroke(1.6.dp.toPx()))
        drawCircle(c, radius = h * 0.22f, center = Offset(size.width * 0.72f, size.height / 2))
    }
}

// ================================================================================================
// Small data helpers
// ================================================================================================
@Composable
private fun rememberBatteryPercent(): Int {
    val context = LocalContext.current
    val v by produceState(initialValue = readBattery(context)) {
        while (true) {
            delay(60_000L)
            value = readBattery(context)
        }
    }
    return v
}

/** v14.3.6: falls back to the sticky battery broadcast; -1 = unknown (shown as «–», never a fake «0»). */
private fun readBattery(context: Context): Int {
    val prop = runCatching {
        (context.getSystemService(Context.BATTERY_SERVICE) as? BatteryManager)?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY) ?: -1
    }.getOrDefault(-1)
    if (prop in 1..100) return prop
    val sticky = runCatching {
        context.registerReceiver(null, android.content.IntentFilter(android.content.Intent.ACTION_BATTERY_CHANGED))?.let { i ->
            val l = i.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
            val sc = i.getIntExtra(BatteryManager.EXTRA_SCALE, 100).coerceAtLeast(1)
            if (l >= 0) l * 100 / sc else -1
        } ?: -1
    }.getOrDefault(-1)
    return when {
        sticky in 0..100 -> sticky
        prop == 0 -> 0
        else -> -1
    }
}

private fun batteryLabel(b: Int, isFa: Boolean): String = if (b < 0) "–" else if (isFa) DexBidi.num(b, true) else "$b"

private val FaWeekdays = arrayOf("یکشنبه", "دوشنبه", "سه‌شنبه", "چهارشنبه", "پنجشنبه", "جمعه", "شنبه")

/** Gregorian → Jalali (jalaali algorithm). Returns [y, m, d]. */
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

private fun dateLine(isFa: Boolean): String {
    val c = Calendar.getInstance()
    return if (isFa) {
        val j = gregorianToJalali(c.get(Calendar.YEAR), c.get(Calendar.MONTH) + 1, c.get(Calendar.DAY_OF_MONTH))
        val month = com.purrsi.feature.today.DexCalendar.monthName(j[1], com.purrsi.feature.today.DexCalendar.preferAfghan)
        "${FaWeekdays[c.get(Calendar.DAY_OF_WEEK) - 1]} · ${DexBidi.num(j[2], true)} $month"
    } else {
        java.text.SimpleDateFormat("EEE · d MMM", java.util.Locale.US).format(c.time).uppercase()
    }
}

private fun greeting(isFa: Boolean): String {
    val h = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    return when {
        h in 5..11 -> if (isFa) "صبح بخیر" else "Good morning"
        h in 12..16 -> if (isFa) "ظهر بخیر" else "Good afternoon"
        h in 17..20 -> if (isFa) "عصر بخیر" else "Good evening"
        else -> if (isFa) "شب بخیر" else "Good night"
    }
}

private fun sendMediaPlayPause(context: Context) {
    runCatching {
        val am = context.getSystemService(Context.AUDIO_SERVICE) as android.media.AudioManager
        val now = android.os.SystemClock.uptimeMillis()
        am.dispatchMediaKeyEvent(KeyEvent(now, now, KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE, 0))
        am.dispatchMediaKeyEvent(KeyEvent(now, now, KeyEvent.ACTION_UP, KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE, 0))
    }
}

/** What Purrsi is "saying" right now: his reply, else the live status. */
internal fun DexHomeState.line(): String = speech?.takeIf { it.isNotBlank() } ?: statusLabel


// ================================================================================================
// HEADER (brand row) + TAB ROW
// ================================================================================================
@Composable
fun DexSkinHeader(
    skin: DexSkin,
    isFa: Boolean,
    level: Int,
    hasKey: Boolean,
    onSettings: () -> Unit,
    onStudio: () -> Unit
) {
    val p = skin.palette
    val cfg = androidx.compose.ui.platform.LocalConfiguration.current
    // 2.1.3 — there used to be a `compact` branch here that swallowed the themed header and handed the row to
    // a stock «پرسی · settings · paw» bar whenever the screen was under 380dp or the font scale over 1.15.
    // The effect was that NOIR, CYBER, MATRIX, HOLO… all lost their masthead on a 360dp phone or at a large
    // font, and the screenshot matrix photographed the same generic header thirteen times under thirteen names.
    // Every theme keeps its own header now; the compact case is handled by each header's own sizing.
    val headerAction = dexActionSize(cfg.screenWidthDp, 2, 0, reservedDp = 120)
    when (skin) {
        DexSkin.NOIR -> NoirHeader(isFa, level, hasKey, onSettings, onStudio)
        DexSkin.CYBER -> Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(headerAction).clip(CutCornerShape(topEnd = 12.dp, bottomStart = 12.dp)).background(p.accent2).semantics { contentDescription = if (isFa) "استودیو" else "Studio"; role = Role.Button }
                .dexPress(accent = p.accent2, role = Role.Button, onClick = onStudio)
            ) { DexIconPaw(size = 20.dp, tint = Color.Black) }
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                GlitchTitle("PURRSI", if (cfg.screenWidthDp < 400) 24 else 30, listOf(Color(0xFFFCEE0A), Color(0xFF3DFFB0), Color(0xFFFF2A6D)))
                Text("NEURAL COMPANION v${dexShortVersion()}", color = p.accent.copy(alpha = 0.75f), fontSize = 11.sp, letterSpacing = 3.sp, fontFamily = DexSkinFonts.mono)
            }
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(headerAction).clip(CutCornerShape(topStart = 12.dp, bottomEnd = 12.dp)).background(p.accent.copy(alpha = 0.06f))
                    .border(1.5.dp, p.accent, CutCornerShape(topStart = 12.dp, bottomEnd = 12.dp)).semantics { contentDescription = if (isFa) "تنظیمات" else "Settings"; role = Role.Button }.clickable(role = Role.Button, onClick = onSettings)
            ) { DexIconSettings(size = 19.dp, tint = p.accent) }
        }
        DexSkin.GLASS -> Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.weight(1f)) {
                Text(greeting(isFa), color = Color.White.copy(alpha = 0.62f), fontSize = 13.sp)
                Text(if (isFa) "پرسی" else "Purrsi", color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Black)
            }
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(50.dp).glassBox(CircleShape).semantics { contentDescription = if (isFa) "تنظیمات" else "Settings"; role = Role.Button }.clickable(role = Role.Button, onClick = onSettings)
            ) { DexIconSettings(size = 20.dp, tint = Color.White) }
        }
        DexSkin.NOTHING -> Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
            Text("PURRSI", color = Color.White, fontSize = 15.sp, letterSpacing = 3.sp, fontFamily = DexSkinFonts.mono, fontWeight = FontWeight.Bold)
            Spacer(Modifier.width(10.dp))
            Text("( ${dexShortVersion()} )", color = Color(0xFF7A7A7A), fontSize = 13.sp, fontFamily = DexSkinFonts.mono)
            if (hasKey) {
                Spacer(Modifier.width(8.dp))
                Box(Modifier.size(6.dp).clip(CircleShape).background(Color(0xFFD71921)))
            }
            Spacer(Modifier.weight(1f))
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(48.dp).clip(CircleShape).border(1.dp, Color(0xFF3A3A3A), CircleShape).semantics { contentDescription = if (isFa) "تنظیمات" else "Settings"; role = Role.Button }.clickable(role = Role.Button, onClick = onSettings)
            ) { DexIconSettings(size = 18.dp, tint = Color.White) }
        }
        DexSkin.ARCADE -> Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(48.dp).pixelBox(Color(0xFFB8324F)).semantics { contentDescription = if (isFa) "تنظیمات" else "Settings"; role = Role.Button }.clickable(role = Role.Button, onClick = onSettings)
            ) { DexIconSettings(size = 17.dp, tint = Color.White) }
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                Text(
                    "PURRSI", color = Color(0xFFFFD23F), fontSize = 21.sp, fontFamily = DexSkinFonts.pixel,
                    style = TextStyle(shadow = Shadow(Color(0xFFB8324F), Offset(5f, 5f), 0f))
                )
                Spacer(Modifier.height(4.dp))
                Text("QUEST", color = Color(0xFF3DDC97), fontSize = 11.sp, fontFamily = DexSkinFonts.pixel, letterSpacing = 3.sp)
            }
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(48.dp).pixelBox(Color(0xFFB8324F)).semantics { contentDescription = if (isFa) "استودیو" else "Studio"; role = Role.Button }
                .dexPress(accent = p.accent2, role = Role.Button, onClick = onStudio)
            ) { Text("LV" + level.coerceIn(0, 99), color = Color.White, fontSize = 11.sp, fontFamily = DexSkinFonts.pixel) }
        }
        DexSkin.BRUTAL -> Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(end = 4.dp, bottom = 4.dp)) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(50.dp).brutalBox(Color.White, radius = 15.dp, offset = 4.dp).semantics { contentDescription = if (isFa) "تنظیمات" else "Settings"; role = Role.Button }.clickable(role = Role.Button, onClick = onSettings)
            ) { DexIconSettings(size = 20.dp, tint = Ink) }
            Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                Text(if (isFa) "پرسی" else "Purrsi", color = Ink, fontSize = 32.sp, fontWeight = FontWeight.Black)
                Text(
                    if (isFa) "آنلاین" else "ONLINE", color = Ink, fontSize = 11.sp, fontWeight = FontWeight.Black,
                    modifier = Modifier.align(Alignment.TopEnd).offset(x = (-6).dp, y = (-2).dp).graphicsLayer { rotationZ = -10f }
                        .brutalBox(Color(0xFFB8FF3C), radius = 8.dp, offset = 2.dp, stroke = 2.dp).padding(horizontal = 7.dp, vertical = 1.dp)
                )
            }
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(50.dp).brutalBox(Color(0xFFFF5CA8), radius = 15.dp, offset = 4.dp).semantics { contentDescription = if (isFa) "استودیو" else "Studio"; role = Role.Button }
                .dexPress(accent = p.accent2, role = Role.Button, onClick = onStudio)
            ) { DexIconPaw(size = 20.dp, tint = Ink) }
        }
        DexSkin.HOLO -> Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            HoloSquare(if (isFa) "تنظیمات" else "Settings", onSettings) { DexIconSettings(size = 18.dp, tint = p.primaryBright) }
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                // 2.1.2 — the header said "D·E·X·T·E·R", the name of a product that does not exist. Every other
                // theme prints the app's own name in its header, so HOLO does too; the hologram look stays in
                // the Orbitron face, the spacing and the glow.
                Text(
                    "PURRSI", color = p.primaryBright, fontSize = 21.sp, fontFamily = DexSkinFonts.orbitron, fontWeight = FontWeight.Bold,
                    letterSpacing = 4.sp, style = TextStyle(shadow = Shadow(p.primaryBright.copy(alpha = 0.8f), Offset.Zero, 18f))
                )
                Text(if (isFa) "دستیار هوشمند شخصی" else "PERSONAL AI ASSISTANT", color = p.primaryBright.copy(alpha = 0.6f), fontSize = 11.sp)
            }
            HoloSquare(if (isFa) "استودیو" else "Studio", onStudio) { DexIconGrid(size = 18.dp, tint = p.primaryBright) }
        }
        DexSkin.SYNTHWAVE -> Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(48.dp).skinSurface(skin, SkinRole.BUTTON).semantics { contentDescription = if (isFa) "تنظیمات" else "Settings"; role = Role.Button }.clickable(role = Role.Button, onClick = onSettings)) {
                DexIconSettings(size = 18.dp, tint = p.accent)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                Text(
                    "PURRSI", fontSize = 28.sp, fontFamily = DexSkinFonts.orbitron, fontWeight = FontWeight.Black, letterSpacing = 2.sp,
                    style = TextStyle(
                        brush = Brush.verticalGradient(listOf(Color(0xFFFDE047), Color(0xFFFB923C), Color(0xFFDB2777))),
                        shadow = Shadow(Color(0xFFDB2777).copy(alpha = 0.8f), Offset.Zero, 22f)
                    )
                )
                // 2.1.5 — at 9sp with 4sp letter-spacing this line was a smudge under a 28sp gradient wordmark;
                // the requested fix was "remove it or make it legible". It is legible: 12sp mono, 2sp tracking,
                // and it says something (the theme's date) instead of a text-shaped grey bar.
                Text("OUTRUN · 1986", color = p.accent.copy(alpha = 0.9f), fontSize = 12.sp, fontFamily = DexSkinFonts.mono, letterSpacing = 2.sp)
            }
            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(48.dp).skinSurface(skin, SkinRole.BUTTON).semantics { contentDescription = if (isFa) "استودیو" else "Studio"; role = Role.Button }
                .dexPress(accent = p.accent2, role = Role.Button, onClick = onStudio)) {
                DexIconPaw(size = 18.dp, tint = p.accent)
            }
        }
        DexSkin.MATRIX -> Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(48.dp).skinSurface(skin, SkinRole.BUTTON).semantics { contentDescription = if (isFa) "تنظیمات" else "Settings"; role = Role.Button }.clickable(role = Role.Button, onClick = onSettings)) {
                DexIconSettings(size = 17.dp, tint = p.primaryGlow)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                val cursor = rememberPulse(DexSkinState.animatedEffects, 520, 0f, 1f)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("> PURRSI", color = p.primaryGlow, fontSize = 21.sp, fontFamily = DexSkinFonts.mono, fontWeight = FontWeight.Bold,
                        style = TextStyle(shadow = Shadow(p.primaryBright, Offset.Zero, 14f)))
                    Box(Modifier.padding(start = 3.dp).size(width = 10.dp, height = 20.dp).graphicsLayer { alpha = if (cursor() > 0.5f) 1f else 0f }.background(p.primaryGlow))
                }
                Text("wake up, neo…", color = p.primaryBright.copy(alpha = 0.6f), fontSize = 11.sp, fontFamily = DexSkinFonts.mono)
            }
            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(48.dp).skinSurface(skin, SkinRole.BUTTON).semantics { contentDescription = if (isFa) "استودیو" else "Studio"; role = Role.Button }
                .dexPress(accent = p.accent2, role = Role.Button, onClick = onStudio)) {
                DexIconPaw(size = 17.dp, tint = p.primaryGlow)
            }
        }
        DexSkin.SAKURA -> Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(48.dp).skinSurface(skin, SkinRole.BUTTON).semantics { contentDescription = if (isFa) "تنظیمات" else "Settings"; role = Role.Button }.clickable(role = Role.Button, onClick = onSettings)) {
                DexIconSettings(size = 18.dp, tint = p.primaryGlow)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                Text(if (isFa) "پرسی" else "Purrsi", color = Color(0xFFFCE7F3), fontSize = 28.sp, fontWeight = FontWeight.Black,
                    style = TextStyle(shadow = Shadow(Color(0xFFF472B6).copy(alpha = 0.7f), Offset.Zero, 20f)))
                Text(if (isFa) "باغ آرام" else "Quiet garden", color = p.primaryGlow.copy(alpha = 0.8f), fontSize = 11.sp)
            }
            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(48.dp).skinSurface(skin, SkinRole.BUTTON).semantics { contentDescription = if (isFa) "استودیو" else "Studio"; role = Role.Button }
                .dexPress(accent = p.accent2, role = Role.Button, onClick = onStudio)) {
                DexIconPaw(size = 18.dp, tint = p.primaryGlow)
            }
        }
        DexSkin.EMBER -> WarmSkinHeader(skin, isFa, onSettings, onStudio)
        DexSkin.OCEAN -> OceanSkinHeader(skin, isFa, onSettings, onStudio)
        DexSkin.GOLD -> GoldSkinHeader(skin, isFa, onSettings, onStudio)
        DexSkin.NOIR -> NoirHeader(isFa, level, hasKey, onSettings, onStudio)
    }
}

/**
 * NOIR — 2.1.3. Editorial masthead: the name set small and wide with a gold rule above and below it, the
 * level as a serif numeral on the left, two hairline actions on the right. No glow, no icon in the middle.
 */
@Composable
private fun NoirHeader(isFa: Boolean, level: Int, hasKey: Boolean, onSettings: () -> Unit, onStudio: () -> Unit) {
    val p = DexSkin.NOIR.palette
    // 2.1.3 — the masthead used to be a single row: round settings button, growth-less centred column, round
    // studio button. The centre column has zero minimum width, so on a 360dp screen the title ate the row, the
    // studio button was measured to 0dp, and the theme lost half its header. Two rows instead — name and
    // edition over a gold rule, actions under it — is the editorial shape anyway, and it cannot starve.
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.fillMaxWidth().height(1.dp).background(p.primary.copy(alpha = 0.55f)))
        Spacer(Modifier.height(9.dp))
        Text(
            if (isFa) "پرسی" else "PURRSI",
            color = p.text, fontSize = 20.sp, fontWeight = FontWeight.Medium,
            letterSpacing = if (isFa) 1.sp else 7.sp, maxLines = 1
        )
        Spacer(Modifier.height(3.dp))
        Text(
            (if (isFa) "شمارهٔ " else "EDITION ") + String.format(java.util.Locale.US, "%02d", level) +
                (if (hasKey) " · " + (if (isFa) "کلید فعال" else "KEY ON") else ""),
            color = p.muted, fontSize = 11.sp, letterSpacing = 2.sp, maxLines = 1
        )
        Spacer(Modifier.height(9.dp))
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(48.dp).clip(CircleShape).border(1.dp, p.border, CircleShape)
                    .semantics { contentDescription = if (isFa) "تنظیمات" else "Settings"; role = Role.Button }
                    .clickable(role = Role.Button, onClick = onSettings)
            ) { DexIconSettings(size = 17.dp, tint = p.muted) }
            // a hairline between the two actions, the way a masthead separates its folios
            Box(Modifier.weight(1f).height(1.dp).padding(horizontal = 10.dp).background(p.border.copy(alpha = 0.7f)))
            Box(Modifier.size(48.dp).clip(CircleShape).border(1.dp, p.border, CircleShape).clickable(role = Role.Button, onClick = onStudio)
                .semantics { contentDescription = if (isFa) "استودیو" else "Studio"; role = Role.Button },
                contentAlignment = Alignment.Center) { DexIconGrid(size = 17.dp, tint = p.muted) }
        }
        Spacer(Modifier.height(9.dp))
        Box(Modifier.fillMaxWidth().height(1.dp).background(p.primary.copy(alpha = 0.22f)))
    }
}

@Composable
private fun WarmSkinHeader(skin: DexSkin, isFa: Boolean, onSettings: () -> Unit, onStudio: () -> Unit) {
    val p = skin.palette
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(48.dp).clip(RoundedCornerShape(16.dp)).background(p.primaryBright.copy(alpha = 0.10f))
                .border(1.dp, p.primaryBright.copy(alpha = 0.55f), RoundedCornerShape(16.dp)).semantics { contentDescription = if (isFa) "تنظیمات" else "Settings"; role = Role.Button }.clickable(role = Role.Button, onClick = onSettings)
        ) { DexIconSettings(size = 18.dp, tint = p.primaryGlow) }
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
            Text(
                if (isFa) "پرسی" else "PURRSI", fontSize = 27.sp, fontFamily = if (isFa) null else DexSkinFonts.orbitron, fontWeight = FontWeight.Black,
                style = TextStyle(
                    brush = Brush.verticalGradient(listOf(Color(0xFFFDBA74), Color(0xFFF97316), Color(0xFFEF4444))),
                    shadow = Shadow(Color(0xFFF97316).copy(alpha = 0.7f), Offset.Zero, 18f)
                )
            )
            Text(if (isFa) "گرم و آرام" else "SLOW BURN", color = p.primaryGlow.copy(alpha = 0.75f), fontSize = 11.sp, letterSpacing = 2.sp)
        }
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(48.dp).clip(RoundedCornerShape(16.dp)).background(p.primaryBright.copy(alpha = 0.10f))
                .border(1.dp, p.primaryBright.copy(alpha = 0.55f), RoundedCornerShape(16.dp)).semantics { contentDescription = if (isFa) "استودیو" else "Studio"; role = Role.Button }
                .dexPress(accent = p.accent2, role = Role.Button, onClick = onStudio)
        ) { DexIconPaw(size = 18.dp, tint = p.primaryGlow) }
    }
}

@Composable
private fun OceanSkinHeader(skin: DexSkin, isFa: Boolean, onSettings: () -> Unit, onStudio: () -> Unit) {
    val p = skin.palette
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(48.dp).clip(CircleShape).background(p.accent.copy(alpha = 0.12f))
                .border(1.dp, p.accent.copy(alpha = 0.45f), CircleShape).semantics { contentDescription = if (isFa) "تنظیمات" else "Settings"; role = Role.Button }.clickable(role = Role.Button, onClick = onSettings)
        ) { DexIconSettings(size = 18.dp, tint = p.primaryGlow) }
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
            Text(
                if (isFa) "پرسی" else "PURRSI", color = p.text, fontSize = 26.sp,
                fontFamily = if (isFa) null else DexSkinFonts.mono, fontWeight = FontWeight.Bold, letterSpacing = 4.sp,
                style = TextStyle(shadow = Shadow(p.primaryBright.copy(alpha = 0.8f), Offset.Zero, 20f))
            )
            Text(if (isFa) "جریان آرام" else "DEEP CURRENT", color = p.accent.copy(alpha = 0.8f), fontSize = 11.sp, letterSpacing = 3.sp, fontFamily = DexSkinFonts.mono)
        }
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(48.dp).clip(CircleShape).background(p.accent.copy(alpha = 0.12f))
                .border(1.dp, p.accent.copy(alpha = 0.45f), CircleShape).semantics { contentDescription = if (isFa) "استودیو" else "Studio"; role = Role.Button }
                .dexPress(accent = p.accent2, role = Role.Button, onClick = onStudio)
        ) { DexIconPaw(size = 18.dp, tint = p.primaryGlow) }
    }
}

@Composable
private fun GoldSkinHeader(skin: DexSkin, isFa: Boolean, onSettings: () -> Unit, onStudio: () -> Unit) {
    val p = skin.palette
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(48.dp).clip(RoundedCornerShape(12.dp)).background(p.primaryBright.copy(alpha = 0.08f))
                .border(1.dp, p.primaryGlow.copy(alpha = 0.6f), RoundedCornerShape(12.dp)).semantics { contentDescription = if (isFa) "تنظیمات" else "Settings"; role = Role.Button }.clickable(role = Role.Button, onClick = onSettings)
        ) { DexIconSettings(size = 18.dp, tint = p.primaryGlow) }
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
            Text(
                if (isFa) "پرسی" else "PURRSI", fontSize = 24.sp, fontFamily = if (isFa) null else DexSkinFonts.orbitron, fontWeight = FontWeight.Bold,
                letterSpacing = 5.sp,
                style = TextStyle(
                    brush = Brush.verticalGradient(listOf(Color(0xFFFFF1C1), Color(0xFFE9C46A), Color(0xFFB08D57))),
                    shadow = Shadow(Color(0xFFE9C46A).copy(alpha = 0.5f), Offset.Zero, 16f)
                )
            )
            Text(if (isFa) "نسخهٔ لوکس" else "LUXE EDITION", color = p.muted, fontSize = 11.sp, letterSpacing = 3.sp, fontFamily = DexSkinFonts.mono)
        }
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(48.dp).clip(RoundedCornerShape(12.dp)).background(p.primaryBright.copy(alpha = 0.08f))
                .border(1.dp, p.primaryGlow.copy(alpha = 0.6f), RoundedCornerShape(12.dp)).semantics { contentDescription = if (isFa) "استودیو" else "Studio"; role = Role.Button }
                .dexPress(accent = p.accent2, role = Role.Button, onClick = onStudio)
        ) { DexIconPaw(size = 18.dp, tint = p.primaryGlow) }
    }
}

@Composable
private fun HoloSquare(label: String, onClick: () -> Unit, content: @Composable () -> Unit) {
    val p = DexSkin.HOLO.palette
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.size(48.dp).clip(RoundedCornerShape(12.dp)).background(p.primaryBright.copy(alpha = 0.05f))
            .border(1.dp, p.primaryBright.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
            .semantics { contentDescription = label; role = Role.Button }
            .clickable(role = Role.Button, onClick = onClick)
    ) { content() }
}

@Composable
private fun GlitchTitle(text: String, sizeSp: Int, colors: List<Color>) {
    val fx = DexSkinState.animatedEffects
    val jitter = rememberPulse(fx, 180, -1f, 1f)
    Box {
        Text(text, color = Color(0xFFFF2A6D).copy(alpha = 0.75f), fontSize = sizeSp.sp, fontFamily = DexSkinFonts.orbitron, fontWeight = FontWeight.Black,
            letterSpacing = 3.sp, modifier = Modifier.graphicsLayer { translationX = -2.5f * density + jitter() * density })
        Text(text, color = Color(0xFF00F0FF).copy(alpha = 0.75f), fontSize = sizeSp.sp, fontFamily = DexSkinFonts.orbitron, fontWeight = FontWeight.Black,
            letterSpacing = 3.sp, modifier = Modifier.graphicsLayer { translationX = 2.5f * density - jitter() * density })
        Text(text, fontSize = sizeSp.sp, fontFamily = DexSkinFonts.orbitron, fontWeight = FontWeight.Black, letterSpacing = 3.sp,
            style = TextStyle(brush = Brush.linearGradient(colors)))
    }
}

/** Voice / Chat / Hub switcher + quick icons, styled per skin. */
@Composable
fun DexSkinTabs(
    skin: DexSkin,
    isFa: Boolean,
    mainTab: Int,
    hubDot: Boolean,
    showIslandButton: Boolean,
    catInsideNotch: Boolean,
    /** 1.9.2: false on the Voice tab, where the dock already owns navigation. */
    showSwitcher: Boolean = true,
    onTab: (Int) -> Unit,
    onSearch: () -> Unit,
    onClipboard: () -> Unit,
    onSee: () -> Unit = {},
    onIsland: () -> Unit
) {
    val labels = if (isFa) listOf("صدا", "گفتگو", "میز کار") else listOf("Voice", "Chat", "Hub")
    val cfg = androidx.compose.ui.platform.LocalConfiguration.current
    val compact = cfg.screenWidthDp < 380 || LocalDensity.current.fontScale > 1.15f
    val iconTint = skinContent(skin, SkinRole.BUTTON)
    val brutal = skin == DexSkin.BRUTAL
    // 1.8.1: the row is one line that must fit. Actions shrink (48 → 34dp) before anything is pushed
    // off the edge; the tab track takes whatever is left.
    val actionCount = if (showIslandButton) 3 else 2
    val gap = if (brutal) 10 else 7
    val actionSize = dexActionSize(cfg.screenWidthDp, actionCount, gap, reservedDp = 132)

    if (compact) {
        // Give the three navigation labels the full row; keep utility actions on their own row.
        // This prevents scaled Persian labels and fixed-size icon buttons from colliding.
        Column(
            modifier = Modifier.fillMaxWidth().padding(end = if (brutal) 4.dp else 0.dp, bottom = if (brutal) 4.dp else 0.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            if (showSwitcher) SkinTabTrack(skin, labels, mainTab, hubDot, onTab, Modifier.fillMaxWidth())
            Row(
                horizontalArrangement = if (showSwitcher) Arrangement.spacedBy(8.dp) else Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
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
        // Fixed height avoids fillMaxHeight expanding the selected pill to the parent's full height.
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
    size: androidx.compose.ui.unit.Dp = 48.dp,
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

/**
 * 2.1.3 — the entrance of block [index] in the home column.
 *
 * A top-level composable rather than a lambda inside [DexSkinHome]: `rememberStagger` is @Composable, and a
 * @Composable call cannot be made from a plain lambda (CI: "`@Composable` invocations can only happen from the
 * context of a `@Composable` function"). Keeping it here also means every theme gets the same entrance and the
 * same `animatedEffects` gate, instead of each block deciding for itself.
 */
@Composable
private fun blockEnter(index: Int): Modifier =
    if (DexSkinState.animatedEffects) rememberStagger(index) else Modifier

// ================================================================================================
// HOME
// ================================================================================================
@Composable
fun DexSkinHome(
    skin: DexSkin,
    s: DexHomeState,
    a: DexHomeActions,
    sprite: @Composable (Dp) -> Unit,
    /** v1.8.0: tapping the day card opens the pet sheet (identity, shop, week, trips). */
    onOpenPetCard: () -> Unit = {}
) {
    if (com.purrsi.BuildConfig.DEX_QA_ENABLED && skin in setOf(DexSkin.OCEAN, DexSkin.CYBER,
            DexSkin.SAKURA, DexSkin.ARCADE, DexSkin.GLASS, DexSkin.SYNTHWAVE)) {
        com.purrsi.diag.scene3d.ThemedConceptHome(skin.id, s, a, sprite, onOpenPetCard)
        return
    }
    BoxWithConstraints(Modifier.fillMaxSize()) {
        // 1.5.0 "motion": the home spine settles in on switch instead of snapping. Springy but short
        // (damping 0.75 / stiffness 380 lands around 240–300 ms), and it holds still entirely when
        // effects are off, when the app is calm, or when the system asks for reduced motion.
        // v1.7.0: simply opening this screen means the user is here, so the idle-calm freeze must not
        // start while they are looking at it. Battery intent is kept: calm still starts after 20 s of no
        // touch, this only re-stamps that clock on entry and on every switch.
        LaunchedEffect(skin) { DexSkinState.keepAwake() }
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
        // 2.1.1: the rule is "one screen, nothing cut, no scroll".
        //  - The theme is measured once and, if it fits, laid out at its natural height.
        //  - If it does not fit, the whole block scales uniformly (never squashed on one axis), floored
        //    at 0.72 so captions stay readable. There is no scroll fallback: the scroll is what presented
        //    itself to the user as a card cut off above the dock.
        // The lambda is annotated because Kotlin cannot infer the type of a composable lambda whose
        // body is a composable call chain (CI: "Cannot infer type for this parameter").
        // 2.1.2 — "no extra space" cannot be solved per theme: every theme has a different number of blocks,
        // so pinning them to the top of the stage left the leftover space pooled under the last one (GLASS and
        // MATRIX showed it as a band above the dock) and a bigger hero just moved the pool elsewhere. The column
        // now distributes the leftover *between* the blocks (`SpaceBetween`), evenly, whatever their count; the
        // gap still never shrinks below 12dp, and on a screen that is full it is exactly 12dp.
        // 2.1.4 — the fill factor. The stage knows its height; DexFitBox reports the theme's natural height
        // once it has measured. Whatever is left over is handed to the pet (and only to the pet): a theme that
        // is 20% short draws its Purrsi 20% bigger instead of parking the space in a gap. The cap keeps a very
        // short theme from growing a cartoon-sized cat, and it never exceeds the width either, so nothing
        // clips. Everything is *sized* (no `graphicsLayer` upscale), so text stays crisp.
        val stagePx = androidx.compose.ui.platform.LocalDensity.current.run { maxHeight.toPx() }
        var naturalPx by remember { mutableIntStateOf(0) }
        val fill: Float = if (naturalPx > 0 && stagePx > 0 && naturalPx < stagePx) {
            (stagePx / naturalPx).coerceIn(1f, 1.18f)
        } else 1f
        val fillSprite: @Composable (Dp) -> Unit = { size -> sprite(size * fill) }
        val themeContent: @Composable () -> Unit = @Composable {
        // 2.1.3 — the blocks of the theme arrive one after another instead of appearing all at once. This is
        // the "more animation" the user asked for, and it is done at ONE place (here) rather than in thirteen
        // themes: each block is wrapped in the same stagger modifier, so the order is the reading order, the
        // step is `DexMotion.STAGGER_STEP_MS`, and reduce-motion / animated-off snap everything to its final
        // state instantly (see rememberStagger).
        // 2.1.4 — "full screen, fitted to the phone" (the user's standing complaint). This column used to be
        // `spacedBy(12.dp, CenterVertically)` and only `fillMaxWidth`, so it was exactly as tall as its
        // content: a theme with fewer/shorter blocks sat in the middle of the stage with the leftover pooled
        // above AND below it, and every theme floated by a different amount. The column now takes the whole
        // stage height and spreads its blocks to fill it, with 12dp as the *minimum* gap, so
        // "short" themes fill the screen instead of hovering in it. If the content is still taller than the
        // stage, DexFitBox scales the whole block down as before — nothing is cut, nothing is padded.
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            // 2.1.4 — the screen is filled by *content*, not by stretched gaps.
            //
            // Two earlier attempts failed here: `CenterVertically` on a self-sized column pooled the leftover
            // above and below the theme (every theme floated at a different height, half-empty), and
            // `SpaceBetween` on a stage-height column turned the leftover into one huge void inside the theme
            // (HOLO's empty half). So the column keeps its honest 12dp rhythm and the leftover is absorbed by
            // the thing the theme is *for*: the pet grows into it (see `fillSprite` below). Gaps stay 12dp on
            // every screen; nothing is padded, nothing is stretched.
            verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
            modifier = Modifier.fillMaxWidth()
                // 2.1.0 — alignment. Every theme piece is laid out in this ONE centred column now, and the
                // column is clipped to its own width, so a block that paints past the right edge (the
                // BRUTAL hero's offset shadow, the CYBER ticker) is cut at the same x as everything else
                // instead of making the screen look 20dp off-centre.
                .clipToBounds()
                .graphicsLayer {
                    alpha = f
                    translationY = (1f - f) * 18.dp.toPx()
                    scaleX = 0.985f + 0.015f * f
                    scaleY = 0.985f + 0.015f * f
                }
        ) {
            // v1.8.0: the strip used to sit at the very end of a scrollable column, so in six themes it
            // was below the fold and simply not there. It is the first thing under the header now, in all
            // thirteen themes, which is also where a "today" line belongs.
            // v1.8.0: the strip grew into the «روزِ پرسی» card — identity, care progress, coins and
            // the real week. It stays the first block under the header in every theme, and it is now
            // also the entry point to the new pet sheet.
            // `blockEnter(0)` is the entrance of the first block, so the screen reads top-down.
            Box(Modifier.fillMaxWidth().then(blockEnter(0))) {
            DexSkinPetCard(
                skin = skin,
                isFa = s.isFa,
                // 2.1.0: no extra 2dp here — every block in the column is separated by the same 12dp, so
                // the gap above and below the day card is identical to every other gap on the screen.
                onClick = onOpenPetCard
            )
            }
            // The blocks stay children of a Column so their `ColumnScope` receivers survive (they are
            // ColumnScope extensions); this inner column carries the stagger and the same 12dp gap, so the
            // rhythm is unchanged.
            // 2.1.4 — the theme's own blocks take most of the stage (60%) and spread *between themselves*.
            // Without this the outer SpaceBetween had exactly two children (the day card and this column), so
            // a three-block theme put all of its leftover into one gap under the day card — the big void in
            // HOLO/SYNTHWAVE. Distributing inside the block keeps the reading order tight and still fills the
            // phone; a theme whose blocks already exceed 60% keeps its natural 12dp rhythm.
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth().then(blockEnter(1))
            ) {
            when (skin) {
                DexSkin.CYBER -> CyberHome(s, a, fillSprite)
                DexSkin.GLASS -> GlassHome(s, a, fillSprite)
                DexSkin.NOTHING -> NothingHome(s, a)
                DexSkin.ARCADE -> ArcadeHome(s, a)
                DexSkin.BRUTAL -> BrutalHome(s, a, fillSprite)
                DexSkin.HOLO -> HoloHome(s, a, fillSprite)
                // 1.6.0: one skin, one structure. These six used to share GenericHome, which is why
                // thirteen themes still read as one app in thirteen palettes.
                DexSkin.MATRIX -> MatrixLayout(s, a, fillSprite)
                DexSkin.SYNTHWAVE -> SynthwaveLayout(s, a, fillSprite)
                DexSkin.SAKURA -> SakuraLayout(s, a, fillSprite)
                DexSkin.EMBER -> EmberLayout(s, a, fillSprite)
                DexSkin.OCEAN -> OceanLayout(s, a, fillSprite)
                DexSkin.GOLD -> GoldLayout(s, a, fillSprite)
                else -> GenericHome(skin, s, a, fillSprite)
            }
            }
        }
        }
        // 2.1.0: the column above is the only place that lays the screen out. Because that column is
        // scaled as a whole, `Modifier.dexPress` must not add its own child scale on top of it (the
        // parent scale multiplied the press and the label slid off its own tile). The local says so once,
        // so every tile, tab and header button in every theme obeys it.
        androidx.compose.runtime.CompositionLocalProvider(com.purrsi.ui.LocalDexHomeScaled provides true) {
            // 2.1.1 — the scroll fallback is gone.
            //
            // It was the actual cause of every "بریدگی" in the 2.1.0 screenshots: a theme one block taller
            // than the stage did not scale at all, it silently became a `verticalScroll`, and the scroll
            // clipped its last card at the stage edge — right above the dock. GLASS, HOLO, CYBER, NOTHING,
            // SAKURA and OCEAN were all rendering at 100% and being cut, while the shorter themes were the
            // only ones that fitted. There is no scroll any more: the block always scales to the stage, so
            // what you see is the whole screen, in all thirteen themes, on every phone.
            DexFitBox(
                modifier = Modifier.fillMaxSize(),
                // 2.1.4 — 0.80, because SAKURA/SYNTHWAVE/MATRIX gained the blocks they were missing and now
                // measure taller than a 360×760dp stage: at 0.86 the last block ran under the dock and was cut,
                // which is the "بریدگی" the user keeps reporting. At 0.80 the whole theme shrinks to fit and
                // 11sp captions land at 8.8sp — small, but visible, and *nothing is clipped*. Clipping is the
                // one outcome that is never acceptable here.
                minScale = 0.80f,
                centerVertically = false,
                fillMaxHeight = true,
                contentAlignment = Alignment.Center,
                onNaturalHeightPx = { if (it != naturalPx) naturalPx = it }
            ) { themeContent() }
        }
    }
}

/** "Send now" while listening / overlay-permission prompt — shared by every skin. */
@Composable
private fun HomeExtras(skin: DexSkin, s: DexHomeState, a: DexHomeActions) {
    val fg = skinContent(skin, SkinRole.CHIP)
    if (s.liveState == LiveState.LISTENING) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(vertical = 4.dp).skinSurface(skin, SkinRole.CHIP).clickable(role = Role.Button, onClick = a.onForceSend).defaultMinSize(minHeight = 48.dp).padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            DexIconSend(size = 12.dp, tint = fg)
            Spacer(Modifier.width(6.dp))
            Text(if (s.isFa) "پایان صحبت و ارسال" else "Send now", color = fg, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
        }
    } else if (!s.hasOverlayPermission) {
        Text(
            if (s.isFa) "فعال‌سازی مجوز نمایش روی برنامه‌ها" else "Enable overlay permission",
            color = fg, fontSize = 11.sp, fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(vertical = 4.dp).skinSurface(skin, SkinRole.CHIP).clickable(role = Role.Button, onClick = a.onOverlayPerm).defaultMinSize(minHeight = 48.dp).padding(horizontal = 14.dp, vertical = 10.dp)
        )
    }
    val stateColor = when (s.liveState) {
        LiveState.LISTENING -> Color(0xFF34D399)
        LiveState.SPEAKING -> Color(0xFF60A5FA)
        LiveState.THINKING -> Color(0xFFFBBF24)
        LiveState.ERROR -> Color(0xFFF87171)
        else -> skin.palette.accent
    }
    // 1.8.1: the prominent "Active on screen" status card was not clickable — a tap on the biggest
    // element of six themes did nothing. When overlay access is missing it now performs the fix
    // (grant permission); otherwise it opens Purrsi Studio, which is where the pet's on-screen
    // behaviour is configured. No dead surfaces on the home screen.
    val statusTap: (() -> Unit)? = if (!s.hasOverlayPermission) a.onOverlayPerm else a.onStudio
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth().padding(top = 5.dp, bottom = 3.dp)
            .skinSurface(skin, SkinRole.CHIP)
            .then(if (statusTap != null) Modifier.clickable(role = Role.Button, onClick = statusTap) else Modifier)
            .semantics {
                liveRegion = LiveRegionMode.Polite
                if (statusTap != null) contentDescription = if (s.isFa) "وضعیت دستیار — باز کردن استودیو" else "Assistant status — open studio"
            }
            .defaultMinSize(minHeight = 52.dp)
            .padding(horizontal = 13.dp, vertical = 8.dp)
    ) {
        Box(
            Modifier.size(9.dp).clip(CircleShape).background(stateColor)
        )
        Spacer(Modifier.width(9.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Text(
                if (s.isFa) "وضعیت دستیار" else "ASSISTANT STATUS",
                color = fg.copy(alpha = 0.62f), fontSize = 11.sp, fontWeight = FontWeight.Bold,
                letterSpacing = if (s.isFa) 0.sp else 1.1.sp
            )
            Text(
                s.statusLabel.ifBlank { if (s.isFa) "آمادهٔ فرمان" else "Ready for commands" },
                color = fg, fontSize = 12.sp, fontWeight = FontWeight.SemiBold,
                maxLines = 1, overflow = TextOverflow.Ellipsis
            )
        }
        Text(
            when (s.liveState) {
                LiveState.LISTENING -> if (s.isFa) "در حال شنیدن" else "LISTENING"
                LiveState.SPEAKING -> if (s.isFa) "در حال پاسخ" else "SPEAKING"
                LiveState.THINKING -> if (s.isFa) "در حال پردازش" else "THINKING"
                LiveState.ERROR -> if (s.isFa) "خطا" else "ERROR"
                else -> if (s.isFa) "آماده" else "READY"
            },
            color = stateColor, fontSize = 11.sp, fontWeight = FontWeight.Bold,
            maxLines = 1
        )
    }
}

@Composable
private fun TilesRow(skin: DexSkin, s: DexHomeState, a: DexHomeActions) {
    val tiles = skinTiles(skin)
    val widthDp = LocalDexWindow.current.width.value
    // Android's own breakpoints, not a theme's personality: below 600dp the window is COMPACT and the
    // tiles are twenty percent of the screen wide; from 600dp up it is MEDIUM/EXPANDED and they are not.
    // Before this, the layout was chosen by `themeSpecFor(skin).paintsItsOwnSurfaces && fontScale < 1.3`,
    // i.e. by which theme was on screen — so the same phone drew a 4-tile row on one theme and a
    // 2×2 block on the next, and the two blocks were a different height. The size class is the same on
    // every theme, so the block is too.
    val largeText = LocalDensity.current.fontScale >= 1.3f
    val twoColumns = widthDp >= 600f || largeText
    if (twoColumns) {
        Column(Modifier.fillMaxWidth()) {
            tiles.chunked(2).forEachIndexed { r, pair ->
                if (r > 0) Spacer(Modifier.height(if (skin == DexSkin.BRUTAL) 14.dp else 9.dp))
                DexSkinTileRow(skin) {
                    pair.forEach { t ->
                        val ti = tileInfo(t, s, a)
                        DexSkinTile(skin, tiles.indexOf(t), ti.label, ti.active, Modifier.weight(1f), ti.onClick) { c -> ti.icon(c, 18.dp) }
                    }
                }
            }
        }
    } else {
        DexSkinTileRow(skin) {
            tiles.forEachIndexed { i, t ->
                val ti = tileInfo(t, s, a)
                DexSkinTile(skin, i, ti.label, ti.active, Modifier.weight(1f), ti.onClick) { c -> ti.icon(c, 20.dp) }
            }
        }
    }
}

// ------------------------------------------------------------------------------------------------ CYBER
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ColumnScope.CyberHome(s: DexHomeState, a: DexHomeActions, sprite: @Composable (Dp) -> Unit) {
    val p = DexSkin.CYBER.palette
    // neural sync bar
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).clip(CutCornerShape(topEnd = 14.dp, bottomStart = 14.dp))
            .background(p.accent2.copy(alpha = 0.06f)).border(1.dp, p.accent2.copy(alpha = 0.55f), CutCornerShape(topEnd = 14.dp, bottomStart = 14.dp))
            .clickable(role = Role.Button, onClick = a.onStudio).padding(horizontal = 14.dp)
    ) {
        // HUD bracket: the signature element of this skin, drawn rather than decorated
        Text("◤", color = p.accent2, fontSize = 11.sp, fontFamily = DexSkinFonts.orbitron)
        Text(if (s.isFa) "سینک عصبی" else "NEURAL SYNC", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.width(10.dp))
        Canvas(Modifier.weight(1f).height(14.dp)) {
            val n = 14
            val on = (s.energy.coerceIn(0, 100) * n + 99) / 100
            val gap = 3.dp.toPx()
            val w = (size.width - gap * (n - 1)) / n
            for (i in 0 until n) {
                // RTL: fill from the start (right) side like the mockup
                val idx = if (layoutDirection == LayoutDirection.Rtl) n - 1 - i else i
                val x = idx * (w + gap)
                val path = Path().apply { moveTo(x + w * 0.35f, 0f); lineTo(x + w, 0f); lineTo(x + w * 0.65f, size.height); lineTo(x, size.height); close() }
                drawPath(path, if (i < on) p.accent2 else p.accent2.copy(alpha = 0.15f))
            }
        }
        Spacer(Modifier.width(10.dp))
        Text(if (s.isFa) DexBidi.num(s.energy, true) + "٪" else "${s.energy}%", color = p.accent2, fontSize = 14.sp, fontWeight = FontWeight.Bold, fontFamily = DexSkinFonts.orbitron)
    }
    DexSkinHero(DexSkin.CYBER, s.liveState, s.focusActive, s.mood, s.energy, s.level, s.isFa) { sprite(140.dp) }
    // Yellow ticker tape.
    // 1.8.1: it used to be `scaleX = 1.08` (which pushed both ends past the screen edge — the "◢" was
    // cut in half in the report) and it printed the same sentence twice, which is also the sentence the
    // status card below already shows. It is now exactly screen-wide, clipped to its own shape, and it
    // carries the *speech* when Purrsi has something to say, otherwise a plain status tagline — never a
    // duplicate of the card underneath.
    val fx = DexSkinState.animatedEffects
    val tickerLine = s.speech?.takeIf { it.isNotBlank() }
    val tagline = if (s.isFa) "سیستم پایدار" else "SYSTEM STABLE"
    val levelTag = if (s.isFa) "سطح ${DexBidi.num(s.level, true)}" else "LV ${s.level}"
    val segment = listOfNotNull(tickerLine, tagline, levelTag).joinToString(if (s.isFa) " ◢ " else " ◢ ")
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp)
            .clip(androidx.compose.foundation.shape.RoundedCornerShape(2.dp))
            .graphicsLayer { rotationZ = -1.2f }
            .background(p.accent2)
            .padding(vertical = 7.dp, horizontal = 10.dp)
    ) {
        Text(
            "◢ " + segment,
            color = Color.Black,
            fontSize = 12.sp,
            fontWeight = FontWeight.Black,
            maxLines = 1,
            overflow = TextOverflow.Clip,
            modifier = Modifier
                .fillMaxWidth()
                .then(if (fx && segment.length > 26) Modifier.basicMarquee(iterations = Int.MAX_VALUE, velocity = 40.dp) else Modifier)
        )
    }
    HomeExtras(DexSkin.CYBER, s, a)
    TilesRow(DexSkin.CYBER, s, a)
}

// ------------------------------------------------------------------------------------------------ GLASS
@Composable
private fun ColumnScope.GlassHome(s: DexHomeState, a: DexHomeActions, sprite: @Composable (Dp) -> Unit) {
    val context = LocalContext.current
    // hero card
    // 2.1.2 — the hero was a fixed 256dp plate holding ~170dp of content (the "اضافه‌گی" in the GLASS
    // screenshot). It is sized by its content now, and the sprite — which was the small thing in a big plate —
    // grew into the space that was being wasted.
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth().heightIn(min = 168.dp).clip(RoundedCornerShape(30.dp))
            .background(Brush.linearGradient(listOf(Color(0xFF8B5CF6).copy(alpha = 0.55f), Color(0xFFEC4899).copy(alpha = 0.22f), Color(0xFF3B82F6).copy(alpha = 0.30f))))
            .glassBox(RoundedCornerShape(30.dp), strong = true)
            .border(1.dp, Color.White.copy(alpha = 0.30f), RoundedCornerShape(30.dp))
            .clickable(onClick = a.onStudio).padding(horizontal = 18.dp)
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(
                if (s.speech.isNullOrBlank()) (if (s.isFa) "سرحالم!" else "Feeling great!") else (if (s.isFa) "پرسی:" else "Purrsi:"),
                color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Black
            )
            Text(
                s.speech?.takeIf { it.isNotBlank() } ?: (if (s.isFa) "${s.mood} · انرژی ${DexBidi.num(s.energy, true)}٪" else "${s.mood} · ${s.energy}% energy"),
                color = Color.White.copy(alpha = 0.72f), fontSize = 12.sp, maxLines = 3, overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(4.dp))
            GlassPill(if (s.live) s.statusLabel else if (s.isFa) "گوش به زنگ" else "On call")
            GlassPill(if (s.focusActive) (if (s.isFa) "حالت تمرکز" else "Focus mode") else (if (s.isFa) "حالت شاد" else "Happy mode"))
        }
        // 2.1.3 — the sprite sits in a soft halo with a slow rotating ring, so the right half of the card is
        // composed instead of "a small cat in a big box". The rotation is driven by the shared pulse clock and
        // stops dead when animated effects are off.
        Box(contentAlignment = Alignment.Center) {
            val spin = rememberSpin(DexSkinState.animatedEffects, 14000)
            Canvas(Modifier.size(156.dp).graphicsLayer { rotationZ = spin() }) {
                val st = 2.dp.toPx()
                drawArc(Color.White.copy(alpha = 0.35f), 0f, 120f, false,
                    style = Stroke(st, cap = StrokeCap.Round),
                    topLeft = Offset(st, st), size = Size(size.width - 2 * st, size.height - 2 * st))
                drawArc(Color(0xFFF9A8D4).copy(alpha = 0.55f), 180f, 60f, false,
                    style = Stroke(st, cap = StrokeCap.Round),
                    topLeft = Offset(st, st), size = Size(size.width - 2 * st, size.height - 2 * st))
            }
            Box(Modifier.size(132.dp).clip(CircleShape).background(Brush.radialGradient(listOf(Color.White.copy(alpha = 0.20f), Color.Transparent))))
            sprite(150.dp)
        }
    }
    // widgets
    val battery = rememberBatteryPercent()
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
        GlassRingWidget(
            Modifier.weight(1f), progress = battery.coerceAtLeast(0) / 100f, color = Color(0xFF34D399),
            value = batteryLabel(battery, s.isFa), label = if (s.isFa) "باتری" else "Battery"
        )
        val mins = if (s.focusActive) (s.focusRemainingSecs + 59) / 60 else 25
        GlassRingWidget(
            Modifier.weight(1f), progress = if (s.focusActive) (s.focusRemainingSecs / 1500f).coerceIn(0.05f, 1f) else 0.35f, color = Color(0xFFFBBF24),
            value = (if (s.isFa) DexBidi.num(mins, true) else "$mins") + "′", label = if (s.isFa) "تمرکز" else "Focus", onClick = a.onFocus
        )
    }
    // media / status wide card
    val np = remember3s { com.purrsi.data.PurrsiPreferences.getNowPlaying(context) }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth().height(74.dp).glassBox(RoundedCornerShape(24.dp))
            .background(Brush.horizontalGradient(listOf(Color(0xFF2563EB).copy(alpha = 0.35f), Color.Transparent)))
            .padding(horizontal = 12.dp)
    ) {
        Box(
            Modifier.size(50.dp).clip(RoundedCornerShape(14.dp))
                .background(Brush.linearGradient(listOf(Color(0xFFF43F5E), Color(0xFFF59E0B), Color(0xFFA78BFA))))
        )
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(np?.title ?: (if (s.isFa) "دستیار آماده‌ست" else "Assistant ready"), color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(np?.let { it.artist.ifBlank { it.appName } } ?: s.statusLabel, color = Color.White.copy(alpha = 0.65f), fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(48.dp).clip(CircleShape).background(Color.White)
                .semantics {
                    contentDescription = when {
                        np?.isPlaying == true -> if (s.isFa) "مکث رسانه" else "Pause media"
                        np != null -> if (s.isFa) "پخش رسانه" else "Play media"
                        else -> if (s.isFa) "شروع فرمان صوتی" else "Start voice command"
                    }
                    role = Role.Button
                }
                .clickable(role = Role.Button) { if (np != null) sendMediaPlayPause(context) else a.onMic() }
        ) {
            when {
                np?.isPlaying == true -> DexIconPause(size = 16.dp, tint = Color(0xFF111827))
                np != null -> DexIconPlay(size = 16.dp, tint = Color(0xFF111827))
                else -> DexIconMic(size = 18.dp, tint = Color(0xFF111827))
            }
        }
    }
    HomeExtras(DexSkin.GLASS, s, a)
    TilesRow(DexSkin.GLASS, s, a)
}

@Composable
private fun <T> remember3s(read: () -> T): T {
    val v by produceState(initialValue = read()) {
        while (true) {
            delay(3000L)
            value = read()
        }
    }
    return v
}

@Composable
private fun GlassPill(text: String) {
    Text(
        text, color = Color.White, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis,
        modifier = Modifier.clip(RoundedCornerShape(50)).background(Color.White.copy(alpha = 0.14f))
            .border(1.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(50)).padding(horizontal = 11.dp, vertical = 5.dp)
    )
}

@Composable
private fun GlassRingWidget(modifier: Modifier, progress: Float, color: Color, value: String, label: String, onClick: (() -> Unit)? = null) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.height(124.dp).glassBox(RoundedCornerShape(26.dp))
            .background(Brush.verticalGradient(listOf(Color(0xFF3B82F6).copy(alpha = 0.22f), Color.Transparent)))
            .then(if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier)
            .semantics { contentDescription = "$label: $value" }
            .padding(top = 12.dp, bottom = 8.dp)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(74.dp)) {
            Canvas(Modifier.fillMaxSize()) {
                val st = 8.dp.toPx()
                drawCircle(Color.White.copy(alpha = 0.16f), radius = size.minDimension / 2 - st / 2, style = Stroke(st))
                drawArc(color, -90f, 360f * progress.coerceIn(0f, 1f), false, style = Stroke(st, cap = StrokeCap.Round),
                    topLeft = Offset(st / 2, st / 2), size = Size(size.width - st, size.height - st))
                drawCircle(Color(0xFF1E1B3A), radius = size.minDimension / 2 - st - 2.dp.toPx())
            }
            Text(value, color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Black)
        }
        Spacer(Modifier.weight(1f))
        Text(label, color = Color.White.copy(alpha = 0.72f), fontSize = 12.sp)
    }
}

// ------------------------------------------------------------------------------------------------ NOTHING
@Composable
private fun ColumnScope.NothingHome(s: DexHomeState, a: DexHomeActions) {
    val blink = rememberPulse(DexSkinState.animatedEffects, 700, 0.15f, 1f)
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            DotMatrixText(rememberClockText(), 7.dp, Color.White, Color(0xFF1A1A1A))
        }
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            // 2.1.2 — same locale trap as the clock: the date/level digits were formatted with the device
            // locale and printed Latin-font Persian digits next to a dot-matrix clock.
            dateLine(s.isFa) + " · " + (if (s.isFa) "پرسی آنلاین" else "PURRSI ONLINE"),
            color = Color(0xFF8A8A8A), fontSize = 11.sp, fontFamily = if (s.isFa) null else DexSkinFonts.mono
        )
        Spacer(Modifier.width(6.dp))
        Box(Modifier.size(7.dp).graphicsLayer { alpha = blink() }.clip(CircleShape).background(NothingCoral))
    }
    if (!s.speech.isNullOrBlank() || s.live || s.statusIsError) {
        Text(
            s.line(), color = if (s.statusIsError) NothingCoral else Color.White, fontSize = 12.sp, textAlign = TextAlign.Center, maxLines = 3,
            overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(horizontal = 12.dp)
        )
    }
    Box(Modifier.clickable(onClick = a.onStudio)) {
        DexRetroSprite(RetroStyle.DOTS, s.pose, s.liveState, 196.dp)
    }
    // stats row with hairlines
    val battery = rememberBatteryPercent()
    Column(Modifier.fillMaxWidth()) {
        Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0xFF262626)))
        Row(Modifier.fillMaxWidth().height(72.dp), verticalAlignment = Alignment.CenterVertically) {
            NothingStat(Modifier.weight(1f), "${s.energy.coerceIn(0, 999)}", if (s.isFa) "انرژی" else "ENERGY", Color.White)
            Box(Modifier.width(1.dp).fillMaxHeight().background(Color(0xFF262626)))
            NothingStat(Modifier.weight(1f), if (battery < 0) "–" else "$battery", if (s.isFa) "باتری" else "BATTERY", Color.White)
            Box(Modifier.width(1.dp).fillMaxHeight().background(Color(0xFF262626)))
            // 2.1.5 — the level counter was #D71921 on the dot-matrix black: 3.6:1, the least readable number on
            // the theme's hero. The bright coral is 6.4:1 and is still "the one red" of the design.
            NothingStat(Modifier.weight(1f), String.format(java.util.Locale.US, "%02d", s.level.coerceIn(0, 99)), if (s.isFa) "سطح" else "LEVEL", NothingCoral)
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0xFF262626)))
    }
    HomeExtras(DexSkin.NOTHING, s, a)
    TilesRow(DexSkin.NOTHING, s, a)
}

@Composable
private fun NothingStat(modifier: Modifier, value: String, label: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = modifier) {
        Text(value, color = color, fontSize = 26.sp, fontFamily = DexSkinFonts.mono, fontWeight = FontWeight.Bold)
        Text(label, color = Color(0xFF8A8A8A), fontSize = 11.sp)
    }
}

// ------------------------------------------------------------------------------------------------ ARCADE
@Composable
private fun ColumnScope.ArcadeHome(s: DexHomeState, a: DexHomeActions) {
    val twinkle = rememberPulse(DexSkinState.animatedEffects, 900, 0.2f, 1f)
    Box(
        modifier = Modifier.fillMaxWidth().height(heroHeightFor(DexSkin.ARCADE)).pixelBox(Color(0xFF2B2A6B)).padding(3.dp).clickable(onClick = a.onStudio)
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val groundTop = size.height * 0.70f
            drawRect(Brush.verticalGradient(listOf(Color(0xFF2B2A6B), Color(0xFF5B3F9C)), endY = groundTop), size = Size(size.width, groundTop))
            // CRT lines over the sky
            var y = 0f
            while (y < groundTop) { drawRect(Color.Black.copy(alpha = 0.16f), Offset(0f, y), Size(size.width, 1.5f * density)); y += 4f * density }
            val tile = 10.dp.toPx()
            var gy = groundTop
            var row = 0
            while (gy < size.height) {
                var x = 0f
                var k = row
                while (x < size.width) {
                    drawRect(if (k % 2 == 0) Color(0xFF3DDC97) else Color(0xFF2FB67C), topLeft = Offset(x, gy), size = Size(tile, tile))
                    x += tile; k++
                }
                gy += tile; row++
            }
            drawRect(Color.Black, topLeft = Offset(0f, groundTop), size = Size(size.width, 3.dp.toPx()))
        }
        Canvas(Modifier.fillMaxSize().graphicsLayer { alpha = twinkle() }) {
            val px = 3.dp.toPx()
            listOf(0.12f to 0.15f, 0.70f to 0.10f, 0.86f to 0.42f, 0.30f to 0.50f, 0.55f to 0.22f).forEach { (fx, fy) ->
                drawRect(Color.White, topLeft = Offset(size.width * fx, size.height * fy), size = Size(px, px))
            }
        }
        Box(Modifier.align(Alignment.BottomCenter).padding(bottom = 30.dp)) {
            DexRetroSprite(RetroStyle.PIXELS, s.pose, s.liveState, 150.dp)
        }
        Text(
            s.speech?.takeIf { it.isNotBlank() } ?: if (s.live) s.statusLabel else if (s.isFa) "میو! بازی کنیم؟" else "MEOW! PLAY?",
            color = Color.Black, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis,
            modifier = Modifier.align(Alignment.TopEnd).padding(10.dp).width(150.dp).pixelBox(Color.White).padding(horizontal = 9.dp, vertical = 6.dp)
        )
    }
    // HP / Joy / XP
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(7.dp)) {
        ArcadeBar(if (s.isFa) "جان" else "HP", s.energy, Color(0xFFFF4F79))
        // 2.1.0: "JOY" was `40 + bond%60` and "XP" was `bond*7 % 100` — invented bars that went *down*
        // when the real number went up. Both now read the values the app actually owns.
        ArcadeBar(if (s.isFa) "شادی" else "JOY", s.moodJoy, Color(0xFFFFD23F))
        ArcadeBar("XP", s.xpProgress, Color(0xFF3DDC97))
    }
    HomeExtras(DexSkin.ARCADE, s, a)
    // menu 2x2
    val items = listOf(
        Triple((if (s.isFa) "▶ صحبت صوتی" else "▶ TALK"), true, a.onMic),
        Triple((if (s.isFa) "فرمان" else "COMMAND"), false, a.onChat),
        Triple(tileInfo(HomeTile.FOCUS, s, a).label, s.focusActive, a.onFocus),
        Triple((if (s.isFa) "فروشگاه لباس" else "OUTFIT SHOP"), false, a.onStudio)
    )
    // 2.1.1 — was a 2×2 stack of 48dp buttons (104dp tall), the shortest control block of the thirteen.
    // It is the shared tile row now, so ARCADE's block is the same height as every other theme's; the labels
    // keep coming from ARCADE's own item list and keep their pixel boxes.
    Row(Modifier.fillMaxWidth()) {
        DexSkinTileRow(DexSkin.ARCADE) {
            items.forEachIndexed { i, (label, sel, click) ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier.weight(1f).height(DexMetrics.Tile.stacked)
                        .pixelBox(if (sel) Color(0xFFFFD23F) else Color(0xFF2B2A6B))
                        .clickable(role = Role.Button, onClick = click).padding(6.dp)
                ) {
                    Text(label, color = if (sel) Color.Black else Color.White, fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                }
            }
        }
    }
}

@Composable
private fun ArcadeBar(label: String, value: Int, color: Color) {
    // 2.1.0 — the three meters share ONE label column and one alignment: the label sits inside a
    // fixed-width box, so the bar of every row starts at exactly the same x (before this the label's
    // font size changed per row and the bars began at three different places, which is what made this
    // block look ragged).
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Box(Modifier.width(46.dp), contentAlignment = Alignment.CenterStart) {
            Text(
                label, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1,
                fontFamily = DexSkinFonts.pixel
            )
        }
        Canvas(Modifier.weight(1f).height(14.dp)) {
            val n = 10
            val on = (value.coerceIn(0, 100) * n + 50) / 100
            val gap = 4.dp.toPx()
            val w = (size.width - gap * (n - 1)) / n
            for (i in 0 until n) {
                val idx = if (layoutDirection == LayoutDirection.Rtl) n - 1 - i else i
                val x = idx * (w + gap)
                drawRect(Color.Black, Offset(x, 0f), Size(w, size.height))
                drawRect(if (i < on) color else Color(0xFF3A3970), Offset(x + 2f, 2f), Size(w - 4f, size.height - 4f))
                if (i < on) drawRect(Color.White.copy(alpha = 0.35f), Offset(x + 2f, 2f), Size(w - 4f, 2.5f))
            }
        }
    }
}

// ------------------------------------------------------------------------------------------------ BRUTAL
@Composable
private fun ColumnScope.BrutalHome(s: DexHomeState, a: DexHomeActions, sprite: @Composable (Dp) -> Unit) {
    val wob = rememberPulse(DexSkinState.animatedEffects, 1200, -3f, 3f)
    Box(
        // 2.1.0: the hero height comes from the theme family (BrutalHome and BrutalHero used to disagree:
        // 268dp here, 244dp there), and the end padding equals the offset shadow exactly, so the shadow
        // never runs past the screen edge or leaves one side of the card narrower than the other.
        modifier = Modifier.fillMaxWidth().padding(end = 6.dp, bottom = 6.dp).height(heroHeightFor(DexSkin.BRUTAL))
            .brutalBox(Color(0xFF4D7CFE), radius = 28.dp, offset = 6.dp).clip(RoundedCornerShape(28.dp)).clickable(onClick = a.onStudio)
    ) {
        Canvas(Modifier.size(210.dp).align(Alignment.BottomCenter).offset(y = 36.dp)) {
            drawCircle(Color(0xFFFFD23F))
            drawCircle(Ink, style = Stroke(3.dp.toPx()))
        }
        Box(Modifier.align(Alignment.BottomCenter).padding(bottom = 4.dp)) { sprite(176.dp) }
        Text(
            s.speech?.takeIf { it.isNotBlank() } ?: if (s.live) s.statusLabel else if (s.isFa) "امروز چی کار کنیم رفیق؟" else "What are we doing today?",
            color = Ink, fontSize = 12.5.sp, fontWeight = FontWeight.Black, maxLines = 3, overflow = TextOverflow.Ellipsis,
            modifier = Modifier.align(Alignment.TopEnd).padding(14.dp).width(190.dp).graphicsLayer { rotationZ = wob() }
                .brutalBox(Color.White, radius = 14.dp, offset = 3.dp, stroke = 2.5.dp).padding(horizontal = 11.dp, vertical = 7.dp)
        )
        Text(
            (if (s.isFa) "انرژی ${DexBidi.num(s.energy, true)}٪ " else "Energy ${s.energy}% "),
            color = Ink, fontSize = 11.sp, fontWeight = FontWeight.Black,
            modifier = Modifier.align(Alignment.BottomStart).padding(start = 16.dp, bottom = 46.dp).graphicsLayer { rotationZ = -8f }
                .brutalBox(Color(0xFFB8FF3C), radius = 10.dp, offset = 3.dp, stroke = 2.5.dp).padding(horizontal = 9.dp, vertical = 3.dp)
        )
        Text(
            "LV ${s.level}", color = Ink, fontSize = 12.sp, fontWeight = FontWeight.Black,
            modifier = Modifier.align(Alignment.CenterEnd).padding(end = 16.dp, top = 40.dp).graphicsLayer { rotationZ = 9f }
                .brutalBox(Color(0xFFFF5CA8), radius = 10.dp, offset = 3.dp, stroke = 2.5.dp).padding(horizontal = 9.dp, vertical = 3.dp)
        )
    }
    HomeExtras(DexSkin.BRUTAL, s, a)
    // 2.1.1 — two 68dp rows (150dp with the gap) against a 72dp block everywhere else. Now one row of the
    // shared height, with BRUTAL's own hard shadows and its four sticker colours kept per cell.
    val colors = listOf(Color(0xFFFFD23F), Color(0xFFFF5CA8), Color(0xFFB8FF3C), Color.White)
    val tiles = skinTiles(DexSkin.BRUTAL)
    Row(Modifier.fillMaxWidth().padding(end = 5.dp)) {
        DexSkinTileRow(DexSkin.BRUTAL) {
            tiles.forEachIndexed { i, t ->
                val ti = tileInfo(t, s, a)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.weight(1f).height(DexMetrics.Tile.stacked)
                        .brutalBox(colors[i % colors.size], radius = 18.dp, offset = 5.dp)
                        .semantics { contentDescription = ti.label }
                        .clickable(role = Role.Button, onClick = ti.onClick)
                ) {
                    Text(ti.label, color = Ink, fontSize = 13.sp, fontWeight = FontWeight.Black, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Spacer(Modifier.width(6.dp))
                    ti.icon(Ink, 20.dp)
                }
            }
        }
    }
}

// ------------------------------------------------------------------------------------------------ HOLO
@Composable
private fun ColumnScope.HoloHome(s: DexHomeState, a: DexHomeActions, sprite: @Composable (Dp) -> Unit) {
    val p = DexSkin.HOLO.palette
    DexSkinHero(DexSkin.HOLO, s.liveState, s.focusActive, s.mood, s.energy, s.level, s.isFa) { sprite(124.dp) }
    // voice wave
    val fx = DexSkinState.animatedEffects
    val phase = rememberSpin(fx, 2400)
    Canvas(Modifier.fillMaxWidth().height(36.dp).padding(horizontal = 10.dp)) {
        val n = 28
        val gap = 4.dp.toPx()
        val w = (size.width - gap * (n - 1)) / n
        val amp = s.amplitude().coerceIn(0f, 1f)
        val ph = phase() / 360f * 6.283f
        for (i in 0 until n) {
            val base = 0.25f + 0.25f * kotlin.math.sin(i * 0.55f + ph).let { (it + 1f) / 2f }
            val hgt = size.height * (base + if (s.live) amp * 0.7f * kotlin.math.abs(kotlin.math.sin(i * 1.3f + ph * 2)) else 0f).coerceIn(0.12f, 1f)
            drawRoundRect(
                Brush.verticalGradient(listOf(p.primaryBright, p.accent.copy(alpha = 0.6f))),
                topLeft = Offset(i * (w + gap), (size.height - hgt) / 2), size = Size(w, hgt), cornerRadius = CornerRadius(w / 2)
            )
        }
    }
    Text(
        "«" + (s.speech?.takeIf { it.isNotBlank() } ?: if (s.live || s.statusIsError) s.statusLabel else if (s.isFa) "بگو پرسی… گوش می‌دم" else "Say “Purrsi”… I’m listening") + "»",
        color = if (s.statusIsError) Color(0xFFF87171) else p.text.copy(alpha = 0.85f), fontSize = 12.sp, textAlign = TextAlign.Center, maxLines = 3,
        overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(horizontal = 12.dp)
    )
    HomeExtras(DexSkin.HOLO, s, a)
    TilesRow(DexSkin.HOLO, s, a)
}

// ------------------------------------------------------------------------------------------------ SYNTH / MATRIX / SAKURA
@Composable
private fun ColumnScope.GenericHome(skin: DexSkin, s: DexHomeState, a: DexHomeActions, sprite: @Composable (Dp) -> Unit) {
    DexSkinVitalityChip(skin, s.mood, s.energy, s.isFa, s.focusActive, a.onStudio)
    DexSkinHero(skin, s.liveState, s.focusActive, s.mood, s.energy, s.level, s.isFa) { sprite(140.dp) }
    val p = skin.palette
    when (skin) {
        DexSkin.MATRIX -> Text(
            "> " + s.line() + "_", color = if (s.statusIsError) Color(0xFFEF4444) else p.primaryGlow, fontSize = 12.sp,
            fontFamily = if (s.isFa) null else DexSkinFonts.mono, maxLines = 3, overflow = TextOverflow.Ellipsis,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp)
        )
        else -> Text(
            s.line(), color = if (s.statusIsError) Color(0xFFF87171) else p.text.copy(alpha = 0.85f), fontSize = 12.sp, textAlign = TextAlign.Center,
            maxLines = 3, overflow = TextOverflow.Ellipsis,
            style = TextStyle(shadow = Shadow(p.primaryBright.copy(alpha = 0.6f), Offset.Zero, 12f)),
            modifier = Modifier.padding(horizontal = 12.dp)
        )
    }
    HomeExtras(skin, s, a)
    TilesRow(skin, s, a)
}

// ================================================================================================
// DOCK
// ================================================================================================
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
    /** 1.9.2: the glass dock's mark button selects the Voice tab. */
    onVoice: () -> Unit = {},
    micIcon: @Composable (Color, Boolean) -> Unit,
    pawIcon: @Composable (Color) -> Unit,
    markIcon: @Composable (Color) -> Unit
) {
    val petLabel = when {
        petActive && isFa -> "فعال روی صفحه"
        petActive -> "Active on screen"
        skin == DexSkin.CYBER && isFa -> "فعال‌سازی روی صفحه"
        isFa -> "نمایش روی صفحه"
        else -> "Show on screen"
    }
    val p = skin.palette
    // 2.1.1 — the dock is one band of one height on every theme.
    //
    // The dock is the last block of the screen, so its height decides where the home content ends: ARCADE's
    // pad is 104dp tall and HOLO's ring is 104dp, while the default row is 54dp. Measured against the stage,
    // that moved the whole screen up or down by up to 50dp depending on the theme — "the blocks are not the
    // same size". Tall themes keep their own art inside the band instead of growing past it.
    val dockHeight = DexMetrics.Tile.dock
    // 1.9.2: the glass/crystal group paints white icons on a light chip on light themes (the HOLO
    // screenshot had a near-invisible mic). Where the theme is light, icons use the theme's own
    // content colour, which is contrast-checked per skin.
    val onLightDock = p.isLight
    val crystalIcon = if (onLightDock) skinContent(skin, SkinRole.BUTTON) else Color.White
    when (skin) {
        DexSkin.CYBER -> Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
            CyberDockBtn(onMic, voiceRunning) { micIcon(p.primaryBright, voiceRunning) }
            Row(
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center,
                modifier = Modifier.weight(1f).height(56.dp).clip(CyberSlant).background(if (petActive) p.accent else p.accent2).clickable(onClick = onPet)
            ) {
                DexIconBolt(size = 18.dp, tint = Color.Black)
                Spacer(Modifier.width(8.dp))
                Text(petLabel, color = Color.Black, fontSize = 15.sp, fontWeight = FontWeight.Black, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            CyberDockBtn(onStudio, studioOpen) { pawIcon(p.primaryBright) }
        }
        DexSkin.GLASS -> Box(Modifier.fillMaxWidth().height(84.dp), contentAlignment = Alignment.BottomCenter) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly,
                modifier = Modifier.fillMaxWidth().height(64.dp).glassBox(RoundedCornerShape(40.dp))
            ) {
                // 1.9.2: this was `onClick = {}` — an unlabelled button with no action (a dead tap in the
                // dock of every glass theme). It selects the Voice tab, which is what its position means.
                GlassNavBtn(
                    active = true, onClick = onVoice,
                    description = if (isFa) "صدا" else "Voice"
                ) { com.purrsi.ui.PixelPurrsiMark(size = 14.dp, tintWhite = Color.White, tongueColor = Color(0xFFF472B6)) }
                GlassNavBtn(active = false, onClick = onChat, description = if (isFa) "گفتگو" else "Chat") {
                    DexIconChat(size = 20.dp, tint = if (onLightDock) crystalIcon else Color(0xFFF9A8D4))
                }
                Spacer(Modifier.width(70.dp))
                GlassNavBtn(active = petActive, onClick = onPet, description = petLabel) {
                    pawIcon(if (onLightDock) crystalIcon else Color.White.copy(alpha = 0.85f))
                }
                GlassNavBtn(active = studioOpen, onClick = onStudio, description = if (isFa) "استودیو" else "Studio") {
                    DexIconCrown(size = 19.dp, tint = if (onLightDock) crystalIcon else Color.White.copy(alpha = 0.85f))
                }
            }
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.align(Alignment.TopCenter).size(68.dp).clip(CircleShape)
                    .background(Brush.linearGradient(if (voiceRunning) listOf(Color(0xFF10B981), Color(0xFF06B6D4)) else listOf(Color(0xFF8B5CF6), Color(0xFFEC4899))))
                    .border(3.dp, Color.White.copy(alpha = 0.40f), CircleShape).clickable(onClick = onMic)
            ) { micIcon(Color.White, voiceRunning) }
        }
        DexSkin.NOTHING -> Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(52.dp).clip(CircleShape).background(Color(0xFF1A1A1A)).semantics { contentDescription = if (isFa) "استودیو" else "Studio"; role = Role.Button }
                .dexPress(accent = p.accent2, role = Role.Button, onClick = onStudio)) { pawIcon(Color.White) }
            Row(
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center,
                modifier = Modifier.weight(1f).height(54.dp).clip(RoundedCornerShape(50)).background(Color.White).clickable(onClick = onPet)
            ) {
                Box(Modifier.size(8.dp).clip(CircleShape).background(if (petActive) Color(0xFFD71921) else Color(0xFF9A9A9A)))
                Spacer(Modifier.width(9.dp))
                Text(petLabel, color = Color.Black, fontSize = 15.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(52.dp).clip(CircleShape).background(Color(0xFF1A1A1A)).clickable(onClick = onMic)
            ) { micIcon(if (voiceRunning) Color(0xFFD71921) else Color.White, voiceRunning) }
        }
        DexSkin.ARCADE -> ArcadePad(isFa, voiceRunning, petActive, onMic, onPet, onStudio, micIcon)
        DexSkin.BRUTAL -> Row(
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.fillMaxWidth().padding(end = 6.dp, bottom = 6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center,
                modifier = Modifier.weight(1f).height(60.dp).brutalBox(Ink, radius = 22.dp, shadow = Color(0xFFFF5CA8), offset = 6.dp).clickable(onClick = onPet)
            ) { Text("$petLabel ", color = Color(0xFFFFD23F), fontSize = 17.sp, fontWeight = FontWeight.Black, maxLines = 1, overflow = TextOverflow.Ellipsis) }
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(60.dp).brutalBox(Color(0xFFB8FF3C), radius = 20.dp, offset = 5.dp).clickable(onClick = onMic)
            ) { micIcon(Ink, voiceRunning) }
        }
        DexSkin.HOLO -> {
            val pulse = rememberPulse(DexSkinState.animatedEffects, 1600, 1f, 1.14f)
            // 2.1.1 — the two pills were sized by their own text, so the dock was a ring with two floating
            // labels at two different heights. They now fill the band's height and line up with the ring.
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth().height(dockHeight)) {
                HoloSidePill(petLabel, petActive, onPet, Modifier.weight(1f).fillMaxHeight())
                Box(Modifier.size(dockHeight), contentAlignment = Alignment.Center) {
                    val ring = dockHeight
                    Box(Modifier.size(ring).graphicsLayer { scaleX = pulse(); scaleY = pulse() }.clip(CircleShape).background(p.primaryBright.copy(alpha = 0.12f)))
                    Box(Modifier.size(ring - 10.dp).clip(CircleShape).border(1.dp, p.primaryBright.copy(alpha = 0.5f), CircleShape))
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.size(ring - 20.dp).clip(CircleShape).background(Brush.radialGradient(listOf(Color(0xFF99F6E4), Color(0xFF14B8A6)))).clickable(onClick = onMic)
                    ) { micIcon(Color(0xFF020617), voiceRunning) }
                }
                HoloSidePill(if (isFa) "استودیو" else "Studio", studioOpen, onStudio, Modifier.weight(1f).fillMaxHeight())
            }
        }
        else -> {
            val btnFg = skinContent(skin, SkinRole.BUTTON)
            val priFg = skinContent(skin, SkinRole.PRIMARY)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.size(54.dp).skinSurface(skin, SkinRole.BUTTON, voiceRunning).clickable(onClick = onMic)) { micIcon(btnFg, voiceRunning) }
                Row(
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.weight(1f).height(54.dp).skinSurface(skin, SkinRole.PRIMARY, petActive).clickable(onClick = onPet)
                ) {
                    if (skin == DexSkin.MATRIX) Text(">_", color = priFg, fontSize = 13.sp, fontFamily = DexSkinFonts.mono) else markIcon(priFg)
                    Spacer(Modifier.width(8.dp))
                    Text(if (skin == DexSkin.MATRIX) "[ $petLabel ]" else petLabel, color = priFg, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Box(contentAlignment = Alignment.Center, modifier = Modifier.size(54.dp).skinSurface(skin, SkinRole.BUTTON, studioOpen).semantics { contentDescription = if (isFa) "استودیو" else "Studio"; role = Role.Button }
                .dexPress(accent = p.accent2, role = Role.Button, onClick = onStudio)) { pawIcon(btnFg) }
            }
        }
    }
}

@Composable
private fun CyberDockBtn(onClick: () -> Unit, active: Boolean, content: @Composable () -> Unit) {
    val p = DexSkin.CYBER.palette
    val shape = CutCornerShape(bottomEnd = 12.dp)
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.size(56.dp).clip(shape).background(p.primaryBright.copy(alpha = if (active) 0.25f else 0.08f))
            .border(1.5.dp, p.primaryBright, shape).clickable(onClick = onClick)
    ) { content() }
}

@Composable
private fun RowScope.GlassNavBtn(
    active: Boolean,
    onClick: () -> Unit,
    description: String? = null,
    content: @Composable () -> Unit
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.size(48.dp).clip(CircleShape)
            .background(if (active) Color(0xFFF472B6).copy(alpha = 0.35f) else Color.Transparent)
            .semantics { if (description != null) contentDescription = description }
            .clickable(role = Role.Button, onClick = onClick)
    ) { content() }
}

@Composable
private fun HoloSidePill(label: String, active: Boolean, onClick: () -> Unit, modifier: Modifier) {
    val p = DexSkin.HOLO.palette
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.defaultMinSize(minHeight = 48.dp).clip(RoundedCornerShape(50)).background(p.primaryBright.copy(alpha = if (active) 0.16f else 0.04f))
            .border(1.dp, p.primaryBright.copy(alpha = if (active) 0.8f else 0.3f), RoundedCornerShape(50)).clickable(role = Role.Button, onClick = onClick)
    ) { Text(label, color = if (active) p.primaryBright else p.text.copy(alpha = 0.8f), fontSize = 11.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis) }
}

@Composable
private fun ArcadePad(
    isFa: Boolean, voiceRunning: Boolean, petActive: Boolean,
    onMic: () -> Unit, onPet: () -> Unit, onStudio: () -> Unit, micIcon: @Composable (Color, Boolean) -> Unit
) {
    val blink = rememberPulse(DexSkinState.animatedEffects, 600, 0f, 1f)
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        // 2.1.1 — 84dp, the dock band height, so ARCADE's pad ends where every other theme's dock ends.
        // The A/B buttons were drawn 12dp above the row's centre line, which pushed the pad past the band
        // (and, with the pad's own dpad, made the dock 96dp instead of 84). They sit on the centre line now.
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().height(DexMetrics.Tile.dock)) {
            // D-pad → studio
            Canvas(Modifier.size(78.dp).semantics { contentDescription = if (isFa) "استودیو" else "Studio"; role = Role.Button }
                .dexPress(accent = DexSkin.ARCADE.palette.accent2, role = Role.Button, onClick = onStudio)) {
                val u = size.width / 3
                val dark = Color(0xFF15142E)
                drawRect(dark, Offset(u, 0f), Size(u, size.height))
                drawRect(dark, Offset(0f, u), Size(size.width, u))
                drawRect(Color(0xFF2E2D5A), Offset(u + 3f, 3f), Size(u - 6f, size.height - 6f))
                drawRect(Color(0xFF2E2D5A), Offset(3f, u + 3f), Size(size.width - 6f, u - 6f))
            }
            // 2.1.5 — the arcade pad was the smallest control in the app: 9sp captions in a pixel face (illegible at
            // any scale) and two buttons whose *visual* discs were 50/56dp but whose tap area was the disc, because
            // the padding that drew the black ring was inside the clickable. The captions are 12sp now, and both
            // buttons keep a 48dp-minimum interactive box around a centred disc, with 12dp between them.
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.weight(1f).fillMaxHeight().clickable(role = Role.Button, onClick = onPet)
            ) {
                Text(
                    if (petActive) "ON SCREEN" else "PRESS START", color = Color(0xFFFFD23F), fontSize = 12.sp, fontFamily = DexSkinFonts.pixel,
                    maxLines = 1,
                    modifier = Modifier.graphicsLayer { alpha = if (petActive) 1f else if (blink() > 0.5f) 1f else 0.15f }
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    if (isFa) "نمایش روی صفحه" else "show on screen",
                    color = Color.White.copy(alpha = 0.75f), fontSize = 11.sp, maxLines = 1
                )
            }
            ArcadeButton("B", active = petActive, onClick = onPet)
            Spacer(Modifier.width(DexMetrics.Space.m))
            ArcadeButton("A", active = voiceRunning, onClick = onMic, leading = if (voiceRunning) micIcon else null)
        }
    }
}

/**
 * 2.1.5 — one ARCADE face button: a 64dp interactive box (well over the 48dp minimum) around a 52dp disc, with the
 * letter in the pixel face at a size that is actually a size. `leading` lets the voice button show the mic while it
 * is listening instead of a letter that means nothing in that state.
 */
@Composable
private fun ArcadeButton(
    letter: String,
    active: Boolean,
    onClick: () -> Unit,
    leading: (@Composable (Color, Boolean) -> Unit)? = null
) {
    val disc = if (letter == "A") Color(0xFFFF4F79) else Color(0xFF3DDC97)
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.size(64.dp).clip(CircleShape)
            .semantics { contentDescription = if (letter == "A") "A" else "B"; role = Role.Button }
            .clickable(role = Role.Button, onClick = onClick)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(52.dp).clip(CircleShape).background(Color.Black).padding(3.dp).clip(CircleShape)
                .background(if (active) disc.copy(alpha = 0.85f) else disc)
        ) {
            if (leading != null) leading(Color.Black, active)
            else if (letter == "A") Text("A", color = Color.Black, fontSize = 15.sp, fontFamily = DexSkinFonts.pixel)
            else Text("B", color = Color.Black, fontSize = 15.sp, fontFamily = DexSkinFonts.pixel)
        }
    }
}

/** v14.3.6: the version shown in the skin headers comes from the build (it said «13.7» since v13.7). «14.3.6» → «14.3». */
internal fun dexShortVersion(name: String = com.purrsi.BuildConfig.VERSION_NAME): String =
    name.split('.').take(2).joinToString(".").ifBlank { name }
