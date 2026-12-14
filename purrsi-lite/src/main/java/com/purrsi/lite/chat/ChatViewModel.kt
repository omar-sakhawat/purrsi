package com.purrsi.lite.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.purrsi.lite.core.LiteExecutors
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * The chat's state holder.
 *
 * Deliberately transport-agnostic: it asks a [ChatTransport] for a reply and knows nothing about OkHttp, JSON or
 * Gemini. That is what lets this file be unit-tested on the JVM with a fake transport in milliseconds, and it is
 * the seam every later feature plugs into instead of calling the network from an Activity.
 *
 * Ordering guarantee: every state write happens on the view-model scope, so two replies racing cannot interleave a
 * half-applied list. The list is immutable and replaced wholesale, which is cheaper than it sounds for the sizes
 * a chat screen holds and removes a whole class of "item changed without notifyItemChanged" bugs.
 */
class ChatViewModel(
    private val transport: ChatTransport,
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
        val draft: String = ""
    ) {
        val isEmpty: Boolean get() = messages.isEmpty()
    }

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    private var nextId = 1L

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
            it.copy(messages = it.messages + userMessage, sending = true, draft = "")
        }

        viewModelScope.launch {
            val result = try {
                kotlinx.coroutines.withContext(io) { transport.reply(clean) }
            } catch (c: kotlinx.coroutines.CancellationException) {
                throw c
            } catch (t: Throwable) {
                null
            }

            if (result == null) {
                // The bubble is not removed on failure: losing what the user typed is worse than a red row they
                // can see and retry.
                _state.update { s ->
                    s.copy(
                        messages = s.messages.map {
                            if (it.id == userMessage.id) it.copy(pending = false, failed = true) else it
                        },
                        sending = false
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

/** The seam between the chat screen and whatever talks to the model. */
fun interface ChatTransport {
    suspend fun reply(prompt: String): String?
}
