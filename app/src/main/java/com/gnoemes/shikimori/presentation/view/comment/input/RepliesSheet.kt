package com.gnoemes.shikimori.presentation.view.comment.input

import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.entity.comment.presentation.input.CommentReply
import com.gnoemes.shikimori.presentation.view.common.fragment.ActionSheet
import com.gnoemes.shikimori.utils.withArgs

/** «Ответ для» with several comments answered at once (S9 §3.4): the ✕ beside a nickname takes that reply away. */
class RepliesSheet : ActionSheet() {

    companion object {
        private const val ARGUMENT_REPLIES = "ARGUMENT_REPLIES"

        fun newInstance(replies: List<CommentReply>) = RepliesSheet().withArgs {
            putParcelableArrayList(ARGUMENT_REPLIES, ArrayList(replies))
        }
    }

    override val title: String
        get() = getString(R.string.comment_replies)

    override fun rows(): List<Row> = arguments?.getParcelableArrayList<CommentReply>(ARGUMENT_REPLIES).orEmpty().map { reply ->
        Row(
                label = reply.nickname,
                button = Button(R.drawable.ic_close, getString(R.string.comment_replies_remove)) {
                    (parentFragment as? Callback)?.onReplyRemoved(reply.commentId)
                }
        )
    }

    interface Callback {
        fun onReplyRemoved(commentId: Long)
    }
}
