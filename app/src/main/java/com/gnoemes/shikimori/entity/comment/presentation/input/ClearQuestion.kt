package com.gnoemes.shikimori.entity.comment.presentation.input

import androidx.annotation.StringRes
import com.gnoemes.shikimori.R

/** What the comment input says before it clears all of its text: how much goes depends on what the text is. */
enum class ClearQuestion(@StringRes val title: Int, @StringRes val message: Int) {
    COMMENT(R.string.comment_clear_title, R.string.comment_clear_message),

    /** A change of an own comment: the comment itself stays. */
    EDIT(R.string.comment_clear_title, R.string.comment_clear_edit_message),

    /** With the fields of its screen. */
    FORM(R.string.comment_clear_form_title, R.string.comment_clear_form_message),

    /** The same in a change of a topic, which stays as it is. */
    TOPIC_EDIT(R.string.comment_clear_form_title, R.string.comment_clear_form_edit_message),

    /** The same in a change of a review. */
    REVIEW_EDIT(R.string.comment_clear_form_title, R.string.comment_clear_review_edit_message)
}
