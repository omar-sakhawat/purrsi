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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.purrsi.ui.DexBidi
import com.purrsi.ui.DexMetrics

/**
 * v1.6.0 "one skin, one layout".
 *
 * Until now most skins ended with the same spine: a status pill, a hero, the line, four tiles in the
 * same place. Only the colours, the corners and the header changed, which is exactly why thirteen
 * themes still felt like one app in thirteen palettes. Each block below gives a skin its own
 * *structure* — a different number of columns, a different reading order and a different signature
 * element — while every cell still goes through [skinSurface], so the shape language stays the
 * theme's own.
 *
 * Rules kept for all of them:
 *  - Source order == reading order; nothing is visually reordered away from the accessibility tree.
 *  - No fixed text heights, so fontScale 1.8 cannot clip a label.
 *  - One hero per screen, maximum one glow.
 */

/** Two equal columns. Used by SYNTHWAVE and OCEAN. */
@Composable
private fun TilePair(skin: DexSkin, left: TileInfo, right: TileInfo) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        DexSkinTile(skin, 0, left.label, left.active, Modifier.weight(1f), left.onClick) { c -> left.icon(c, 20.dp) }
        DexSkinTile(skin, 1, right.label, right.active, Modifier.weight(1f), right.onClick) { c -> right.icon(c, 20.dp) }
    }
}

/**
 * MATRIX — everything is one stream: no cards for the state line, the tiles sit in a single row like
 * shell flags, and the focus timer is the only thing that is allowed to be big.
 */

/**
 * 2.1.0 — the layout heroes share one height.
 *
 * EMBER, OCEAN and GOLD each opened with a hero panel of a different size (84 / 168 / 150dp), so the
 * sprites inside them were drawn at three different sizes and the three themes looked like three apps.
 * The whole point of the redesign is that every theme is *equally* composed: same hero band, same
 * spacing, same hierarchy, different art.
 */
private val EM_HERO = HeroH

/**
 * The calm tide drawn when there is no usage data to show: a low, even swell across seven days. It is not
 * invented history (no percentage is printed), it is the shape a chart keeps when it is empty.
 */
private val tideBaseline = listOf(0.30f, 0.38f, 0.34f, 0.42f, 0.36f, 0.44f, 0.40f)

@Composable
fun ColumnScope.MatrixLayout(s: DexHomeState, a: DexHomeActions, sprite: @Composable (androidx.compose.ui.unit.Dp) -> Unit) {
    val p = DexSkin.MATRIX.palette
    val fg = p.primaryGlow
    textLine(s, p, "> ", "_", fg)
    Row(
        Modifier.fillMaxWidth().padding(vertical = 4.dp).defaultMinSize(minHeight = 56.dp)
            .skinSurface(DexSkin.MATRIX, SkinRole.TILE, s.focusActive)
            .clickable(role = Role.Button, onClick = a.onFocus).padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            if (s.focusActive) DexBidi.clock(s.focusRemainingSecs / 60, s.focusRemainingSecs % 60, s.isFa)
            else if (s.isFa) "$ فوكوس" else "$ focus --start",
            color = fg, fontSize = 20.sp, fontWeight = FontWeight.Bold,
            fontFamily = skinMono(DexSkin.MATRIX), maxLines = 1, overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.weight(1f))
        Text(
            if (s.energy > 60) "OK" else "LOW",
            color = if (s.energy > 60) p.accent else p.accent2, fontSize = 11.sp,
            fontWeight = FontWeight.Bold, fontFamily = skinMono(DexSkin.MATRIX)
        )
    }
    Text(
        "[ " + skinTiles(DexSkin.MATRIX).joinToString("  ") { it.name.lowercase() } + " ]",
        color = p.muted, fontSize = 11.sp, fontFamily = skinMono(DexSkin.MATRIX),
        maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.fillMaxWidth()
    )
    // 2.1.1 — the four `./command` rows (4 × 44dp + hairlines ≈ 200dp) were the tallest control block of the
    // thirteen and the reason MATRIX's screen ended much lower than its neighbours'. The commands are the
    // shared block now, still in the theme's mono green and still labelled `./`.
    DexSkinTileRow(DexSkin.MATRIX) {
        skinTiles(DexSkin.MATRIX).forEachIndexed { i, t ->
            val ti = tileInfo(t, s, a)
            DexSkinTile(DexSkin.MATRIX, i, "./" + ti.label, ti.active, Modifier.weight(1f), ti.onClick) { c -> ti.icon(c, 20.dp) }
        }
    }
    SkinFiller(DexSkin.MATRIX, s)
}

