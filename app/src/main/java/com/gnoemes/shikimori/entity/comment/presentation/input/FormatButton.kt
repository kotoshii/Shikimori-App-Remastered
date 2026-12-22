package com.gnoemes.shikimori.entity.comment.presentation.input

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.gnoemes.shikimori.R

/**
 * The comment input's format buttons, in the user's order (S9 §3.3). A button whose family has several kinds opens a
 * sheet of them ([FormatKind]).
 */
enum class FormatButton(@StringRes val label: Int, @DrawableRes val icon: Int) {
    BOLD(R.string.comment_format_bold, R.drawable.ic_bold),
    ITALIC(R.string.comment_format_italic, R.drawable.ic_italic),
    UNDERLINE(R.string.comment_format_underline, R.drawable.ic_underline),
    STRIKE(R.string.comment_format_strike, R.drawable.ic_strike),
    COLOR(R.string.comment_format_color, R.drawable.ic_palette),
    SPOILER(R.string.comment_format_spoiler, R.drawable.ic_spoiler),
    CODE(R.string.comment_format_code, R.drawable.ic_code),
    LINK(R.string.comment_format_link, R.drawable.ic_links),
    SMILEYS(R.string.comment_format_smileys, R.drawable.ic_mood),
    PICTURE(R.string.comment_format_picture, R.drawable.ic_image),
    HEADING(R.string.comment_format_heading, R.drawable.ic_heading),
    QUOTE(R.string.comment_format_quote, R.drawable.ic_quote),
    LIST(R.string.comment_format_list, R.drawable.ic_bullets),
    MORE(R.string.comment_format_more, R.drawable.ic_more_tools)
}
