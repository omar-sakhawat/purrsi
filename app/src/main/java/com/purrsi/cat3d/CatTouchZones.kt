package com.purrsi.cat3d

/** Temporary screen-space interaction zones; replace with model geometry picking. */
object CatTouchZones {
    fun clipFor(x: Float, y: Float): String? {
        if (!x.isFinite() || !y.isFinite() || x !in .2f.. .8f || y !in .15f.. .9f) return null
        return when {
            y < .42f -> "tap_head"
            y < .72f -> "tap_belly"
            else -> "tap_paw"
        }
    }
}
