package com.purrsi.lite.chat

import android.graphics.Color
import android.view.Gravity
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.purrsi.lite.R
import com.purrsi.lite.databinding.ItemMessageBinding

/**
 * The chat list.
 *
 * [ListAdapter] rather than a hand-rolled adapter: `DiffUtil` moves the recycling cost off the main thread's
 * critical path (it diffs on a background thread by default) and removes the "called notifyDataSetChanged and
 * dropped a frame" class of bug. Bubbles are single `TextView`s — no nested container per row, so the measured
 * bind cost is one text set and one background tint.
 */
class ChatAdapter : ListAdapter<ChatMessage, ChatAdapter.Holder>(DIFF) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val binding = ItemMessageBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return Holder(binding)
    }

    override fun onBindViewHolder(holder: Holder, position: Int) = holder.bind(getItem(position))

    class Holder(private val binding: ItemMessageBinding) : RecyclerView.ViewHolder(binding.root) {

        fun bind(message: ChatMessage) {
            val context = binding.root.context
            binding.bubble.text = message.text
            binding.bubble.gravity = if (message.fromUser) Gravity.END else Gravity.START

            // Three visual states, each a theme colour rather than a hard-coded one, so a light skin stays legible:
            // settled (surfaceVariant), in-flight (primaryContainer) and failed (errorContainer).
            val attr = when {
                message.failed -> com.google.android.material.R.attr.colorErrorContainer
                message.pending -> com.google.android.material.R.attr.colorPrimaryContainer
                else -> com.google.android.material.R.attr.colorSurfaceVariant
            }
            val tint = com.purrsi.lite.ui.SkinStore.color(context, attr)
            binding.bubble.background.setTint(tint)
            binding.bubble.setTextColor(
                com.purrsi.lite.ui.SkinStore.color(
                    context,
                    if (message.failed) com.google.android.material.R.attr.colorOnErrorContainer
                    else com.google.android.material.R.attr.colorOnSurface
                )
            )
            // A failed row stays tappable so retry() has a target that is discoverable, not hidden in a menu.
            binding.bubble.isClickable = message.failed
        }
    }

    private companion object {
        val DIFF = object : DiffUtil.ItemCallback<ChatMessage>() {
            override fun areItemsTheSame(a: ChatMessage, b: ChatMessage) = a.id == b.id
            override fun areContentsTheSame(a: ChatMessage, b: ChatMessage) = a == b
        }
    }
}

/** Small helper so no screen hard-codes a hex value again (the 2.1.5 contrast audit's whole complaint). */
private fun android.graphics.drawable.Drawable.setTint(color: Int) {
    androidx.core.graphics.drawable.DrawableCompat.setTint(this.mutate(), color)
}
