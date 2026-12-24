package com.gnoemes.shikimori.presentation.view.comment.input

import com.gnoemes.shikimori.entity.comment.presentation.input.PendingPost
import com.gnoemes.shikimori.entity.comment.presentation.input.PostFailure
import com.gnoemes.shikimori.entity.comment.presentation.input.PostResult

/**
 * A screen that shows the comment input at its bottom (`CommentInputFragment`, a child fragment): it hears what
 * the input's writes came to, and draws its list from that. The input does the writes and shows refusals itself
 * (P15-T1 spec §2, S9 §9.1).
 *
 * The input's container is a direct child of the page's layout, which starts under the toolbar: the @ list keeps inside that
 * layout (`CommentInputViews.mentionArea`). Before a sheet of the screen's own opens over the input, the screen calls
 * `CommentInputFragment.makeWayForSheet`.
 */
interface CommentInputHost {

    /** A write has started. */
    fun onPostPending(post: PendingPost)

    /** The server saved it. */
    fun onPostDone(result: PostResult)

    /** It did not go through, and the input already shows why; or the user signed out before its answer came. */
    fun onPostFailed(failure: PostFailure)
}
