package com.purrsi.lite.ui

import android.content.Context
import android.graphics.Canvas
import android.util.AttributeSet
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.ContextCompat
import com.purrsi.lite.R

/**
 * A theme row that can draw its own selection ring.
 *
 * The ring is a second drawable painted on the view's bounds, not a wrapper: one view, one pass.
 * `strokeColor = 0` means "not selected" and costs a single branch in onDraw.
 */
class SkinRowView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : ConstraintLayout(context, attrs, defStyleAttr) {

    var strokeColor: Int = 0
        set(value) {
            if (field != value) {
                field = value
                invalidate()
            }
        }

    private val ring = ContextCompat.getDrawable(context, R.drawable.bg_skin_ring)

    override fun dispatchDraw(canvas: Canvas) {
        super.dispatchDraw(canvas)
        if (strokeColor != 0) {
            ring?.let {
                it.setBounds(0, 0, width, height)
                it.setTint(strokeColor)
                it.draw(canvas)
            }
        }
    }
}
