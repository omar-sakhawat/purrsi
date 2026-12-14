package com.purrsi.lite

import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.purrsi.lite.chat.ChatAdapter
import com.purrsi.lite.chat.ChatTransport
import com.purrsi.lite.chat.ChatViewModel
import com.purrsi.lite.databinding.ActivityChatBinding
import kotlinx.coroutines.launch

/**
 * The chat screen.
 *
 * Binds a flat layout, renders a `StateFlow` for as long as the screen is started, and owns no business logic.
 * The transport is injected through a factory rather than constructed here, so this Activity has no idea whether
 * replies come from Gemini, a fake, or a queue.
 */
class ChatActivity : AppCompatActivity() {

    private companion object {
        /**
         * Placeholder transport: echoes the prompt back after a short, cancellable pause.
         *
         * Written as a `val` outside the factory on purpose — the factory can be asked to create the view model
         * more than once (process death restore), and a transport that allocates per call would be a different
         * object each time, which matters the moment the real one holds a socket.
         */
        val ECHO_TRANSPORT = ChatTransport { prompt ->
            kotlinx.coroutines.delay(350)
            prompt
        }
    }

    private lateinit var binding: ActivityChatBinding
    private val adapter = ChatAdapter()

    // A plain factory, not `initializer {}`: that path needs `lifecycle-viewmodel-savedstate` +
    // `androidx.lifecycle:lifecycle-viewmodel`'s creation-extras on the classpath, and pulling two artefacts in to
    // save six lines is exactly the bloat this module exists to avoid.
    private val viewModel: ChatViewModel by viewModels {
        object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T =
                ChatViewModel(ECHO_TRANSPORT) as T
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityChatBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbar.setNavigationOnClickListener { onBackPressedDispatcher.onBackPressed() }
        binding.messages.layoutManager = LinearLayoutManager(this)
        binding.messages.adapter = adapter

        binding.send.setOnClickListener { viewModel.send() }
        binding.input.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEND) {
                viewModel.send()
                true
            } else {
                false
            }
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.state.collect { state ->
                    adapter.submitList(state.messages)
                    binding.empty.visibility = if (state.isEmpty) View.VISIBLE else View.GONE
                    binding.send.isEnabled = !state.sending && state.draft.isNotBlank()
                    binding.send.text = getString(if (state.sending) R.string.chat_sending else R.string.chat_send)
                    // Only touch the field when the value actually differs, or every keystroke would fight the
                    // user's cursor (the classic "setText on your own edit text" loop).
                    if (binding.input.text?.toString() != state.draft) {
                        binding.input.setText(state.draft)
                    }
                    if (state.messages.isNotEmpty()) {
                        binding.messages.scrollToPosition(state.messages.size - 1)
                    }
                }
            }
        }

        // The draft is owned by the view model so a rotation (or the process being killed behind the keyboard)
        // does not lose what was typed.
        binding.input.doAfterTextChanged { viewModel.onDraftChanged(it?.toString().orEmpty()) }
    }
}

private fun android.widget.EditText.doAfterTextChanged(onChange: (CharSequence?) -> Unit) {
    addTextChangedListener(object : android.text.TextWatcher {
        override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) = Unit
        override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) = onChange(s)
        override fun afterTextChanged(s: android.text.Editable?) = Unit
    })
}
