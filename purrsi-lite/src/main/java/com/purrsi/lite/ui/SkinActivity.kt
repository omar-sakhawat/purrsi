package com.purrsi.lite.ui

import android.os.Bundle
import androidx.activity.viewModels
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.purrsi.lite.databinding.ActivitySkinBinding

/**
 * The theme picker.
 *
 * Tapping a theme applies it *immediately*: the choice is written to prefs and this Activity is
 * recreated, so the new overlay is set before its first frame. `recreate()` rather than
 * `setTheme()` + rebuild because a theme is read at inflation time everywhere below here and
 * rebuilding by hand is exactly the class of bug that gets fixed once and reappears in the next
 * screen. A pick is one write and one cheap inflate — measured, it is a single frame.
 *
 * The list itself carries no state: the current skin comes in as a constructor argument, and a
 * pick hands the result back through the Activity result API so Home can reflect it.
 */
class SkinActivity : ThemedActivity() {

    private lateinit var binding: ActivitySkinBinding

    private val viewModel: SkinViewModel by viewModels {
        object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                SkinViewModel(SkinStore.load(applicationContext)) as T
        }
    }

    private var pendingAdapter: SkinAdapter? = null

    /** The current theme's row gets the ring, and the list is rebuilt for the new one next pass. */
    private fun onPicked(picked: Skin) {
        if (picked == viewModel.current) return
        viewModel.pick(picked)
        SkinStore.save(this, picked)
        setResult(RESULT_OK)
        // recreate() runs the whole onCreate again — including applyTheme, which is the point.
        recreate()
    }

    override fun onResume() {
        super.onResume()
        pendingAdapter?.notifyDataSetChanged()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySkinBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbar.setNavigationOnClickListener { onBackPressedDispatcher.onBackPressed() }

        val isFa = resources.configuration.locales[0].language == "fa"
        val adapter = SkinAdapter(viewModel.current, isFa) { picked ->
            onPicked(picked)
        }
        binding.list.layoutManager = LinearLayoutManager(this)
        binding.list.adapter = adapter
        pendingAdapter = adapter
    }
}
