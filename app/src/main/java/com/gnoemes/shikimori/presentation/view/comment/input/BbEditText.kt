package com.gnoemes.shikimori.presentation.view.comment.input

import android.content.Context
import android.text.InputFilter
import android.text.Spanned
import android.util.AttributeSet
import androidx.appcompat.widget.AppCompatEditText

/**
 * The comment input's box: raw BB text, what it shows is what is sent (S9 §3.5, P15-T1 spec §6.4).
 * - The menu's «Вставить» pastes plain text, so styles from other apps never enter the text.
 * - `\r\n` and `\r` become `\n`, so the length counted here is the one the server counts after its clean-up.
 * - It reports selection changes, which a `TextWatcher` does not, and its window getting the focus back.
 */
class BbEditText(context: Context, attrs: AttributeSet?) : AppCompatEditText(context, attrs) {

    /** Null during the constructor: `TextView` sets its first selection before this class's fields exist. */
    var onSelectionChange: ((start: Int, end: Int) -> Unit)? = null

    /** The screen is on top again: a sheet or a dialog over it has closed. */
    var onWindowFocus: (() -> Unit)? = null

    init {
        filters = arrayOf(LineBreaks)
    }

    override fun onSelectionChanged(selStart: Int, selEnd: Int) {
        super.onSelectionChanged(selStart, selEnd)
        onSelectionChange?.invoke(selStart, selEnd)
    }

    override fun onWindowFocusChanged(hasWindowFocus: Boolean) {
        super.onWindowFocusChanged(hasWindowFocus)
        if (hasWindowFocus) onWindowFocus?.invoke()
    }

    override fun onTextContextMenuItem(id: Int): Boolean =
            super.onTextContextMenuItem(if (id == android.R.id.paste) android.R.id.pasteAsPlainText else id)

    //only a text that holds a \r is rewritten: a keyboard's ordinary typing goes through untouched
    private object LineBreaks : InputFilter {
        override fun filter(source: CharSequence, start: Int, end: Int, dest: Spanned, dstart: Int, dend: Int): CharSequence? {
            val part = source.subSequence(start, end)
            if (part.none { it == '\r' }) return null
            return part.toString().replace("\r\n", "\n").replace('\r', '\n')
        }
    }
}