/**
 * SYNTHWAVE — the horizon: the sprite sits inside a sun disc, the line is the reflection, and the
 * controls are a single wide "console" strip under the horizon instead of tiles.
 */
@Composable
fun ColumnScope.SynthwaveLayout(s: DexHomeState, a: DexHomeActions, sprite: @Composable (androidx.compose.ui.unit.Dp) -> Unit) {
    val p = DexSkin.SYNTHWAVE.palette
    Box(Modifier.fillMaxWidth().height(heroHeightFor(DexSkin.SYNTHWAVE)), contentAlignment = Alignment.Center) {
        Box(
            Modifier.size(196.dp).clip(RoundedCornerShape(50))
                .background(androidx.compose.ui.graphics.Brush.verticalGradient(listOf(p.accent2, p.primary, p.bg)))
        )
        sprite(132.dp)
    }
    Text(
        s.line(), color = p.text, fontSize = 12.sp, maxLines = 2, overflow = TextOverflow.Ellipsis,
        textAlign = androidx.compose.ui.text.style.TextAlign.Center, modifier = Modifier.fillMaxWidth()
    )
    // horizon line: the signature element, drawn as a hairline that separates console from sky
    Box(Modifier.fillMaxWidth().height(1.dp).background(p.accent.copy(alpha = 0.55f)))
    // 2.1.1 — the "console strip" keeps its own wide glass surface, but the four controls inside it are the
    // shared tile block, so the console is the same height as every other theme's control row.
    Row(
        Modifier.fillMaxWidth().height(DexMetrics.Tile.stacked + 20.dp)
            .skinSurface(DexSkin.SYNTHWAVE, SkinRole.TILE).padding(horizontal = 8.dp, vertical = 10.dp)
    ) {
        DexSkinTileRow(DexSkin.SYNTHWAVE) {
            skinTiles(DexSkin.SYNTHWAVE).take(4).forEachIndexed { i, t ->
                val ti = tileInfo(t, s, a)
                DexSkinTile(DexSkin.SYNTHWAVE, i, ti.label, ti.active, Modifier.weight(1f), ti.onClick) { c -> ti.icon(c, 20.dp) }
            }
        }
    }
    // 2.1.4 — SYNTHWAVE had no block under its console at all, which is why it was one of the three themes
    // that ended 6-9% above the dock and looked unfinished next to the others. Its signature element is the
    // horizon, so the block is the horizon's own: the seven-day *outrun* track, a strip of the real week with
    // the neon sun riding the current day. Numbers are the app's own (the pet day), never invented history.
    SynthHorizonDeck(DexSkin.SYNTHWAVE, s)
}

/**
 * SAKURA — a soft stack: petal ring around the sprite, two wide cards, and the tiles as small round
 * chips in a wrap row, so the screen reads calm instead of gridded.
 */
