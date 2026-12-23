package com.gnoemes.shikimori.entity.comment.presentation.input

//what the comment input tells the screen that shows it (P15-T1 spec §2, `CommentInputHost`)

/** A write has started: [body] is what was sent; [editOf] is the comment being changed, null for a new one. */
data class PendingPost(val editOf: Long?, val body: String)

/** What the server saved. */
sealed class PostResult {

    /** The server's comment, as the app reads comments: the screen shows it as it shows its other rows. */
    data class Comment(val comment: com.gnoemes.shikimori.entity.comment.domain.Comment, val editOf: Long?) : PostResult()
}

/**
 * A write did not go through; the input shows why and has the text back. [targetGone]: the server answered 404,
 * what was written to (a topic, a comment being changed) is gone.
 */
data class PostFailure(val editOf: Long?, val targetGone: Boolean)
