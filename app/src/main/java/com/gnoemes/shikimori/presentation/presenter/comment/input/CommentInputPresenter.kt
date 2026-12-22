package com.gnoemes.shikimori.presentation.presenter.comment.input

import com.arellomobile.mvp.InjectViewState
import com.gnoemes.shikimori.data.local.draft.CommentDraftStore
import com.gnoemes.shikimori.domain.comment.CommentInputInteractor
import com.gnoemes.shikimori.domain.user.UserInteractor
import com.gnoemes.shikimori.entity.app.domain.exceptions.ServiceCodeException
import com.gnoemes.shikimori.entity.comment.domain.Comment
import com.gnoemes.shikimori.entity.comment.presentation.input.BbFormat
import com.gnoemes.shikimori.entity.comment.presentation.input.CommentDraft
import com.gnoemes.shikimori.entity.comment.presentation.input.CommentInputState
import com.gnoemes.shikimori.entity.comment.presentation.input.FormatButton
import com.gnoemes.shikimori.entity.comment.presentation.input.FormatKind
import com.gnoemes.shikimori.entity.comment.presentation.input.InputTarget
import com.gnoemes.shikimori.entity.comment.presentation.input.PendingPost
import com.gnoemes.shikimori.entity.comment.presentation.input.PostFailure
import com.gnoemes.shikimori.entity.comment.presentation.input.PostResult
import com.gnoemes.shikimori.entity.common.domain.WriteResult
import com.gnoemes.shikimori.presentation.presenter.base.BaseNetworkPresenter
import com.gnoemes.shikimori.presentation.view.comment.input.CommentInputView
import javax.inject.Inject

/**
 * The comment input (P15-T1, S9): it owns the draft - the text, its selection, «Оффтоп» - and the whole send:
 * the lock, the answer, the refusal's words, the draft kept until the server took the text. The screen that shows
 * the input only hears what came of it (`CommentInputHost`).
 *
 * The box reports each change with the characters themselves, and this copy is the draft (P15-T1 spec §6.1); the
 * text goes back to the box only when it changes from outside (a restore, a send, a refusal).
 */
