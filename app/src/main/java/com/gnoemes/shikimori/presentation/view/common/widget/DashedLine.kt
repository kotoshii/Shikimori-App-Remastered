package com.gnoemes.shikimori.presentation.view.common.widget

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View
import androidx.annotation.ColorInt
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.utils.colorAttr

/**
 * The site's 1 px dashed border, in dp here; dashes and gaps three times its width, about as a browser draws them (inferred, not
 * measured). Dash by dash: a paint's own dashes come out as a solid line before Android 9.
 */
class DashedLine(context: Context) {

    val width = context.resources.displayMetrics.density
    private val dash = width * 3
    private val paint = Paint().apply { strokeWidth = width }

    fun draw(canvas: Canvas, from: Float, to: Float, y: Float, @ColorInt color: Int) {
        paint.color = color
        var x = from
        while (x < to) {
            canvas.drawLine(x, y, minOf(x + dash, to), y, paint)
            x += dash * 2
        }
    }
}

/** The line between two comments. In the colour of a field's ring, not of the solid dividers: half of it is gaps, and theirs is too faint for that. */
class DashedDividerView(context: Context, attrs: AttributeSet?) : View(context, attrs) {

    private val line = DashedLine(context)
    private val color = context.colorAttr(R.attr.colorFieldBorder)

    override fun onDraw(canvas: Canvas) = line.draw(canvas, 0f, width.toFloat(), height / 2f, color)
}
