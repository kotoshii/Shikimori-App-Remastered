package com.gnoemes.shikimori.presentation.view.comment.input

import com.arellomobile.mvp.viewstate.strategy.AddToEndSingleStrategy
import com.arellomobile.mvp.viewstate.strategy.OneExecutionStateStrategy
import com.arellomobile.mvp.viewstate.strategy.SkipStrategy
import com.arellomobile.mvp.viewstate.strategy.StateStrategyType
import com.gnoemes.shikimori.entity.comment.presentation.input.BbEdit
import com.gnoemes.shikimori.entity.comment.presentation.input.ClearQuestion
import com.gnoemes.shikimori.entity.comment.presentation.input.CommentInputState
import com.gnoemes.shikimori.entity.comment.presentation.input.CommentPreview
import com.gnoemes.shikimori.entity.comment.presentation.input.CommentReply
import com.gnoemes.shikimori.entity.comment.presentation.input.FormatButton
import com.gnoemes.shikimori.entity.comment.presentation.input.FormatKind
import com.gnoemes.shikimori.entity.comment.presentation.input.PendingPost
import com.gnoemes.shikimori.entity.comment.presentation.input.PictureRow
import com.gnoemes.shikimori.entity.comment.presentation.input.PostFailure
import com.gnoemes.shikimori.entity.comment.presentation.input.PostResult
import com.gnoemes.shikimori.entity.user.domain.UserBrief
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
     * A format button's change (P15-T1 spec §6.1): put into the text the box has, so what stands around it keeps its
     * marks. Once: a view that comes later gets it after the kept text it belongs to.
     */
    @StateStrategyType(OneExecutionStateStrategy::class)
    fun replaceText(edit: BbEdit)

    //what the format buttons open. Dropped without a view: they answer a tap

    @StateStrategyType(SkipStrategy::class)
    fun showFormatSheet(button: FormatButton)

    /** «Цвет», with [current], as it is written in the text, marked; none when null or not one of the ten. */
    @StateStrategyType(SkipStrategy::class)
    fun showColors(current: String?)

    /** The dialog of a [kind] that asks for something, its boxes filled with [values]. */
    @StateStrategyType(SkipStrategy::class)
    fun askFor(kind: FormatKind, values: List<String>)

    /** What was found out about the text in that dialog's first box; with [isError] the box does not take it. */
    @StateStrategyType(SkipStrategy::class)
    fun showAskNote(note: String, isError: Boolean)

    /** The sheet that finds a title, a character or a person; [isGrid]: several of them, for «Сетка тайтлов». */
    @StateStrategyType(SkipStrategy::class)
    fun showLinkSheet(isGrid: Boolean)

    @StateStrategyType(SkipStrategy::class)
    fun showSmileys()

    /** The phone's own picker of pictures, one or several. */
    @StateStrategyType(SkipStrategy::class)
    fun pickPictures()

    /** The row about the pictures being uploaded, or the ones that failed; null for none. */
    @StateStrategyType(AddToEndSingleStrategy::class)
    fun showPictures(row: PictureRow?)

    /** A short pop-up about something done; once, also when the screen was not there as it was done. */
    @StateStrategyType(OneExecutionStateStrategy::class)
    fun showHint(message: String)

    //the @ list (P15-T1 spec §3.7), a card over the screen. Dropped without a view: it belongs to the word being typed

    @StateStrategyType(SkipStrategy::class)
    fun showMentionsLoading()

    @StateStrategyType(SkipStrategy::class)
    fun showMentions(users: List<UserBrief>)

    @StateStrategyType(SkipStrategy::class)
    fun hideMentions()

    /**
     * The input is there for a signed-in user only (S9 §1), checked each time its view comes back, so a screen left
     * open over a sign-out or a sign-in follows it (P15-T1 Q29 a).
     */
    @StateStrategyType(AddToEndSingleStrategy::class)
    fun showInput(show: Boolean)

    /** The comments being answered, two or more, to take one of them away. Dropped without a view: it answers a tap. */
    @StateStrategyType(SkipStrategy::class)
    fun showReplies(replies: List<CommentReply>)

    /** Everything but the text: sending, the send and the preview button, the error line, the counter, «Оффтоп», what the text is. */
    @StateStrategyType(AddToEndSingleStrategy::class)
    fun showState(state: CommentInputState)

    /**
     * The input over the whole screen, or back at the bottom of its screen (S9 §6.5). The look that comes gets everything
     * again after this: the text, the state, the pictures, the preview.
     */
    @StateStrategyType(AddToEndSingleStrategy::class)
    fun showFullScreen(isFull: Boolean)

    /** The preview, or a text on its way, in the box's place; null for the typed text. */
    @StateStrategyType(AddToEndSingleStrategy::class)
    fun showPreview(preview: CommentPreview?)

    /** The dialog before all of the text goes, shown again on a rebuilt view until it is answered; null closes it. */
    @StateStrategyType(AddToEndSingleStrategy::class)
    fun askToClear(question: ClearQuestion?)

    /** Back to typing: the box gets the focus and the keyboard. Dropped without a view: it answers a tap. */
    @StateStrategyType(SkipStrategy::class)
    fun focusBox()

    /** Done with the box (a change was sent, the place has closed): the keyboard goes down and the box loses its focus. Once, never replayed. */
    @StateStrategyType(OneExecutionStateStrategy::class)
    fun hideKeyboard()

    //what a form's screen hears (FormInputHost). The text reaches it also when it changed with no view, by a picture's tag

    @StateStrategyType(AddToEndSingleStrategy::class)
    fun reportFormText(text: String)

    @StateStrategyType(OneExecutionStateStrategy::class)
    fun submitForm(text: String)

    @StateStrategyType(OneExecutionStateStrategy::class)
    fun clearForm()

    //the three events for the screen that shows the input (CommentInputHost): each reaches it once, also when it
    //was being rebuilt as the answer came (P15-T1 spec §2)

    @StateStrategyType(OneExecutionStateStrategy::class)
    fun postPending(post: PendingPost)

    @StateStrategyType(OneExecutionStateStrategy::class)
    fun postDone(result: PostResult)

    @StateStrategyType(OneExecutionStateStrategy::class)
    fun postFailed(failure: PostFailure)
}