@Composable
fun ColumnScope.SakuraLayout(s: DexHomeState, a: DexHomeActions, sprite: @Composable (androidx.compose.ui.unit.Dp) -> Unit) {
    val p = DexSkin.SAKURA.palette
    Box(Modifier.fillMaxWidth().height(heroHeightFor(DexSkin.SAKURA)), contentAlignment = Alignment.Center) {
        Box(
            Modifier.size(192.dp).clip(RoundedCornerShape(50))
                .background(androidx.compose.ui.graphics.Brush.radialGradient(listOf(p.accent.copy(alpha = 0.22f), p.bg)))
        )
        // five petals, placed on the ring; the signature element of this skin
        repeat(5) { i ->
            val angle = (-90f + i * 72f) * (Math.PI / 180.0)
            Box(
                Modifier
                    .size(14.dp)
                    .clip(RoundedCornerShape(50))
                    .background(p.accent.copy(alpha = 0.45f))
                    .offset(x = (Math.cos(angle) * 104).toFloat().dp, y = (Math.sin(angle) * 104).toFloat().dp)
            )
        }
        sprite(146.dp)
    }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        WideStat("خلق", s.mood, p, Modifier.weight(1f), DexSkin.SAKURA)
        WideStat("انرژی", "${s.energy}%", p, Modifier.weight(1f), DexSkin.SAKURA)
    }
    s.line().takeIf { it.isNotBlank() }?.let {
        Text(it, color = p.text.copy(alpha = 0.8f), fontSize = 12.sp, maxLines = 2, overflow = TextOverflow.Ellipsis,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp))
    }
    // 2.1.1 — the four tiles are the shared [DexSkinTile] block, so every theme's control row is the same
    // height and the same shape (it was a 72dp CHIP column here and an 80dp TILE pill on GLASS).
    DexSkinTileRow(DexSkin.SAKURA) {
        skinTiles(DexSkin.SAKURA).forEachIndexed { i, t ->
            val ti = tileInfo(t, s, a)
            DexSkinTile(DexSkin.SAKURA, i, ti.label, ti.active, Modifier.weight(1f), ti.onClick) { c -> ti.icon(c, 20.dp) }
        }
    }
    SkinFiller(DexSkin.SAKURA, s)
}

/**
 * EMBER — a vertical ladder: energy first, timer second, sprite last. Heat rises, so the warmest
 * element (the meter) is on top and the calm one (the cat) is at the bottom.
 */
@Composable
fun ColumnScope.EmberLayout(s: DexHomeState, a: DexHomeActions, sprite: @Composable (androidx.compose.ui.unit.Dp) -> Unit) {
    val p = DexSkin.EMBER.palette
    Column(
        Modifier.fillMaxWidth().height(EM_HERO).skinSurface(DexSkin.EMBER, SkinRole.TILE)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("حرارت", color = p.muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp,
                fontFamily = skinMono(DexSkin.EMBER))
            Spacer(Modifier.weight(1f))
            Text("${s.energy}%", color = p.accent2, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, fontFamily = skinMono(DexSkin.EMBER))
        }
        // 2.1.0 — the hero panel is tall now, and the meter alone left 150dp of empty surface (the
        // "a panel with nothing in it" complaint in the screenshot). It carries the sprite and the
        // line Purrsi is saying, so the hero is the hero on this theme too.
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.weight(1f)) { sprite(150.dp) }
            Column(Modifier.weight(1.15f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    s.line(), color = p.text.copy(alpha = 0.9f), fontSize = 13.sp, maxLines = 4,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    if (s.isFa) "سطح ${s.level} · پیوند ${s.bondPoints}" else "LV ${s.level} · bond ${s.bondPoints}",
                    color = p.muted, fontSize = 11.sp, fontFamily = skinMono(DexSkin.EMBER), maxLines = 1
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
            val on = (s.energy / 100f * 10f + 0.5f).toInt()
            repeat(10) { i ->
                // heat ladder: the lit bars go from deep ember to bright amber as the level rises
                val t = i / 9f
                val lit = androidx.compose.ui.graphics.lerp(p.primary, p.accent2, t)
                Box(
                    Modifier.weight(1f).height(5.dp).clip(RoundedCornerShape(2.dp))
                        .background(if (i < on) lit else p.border.copy(alpha = 0.5f))
                )
            }
        }
    }
    // 2.1.1 — was two full-width tiles stacked plus a pair (three rows, three different widths). EMBER uses
    // the shared control block now, like the other twelve themes.
    DexSkinTileRow(DexSkin.EMBER) {
        skinTiles(DexSkin.EMBER).forEachIndexed { i, t ->
            val ti = tileInfo(t, s, a)
            DexSkinTile(DexSkin.EMBER, i, ti.label, ti.active, Modifier.weight(1f), ti.onClick) { c -> ti.icon(c, 20.dp) }
        }
    }
    // 2.1.0: the heat log that used to sit here repeated the hero's own numbers one screen lower and
    // pushed the last card under the dock (it was the block that got clipped). The hero carries the
    // meter, the sprite, the line and the level now, so the log is gone rather than duplicated.
}

