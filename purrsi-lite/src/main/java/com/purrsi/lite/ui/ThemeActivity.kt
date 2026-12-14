package com.purrsi.lite.ui

import android.content.Context
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity

/**
 * The one place a theme is applied: before `setContentView`, so the first frame is already painted
 * in the right palette and no widget ever re-themes itself mid-inflate.
 *
 * `onCreate` is not the only entry point that needs a theme — a configuration change (rotation, a
 * language switch) recreates the Activity and runs it again, and `SkinStore.load` is a single
 * SharedPreferences read, so re-reading here costs nothing on the cold path that matters.
 */
abstract class ThemedActivity : AppCompatActivity() {

    /** The skin this Activity is currently painted with. Set by [applyTheme]. */
    protected var skin: Skin = Skin.DEFAULT

    override fun onCreate(savedInstanceState: Bundle?) {
        skin = applyTheme(this)
        super.onCreate(savedInstanceState)
    }

    /** Re-read the persisted skin and set its style overlay. */
    protected fun refreshTheme() {
        applyTheme(this)
    }

    companion object {
        /** Read the saved skin and set its theme on [context] before any view is inflated. */
        fun applyTheme(context: Context): Skin {
            val saved = SkinStore.load(context)
            context.setTheme(saved.styleRes)
            return saved
        }
    }
}
