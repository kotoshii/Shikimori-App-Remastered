package com.gnoemes.shikimori.presentation.view.comment.input

import android.content.Context
import android.graphics.Rect
import android.text.InputFilter
import android.text.Spanned
import android.util.AttributeSet
import android.util.Log
import android.view.ActionMode
import android.view.KeyEvent
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.widget.AppCompatEditText
import com.gnoemes.shikimori.presentation.presenter.comment.input.withPlainLineBreaks
import com.gnoemes.shikimori.utils.inputMethodManager

/**
 * The comment input's box: raw BB text, what it shows is what is sent (S9 §3.5, P15-T1 spec §6.4).
 * - The menu's «Вставить» pastes plain text, so styles from other apps never enter the text.
 * - `\r\n` and `\r` become `\n`, so the length counted here is the one the server counts after its clean-up.
 * - It reports selection changes, which a `TextWatcher` does not, and its window getting the focus back.
 * - The menu of the selected text stands above [menuAnchor], when there is one, not above the text.
 * - Back goes to [onBackOverKeyboard] first, before the keyboard closes on it.
 * - It is as high as its text, and scrolls together with what it stands in (InputScrollView). Android's own scroll of a text box stops
 *   with the finger, and carries the caret along.
 * - While it [isLocked] it takes no typing, and keeps the focus and the keyboard; a box that is off (`isEnabled`) closes it.
 */
class BbEditText(context: Context, attrs: AttributeSet?) : AppCompatEditText(context, attrs) {

    /** Null during the constructor: `TextView` sets its first selection before this class's fields exist. */
    var onSelectionChange: ((start: Int, end: Int) -> Unit)? = null

    /** The screen is on top again: a sheet or a dialog over it has closed. */
    var onWindowFocus: (() -> Unit)? = null

    /**
     * The view, one that holds this box, which the text's menu («Копировать», «Вставить»…) stands above: right above the
     * text it covered the format buttons (P15-T1 Q31).
     */
    var menuAnchor: ViewGroup? = null

    /**
     * Back while the keyboard is open, as it is pressed and as it is let go ([released]): true when something over the
     * screen takes it, and the keyboard stays.
     */
    var onBackOverKeyboard: ((released: Boolean) -> Boolean)? = null

    var isLocked = false
        set(value) {
            if (field == value) return
            field = value
            //the keyboard remembers the word it was not let write, and would put it in with the next letter
            if (!value) context.inputMethodManager()?.restartInput(this)
        }

    //the app's own text comes in, also while the box is locked
    private var isPutting = false

    init {
        filters = arrayOf(LineBreaks, Lock())
    }

