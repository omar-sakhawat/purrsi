package com.purrsi.lite.ui

import android.content.Context
import android.util.TypedValue
import androidx.annotation.AttrRes
import androidx.annotation.ColorInt

/**
 * Reading a theme colour outside a view, and applying a skin.
 *
 * In Views, a colour is a *theme attribute*, and widgets resolve it themselves. The only two places that cannot
 * are an adapter (which has a Context, not a themed inflater) and code that has to paint a drawable by hand — so
 * both go through here rather than keeping a palette object alive in Kotlin, which is what the 2.1.5 build did.
 */
object Skin {

    @ColorInt
    fun themeColor(context: Context, @AttrRes attr: Int): Int {
        val value = TypedValue()
        if (!context.theme.resolveAttribute(attr, value, true)) return 0
        return if (value.type >= TypedValue.TYPE_FIRST_COLOR_INT && value.type <= TypedValue.TYPE_LAST_COLOR_INT) {
            value.data
        } else {
            androidx.core.content.ContextCompat.getColor(context, value.resourceId)
        }
    }
}
