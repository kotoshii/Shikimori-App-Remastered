package com.gnoemes.shikimori.presentation.view.comment

import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.entity.comment.presentation.CommentAction
import com.gnoemes.shikimori.presentation.view.common.fragment.ActionSheet
import com.gnoemes.shikimori.utils.withArgs

/**
 * The «Комментарий» sheet (S7 §3.6): what can be done with a comment on screen. The answer names the comment, so a sheet
 * that Android brought back with the screen still knows it.
 */
class CommentActionsSheet : ActionSheet() {

    companion object {
        const val TAG = "CommentActionsSheet"

        private const val ARGUMENT_ID = "ARGUMENT_ID"
        private const val ARGUMENT_ACTIONS = "ARGUMENT_ACTIONS"

        fun newInstance(commentId: Long, actions: List<CommentAction>) = CommentActionsSheet().withArgs {
            putLong(ARGUMENT_ID, commentId)
            putStringArray(ARGUMENT_ACTIONS, actions.map { it.name }.toTypedArray())
        }
    }

    override val title: String
        get() = getString(R.string.comment_title)

    override fun rows(): List<Row> {
        val id = requireNotNull(arguments).getLong(ARGUMENT_ID)
        return arguments?.getStringArray(ARGUMENT_ACTIONS).orEmpty().map { CommentAction.valueOf(it) }.map { action ->
            Row(label = getString(action.label), icon = action.icon, isDestructive = action.isDestructive,
                    onClick = { (parentFragment as? Callback)?.onCommentAction(action, id) })
        }
    }

    interface Callback {
        fun onCommentAction(action: CommentAction, commentId: Long)
    }
}
