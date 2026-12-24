package com.gnoemes.shikimori.entity.comment.presentation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.gnoemes.shikimori.R

/** What the «Комментарий» sheet offers for a comment, in its rows' order (S7 §3.6); the screen's presenter picks the rows. */
enum class CommentAction(@StringRes val label: Int, @DrawableRes val icon: Int, val isDestructive: Boolean = false) {
    REPLY(R.string.comment_action_reply, R.drawable.ic_reply),
    QUOTE(R.string.comment_action_quote, R.drawable.ic_quote),
    EDIT(R.string.comment_action_edit, R.drawable.ic_edit_small),
    DELETE(R.string.common_delete, R.drawable.ic_delete_outline, isDestructive = true),

    /** Of the comment's author. */
    OPEN_PROFILE(R.string.comment_open_profile, R.drawable.ic_profile),
    COPY_LINK(R.string.comment_action_copy_link, R.drawable.ic_links),
    REPORT(R.string.report_title, R.drawable.ic_flag)
}
