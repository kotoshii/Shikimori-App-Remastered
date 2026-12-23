package com.gnoemes.shikimori.presentation.view.common.widget.shikimori

import android.view.ActionMode
import android.view.Menu
import android.view.MenuItem
import android.widget.TextView
import com.gnoemes.shikimori.R

/**
 * «Цитировать» in the phone's menu of the words selected in user text (P15-T1 Q34), next to «Копировать».
 *
 * @param isAvailable asked each time the menu opens: there is an input to quote into
 * @param onQuote gets the selected words as plain text: rendered text cannot be turned back into its tags
 */
class TextQuoter(val isAvailable: () -> Boolean, val onQuote: (String) -> Unit) {

    /** Each text block of a text is a view of its own, so the words are a part of one block. */
    fun addTo(view: TextView) {
        view.customSelectionActionModeCallback = QuoteMenu(view)
    }

    private inner class QuoteMenu(private val view: TextView) : ActionMode.Callback {

        //the phone's own items are in the menu already; the menu sorts by the order, and keeps equal ones as they were added
        override fun onCreateActionMode(mode: ActionMode, menu: Menu): Boolean {
            if (isAvailable()) {
                val order = menu.findItem(android.R.id.copy)?.order ?: Menu.NONE
                menu.add(Menu.NONE, R.id.menu_quote, order, R.string.comment_action_quote).setShowAsAction(MenuItem.SHOW_AS_ACTION_ALWAYS)
            }
            return true
        }

        override fun onPrepareActionMode(mode: ActionMode, menu: Menu): Boolean = false

        override fun onActionItemClicked(mode: ActionMode, item: MenuItem): Boolean {
            if (item.itemId != R.id.menu_quote) return false
            val start = minOf(view.selectionStart, view.selectionEnd)
            val end = maxOf(view.selectionStart, view.selectionEnd)
            val words = if (start in 0 until end) view.text.subSequence(start, end).toString() else ""
            //first: the quote takes the focus off this text, which would end the menu too
            mode.finish()
            if (words.isNotEmpty()) onQuote(words)
            return true
        }

        override fun onDestroyActionMode(mode: ActionMode) = Unit
    }
}
