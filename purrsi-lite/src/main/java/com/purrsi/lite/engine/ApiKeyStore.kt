package com.purrsi.lite.engine

import android.content.Context

/**
 * Where the Gemini API key lives. One SharedPreferences key, private to the app.
 *
 * Kept out of [com.purrsi.lite.ui.SkinStore]'s file on purpose: settings that a user edits and
 * secrets that a user pastes have different lifetimes (a theme survives a "reset settings", a
 * key should not be logged by accident). `MODE_PRIVATE` is the default on Android 7+, and the
 * app has `allowBackup="false"` in the manifest, so the key never leaves the device.
 */
object ApiKeyStore {

    private const val PREFS = "purrsi_lite_secrets"
    private const val KEY_API = "gemini_api_key"

    fun load(context: Context): String =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY_API, "").orEmpty()

    fun save(context: Context, key: String) {
        val clean = key.trim()
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString(KEY_API, clean).apply()
    }

    fun hasKey(context: Context): Boolean = load(context).isNotBlank()
}