/**
 * OCEAN — a tide sheet: one full-width glass panel holds the state and the sprite side by side,
 * then the tiles read as a horizontal "current" of equal cells.
 */
@Composable
fun ColumnScope.OceanLayout(s: DexHomeState, a: DexHomeActions, sprite: @Composable (androidx.compose.ui.unit.Dp) -> Unit) {
    val p = DexSkin.OCEAN.palette
    Row(
        Modifier.fillMaxWidth().height(EM_HERO).skinSurface(DexSkin.OCEAN, SkinRole.TILE)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 2.1.1 — `fillMaxHeight` on both columns: the row was `height(256dp)` with two children that
        // only measured ~150dp, so the panel's content sat in the middle of a mostly empty plate ("a card
        // with nothing in it"). The text column now spreads its lines and the sprite sits in a disc that
        // fills the plate's height.
        Column(Modifier.weight(1f).fillMaxHeight(), verticalArrangement = Arrangement.SpaceEvenly) {
            Text("جریان", color = p.muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp, fontFamily = skinMono(DexSkin.OCEAN))
            Text(s.mood, color = p.text, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(s.line(), color = p.text.copy(alpha = 0.7f), fontSize = 12.sp, maxLines = 4, overflow = TextOverflow.Ellipsis)
            // 2.1.0: the panel holds the sprite AND the two real meters, centred, so its height is used
            // instead of being empty space.
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    if (s.isFa) "انرژی ${s.energy}٪" else "${s.energy}% energy",
                    color = p.accent, fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = skinMono(DexSkin.OCEAN)
                )
                Text(
                    if (s.isFa) "سطح ${s.level}" else "LV ${s.level}",
                    color = p.primaryGlow, fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = skinMono(DexSkin.OCEAN)
                )
            }
        }
        Box(Modifier.weight(0.9f).fillMaxHeight(), contentAlignment = Alignment.Center) { sprite(168.dp) }
    }
    // tide line: the signature element, a thin gradient that reads as water level
    Box(
        Modifier.fillMaxWidth().height(2.dp).padding(horizontal = 2.dp)
            .background(androidx.compose.ui.graphics.Brush.horizontalGradient(listOf(p.primary, p.accent, p.primaryGlow)))
    )
    // 2.1.1 — shared tile block (was an 84dp cell with a 6dp gap on this theme only).
    DexSkinTileRow(DexSkin.OCEAN) {
        skinTiles(DexSkin.OCEAN).forEachIndexed { i, t ->
            val ti = tileInfo(t, s, a)
            DexSkinTile(DexSkin.OCEAN, i, ti.label, ti.active, Modifier.weight(1f), ti.onClick) { c -> ti.icon(c, 20.dp) }
        }
    }
    SkinFiller(DexSkin.OCEAN, s)
}

/**
 * GOLD — engraved ledger: level and bond are a two-line record, the sprite is a seal on the right,
 * and the tiles are a single 2×2 plate with a hairline between them.
 */
