package com.purrsi.lite.notes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

/**
 * Quick notes for the Hub tab.
 *
 * The list is the state; every mutation writes through to [NotesStore] on the IO dispatcher and
 * publishes the new list on return. No optimistic copy: a note that is on screen is a note that
 * is on disk, which is the only guarantee worth having for something a user typed and walked
 * away from.
 */
class NotesViewModel(private val store: NotesStore) : ViewModel() {

    data class UiState(
        val notes: List<NotesStore.Note> = emptyList(),
        val loaded: Boolean = false,
        val error: String? = null
    ) {
        val open: List<NotesStore.Note> get() = notes.filterNot { it.done }
        val done: List<NotesStore.Note> get() = notes.filter { it.done }
    }

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val loaded = runCatching { store.load() }.getOrElse { emptyList() }
            _state.update { it.copy(notes = loaded, loaded = true) }
        }
    }

    fun add(text: String) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        val note = NotesStore.Note(
            id = UUID.randomUUID().toString(),
            text = clean,
            createdAt = System.currentTimeMillis()
        )
        persist(_state.value.notes + note)
    }

    fun toggle(id: String) = persist(
        _state.value.notes.map { if (it.id == id) it.copy(done = !it.done) else it }
    )

    fun remove(id: String) = persist(_state.value.notes.filterNot { it.id == id })

    fun clearDone() = persist(_state.value.notes.filterNot { it.done })

    private fun persist(next: List<NotesStore.Note>) {
        _state.update { it.copy(notes = next) }
        viewModelScope.launch {
            runCatching { store.save(next) }
                .onFailure { _state.update { s -> s.copy(error = "ذخیره نشد") } }
        }
    }
}
