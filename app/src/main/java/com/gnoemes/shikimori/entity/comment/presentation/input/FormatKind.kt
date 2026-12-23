package com.gnoemes.shikimori.entity.comment.presentation.input

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.gnoemes.shikimori.R

/**
 * A row of a format button's sheet (S9 §3.3): what it is called, a line on what it gives, and its icon; a heading has
 * its [headingLevel] instead, and its row shows the level's size.
 */
enum class FormatKind(
        val button: FormatButton,
        @StringRes val label: Int,
        @StringRes val hint: Int,
        @DrawableRes val icon: Int?,
        val headingLevel: Int = 0
) {
    SPOILER_INLINE(FormatButton.SPOILER, R.string.comment_spoiler_inline, R.string.comment_spoiler_inline_hint, R.drawable.ic_spoiler_inline),
    SPOILER_LABELLED(FormatButton.SPOILER, R.string.comment_spoiler_labelled, R.string.comment_spoiler_labelled_hint, R.drawable.ic_label),
    SPOILER_BLOCK(FormatButton.SPOILER, R.string.comment_spoiler_block, R.string.comment_spoiler_block_hint, R.drawable.ic_spoiler_block),
    SPOILER_BLOCK_LABELLED(FormatButton.SPOILER, R.string.comment_spoiler_block_labelled, R.string.comment_spoiler_block_labelled_hint, R.drawable.ic_spoiler_block_named),

    CODE_INLINE(FormatButton.CODE, R.string.comment_code_inline, R.string.comment_code_inline_hint, R.drawable.ic_code),
    CODE_BLOCK(FormatButton.CODE, R.string.comment_code_block, R.string.comment_code_block_hint, R.drawable.ic_code_block),

    LINK_ADDRESS(FormatButton.LINK, R.string.comment_link_address, R.string.comment_link_address_hint, R.drawable.ic_links),
    LINK_ENTRY(FormatButton.LINK, R.string.comment_link_entry, R.string.comment_link_entry_hint, R.drawable.ic_entry),
    LINK_USER(FormatButton.LINK, R.string.comment_link_user, R.string.comment_link_user_hint, R.drawable.ic_at),
    LINK_POST(FormatButton.LINK, R.string.comment_link_post, R.string.comment_link_post_hint, R.drawable.ic_forum),

    PICTURE_UPLOAD(FormatButton.PICTURE, R.string.comment_picture_upload, R.string.comment_picture_upload_hint, R.drawable.ic_upload),
    PICTURE_ADDRESS(FormatButton.PICTURE, R.string.comment_picture_address, R.string.comment_picture_address_hint, R.drawable.ic_global),

    HEADING_1(FormatButton.HEADING, R.string.comment_heading_1, R.string.comment_heading_1_hint, null, 1),
    HEADING_2(FormatButton.HEADING, R.string.comment_heading_2, R.string.comment_heading_2_hint, null, 2),
    HEADING_3(FormatButton.HEADING, R.string.comment_heading_3, R.string.comment_heading_3_hint, null, 3),
    HEADING_4(FormatButton.HEADING, R.string.comment_heading_4, R.string.comment_heading_4_hint, null, 4),
    HEADING_5(FormatButton.HEADING, R.string.comment_heading_5, R.string.comment_heading_5_hint, null, 5),

    CENTER(FormatButton.MORE, R.string.comment_center, R.string.comment_center_hint, R.drawable.ic_align_center),
    RIGHT(FormatButton.MORE, R.string.comment_right, R.string.comment_right_hint, R.drawable.ic_align_right),
    SIZE(FormatButton.MORE, R.string.comment_size, R.string.comment_size_hint, R.drawable.ic_text_size),
    LINE(FormatButton.MORE, R.string.comment_line, R.string.comment_line_hint, R.drawable.ic_line),
    VIDEO(FormatButton.MORE, R.string.comment_video, R.string.comment_video_hint, R.drawable.ic_video),
    POSTER(FormatButton.MORE, R.string.comment_poster, R.string.comment_poster_hint, R.drawable.ic_poster),
    ENTRY_GRID(FormatButton.MORE, R.string.comment_entry_grid, R.string.comment_entry_grid_hint, R.drawable.ic_title_grid)
}
