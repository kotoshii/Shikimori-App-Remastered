package com.gnoemes.shikimori.presentation.view.comment.input

import android.graphics.Typeface
import android.widget.TextView
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.entity.comment.presentation.input.FormatButton
import com.gnoemes.shikimori.entity.comment.presentation.input.FormatKind
import com.gnoemes.shikimori.presentation.view.common.fragment.ActionSheet
import com.gnoemes.shikimori.utils.colorAttr
import com.gnoemes.shikimori.utils.withArgs

/**
 * The sheet of a format button whose family has several kinds: «Спойлер», «Код», «Заголовок»… (S9 §3.3). A tap on a
 * kind answers the input that opened it ([Callback]).
 */
class FormatSheet : ActionSheet() {

    companion object {
        private const val ARGUMENT_BUTTON = "ARGUMENT_BUTTON"

        //the levels' sizes on a sheet's row: the renderer's 25/21/18/18/15, scaled (S9 §3.3)
        private val HEADING_SIZES = listOf(22f, 19f, 17f, 17f, 15f)
        private const val FIRST_BAND_LEVEL = 4

        fun newInstance(button: FormatButton) = FormatSheet().withArgs { putString(ARGUMENT_BUTTON, button.name) }
    }

    private val button: FormatButton
        get() = FormatButton.valueOf(requireNotNull(arguments?.getString(ARGUMENT_BUTTON)))

    override val title: String
        get() = getString(button.label)

    override fun rows(): List<Row> = FormatKind.values().filter { it.button == button }.map { kind ->
        Row(
                label = getString(kind.label),
                hint = getString(kind.hint),
                icon = kind.icon,
                dressLabel = { if (kind.headingLevel > 0) dressHeading(it, kind.headingLevel) },
                onClick = { (parentFragment as? Callback)?.onKindClicked(kind) }
        )
    }

    //the label in its level's size, levels 4 and 5 on the site's grey band
    private fun dressHeading(label: TextView, level: Int) {
        label.textSize = HEADING_SIZES[level - 1]
        label.setTypeface(label.typeface, Typeface.BOLD)
        label.setTextColor(label.context.colorAttr(R.attr.colorOnPrimary))
        if (level >= FIRST_BAND_LEVEL) label.setBackgroundResource(R.drawable.bg_heading_band)
    }

    interface Callback {
        fun onKindClicked(kind: FormatKind)
    }
}
