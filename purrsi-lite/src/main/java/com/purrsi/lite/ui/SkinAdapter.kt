package com.purrsi.lite.ui

import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.purrsi.lite.databinding.ItemSkinBinding

/**
 * The theme picker's list.
 *
 * A row paints *its own* theme's three colours — not the current theme's — so the picker is a
 * preview: you see the card before you commit to it. That is the one place in the app where a
 * colour is read from the resource table rather than from the theme, and it is why the swatch
 * uses `@ColorRes` ids carried on the item instead of a theme attribute.
 */
class SkinAdapter(
    private val current: Skin,
    private val isFa: Boolean,
    private val onPick: (Skin) -> Unit
) : RecyclerView.Adapter<SkinAdapter.Holder>() {

    class Holder(val binding: ItemSkinBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder =
        Holder(ItemSkinBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun getItemCount(): Int = Skin.all.size

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val skin = Skin.all[position]
        val b = holder.binding
        val ctx = b.root.context
        b.name.text = if (isFa) skin.labelFa else skin.labelEn
        b.promise.text = skin.promiseFa

        // The swatch paints this theme's own card, border and accent — the three colours the
        // 2.1.5 contrast audit measured. Each Skin entry carries its @ColorRes ids, so there is no
        // `when (skin)` here either: a new theme adds no code, only a table row.
        val dp = ctx.resources.displayMetrics.density
        b.swatch.background = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = 12f * dp
            setColor(ctx.getColor(skin.cardRes))
            setStroke((1.5f * dp).toInt(), ctx.getColor(skin.borderRes))
        }
        b.swatchDot.background = GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setColor(ctx.getColor(skin.accentRes))
        }

        // Selected ring: drawn on the row itself, so it reads the same on light and dark themes.
        b.root.strokeColor = if (skin == current) ctx.getColor(skin.accentRes) else 0
        b.root.setOnClickListener { onPick(skin) }

        if (skin == current) {
            b.root.contentDescription = (if (isFa) skin.labelFa else skin.labelEn) + (if (isFa) " — فعال" else " — active")
        } else {
            b.root.contentDescription = if (isFa) skin.labelFa else skin.labelEn
        }
    }
}
