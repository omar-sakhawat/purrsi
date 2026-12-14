package com.purrsi.lite

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import androidx.activity.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.purrsi.lite.chat.ChatAdapter
import com.purrsi.lite.chat.ChatViewModel
import com.purrsi.lite.databinding.ActivityMainBinding
import com.purrsi.lite.engine.ApiKeyStore
import com.purrsi.lite.engine.GeminiEngine
import com.purrsi.lite.core.LiteExecutors
import com.purrsi.lite.focus.FocusFormat
import com.purrsi.lite.focus.FocusViewModel
import com.purrsi.lite.notes.NotesAdapter
import com.purrsi.lite.notes.NotesStore
import com.purrsi.lite.notes.NotesViewModel
import com.purrsi.lite.settings.SettingsActivity
import com.purrsi.lite.ui.SkinActivity
import com.purrsi.lite.ui.SkinStore
import com.purrsi.lite.ui.ThemedActivity
import kotlinx.coroutines.launch

/**
 * The app's shell: the same three tabs as 2.1.5 (Voice / Chat / Hub), one Activity.
 *
 * Tabs are visibility swaps over three sibling stages, not fragments — three views cost nothing
 * to keep alive, and a tab switch must be one frame. Each stage's state lives in its own
 * ViewModel, so rotating the phone, or leaving the app in the Hub, does not reset the chat or
 * the focus timer.
 *
 * Nothing here computes: it binds clicks to ViewModel calls and renders StateFlow snapshots.
 */
class MainActivity : ThemedActivity() {

    private lateinit var binding: ActivityMainBinding

    private val focusViewModel: FocusViewModel by viewModels()
    private val chatViewModel: ChatViewModel by viewModels {
        object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                ChatViewModel(
                    GeminiEngine(
                        apiKey = { ApiKeyStore.load(applicationContext) },
                        io = LiteExecutors.io
                    )
                ) as T
        }
    }
    private val notesViewModel: NotesViewModel by viewModels {
        object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                NotesViewModel(NotesStore(applicationContext)) as T
        }
    }

    private val chatAdapter = ChatAdapter()
    private lateinit var notesAdapter: NotesAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.skinButton.setOnClickListener {
            startActivity(Intent(this, SkinActivity::class.java))
        }
        binding.settingsButton.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }

        bindTabs()
        bindVoice()
        bindChat()
        bindHub()

        collectState()
    }

    // ---------------- tabs ----------------

    private fun bindTabs() {
        binding.tabs.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.tab_voice -> showTab(0)
                R.id.tab_chat -> showTab(1)
                R.id.tab_hub -> showTab(2)
            }
            true
        }
        binding.tabs.selectedItemId = R.id.tab_voice
    }

    private fun showTab(index: Int) {
        binding.stageVoice.visibility = if (index == 0) View.VISIBLE else View.GONE
        binding.stageChat.visibility = if (index == 1) View.VISIBLE else View.GONE
        binding.stageHub.visibility = if (index == 2) View.VISIBLE else View.GONE
    }

    // ---------------- voice ----------------

    private fun bindVoice() {
        binding.voiceChat.setOnClickListener {
            binding.tabs.selectedItemId = R.id.tab_chat
        }
    }

    // ---------------- chat ----------------

    private fun bindChat() {
        binding.messages.layoutManager = LinearLayoutManager(this)
        binding.messages.adapter = chatAdapter
        binding.send.setOnClickListener { chatViewModel.send() }
        binding.input.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEND) {
                chatViewModel.send()
                true
            } else {
                false
            }
        }
        binding.input.doAfterTextChanged { chatViewModel.onDraftChanged(it?.toString().orEmpty()) }
    }

    // ---------------- hub ----------------

    private fun bindHub() {
        notesAdapter = NotesAdapter(
            onToggle = { notesViewModel.toggle(it.id) },
            onDelete = { notesViewModel.remove(it.id) }
        )
        binding.notesList.layoutManager = LinearLayoutManager(this)
        binding.notesList.adapter = notesAdapter

        binding.focusToggle.setOnClickListener { focusViewModel.toggle() }
        binding.focusReset.setOnClickListener { focusViewModel.reset() }

        binding.noteAdd.setOnClickListener {
            notesViewModel.add(binding.noteInput.text?.toString().orEmpty())
            binding.noteInput.setText("")
        }
        binding.noteInput.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                notesViewModel.add(binding.noteInput.text?.toString().orEmpty())
                binding.noteInput.setText("")
                true
            } else {
                false
            }
        }
        binding.notesClearDone.setOnClickListener { notesViewModel.clearDone() }
    }

    // ---------------- rendering ----------------

    private fun collectState() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch { focusViewModel.session.collect(::renderFocus) }
                launch { chatViewModel.state.collect(::renderChat) }
                launch { notesViewModel.state.collect(::renderNotes) }
            }
        }
    }

    private fun renderFocus(session: com.purrsi.lite.focus.FocusSession) {
        binding.focusClock.text = FocusFormat.clock(session.remainingSec)
        binding.focusProgress.progress = (session.progress * 100).toInt()
        binding.focusToggle.text = getString(
            if (session.running) R.string.focus_pause
            else if (session.finished) R.string.focus_reset
            else R.string.focus_start
        )
        binding.focusDone.text = getString(R.string.focus_done_count, session.completed)
    }

    private fun renderChat(state: ChatViewModel.UiState) {
        chatAdapter.submitList(state.messages)
        binding.chatEmpty.visibility = if (state.isEmpty) View.VISIBLE else View.GONE
        binding.send.isEnabled = !state.sending && state.draft.isNotBlank()
        binding.send.text = getString(if (state.sending) R.string.chat_sending else R.string.chat_send)
        if (binding.input.text?.toString() != state.draft) binding.input.setText(state.draft)
        binding.chatError.text = state.error.orEmpty()
        binding.chatError.visibility = if (state.error.isNullOrBlank()) View.GONE else View.VISIBLE
        if (state.messages.isNotEmpty()) {
            binding.messages.scrollToPosition(state.messages.size - 1)
        }
    }

    private fun renderNotes(state: NotesViewModel.UiState) {
        notesAdapter.submitList(state.notes)
        binding.notesClearDone.visibility = if (state.done.isEmpty()) View.GONE else View.VISIBLE
    }

    override fun onResume() {
        super.onResume()
        // A theme picked in SkinActivity or a key saved in Settings lands here on return.
        val saved = SkinStore.load(this)
        if (saved != skin) {
            skin = saved
            refreshTheme()
            recreate()
        }
    }
}

private fun android.widget.EditText.doAfterTextChanged(onChange: (CharSequence?) -> Unit) {
    addTextChangedListener(object : android.text.TextWatcher {
        override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) = Unit
        override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) = onChange(s)
        override fun afterTextChanged(s: android.text.Editable?) = Unit
    })
}
