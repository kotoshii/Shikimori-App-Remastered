package com.gnoemes.shikimori.presentation.presenter.review.form

import android.content.Context
import com.gnoemes.shikimori.R
import javax.inject.Inject

/** The words of a review's form. */
class ReviewFormTexts @Inject constructor(
        private val context: Context
) {

    /** Refused with no words: the archived server's answer to a ban, and to an account under a day old. */
    val refused: String
        get() = context.getString(R.string.review_create_refused)

    /** Not taken for its parameters («Invalid parameters»), or for no known reason. */
    val notTaken: String
        get() = context.getString(R.string.review_create_failed)

    /** The same for a change. */
    val changeRefused: String
        get() = context.getString(R.string.review_edit_refused)

    /** The same for a change. */
    val changeNotTaken: String
        get() = context.getString(R.string.review_edit_failed)

    val stillSending: String
        get() = context.getString(R.string.review_create_still_sending)
}
