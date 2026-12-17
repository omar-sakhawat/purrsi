package com.purrsi.ui.skin

import android.content.Context
import androidx.compose.ui.graphics.Color
import com.purrsi.data.PurrsiPreferences

/** Named colors are persisted by stable IDs, not enum ordinals or localized labels. */
enum class ThemeAccentChoice(val id: String, val fa: String, val en: String, val color: Color?) {
    DEFAULT("default", "پیش‌فرض", "Default", null),
    OCEAN("ocean", "آبی", "Blue", Color(0xFF38BDF8)),
    MINT("mint", "نعنایی", "Mint", Color(0xFF34D399)),
    ROSE("rose", "صورتی", "Rose", Color(0xFFF472B6)),
    VIOLET("violet", "بنفش", "Violet", Color(0xFFA78BFA)),
    AMBER("amber", "کهربایی", "Amber", Color(0xFFFBBF24));

    companion object {
        fun fromId(id: String?): ThemeAccentChoice = entries.firstOrNull { it.id == id } ?: DEFAULT
    }
}

/** Each skin has a separate preference; resetting one never touches another skin. */
object ThemeAccentStore {
    internal fun key(skin: DexSkin): String = "purr_theme_accent_v1_${skin.id}"

    fun get(context: Context, skin: DexSkin): ThemeAccentChoice = runCatching {
        ThemeAccentChoice.fromId(PurrsiPreferences.getPrefs(context).getString(key(skin), null))
    }.getOrDefault(ThemeAccentChoice.DEFAULT)

    fun set(context: Context, skin: DexSkin, choice: ThemeAccentChoice) {
        val editor = PurrsiPreferences.getPrefs(context).edit()
        if (choice == ThemeAccentChoice.DEFAULT) editor.remove(key(skin))
        else editor.putString(key(skin), choice.id)
        editor.apply()
    }
}

/** Only change shared highlight tokens, never button fill or body text. */
fun paletteWithAccent(base: DexPalette, choice: ThemeAccentChoice): DexPalette {
    val candidate = choice.color ?: return base
    // Shared bright accents are also used by text in parts of the app. Fall back to the
    // theme's text when the selected colour would be unreadable on a common surface.
    val safe = if (listOf(base.bg, base.surface, base.card).all { DexContrast.ratio(candidate, it) >= 4.5 }) candidate else base.text
    return base.copy(primaryBright = safe, accent = safe)
}
