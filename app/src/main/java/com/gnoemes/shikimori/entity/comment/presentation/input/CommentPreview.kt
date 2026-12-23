package com.gnoemes.shikimori.entity.comment.presentation.input

import com.gnoemes.shikimori.entity.common.presentation.richtext.RichText

/** What stands in the comment input's box in place of the typed text while «Предпросмотр» is on (S9 §6.3). */
sealed class CommentPreview {

    /** The server renders the text. */
    object Loading : CommentPreview()

    /** The text as it will look once it is posted. */
    class Shown(val text: RichText) : CommentPreview()
}
