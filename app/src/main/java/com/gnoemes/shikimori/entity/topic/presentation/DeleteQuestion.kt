package com.gnoemes.shikimori.entity.topic.presentation

import androidx.annotation.StringRes
import com.gnoemes.shikimori.R

/** The dialog before a delete (`Context.deleteDialog`); [id] is of the [target]. */
data class DeleteQuestion(val target: DeleteTarget, val id: Long)

/** [done], [failed]: what is said after it. */
enum class DeleteTarget(@StringRes val title: Int, @StringRes val done: Int, @StringRes val failed: Int) {
    COMMENT(R.string.comment_delete_title, R.string.comment_deleted, R.string.comment_delete_failed),
    TOPIC(R.string.topic_delete_title, R.string.topic_deleted, R.string.topic_delete_failed),

    /** With its topic. */
    REVIEW(R.string.review_delete_title, R.string.review_deleted, R.string.review_delete_failed)
}
