package com.gnoemes.shikimori.presentation.presenter.common

import com.gnoemes.shikimori.presentation.presenter.base.LoadSlot
import io.reactivex.Completable
import io.reactivex.android.schedulers.AndroidSchedulers
import java.util.concurrent.TimeUnit

/**
 * The search field over a list: what it shows, sent or not, and the text the list is searched for ([query]). It searches as
 * the user types, after a pause.
 *
 * [showText] sends the field's text back to the screen on every change, so a rebuilt screen (a rotation) shows it again
 * (P10-T2 Q18). [search] loads the list for the new [query].
 */
class TypedSearch(
        private val pause: LoadSlot,
        private val showText: (String) -> Unit,
        private val search: () -> Unit,
        private val isAsYouType: () -> Boolean = { true },
        private val delayMs: Long = DELAY_MS
) {

    /** Null when the list is not searched. */
    var query: String? = null
        private set

    private var fieldText = ""

    /** Whether the field has a text that [takeFieldText] would search. */
    val hasText: Boolean
        get() = fieldText.isNotBlank()

    /**
     * An empty field, for a presenter that starts. After Android killed the app the field brings its old text back, and
     * reports it before the presenter starts, while the new presenter's list has no search.
     */
    fun reset() {
        cancelPause()
        query = null
        fieldText = ""
        showText(fieldText)
    }

    /**
     * Every change of the field's text. The same text again (a restored field, or one set by [showText]) changes nothing. An
     * empty or blank field (its ✕, or the text deleted) drops the search at once: the keyboard's search key does nothing on
     * it, so this is how a search is dropped. Any other text is searched after a pause in typing, unless [isAsYouType] is off
     * or the list already shows it (P10-T3 Q7 b; the site searches as you type too, any length). Each letter starts the pause
     * again.
     */
    fun onTextChanged(text: String) {
        if (text == fieldText) return
        fieldText = text
        showText(text)
        cancelPause()
        when {
            text.isBlank() -> if (query != null) searchFor(null)
            isAsYouType() && text.trim() != query?.trim() -> pause.start {
                Completable.timer(delayMs, TimeUnit.MILLISECONDS, AndroidSchedulers.mainThread())
                        .subscribe { searchFor(text) }
            }
        }
    }

    /** The keyboard's search key: at once. The field's text came already ([onTextChanged]). */
    fun onSubmitted(text: String?) {
        cancelPause()
        searchFor(text)
    }

    /**
     * For a list that the user's choice (a type, «Применить») loads again: it searches what the field shows, sent with the
     * keyboard's key or not. A text typed and not sent stayed in the field while the list ignored it (P10-T2 Q14). A search
     * still waiting for a pause in typing is this one. Does not load the list.
     */
    fun takeFieldText() {
        cancelPause()
        query = fieldText.takeIf { it.isNotBlank() }
    }

    fun cancelPause() = pause.cancel()

    private fun searchFor(text: String?) {
        query = text
        search()
    }

    private companion object {
        /**
         * After the last letter (P10-T3 Q7 b). The site waits 250 ms, but on a phone the gap between letters is often longer,
         * so the list would change under the typing.
         */
        const val DELAY_MS = 500L
    }
}
