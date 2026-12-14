package com.purrsi.lite.home

import com.purrsi.lite.R

/** The four quick actions. One enum, so the order is data rather than four hard-coded lambdas. */
enum class HomeAction { CHAT, FOCUS, SEE, CLIPBOARD }

/** A skin is an id plus the theme overlay it selects. Adding a skin is one entry plus one style block. */
enum class Skin(val id: String, val styleRes: Int, val isLight: Boolean) {
    NOIR("noir", R.style.Theme_Purrsi_Noir, isLight = false),
    BRUTAL("brutal", R.style.Theme_Purrsi_Brutal, isLight = true);
}
