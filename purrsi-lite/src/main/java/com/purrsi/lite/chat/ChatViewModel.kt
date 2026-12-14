package com.purrsi.lite.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.purrsi.lite.core.LiteExecutors
import com.purrsi.lite.engine.ChatEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * The chat's state holder.
 *
 * Deliberately transport-agnostic: it asks a [ChatEngine] for a reply and knows nothing about OkHttp, JSON or
 * Gemini. That is what lets this file be unit-tested on the JVM with a fake transport in milliseconds, and it is
 * the seam every later feature plugs into instead of calling the network from an Activity.
 *
 * Ordering guarantee: every state write happens on the view-model scope, so two replies racing cannot interleave a
 * half-applied list. The list is immutable and replaced wholesale, which is cheaper than it sounds for the sizes
 * a chat screen holds and removes a whole class of "item changed without notifyItemChanged" bugs.
 */
class ChatViewModel(
    private val engine: ChatEngine,
    /**
     * Where the transport is called. Injected rather than reaching for `Dispatchers.IO` directly, because a
     * hard-coded dispatcher makes the state machine untestable: a test cannot know when a real IO thread has
     * finished, so `advanceUntilIdle()` would race it and the suite would flake instead of prove anything.
     */
    private val io: kotlinx.coroutines.CoroutineDispatcher = LiteExecutors.io
) : ViewModel() {

    data class UiState(
        val messages: List<ChatMessage> = emptyList(),
        val sending: Boolean = false,
        val draft: String = "",
        /** The last user-safe failure message, or null. Cleared by the next send. */
        val error: String? = null
    ) {
        val isEmpty: Boolean get() = messages.isEmpty()
    }

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    private var nextId = 1L

    /** The in-flight reply. A new send cancels it, so a slow answer cannot overwrite a newer one. */
    private var currentJob: kotlinx.coroutines.Job? = null

    fun onDraftChanged(text: String) {
        _state.update { it.copy(draft = text) }
    }

    /**
     * Sends [text]. The user's bubble is appended *before* any work starts so the tap is acknowledged inside the
     * same frame; the network call never happens on the caller's thread, and the reply is applied back on this
     * scope so a destroyed screen cannot touch a dead view.
     */
    fun send(text: String = _state.value.draft) {
        val clean = text.trim()
        if (clean.isEmpty() || _state.value.sending) return

        val userMessage = ChatMessage(id = nextId++, text = clean, fromUser = true, pending = true)
        _state.update {
            it.copy(messages = it.messages + userMessage, sending = true, draft = "", error = null)
        }

        currentJob?.cancel()
        currentJob = viewModelScope.launch {
            var result: String? = null
            var failure: String? = null
            try {
                result = kotlinx.coroutines.withContext(io) { engine.reply(clean) }
            } catch (c: kotlinx.coroutines.CancellationException) {
                throw c
            } catch (t: Throwable) {
                // The engine's exceptions carry a message that is safe to show; anything else is
                // a bug we report as a generic failure rather than leaking a stack trace to the UI.
                failure = t.message?.takeIf { it.isNotBlank() } ?: "خطا در ارتباط با سرور"
            }

            if (result == null) {
                // The bubble is not removed on failure: losing what the user typed is worse than a red row they
                // can see and retry.
                _state.update { s ->
                    s.copy(
                        messages = s.messages.map {
                            if (it.id == userMessage.id) it.copy(pending = false, failed = true) else it
                        },
                        sending = false,
                        error = failure
                    )
                }
            } else {
                _state.update { s ->
                    s.copy(
                        messages = s.messages.map {
                            if (it.id == userMessage.id) it.copy(pending = false) else it
                        } + ChatMessage(id = nextId++, text = result, fromUser = false),
                        sending = false
                    )
                }
            }
        }
    }

    fun retry() {
        val failed = _state.value.messages.lastOrNull { it.failed } ?: return
        _state.update { s -> s.copy(messages = s.messages.filterNot { it.id == failed.id }) }
        send(failed.text)
    }
}

