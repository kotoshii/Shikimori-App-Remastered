package com.gnoemes.shikimori.presentation.view.comment.input

import com.arellomobile.mvp.viewstate.strategy.AddToEndSingleStrategy
import com.arellomobile.mvp.viewstate.strategy.OneExecutionStateStrategy
import com.arellomobile.mvp.viewstate.strategy.StateStrategyType
import com.gnoemes.shikimori.entity.comment.presentation.input.CommentInputState
import com.gnoemes.shikimori.entity.comment.presentation.input.PendingPost
import com.gnoemes.shikimori.entity.comment.presentation.input.PostFailure
import com.gnoemes.shikimori.entity.comment.presentation.input.PostResult
import com.gnoemes.shikimori.presentation.view.base.activity.BaseNetworkView

interface CommentInputView : BaseNetworkView {

    /**
     * The text is now this, with this selection: sent only when it changes from outside the box (a restore, a send,
     * a refusal), never for the user's own typing (S9 §6.1 #2). Kept, and brought up to date whenever the view
     * detaches (`CommentInputPresenter.detachView`), so a rebuilt view gets the text as it was. The view sets it
     * only when it differs, since setting a text moves the caret.
     */
    @StateStrategyType(AddToEndSingleStrategy::class)
    fun showText(text: String, selectionStart: Int, selectionEnd: Int)

    /**
     * The input is there for a signed-in user only (S9 §1), checked each time its view comes back, so a screen left
     * open over a sign-out or a sign-in follows it (P15-T1 Q29 a).
     */
    @StateStrategyType(AddToEndSingleStrategy::class)
    fun showInput(show: Boolean)

    /** Everything but the text: sending, the send button, the error line, the counter, «Оффтоп». */
    @StateStrategyType(AddToEndSingleStrategy::class)
    fun showState(state: CommentInputState)

    /** Done with the box (a send): the keyboard goes down and the box loses its focus. Once, never replayed. */
    @StateStrategyType(OneExecutionStateStrategy::class)
    fun hideKeyboard()

    //the three events for the screen that shows the input (CommentInputHost): each reaches it once, also when it
    //was being rebuilt as the answer came (P15-T1 spec §2)

    @StateStrategyType(OneExecutionStateStrategy::class)
    fun postPending(post: PendingPost)

    @StateStrategyType(OneExecutionStateStrategy::class)
    fun postDone(result: PostResult)

    @StateStrategyType(OneExecutionStateStrategy::class)
    fun postFailed(failure: PostFailure)
}