    //one that fills its page is measured by its text all the same. Android's text box that is told its height does not ask for another as
    //the text grows (TextView.checkForResize): the page did not get longer, and the text scrolled inside the box
    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        if (View.MeasureSpec.getMode(heightMeasureSpec) != View.MeasureSpec.EXACTLY) {
            super.onMeasure(widthMeasureSpec, heightMeasureSpec)
            return
        }
        super.onMeasure(widthMeasureSpec, View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED))
        setMeasuredDimension(measuredWidth, View.MeasureSpec.getSize(heightMeasureSpec))
    }

    /** The app's own text in the place of the box's. */
    fun put(text: String) {
        isPutting = true
        setText(text)
        isPutting = false
    }

    override fun onSelectionChanged(selStart: Int, selEnd: Int) {
        super.onSelectionChanged(selStart, selEnd)
        onSelectionChange?.invoke(selStart, selEnd)
    }

    override fun onWindowFocusChanged(hasWindowFocus: Boolean) {
        super.onWindowFocusChanged(hasWindowFocus)
        if (hasWindowFocus) onWindowFocus?.invoke()
    }

    //the last call that gets the key before the keyboard does
    override fun onKeyPreIme(keyCode: Int, event: KeyEvent): Boolean {
        if (keyCode == KeyEvent.KEYCODE_BACK && !event.isCanceled &&
                onBackOverKeyboard?.invoke(event.action == KeyEvent.ACTION_UP) == true) return true
        return super.onKeyPreIme(keyCode, event)
    }

    //Android keeps the menu within the view that starts it, so the anchor starts it. A phone's own menu may take only a
    //text view: HyperOS's fails on the anchor, and HyperOS shows Android's plain menu instead. On a phone that does not
    //catch that itself, its own menu stands right above the text (P15-T1 Q32)
    override fun startActionMode(callback: ActionMode.Callback, type: Int): ActionMode? {
        val anchor = menuAnchor
        if (anchor == null || type != ActionMode.TYPE_FLOATING) return super.startActionMode(callback, type)
        return try {
            anchor.startActionMode(MenuAbove(anchor, callback), type)
        } catch (e: RuntimeException) {
            Log.w(TAG, "the text's menu does not open above the input", e)
            super.startActionMode(callback, type)
        }
    }

    /** Where the caret's line stands, in this box's own pixels and within it. */
    fun caretLine(): Rect {
        val layout = layout ?: return Rect(0, 0, width, height)
        val line = layout.getLineForOffset(selectionEnd.coerceAtLeast(0))
        val shift = totalPaddingTop - scrollY
        return Rect(0, (layout.getLineTop(line) + shift).coerceIn(0, height), width, (layout.getLineBottom(line) + shift).coerceIn(0, height))
    }

    /** Whether the caret's line is in view, or was scrolled away. */
    fun isCaretLineSeen(): Boolean {
        val layout = layout ?: return true
        val seen = Rect()
        if (!getLocalVisibleRect(seen)) return false
        val line = layout.getLineForOffset(selectionEnd.coerceAtLeast(0))
        return layout.getLineBottom(line) + totalPaddingTop > seen.top && layout.getLineTop(line) + totalPaddingTop < seen.bottom
    }

    override fun onTextContextMenuItem(id: Int): Boolean =
            super.onTextContextMenuItem(if (id == android.R.id.paste) android.R.id.pasteAsPlainText else id)

    /** The box's own menu, placed by the selected text's sides and the [anchor]'s top. */
    private inner class MenuAbove(private val anchor: ViewGroup, private val own: ActionMode.Callback) : ActionMode.Callback2() {

        override fun onCreateActionMode(mode: ActionMode, menu: Menu): Boolean = own.onCreateActionMode(mode, menu)
        override fun onPrepareActionMode(mode: ActionMode, menu: Menu): Boolean = own.onPrepareActionMode(mode, menu)
        override fun onActionItemClicked(mode: ActionMode, item: MenuItem): Boolean = own.onActionItemClicked(mode, item)
        override fun onDestroyActionMode(mode: ActionMode) = own.onDestroyActionMode(mode)

        override fun onGetContentRect(mode: ActionMode, view: View, outRect: Rect) {
            //the text's callback knows only its own box
            if (own is ActionMode.Callback2) own.onGetContentRect(mode, this@BbEditText, outRect)
            else outRect.set(0, 0, width, height)
            anchor.offsetDescendantRectToMyCoords(this@BbEditText, outRect)
            outRect.top = 0
            //a selection scrolled out above the box
            outRect.bottom = maxOf(outRect.bottom, 1)
        }
    }

    private companion object {
        const val TAG = "BbEditText"
    }

    //what stood there stays: typing, a paste and a deletion all come through here
    private inner class Lock : InputFilter {
        override fun filter(source: CharSequence, start: Int, end: Int, dest: Spanned, dstart: Int, dend: Int): CharSequence? =
                if (isLocked && !isPutting) dest.subSequence(dstart, dend) else null
    }

    //only a text that holds a \r is rewritten: a keyboard's ordinary typing goes through untouched
    private object LineBreaks : InputFilter {
        override fun filter(source: CharSequence, start: Int, end: Int, dest: Spanned, dstart: Int, dend: Int): CharSequence? {
            val part = source.subSequence(start, end)
            if (part.none { it == '\r' }) return null
            return part.toString().withPlainLineBreaks()
        }
    }
}
