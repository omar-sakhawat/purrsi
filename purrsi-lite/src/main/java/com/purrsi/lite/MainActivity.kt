package com.purrsi.lite

import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.purrsi.lite.databinding.ActivityMainBinding
import com.purrsi.lite.home.HomeAction
import com.purrsi.lite.home.HomeViewModel
import com.purrsi.lite.settings.SettingsActivity
import com.purrsi.lite.ui.SkinActivity
import com.purrsi.lite.ui.ThemedActivity
import kotlinx.coroutines.launch

/**
 * The only Activity in the lite build.
 *
 * Two jobs, both boring on purpose: bind the inflated layout through a generated `ViewBinding` (no
 * `findViewById`, no reflection), and render `HomeViewModel.state` for as long as the screen is *started*.
 *
 * The `repeatOnLifecycle(STARTED)` collector is the piece that is easy to get wrong and expensive to get wrong:
 * without it, a chat reply that arrives while the app is backgrounded touches views that are not on screen, which
 * is both a leak and a crash waiting for a slow device.
 */
class MainActivity : ThemedActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: HomeViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // The theme overlay is already set by ThemedActivity before setContentView — see ui/ThemeActivity.kt.
        bindActions()

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.state.collect(::render)
            }
        }
    }

    private fun bindActions() {
        // A data-driven list rather than four near-identical lambdas: adding a fifth tile is one enum entry.
        val buttons = mapOf(
            binding.tileChat to HomeAction.CHAT,
            binding.tileFocus to HomeAction.FOCUS,
            binding.tileSee to HomeAction.SEE,
            binding.tileClipboard to HomeAction.CLIPBOARD
        )
        buttons.forEach { (button, action) ->
            button.setOnClickListener {
                when (action) {
                    // The one tile that has a destination already. The other three still route through the view
                    // model so the busy/status contract is exercised (and so nothing here is guesswork).
                    HomeAction.CHAT -> startActivity(
                        android.content.Intent(this, ChatActivity::class.java)
                    )
                    else -> viewModel.onAction(action)
                }
            }
        }
        binding.skinButton.setOnClickListener {
            startActivity(android.content.Intent(this, SkinActivity::class.java))
        }
        binding.settingsButton.setOnClickListener {
            startActivity(android.content.Intent(this, SettingsActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        // Coming back from the picker with a different theme: re-read it and rebuild the window so
        // every widget re-inflates against the new overlay. One SharedPreferences read on resume.
        val saved = com.purrsi.lite.ui.SkinStore.load(this)
        if (saved != skin) {
            skin = saved
            refreshTheme()
            recreate()
        }
    }

    private fun render(state: HomeViewModel.UiState) {
        binding.busy.visibility = if (state.busy) View.VISIBLE else View.GONE
        binding.status.text = getString(state.statusRes)
        val enabled = !state.busy
        binding.tileChat.isEnabled = enabled
        binding.tileFocus.isEnabled = enabled
        binding.tileSee.isEnabled = enabled
        binding.tileClipboard.isEnabled = enabled
    }
}
