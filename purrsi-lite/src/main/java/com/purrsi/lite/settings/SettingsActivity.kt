package com.purrsi.lite.settings

import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import com.google.android.material.snackbar.Snackbar
import com.purrsi.lite.R
import com.purrsi.lite.databinding.ActivitySettingsBinding
import com.purrsi.lite.engine.ApiKeyStore
import com.purrsi.lite.ui.ThemedActivity

/**
 * Settings, in one screen for now: the Gemini key, the theme shortcut, and the language note.
 *
 * All the work is one SharedPreferences write. The Activity is a form: read the stored key into
 * the field, write it back on save, and say so. No business logic lives here — the store owns
 * the format, this only owns the widget.
 */
class SettingsActivity : ThemedActivity() {

    private lateinit var binding: ActivitySettingsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbar.setNavigationOnClickListener { onBackPressedDispatcher.onBackPressed() }
        binding.apiKey.setText(ApiKeyStore.load(this))
        binding.apiKey.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) { save(); true } else false
        }
        binding.save.setOnClickListener { save() }
    }

    private fun save() {
        val key = binding.apiKey.text?.toString().orEmpty().trim()
        ApiKeyStore.save(this, key)
        binding.apiKey.clearFocus()
        binding.status.text = if (key.isBlank()) getString(R.string.settings_key_cleared)
        else getString(R.string.settings_key_saved)
        binding.status.visibility = View.VISIBLE
        Snackbar.make(binding.root, binding.status.text, Snackbar.LENGTH_SHORT).show()
    }
}
