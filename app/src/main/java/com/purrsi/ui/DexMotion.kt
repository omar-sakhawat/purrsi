package com.purrsi.ui

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * v1.8.0 — one motion system for the whole app.
 *
 * Research backing (Apple's "Designing Fluid Interfaces" distilled by 2026 UX writing, plus the
 * Android haptics design principles): a tap must be acknowledged immediately, an entering element
 * settles in ~200 ms, and anything the user *decided* on gets ~350 ms. Linear easing reads as
 * mechanical, overshoot reads as cheap unless the gesture carried momentum, and every duration has
 * to collapse to zero when the system "remove animations" flag is on — with the *state change* kept,
 * not removed.
 *
 * These are plain numbers, not Compose specs, so they can be asserted in a unit test.
 */
object DexMotion {
    /** Instant acknowledgement of a press. The 2026 convention is 100–150 ms. */
    const val TAP_MS = 110
    /** Toggle, checkbox, small state flips. */
    const val FLIP_MS = 180
    /** Things that appear / disappear. */
    const val ENTER_MS = 220
    const val EXIT_MS = 160
    /** Things the user deliberately committed to: sheet, page, big card. */
    const val COMMIT_MS = 350
    /** Idle breathing cycle, slow enough to read as life and not as animation. */
    const val BREATH_MS = 4200

    // ── 2.1.3: the sheet / block ladder ───────────────────────────────────────────────────────────────
    // "More animation" cannot mean "every block animates on its own schedule": that is how a screen starts
    // feeling like a slideshow. The extra motion is defined here as one ladder, so a card, a hero, a tab and
    // the dock all speak the same language, and every one of them reads `animatedEffects` + reduce-motion.

    /** Stagger per block in a column. 40 ms keeps 5 blocks under 200 ms total. */
    const val STAGGER_STEP_MS = 40

    /** A block that enters: rise + fade, no scale (scale on text reflows it and shimmers). */
    const val BLOCK_RISE_DP = 12f

    /** Hero entrance: a slightly longer, softer settle than a card's. */
    const val HERO_ENTER_MS = 320

    /** Media / music card breathing when it is playing. */
    const val PULSE_MS = 1800

    /** The dock's selected pill travelling from one tab to the next. */
    const val DOCK_TRAVEL_MS = 260

    /** How far a card compresses under the finger (1 = untouched). Mirrors the existing [pressScale]. */
    const val PRESS_SCALE = 0.94f

    /**
     * The four easing curves the whole app is allowed to use. They are returned by name so the motion
     * system stays assertable and a screen cannot quietly invent a fifth curve.
     */
    enum class Ease { STANDARD, DECELERATE, ACCELERATE, OVERSHOOT_BACK }

    val tapScale: Float = 0.97f
    val pressScale: Float = 0.94f

    /** Spring for momentum-free UI: critically damped, no bounce. */
    const val SPRING_DAMPING = 1.0f
    const val SPRING_STIFFNESS = 380f
    /** Spring for a flicked / dragged element, where a little overshoot is correct. */
    const val SPRING_BOUNCE_DAMPING = 0.78f

    fun tap(reduced: Boolean): Int = if (reduced) 0 else TAP_MS
    fun flip(reduced: Boolean): Int = if (reduced) 0 else FLIP_MS
    fun enter(reduced: Boolean): Int = if (reduced) 0 else ENTER_MS
    fun exit(reduced: Boolean): Int = if (reduced) 0 else EXIT_MS
    fun commit(reduced: Boolean): Int = if (reduced) 0 else COMMIT_MS

    /** Small vertical travel for cards that slide in; zeroed with reduced motion. */
    fun rise(reduced: Boolean): Dp = if (reduced) 0.dp else 10.dp
}

/** Corner radii used everywhere, so the 13 themes cannot drift apart. */
object DexSpace {
    val card: Dp = 18.dp
    val chip: Dp = 12.dp
    val pill: Dp = 24.dp
    val gap: Dp = 8.dp
    val gapL: Dp = 12.dp
    val pad: Dp = 14.dp
}