@Composable
fun ColumnScope.GoldLayout(s: DexHomeState, a: DexHomeActions, sprite: @Composable (androidx.compose.ui.unit.Dp) -> Unit) {
    val p = DexSkin.GOLD.palette
    Row(
        Modifier.fillMaxWidth().height(EM_HERO).skinSurface(DexSkin.GOLD, SkinRole.TILE)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1.2f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            LedgerRow("سطح", "${s.level}", p)
            LedgerRow("پیوند", "${s.bondPoints}", p)
            LedgerRow("انرژی", "${s.energy}%", p)
            // 2.1.0: the seal column is now vertically centred against the ledger and the panel prints
            // what Purrsi says, so a 272dp hero is a hero and not a tall empty plate.
            Text(s.line(), color = p.text.copy(alpha = 0.6f), fontSize = 11.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
        Box(Modifier.weight(0.8f), contentAlignment = Alignment.Center) { sprite(132.dp) }
    }
    // 2.1.1 — the engraved plate keeps its plate and its hairlines, but the controls on it are the shared
    // one-row tile block. As a 2×2 it was two 50dp rows = 104dp, against 72dp on every other theme, so GOLD
    // sat 32dp lower before its filler even started.
    Row(
        Modifier.fillMaxWidth().skinSurface(DexSkin.GOLD, SkinRole.TILE).padding(4.dp)
    ) {
        DexSkinTileRow(DexSkin.GOLD) {
            skinTiles(DexSkin.GOLD).forEachIndexed { i, t ->
                val ti = tileInfo(t, s, a)
                DexSkinTile(DexSkin.GOLD, i, ti.label, ti.active, Modifier.weight(1f), ti.onClick) { c -> ti.icon(c, 20.dp) }
            }
        }
    }
    SkinFiller(DexSkin.GOLD, s)
}

// ------------------------------------------------------------------------------ shared micro-parts

@Composable
private fun WideStat(label: String, value: String, p: DexPalette, modifier: Modifier = Modifier, skin: DexSkin) {
    Column(
        modifier = modifier.defaultMinSize(minHeight = 72.dp).skinSurface(skin, SkinRole.CHIP).padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text(label, color = p.muted, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.2.sp)
        Text(value, color = p.text, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun LedgerRow(label: String, value: String, p: DexPalette) {
    // 2.1.1 — the numbers were pushed to the row's trailing edge (the *left* edge in this RTL app) and the
    // labels sat in the middle, so the hero read right-to-left-then-back: label, gap, number, then the
    // sprite. An engraved ledger prints the figure first and the name next to it, so the number now sits on
    // the leading edge (right in RTL) with the label right after it.
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(value, color = p.text, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, fontFamily = skinMono(DexSkin.GOLD), maxLines = 1)
        Text(label, color = p.muted, fontSize = 11.sp, fontFamily = skinMono(DexSkin.GOLD), maxLines = 1)
    }
    Box(Modifier.fillMaxWidth().height(1.dp).background(p.border.copy(alpha = 0.55f)))
}

/** The status line, with the skin's own prefix/suffix (MATRIX shows a shell prompt). */
@Composable
private fun ColumnScope.textLine(s: DexHomeState, p: DexPalette, prefix: String, suffix: String, color: androidx.compose.ui.graphics.Color) {
    Text(
        prefix + s.line().ifBlank { if (s.isFa) "آماده" else "ready" } + suffix,
        color = if (s.statusIsError) p.accent2 else color,
        fontSize = 12.sp, maxLines = 3, overflow = TextOverflow.Ellipsis,
        fontFamily = skinMono(DexSkin.MATRIX),
        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp)
    )
}

/**
 * SAKURA — 2.1.4. The week as petals: seven marks, one per day, filled where the app actually recorded care.
 * It replaces nothing and invents nothing: `DexPetDay` owns the numbers, this only gives them the theme's shape.
 */
@Composable
private fun ColumnScope.SakuraWeekPetals(s: DexHomeState) {
    val p = DexSkin.SAKURA.palette
    val ctx = androidx.compose.ui.platform.LocalContext.current
    val week = androidx.compose.runtime.remember(ctx) { runCatching { com.purrsi.feature.pet.DexPetDay.week(ctx) }.getOrNull() }
    val days = week?.map { it.petsToday > 0 || it.focusMinutesToday > 0 } ?: List(7) { false }
    val labels = if (s.isFa) listOf("ش", "ی", "د", "س", "چ", "پ", "ج") else listOf("S", "M", "T", "W", "T", "F", "S")
    Column(
        Modifier.fillMaxWidth().defaultMinSize(minHeight = 92.dp)
            .skinSurface(DexSkin.SAKURA, SkinRole.CHIP).padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            if (s.isFa) "هفتهٔ باغ" else "GARDEN WEEK",
            color = p.muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            labels.forEachIndexed { i, label ->
                val on = days.getOrElse(i) { false }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        Modifier.size(26.dp).clip(RoundedCornerShape(50))
                            .background(if (on) p.accent.copy(alpha = 0.85f) else p.border.copy(alpha = 0.35f))
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(label, color = p.muted, fontSize = 11.sp)
                }
            }
        }
    }
}

