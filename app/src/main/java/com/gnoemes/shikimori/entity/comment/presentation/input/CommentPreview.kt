package com.gnoemes.shikimori.entity.comment.presentation.input

import com.gnoemes.shikimori.entity.common.presentation.richtext.RichText

/** What stands in the comment input's box in place of the typed text: «Предпросмотр» (S9 §6.3), or a text on its way. */
sealed class CommentPreview {

    /** The server renders the text. */
    object Loading : CommentPreview()

    /** Not a preview: the comment to be changed is being loaded, and there is no text to show yet. */
    object TextLoading : CommentPreview()

    /** The text as it will look once it is posted. */
    class Shown(val text: RichText) : CommentPreview()
}
