package com.purrsi.lite.ui

import android.content.Context
import android.util.TypedValue
import androidx.annotation.AttrRes
import androidx.annotation.ColorRes
import androidx.annotation.ColorInt
import androidx.annotation.StyleRes
import androidx.core.content.ContextCompat
import com.purrsi.lite.R

/**
 * The thirteen Purrsi themes, exactly as 2.1.5 shipped them: same ids (so an upgraded install keeps its
 * theme), same Persian and English names, same one-line promises, same light/dark flag.
 *
 * A theme is a style. The palette lives in `res/values/colors.xml` and `res/values/themes_skins.xml`, both
 * generated from the 2.1.5 `DexSkin` table — so this enum carries only what a picker needs to *say*, never a
 * colour. There is no `when (skin)` anywhere in the app because a style is resolved by the platform.
 *
 * `fromId` also keeps the 2.1.5 migration: the retired "classic" skin maps to OCEAN for an install that has
 * been upgraded instead of reset to the first entry.
 */
enum class Skin(
    val id: String,
    val labelFa: String,
    val labelEn: String,
    val promiseFa: String,
    @StyleRes val styleRes: Int,
    @ColorRes val cardRes: Int,
    @ColorRes val borderRes: Int,
    @ColorRes val accentRes: Int,
    val isLight: Boolean
) {
    NOIR("noir", "کاغذ سیاه", "Black Paper", "کاغذ سیاه، قاعدهٔ طلایی و سکوت؛ آرام‌ترین تم مجموعه", R.style.Theme_Purrsi_Noir, R.color.noir_card, R.color.noir_border, R.color.noir_accent, isLight = false),
    CYBER("cyber", "شهر شب", "Night City HUD", "گوشهٔ بریده، اسکن‌لاین و گلیچ", R.style.Theme_Purrsi_Cyber, R.color.cyber_card, R.color.cyber_border, R.color.cyber_accent, isLight = false),
    GLASS("glass", "شیشهٔ مایع", "Liquid Glass", "لایه‌های شیشه‌ای شناور با لبهٔ رنگین‌کمانی", R.style.Theme_Purrsi_Glass, R.color.glass_card, R.color.glass_border, R.color.glass_accent, isLight = false),
    NOTHING("nothing", "ماتریس نقطه", "Dot Matrix", "سیاه، سفید و یک نقطهٔ قرمز", R.style.Theme_Purrsi_Nothing, R.color.nothing_card, R.color.nothing_border, R.color.nothing_accent, isLight = false),
    ARCADE("arcade", "آرکید ۸-بیتی", "8-bit Quest", "نوار جان، XP و Press Start", R.style.Theme_Purrsi_Arcade, R.color.arcade_card, R.color.arcade_border, R.color.arcade_accent, isLight = false),
    BRUTAL("brutal", "پاپ بروتال", "Neo-Brutal Pop", "حاشیهٔ کلفت، سایهٔ سخت، رنگ شاد", R.style.Theme_Purrsi_Brutal, R.color.brutal_card, R.color.brutal_border, R.color.brutal_accent, isLight = true),
    HOLO("holo", "هولوگرام", "Holo Deck", "حلقه‌های چرخان و رتیکل هدف‌گیری", R.style.Theme_Purrsi_Holo, R.color.holo_card, R.color.holo_border, R.color.holo_accent, isLight = false),
    SYNTHWAVE("synthwave", "غروب نئون", "Neon Sunset 86", "خورشید راه‌راه و شبکهٔ بی‌انتها", R.style.Theme_Purrsi_Synthwave, R.color.synthwave_card, R.color.synthwave_border, R.color.synthwave_accent, isLight = false),
    MATRIX("matrix", "ترمینال", "Matrix Terminal", "باران کد سبز و prompt ترمینال", R.style.Theme_Purrsi_Matrix, R.color.matrix_card, R.color.matrix_border, R.color.matrix_accent, isLight = false),
    SAKURA("sakura", "ساکورای شب", "Sakura Night", "گلبرگ‌های شناور زیر ماه", R.style.Theme_Purrsi_Sakura, R.color.sakura_card, R.color.sakura_border, R.color.sakura_accent, isLight = false),
    EMBER("ember", "اخگر", "Ember Forge", "ذغال گرم و جرقه‌های بالارونده", R.style.Theme_Purrsi_Ember, R.color.ember_card, R.color.ember_border, R.color.ember_accent, isLight = false),
    OCEAN("ocean", "اقیانوس", "Deep Sea", "لایه‌های موج و نور پخش‌شده در آب", R.style.Theme_Purrsi_Ocean, R.color.ocean_card, R.color.ocean_border, R.color.ocean_accent, isLight = false),
    GOLD("gold", "لوکس طلایی", "Gold Luxe", "طلای نازک روی سیاه، بدون شلوغی", R.style.Theme_Purrsi_Gold, R.color.gold_card, R.color.gold_border, R.color.gold_accent, isLight = false);

    companion object {
        /** 2.1.5's default: CYBER. */
        val DEFAULT: Skin = CYBER

        /** "classic" is no longer a theme, but it is in every upgraded install's prefs. */
        private val RETIRED: Map<String, Skin> = mapOf("classic" to OCEAN)

        fun fromId(id: String?): Skin =
            entries.firstOrNull { it.id == id } ?: RETIRED[id] ?: DEFAULT

        val all: List<Skin> get() = entries
    }
}

/**
 * Reading a theme colour outside a view, and applying a skin.
 *
 * In Views, a colour is a *theme attribute*, and widgets resolve it themselves. The only places that cannot
 * are an adapter (which has a Context, not a themed inflater) and code that paints a drawable by hand — so
 * both go through here rather than keeping a palette object alive in Kotlin, which is what the 2.1.5 build did.
 */
object SkinStore {

    private const val PREFS = "purrsi_lite_prefs"
    private const val KEY_SKIN = "skin_id"

    /** The persisted skin choice. A missing key is a first run and gets 2.1.5's own default. */
    fun load(context: Context): Skin =
        Skin.fromId(context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY_SKIN, null))

    fun save(context: Context, skin: Skin) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY_SKIN, skin.id).apply()
    }

    @ColorInt
    fun color(context: Context, @AttrRes attr: Int): Int {
        val value = TypedValue()
        if (!context.theme.resolveAttribute(attr, value, true)) return 0
        return if (value.type >= TypedValue.TYPE_FIRST_COLOR_INT && value.type <= TypedValue.TYPE_LAST_COLOR_INT) {
            value.data
        } else {
            ContextCompat.getColor(context, value.resourceId)
        }
    }

    /** True for an RTL locale — the app is Persian first. */
    fun isRtl(context: Context): Boolean =
        context.resources.configuration.layoutDirection == android.view.View.LAYOUT_DIRECTION_RTL
}