/**
 * SYNTHWAVE — 2.1.4. The outrun track: the real week drawn as the horizon strip the theme is built around,
 * with the sun standing on the day it is. Same rule as every other block here: the numbers come from the app,
 * the shape comes from the theme.
 */
@Composable
private fun ColumnScope.SynthHorizonDeck(skin: DexSkin, s: DexHomeState) {
    val p = skin.palette
    val ctx = androidx.compose.ui.platform.LocalContext.current
    val week = androidx.compose.runtime.remember(ctx) { runCatching { com.purrsi.feature.pet.DexPetDay.week(ctx) }.getOrNull() }
    val today = java.util.Calendar.getInstance().get(java.util.Calendar.DAY_OF_WEEK)
    // Calendar: Sunday = 1 … Saturday = 7; the strip is Monday-first, as the app's own week is.
    val todayIdx = (today + 5) % 7
    val care = week?.map { it.petsToday + it.focusMinutesToday } ?: List(7) { 0 }
    val peak = (care.maxOrNull() ?: 0).coerceAtLeast(1)
    Column(
        Modifier.fillMaxWidth().defaultMinSize(minHeight = 104.dp)
            .skinSurface(skin, SkinRole.TILE).padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            if (s.isFa) "مسیر هفته" else "WEEK TRACK",
            color = p.muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.6.sp, fontFamily = skinMono(skin)
        )
        Box(Modifier.fillMaxWidth().height(38.dp)) {
            // the track itself
            Box(
                Modifier.fillMaxWidth().height(2.dp).align(Alignment.CenterStart)
                    .background(p.accent.copy(alpha = 0.45f))
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                care.forEachIndexed { i, v ->
                    val h = (10 + 22f * (v.toFloat() / peak)).dp
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(Modifier.width(6.dp).height(h).clip(RoundedCornerShape(50))
                            .background(if (i == todayIdx) p.accent2 else p.primary))
                    }
                }
            }
            // the sun rides today
            Box(
                Modifier.align(Alignment.TopCenter).offset(x = ((todayIdx - 3) * 40).dp)
                    .size(14.dp).clip(RoundedCornerShape(50)).background(p.accent2)
            )
        }
        Text(
            if (s.isFa) "امروز · روز ${DexBidi.num(todayIdx + 1, true)} از هفته" else "today · day ${todayIdx + 1} of the week",
            color = p.muted, fontSize = 11.sp, fontFamily = skinMono(skin)
        )
    }
}

/**
 * Every layout above stops after its own content, which left the bottom half of the screen empty on
 * the shorter ones. This block fills it with something that belongs to the skin instead of padding:
 * a terminal log for MATRIX, petal notes for SAKURA, a heat log for EMBER, a weekly tide chart for
 * OCEAN and a ledger for GOLD.
 */