@InjectViewState
class CommentInputPresenter @Inject constructor(
        private val interactor: CommentInputInteractor,
        private val drafts: CommentDraftStore,
        private val texts: CommentInputTexts,
        private val userInteractor: UserInteractor
) : BaseNetworkPresenter<CommentInputView>() {

    lateinit var target: InputTarget

    /** The draft the screen saved before Android closed the app in the background; it wins over a kept one. */
    var restored: CommentDraft? = null

    private var text = ""
    private var selectionStart = 0
    private var selectionEnd = 0
    private var isOfftopic = false

    //the text of the send that runs: the box is empty and locked meanwhile, and this stays the draft until the
    //server takes it, so a refusal, a failure or the app's death gives it back
    private var sending: String? = null
    private var error: String? = null

    //the store's clears when this draft was read: another one since means a sign-out (CommentDraftStore.clears)
    private var draftsClears = 0

    override fun initData() {
        viewState.showInput(userInteractor.isSignedIn())
        draftsClears = drafts.clears
        (restored ?: drafts.get(target.draftKey))?.let {
            text = it.text
            selectionStart = it.selectionStart.coerceIn(0, text.length)
            selectionEnd = it.selectionEnd.coerceIn(selectionStart, text.length)
            isOfftopic = it.isOfftopic
        }
        restored = null
        viewState.showText(text, selectionStart, selectionEnd)
        showState()
    }

    //the kept text is brought up to date as the view goes, so the next view (a rotation, back from another
    //screen) gets the text the user typed; sent with no view attached, it only replaces the kept command
    override fun detachView(view: CommentInputView) {
        super.detachView(view)
        viewState.showText(text, selectionStart, selectionEnd)
    }

    //back on screen (another tab, then back): shown only while signed in (Q29 a). After a sign-out the text was the
    //other login's, so it goes (P15-T1 spec §6.3), and the answer of a send that ran meanwhile is not waited for: it
    //would bring the text back
    override fun onViewReattached() {
        viewState.showInput(userInteractor.isSignedIn())
        if (drafts.clears == draftsClears) return
        draftsClears = drafts.clears
        sending = null
        text = ""
        selectionStart = 0
        selectionEnd = 0
        isOfftopic = false
        error = null
        viewState.showText(text, 0, 0)
        showState()
    }

    /** The draft as it stands, for the screen's saved state. */
    fun draft(): CommentDraft {
        val shown = sending ?: text
        return if (sending != null) CommentDraft(shown, shown.length, shown.length, isOfftopic)
        else CommentDraft(shown, selectionStart, selectionEnd, isOfftopic)
    }

    ///////////////////////////////////////////////////////////////////////////
    // THE BOX
    ///////////////////////////////////////////////////////////////////////////

    fun onTextChanged(start: Int, before: Int, changed: String) {
        if (sending != null) return
        text = text.withChange(start, before, changed)
        keepDraft()
        showState()
    }

    //dragged by its start handle past its end, a selection comes with its ends swapped
    fun onSelectionChanged(start: Int, end: Int) {
        selectionStart = minOf(start, end)
        selectionEnd = maxOf(start, end)
        if (sending == null) keepDraft()
    }

    fun onOfftopicClicked() {
        if (sending != null) return
        isOfftopic = !isOfftopic
        keepDraft()
        showState()
    }

    //an empty box keeps no draft (P15-T1 spec §6.3)
    private fun keepDraft() {
        if (text.isEmpty()) drafts.remove(target.draftKey)
        else drafts.put(target.draftKey, CommentDraft(text, selectionStart, selectionEnd, isOfftopic))
    }

    ///////////////////////////////////////////////////////////////////////////
    // THE FORMAT BUTTONS (P15-T1 spec §3). A sheet or a dialog leaves the box its selection, so its answer goes to the
    // words that were selected when it opened
    ///////////////////////////////////////////////////////////////////////////

    fun onFormatClicked(button: FormatButton) {
        if (sending != null) return
        when (button) {
            FormatButton.BOLD -> format(BbFormat.Bold)
            FormatButton.ITALIC -> format(BbFormat.Italic)
            FormatButton.UNDERLINE -> format(BbFormat.Underline)
            FormatButton.STRIKE -> format(BbFormat.Strike)
            FormatButton.QUOTE -> format(BbFormat.Quote)
            FormatButton.LIST -> format(BbFormat.BulletList)
            FormatButton.COLOR -> viewState.showColors(BbTextEdits.colorAt(text, selectionStart, selectionEnd))
            FormatButton.SPOILER, FormatButton.CODE, FormatButton.LINK, FormatButton.PICTURE, FormatButton.HEADING,
            FormatButton.MORE -> viewState.showFormatSheet(button)
        }
    }

    fun onColorPicked(hex: String) = format(BbFormat.Color(hex))

    fun onFormatKindPicked(kind: FormatKind) {
        when (kind) {
            FormatKind.SPOILER_INLINE -> format(BbFormat.Spoiler)
            FormatKind.SPOILER_BLOCK -> format(BbFormat.SpoilerBlock(null))
            FormatKind.CODE_INLINE -> format(BbFormat.Code)
            FormatKind.CODE_BLOCK -> format(BbFormat.CodeBlock)
            FormatKind.HEADING_1, FormatKind.HEADING_2, FormatKind.HEADING_3, FormatKind.HEADING_4,
            FormatKind.HEADING_5 -> format(BbFormat.Heading(kind.headingLevel))
            FormatKind.CENTER -> format(BbFormat.Center)
            FormatKind.RIGHT -> format(BbFormat.Right)
            FormatKind.LINE -> format(BbFormat.Line)
            FormatKind.LINK_ADDRESS -> {
                val link = BbTextEdits.linkAt(text, selectionStart, selectionEnd)
                viewState.askFor(kind, listOf(link.address, link.text))
            }
            FormatKind.SPOILER_LABELLED -> ask(kind, BbTextEdits.spoilerLabelAt(text, selectionStart, selectionEnd))
            FormatKind.SPOILER_BLOCK_LABELLED -> ask(kind, BbTextEdits.blockLabelAt(text, selectionStart, selectionEnd))
            FormatKind.SIZE -> ask(kind, BbTextEdits.sizeAt(text, selectionStart, selectionEnd))
            FormatKind.PICTURE_ADDRESS, FormatKind.VIDEO, FormatKind.POSTER -> ask(kind, null)
        }
    }

    /** The dialog of [kind] was confirmed with [values], which its boxes checked with the same [FormatValues]. */
    fun onFormatAsked(kind: FormatKind, values: List<String>) {
        val value = values.first()
        val format = when (kind) {
            FormatKind.LINK_ADDRESS -> FormatValues.address(value)?.let { BbFormat.Link(it, values[1].trim()) }
            FormatKind.PICTURE_ADDRESS -> FormatValues.address(value)?.let { BbFormat.Picture(it) }
            FormatKind.VIDEO -> FormatValues.address(value)?.let { BbFormat.Video(it) }
            FormatKind.POSTER -> FormatValues.address(value)?.let { BbFormat.Poster(it) }
            FormatKind.SIZE -> FormatValues.size(value)?.let { BbFormat.Size(it) }
            FormatKind.SPOILER_LABELLED -> FormatValues.label(value)?.let { BbFormat.LabelledSpoiler(it) }
            FormatKind.SPOILER_BLOCK_LABELLED -> FormatValues.label(value)?.let { BbFormat.SpoilerBlock(it) }
            else -> null
        }
        format?.let { format(it) }
    }

    private fun ask(kind: FormatKind, value: String?) = viewState.askFor(kind, listOf(value.orEmpty()))

    private fun format(format: BbFormat) {
        if (sending != null) return
        val edit = BbTextEdits.apply(text, selectionStart, selectionEnd, format) ?: return
        text = text.replaceRange(edit.start, edit.end, edit.replacement)
        selectionStart = edit.selectionStart
        selectionEnd = edit.selectionEnd
        keepDraft()
        showState()
        viewState.replaceText(edit)
    }

    ///////////////////////////////////////////////////////////////////////////
    // SENDING
    ///////////////////////////////////////////////////////////////////////////

    fun onSendClicked() {
        val comments = target as? InputTarget.Comments ?: return
        val body = CommentLimits.body(text)
        if (sending != null || !CommentLimits.fits(CommentLimits.length(body))) return

        sending = text
        error = null
        text = ""
        selectionStart = 0
        selectionEnd = 0
        viewState.showText(text, 0, 0)
        viewState.hideKeyboard()
        showState()
        viewState.postPending(PendingPost(editOf = null, body = body))

        //a write's Single does not fail: what it came to is its result (CommentInputInteractor)
        interactor.post(comments.id, comments.type, body, isOfftopic)
                .subscribe(::onPostAnswer) { onPostAnswer(WriteResult.Failed(it)) }
                .addToDisposables()
    }

    private fun onPostAnswer(result: WriteResult<Comment>) {
        val sent = sending ?: return
        sending = null
        if (result is WriteResult.Done) {
            //the site's editor turns «Оффтоп» off after a send (P15-T1 spec §4)
            isOfftopic = false
            drafts.remove(target.draftKey)
            showState()
            viewState.postDone(PostResult.Comment(result.value, editOf = null))
            return
        }

        text = sent
        selectionStart = sent.length
        selectionEnd = sent.length
        //what the server said about the text stays under the box; a request that got no such answer (no connection,
        //a timeout, a server error) is the app's usual message, as for any other request (P15-T1 Q27 a)
        error = refusalText(result)
        if (result is WriteResult.Failed) viewState.showErrorMessage(errorMessage(result.error) ?: texts.postNotTaken)
        viewState.showText(text, selectionStart, selectionEnd)
        showState()
        viewState.postFailed(PostFailure(editOf = null, targetGone = result is WriteResult.TargetGone))
    }

    //the server's words when it gave some; else the app's text for what happened (P15-T1 spec §4.3, Q25)
    private fun refusalText(result: WriteResult<Comment>): String? = when (result) {
        is WriteResult.Refused -> result.message ?: if (result.byParameters) texts.postNotTaken else texts.postRefused
        is WriteResult.TargetGone -> errorMessage(ServiceCodeException(HTTP_NOT_FOUND)) ?: texts.postNotTaken
        is WriteResult.Failed, is WriteResult.Done -> null
    }

    private fun showState() {
        val length = CommentLimits.length(CommentLimits.body(text))
        val isSending = sending != null
        viewState.showState(CommentInputState(
                isSending = isSending,
                canSend = !isSending && CommentLimits.fits(length),
                error = error,
                counter = if (!isSending && CommentLimits.showsCounter(length)) texts.counter(length, CommentLimits.COMMENT_MAX) else null,
                isOverLimit = length > CommentLimits.COMMENT_MAX,
                hasOfftopic = target is InputTarget.Comments,
                isOfftopic = isOfftopic
        ))
    }

    //the input is part of its screen, not a screen: back is the screen's
    override fun onBackPressed() = Unit

    private companion object {
        const val HTTP_NOT_FOUND = 404
    }
}
