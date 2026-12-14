package com.purrsi.lite.notes

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.purrsi.lite.databinding.ItemNoteBinding

/**
 * The quick-notes list.
 *
 * `ListAdapter` + `DiffUtil` rather than `notifyDataSetChanged`: the list is small but it changes
 * on every keystroke of the "done" checkbox, and a full rebind of the visible rows makes the tick
 * animate and the scroll jitter. Diffing by id keeps the checkbox animation local to one row.
 */
class NotesAdapter(
    private val onToggle: (NotesStore.Note) -> Unit,
    private val onDelete: (NotesStore.Note) -> Unit
) : ListAdapter<NotesStore.Note, NotesAdapter.Holder>(DIFF) {

    class Holder(val binding: ItemNoteBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder =
        Holder(ItemNoteBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val note = getItem(position)
        val b = holder.binding
        b.noteText.text = note.text
        b.noteText.paintFlags = if (note.done) {
            b.noteText.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
        } else {
            b.noteText.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
        }
        b.noteText.alpha = if (note.done) 0.55f else 1f
        // The listener is re-bound every time, so detach before setting the initial value or
        // recycling a row would fire the old note's toggle on the new one.
        b.noteDone.setOnCheckedChangeListener(null)
        b.noteDone.isChecked = note.done
        b.noteDone.setOnCheckedChangeListener { _, _ -> onToggle(note) }
        b.noteDelete.setOnClickListener { onDelete(note) }
    }

    private companion object {
        val DIFF = object : DiffUtil.ItemCallback<NotesStore.Note>() {
            override fun areItemsTheSame(a: NotesStore.Note, b: NotesStore.Note) = a.id == b.id
            override fun areContentsTheSame(a: NotesStore.Note, b: NotesStore.Note) = a == b
        }
    }
}