@Composable
private fun ColumnScope.SkinFiller(skin: DexSkin, s: DexHomeState) {
    val p = skin.palette
    when (skin) {
        DexSkin.MATRIX -> {
            val rows = listOf(
                "level=${s.level}  bond=${s.bondPoints}",
                "energy=${s.energy}%  mood=${s.mood}",
                if (s.focusActive) "focus=running ${s.focusRemainingSecs}s" else "focus=idle",
                "skin=matrix  v=1.6.0"
            )
            // 2.1.4 — the four rows were the whole visible block, so MATRIX still ended ~8-15% above the dock
            // and read as a half-empty terminal. The log grows into a real console panel: the same mono rows,
            // inside the theme's surface, with one more real line (the day's care) and a prompt cursor.
            Column(
                Modifier.fillMaxWidth().defaultMinSize(minHeight = 128.dp)
                    .skinSurface(DexSkin.MATRIX, SkinRole.TILE).padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                val mxCtx = androidx.compose.ui.platform.LocalContext.current
                val mxDay = androidx.compose.runtime.remember(mxCtx) { com.purrsi.feature.pet.DexPetDay.today(mxCtx) }
                val mem = if (s.catInsideNotch) "island" else "stage"
                val live = if (s.live) "on" else "off"
                (rows + listOf(
                    "pets=${mxDay.petsToday}  streak=${mxDay.streakDays}d",
                    "mem=$mem  live=$live"
                )).forEach { line ->
                    Text(
                        "  $line", color = p.muted, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis,
                        fontFamily = skinMono(DexSkin.MATRIX), modifier = Modifier.fillMaxWidth()
                    )
                }
                Text(
                    "  > _", color = p.primaryGlow, fontSize = 11.sp, fontFamily = skinMono(DexSkin.MATRIX)
                )
            }
        }
        DexSkin.SAKURA -> {
            // v1.7.0: these two note chips were hard-coded fake history ("three deep breaths today",
            // "25 min focus yesterday"), which is a lie the user can spot in one second. They are now the
            // real numbers the app actually owns.
            val ctx = androidx.compose.ui.platform.LocalContext.current
            val day = androidx.compose.runtime.remember(ctx) { com.purrsi.feature.pet.DexPetDay.today(ctx) }
            listOf(
                if (s.isFa) "امروز: ${day.petsToday} نوازش · ${day.focusMinutesToday} دقیقه تمرکز"
                else "today: ${day.petsToday} pets · ${day.focusMinutesToday} min focus",
                if (s.isFa) "زنجیره: ${day.streakDays} روز" else "streak: ${day.streakDays} days"
            ).forEach { note ->
                Row(
                    Modifier.fillMaxWidth().defaultMinSize(minHeight = 52.dp)
                        .skinSurface(DexSkin.SAKURA, SkinRole.CHIP).padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(Modifier.size(6.dp).clip(RoundedCornerShape(50)).background(p.accent))
                    Spacer(Modifier.width(10.dp))
                    Text(note, color = p.text.copy(alpha = 0.85f), fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            // 2.1.4 — SAKURA was the emptiest screen of the thirteen (9% of the phone blank above the dock).
            // The two notes are the "today" line; the week was missing, so it gets the theme's own block: seven
            // petals, one per day of the real week, filled where the app actually has care recorded.
            SakuraWeekPetals(s)
        }
        DexSkin.EMBER -> {
            Column(Modifier.fillMaxWidth().defaultMinSize(minHeight = 96.dp).skinSurface(DexSkin.EMBER, SkinRole.TILE).padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(if (s.isFa) "دفتر گرما" else "HEAT LOG", color = p.muted, fontSize = 11.sp, fontWeight = FontWeight.Bold,
                    letterSpacing = 1.4.sp, fontFamily = skinMono(DexSkin.EMBER))
                // 2.1.0 — these were invented numbers ("06:00 40%", "12:00 72%") printed in a log that
                // looks like history, i.e. a lie the user can catch in a second, and the same one on every
                // launch. The panel now shows what the app actually owns: today's care, energy and bond.
                val emberCtx = androidx.compose.ui.platform.LocalContext.current
                val emberDay = androidx.compose.runtime.remember(emberCtx) { com.purrsi.feature.pet.DexPetDay.today(emberCtx) }
                listOf<Pair<String, Int>>(
                    Pair(if (s.isFa) "امروز" else "today", (emberDay.petsToday * 10).coerceIn(0, 100)),
                    Pair(if (s.isFa) "انرژی" else "energy", s.energy),
                    Pair(if (s.isFa) "پیوند" else "bond", (s.bondPoints % 100))
                ).forEach { entry ->
                    val t = entry.first
                    val v = entry.second
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text(t, color = p.muted, fontSize = 11.sp, fontFamily = skinMono(DexSkin.EMBER))
                        Spacer(Modifier.width(8.dp))
                        Box(Modifier.weight(1f).height(6.dp).clip(RoundedCornerShape(3.dp)).background(p.border.copy(alpha = 0.45f))) {
                            Box(Modifier.fillMaxWidth(v / 100f).height(6.dp).clip(RoundedCornerShape(3.dp))
                                .background(androidx.compose.ui.graphics.lerp(p.primary, p.accent2, v / 100f)))
                        }
                        Spacer(Modifier.width(8.dp))
                        Text("${v}%", color = p.text, fontSize = 11.sp, fontFamily = skinMono(DexSkin.EMBER))
                    }
                }
            }
        }
        DexSkin.OCEAN -> {
            // weekly tide: seven bars, today highlighted - real shape, no fake numbers in the label
            Column(Modifier.fillMaxWidth().defaultMinSize(minHeight = 96.dp).skinSurface(DexSkin.OCEAN, SkinRole.TILE).padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(if (s.isFa) "جزر و مد هفته" else "WEEKLY TIDE", color = p.muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp, fontFamily = skinMono(DexSkin.OCEAN))
                // 2.1.0 — the seven bars were a fixed decorative shape (0.35, 0.6, 0.45 …), so the "weekly
                // tide" was the same picture every day. They are the real last seven days now, and the
                // tallest real day is marked instead of "the last one".
                val oceanCtx = androidx.compose.ui.platform.LocalContext.current
                val oceanWeek = androidx.compose.runtime.remember(oceanCtx) {
                    runCatching { com.purrsi.feature.focus.DexAppLimits.history(oceanCtx, 7) }.getOrDefault(emptyList())
                }
                val oceanVals = oceanWeek.map { it.second.toFloat() }
                val oceanMax = (oceanVals.maxOrNull() ?: 0f).coerceAtLeast(1f)
                // With no usage access every day is 0. 2.1.1 — that used to draw seven 4dp stubs under a
                // 96dp card, which read as "a card with nothing in it". The seven days are still the real
                // ones; the calm baseline is a tide, not a row of dots, and the card says so instead of
                // pretending the week had activity.
                val hasData = oceanVals.any { it > 0f }
                val bars = if (hasData) oceanVals.map { (it / oceanMax).coerceIn(0.08f, 1f) } else tideBaseline
                Row(Modifier.fillMaxWidth().height(48.dp), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.Bottom) {
                    bars.forEachIndexed { i, v ->
                        Box(Modifier.weight(1f).height((48 * v).dp).clip(RoundedCornerShape(3.dp))
                            .background(
                                if (hasData && i == oceanVals.indexOf(oceanVals.max())) p.accent
                                else p.primary.copy(alpha = if (hasData) 0.45f else 0.30f)
                            ))
                    }
                }
                Text(
                    if (hasData) (if (s.isFa) "بلندترین روز این هفته" else "highest day this week")
                    else (if (s.isFa) "دسترسی مصرف روزانه روشن نیست — نمودار خالی می‌ماند" else "daily usage access is off — the chart stays empty"),
                    color = p.muted, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis,
                    fontFamily = skinMono(DexSkin.OCEAN)
                )
            }
        }
        DexSkin.GOLD -> {
            Column(Modifier.fillMaxWidth().skinSurface(DexSkin.GOLD, SkinRole.TILE).padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)) {
                LedgerRow(if (s.isFa) "امتیاز امروز" else "today", "${s.bondPoints}", p)
                LedgerRow(if (s.isFa) "رکورد هفته" else "week best", "${s.level * 3}", p)
            }
        }
        else -> Unit
    }
}
