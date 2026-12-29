package com.gnoemes.shikimori.presentation.presenter.comment.input

import android.util.Log
import com.arellomobile.mvp.InjectViewState
import com.gnoemes.shikimori.data.local.draft.CommentDraftStore
import com.gnoemes.shikimori.domain.comment.CommentInputInteractor
import com.gnoemes.shikimori.domain.comment.CommentInteractor
import com.gnoemes.shikimori.domain.user.UserInteractor
import com.gnoemes.shikimori.entity.app.domain.exceptions.ServiceCodeException
import com.gnoemes.shikimori.entity.comment.domain.Comment
import com.gnoemes.shikimori.entity.comment.domain.CommentableType
import com.gnoemes.shikimori.entity.comment.presentation.input.BbEdit
import com.gnoemes.shikimori.entity.comment.presentation.input.BbFormat
import com.gnoemes.shikimori.entity.comment.presentation.input.ClearQuestion
import com.gnoemes.shikimori.entity.comment.presentation.input.CommentDraft
import com.gnoemes.shikimori.entity.comment.presentation.input.CommentInputState
import com.gnoemes.shikimori.entity.comment.presentation.input.CommentPreview
import com.gnoemes.shikimori.entity.comment.presentation.input.CommentReply
import com.gnoemes.shikimori.entity.comment.presentation.input.FormState
import com.gnoemes.shikimori.entity.comment.presentation.input.FormatButton
import com.gnoemes.shikimori.entity.comment.presentation.input.FormatKind
import com.gnoemes.shikimori.entity.comment.presentation.input.InputAccess
import com.gnoemes.shikimori.entity.comment.presentation.input.InputTarget
import com.gnoemes.shikimori.entity.comment.presentation.input.PendingPost
import com.gnoemes.shikimori.entity.comment.presentation.input.PictureRow
import com.gnoemes.shikimori.entity.comment.presentation.input.PostFailure
import com.gnoemes.shikimori.entity.comment.presentation.input.PostResult
import com.gnoemes.shikimori.entity.comment.presentation.input.QuoteSource
import com.gnoemes.shikimori.entity.common.domain.Type
import com.gnoemes.shikimori.entity.common.domain.WriteResult
import com.gnoemes.shikimori.entity.editor.domain.PreparedPicture
import com.gnoemes.shikimori.entity.user.domain.UserBrief
import com.gnoemes.shikimori.presentation.presenter.base.BaseNetworkPresenter
import com.gnoemes.shikimori.presentation.presenter.common.converter.HtmlContentParser
import com.gnoemes.shikimori.presentation.view.comment.input.CommentInputView
import io.reactivex.Completable
import io.reactivex.Maybe
import io.reactivex.Single
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.schedulers.Schedulers
import java.util.concurrent.TimeUnit
import javax.inject.Inject

/**
 * The comment input (P15-T1, S9): it owns the draft - the text, its selection, «Оффтоп» - the pictures on their way
 * into it, and the whole send: the lock, the answer, the refusal's words, the draft kept until the server took the
 * text. The screen that shows the input only hears what came of it (`CommentInputHost`). It also keeps what the view shows:
 * the text or its preview, at the bottom of its screen or over the whole of it.
 *
 * The box reports each change with the characters themselves, and this copy is the draft (P15-T1 spec §6.1); the
 * text goes back to the box only when it changes from outside (a restore, a send, a refusal).
 */
@InjectViewState
class CommentInputPresenter @Inject constructor(
        private val interactor: CommentInputInteractor,
        private val commentInteractor: CommentInteractor,
        private val drafts: CommentDraftStore,
        private val texts: CommentInputTexts,
        private val userInteractor: UserInteractor,
        private val parser: HtmlContentParser
) : BaseNetworkPresenter<CommentInputView>() {

    lateinit var target: InputTarget

    //what the screen of a form says of it (FormInputHost), which sends the text; the comments have none of this
    private var form = FormState()
    private val isForm: Boolean
        get() = target !is InputTarget.Comments

    //the server takes only so much of a comment; a topic's text can be of any length
    private val hasLimits: Boolean
        get() = target !is InputTarget.Form

    //whether a new comment may be written here, as the screen found out
    private var access = InputAccess.OPEN

    //a change of an own comment is still theirs
    private val isClosed: Boolean
        get() = access != InputAccess.OPEN && editOf == null

    /** The draft the screen saved before Android closed the app in the background; it wins over a kept one. */
    var restored: CommentDraft? = null

    private var text = ""
    private var selectionStart = 0
    private var selectionEnd = 0
    private var isOfftopic = false

    //the comments that «Ответить» put tags into the text for, kept for their nicknames: the tags have only numbers
    private var answered: List<CommentReply> = emptyList()

    //those whose tags are still in the text, which alone says what is answered (P15-T1 Q67)
    private val replies: List<CommentReply>
        get() = if (editOf == null) ReplyTexts.repliesIn(text, answered) else emptyList()

    //the own comment being changed; null while the text is a new comment, whose draft waits in the store meanwhile
    private var editOf: Long? = null
    private val editLoad = loadSlot()
    private var isEditLoading = false

    //that comment as the server has it: a text the user has not changed is no draft. Null for a draft taken up again
    private var loadedText: String? = null

    //the text of the send that runs: the box is empty and locked meanwhile, and this stays the draft until the
    //server takes it, so a refusal, a failure or the app's death gives it back
    private var sending: String? = null
    private var error: String? = null

    //the word the @ list is for; kept after back closed the list, so it stays closed until the word changes
    private var mention: MentionWord? = null
    private val mentionSearch = loadSlot()

    //what the server answered to each word, as long as the screen lives
    private val foundUsers = HashMap<String, List<UserBrief>>()

    private val postLookup = loadSlot()

    private val pictures = PictureQueue()
    private val upload = loadSlot()

    //how much of the picture being sent went out, of 100
    private var sentPercent = 0

    //what the user hears once the run of uploads ends: the pictures made smaller, and why the last failed one failed
    private val shrunk = mutableListOf<PreparedPicture>()
    private var uploadError: String? = null

    //the input over the whole screen (S9 §6.5)
    private var isFull = false

    //what stands in the text's place; null while the text itself does
    private var preview: CommentPreview? = null
    private val previewLoad = loadSlot()

    //the user was typing as the preview opened: only then the keyboard comes back with the text
    private var wasTyping = false

    //the text that the preview shows, or is being loaded for
    private var previewedBody = ""

    //the store's clears when this draft was read: another one since means a sign-out (CommentDraftStore.clears)
    private var draftsClears = 0

    override fun initData() {
        //whether a form is for this user is its screen's to know
        viewState.showInput(isForm || userInteractor.isSignedIn())
        draftsClears = drafts.clears
        val draft = restored ?: target.draftKey?.let(drafts::get)
        restored = null
        //with none, a form may have given its text already
        if (draft != null) {
            editOf = draft.editOf
            take(draft)
        }
        //Android closed the app while the comment was being loaded
        editOf?.takeIf { text.isEmpty() }?.let { loadEdited(it) }
        viewState.showText(text, selectionStart, selectionEnd)
        if (isEditLoading) showPreview(null)
        showState()
    }

    private fun take(draft: CommentDraft?) {
        text = draft?.text.orEmpty()
        selectionStart = (draft?.selectionStart ?: 0).coerceIn(0, text.length)
        selectionEnd = (draft?.selectionEnd ?: 0).coerceIn(selectionStart, text.length)
        isOfftopic = draft?.isOfftopic ?: false
        answered = draft?.replies.orEmpty()
    }

    //the kept text is brought up to date as the view goes, so the next view (a rotation, back from another
    //screen) gets the text the user typed; sent with no view attached, it only replaces the kept command
    override fun detachView(view: CommentInputView) {
        forgetMention()
        postLookup.cancel()
        super.detachView(view)
        viewState.showText(text, selectionStart, selectionEnd)
    }

    //back on screen (another tab, then back): shown only while signed in (Q29 a). After a sign-out the text was the
    //other login's, so it goes (P15-T1 spec §6.3), and the answer of a send that ran meanwhile is not waited for: it
    //would bring the text back
    override fun onViewReattached() {
        if (!isForm) viewState.showInput(userInteractor.isSignedIn())
        if (drafts.clears == draftsClears) return
        draftsClears = drafts.clears
        val unanswered = sending?.let { PostFailure(editOf = editOf, targetGone = false) }
        sending = null
        editLoad.cancel()
        isEditLoading = false
        editOf = null
        loadedText = null
        take(null)
        keepDraft()
        error = null
        backToSmallText()
        dropPictures()
        unanswered?.let(viewState::postFailed)
    }

    /** The screen asks who may write here, or has found out. The user may be typing as the place closes: the text stays a draft. */
    fun onAccessChanged(access: InputAccess) {
        if (access == this.access) return
        this.access = access
        if (isClosed) {
            viewState.hideKeyboard()
            forgetMention()
            backToSmallText()
        }
        showState()
    }

    override fun onDestroy() {
        super.onDestroy()
        deleteFiles(pictures.cancel() + pictures.dropFailed())
    }

    /** The draft as it stands, for the screen's saved state. */
    fun draft(): CommentDraft {
        val sent = sending ?: return CommentDraft(text, selectionStart, selectionEnd, isOfftopic, answered, editOf)
        return CommentDraft(sent, sent.length, sent.length, isOfftopic, answered, editOf)
    }

    private val draftKey: String?
        get() = editOf?.let(::editKey) ?: target.draftKey

    private fun editKey(commentId: Long): String = "edit:$commentId"

    //what a send would write, and the preview shows
    private val body: String
        get() = CommentLimits.body(text)

    //nothing may write into the box: it is empty for a moment, or a form is on its way with the text that it shows, or has none yet
    private val isLocked: Boolean
        get() = sending != null || isEditLoading || form.isSending || !form.isOpen

    private val canSend: Boolean
        get() = !isLocked && !pictures.isRunning && (!isForm || form.canSend) && fits(CommentLimits.length(body))

    private fun fits(length: Int): Boolean = if (hasLimits) CommentLimits.fits(length) else length >= maxOf(form.minLength, 1)

    private val canClear: Boolean
        get() = !isLocked && (text.isNotEmpty() || form.canClear)

    ///////////////////////////////////////////////////////////////////////////
    // THE BOX
    ///////////////////////////////////////////////////////////////////////////

    fun onTextChanged(start: Int, before: Int, changed: String) {
        if (isLocked) return
        pictures.onTextChanged(text, start, start + before, changed)
        text = text.withChange(start, before, changed)
        keepDraft()
        showState()
        //a keyboard can still correct its last word as the preview opens
        refreshPreview()
        //the box reports the caret's new place after the text
        findMention(start + changed.length)
    }

    //dragged by its start handle past its end, a selection comes with its ends swapped
    fun onSelectionChanged(start: Int, end: Int) {
        selectionStart = minOf(start, end)
        selectionEnd = maxOf(start, end)
        if (isLocked) return
        keepDraft()
        findMention(if (start == end) end else null)
    }

    fun onOfftopicClicked() {
        if (sending != null) return
        isOfftopic = !isOfftopic
        keepDraft()
        showState()
    }

    /** «Очистить», which asks first. */
    fun onClearClicked() {
        if (canClear) viewState.askToClear(when {
            target is InputTarget.Form -> if (form.isEditing) ClearQuestion.FORM_EDIT else ClearQuestion.FORM
            editOf != null -> ClearQuestion.EDIT
            else -> ClearQuestion.COMMENT
        })
    }

    fun onClearCancelled() = viewState.askToClear(null)

    /**
     * All of the text goes, with its draft and the pictures on their way into it, and in a form the screen's fields go too. «Оффтоп»
     * stays as it was set, as when the replies go, and a change of a comment stays one.
     */
    fun onClearConfirmed() {
        viewState.askToClear(null)
        forgetMention()
        text = ""
        selectionStart = 0
        selectionEnd = 0
        error = null
        keepDraft()
        viewState.showText(text, selectionStart, selectionEnd)
        endPreview()
        dropPictures()
        if (isForm) viewState.clearForm()
    }

    //an empty box keeps no draft (P15-T1 spec §6.3), and neither does a comment opened to be changed and left as it was: the
    //next time it is loaded fresh. A topic's draft is its form's
    private fun keepDraft() {
        if (isForm) viewState.reportFormText(text)
        val key = draftKey ?: return
        val isNothing = text.isEmpty() || editOf != null && text == loadedText
        if (isNothing) drafts.remove(key) else drafts.put(key, draft())
    }

    ///////////////////////////////////////////////////////////////////////////
    // A REPLY, A QUOTE, A CHANGE OF AN OWN COMMENT (P15-T1 spec §3.10, §6.2): asked from a comment on the screen
    ///////////////////////////////////////////////////////////////////////////

    /** «Ответить»: the comment's tag goes to where the caret is. A change of a comment that is open is put aside with its text. */
    fun onReplyAsked(reply: CommentReply, isToOfftopic: Boolean) {
        if (isSending()) return
        if (editOf != null) {
            if (isUploading()) return
            putAside(null)
        }
        endPreview()
        if (answered.none { it.commentId == reply.commentId }) answered = answered + reply
        val edit = ReplyTexts.reply(text, selectionStart, selectionEnd, reply)
        if (edit != null) change(edit) else {
            //the user typed or pasted that tag before: now its nickname is known
            keepDraft()
            showState()
        }
        if (isToOfftopic) markOfftopic()
        viewState.focusBox()
    }

    /** «Цитировать»: the words go to the end of the open text, a new comment or a change of one. */
    fun onQuoteAsked(source: QuoteSource, quoted: String, isFromOfftopic: Boolean) {
        if (isSending()) return
        if (isEditLoading) {
            viewState.showErrorMessage(texts.stillLoading)
            return
        }
        endPreview()
        ReplyTexts.quote(text, source, quoted)?.let { change(it) }
        if (isFromOfftopic) markOfftopic()
        viewState.focusBox()
    }

    //an answer to an off-topic comment is off-topic too, as in the site's editor (P15-T1 spec §4); the user can turn it off.
    //A comment being changed keeps the mark it was posted with
    private fun markOfftopic() {
        if (isOfftopic || editOf != null) return
        isOfftopic = true
        keepDraft()
        showState()
    }

    /** «Изменить»: the box turns to the text of the own comment [id], and the new comment waits. */
    fun onEditAsked(id: Long) {
        if (isSending()) return
        if (editOf != id) {
            if (isUploading()) return
            putAside(id)
        } else endPreview()
        if (!isEditLoading) viewState.focusBox()
    }

    /** The ✕ of the line over the box: the tags of the replies go from the text, or the change of a comment is dropped. */
    fun onContextRemoved() {
        if (sending != null) return
        if (editOf == null) {
            removeReplies(replies.mapTo(HashSet()) { it.commentId })
            return
        }
        dropPictures()
        endEdit()
    }

    /** The screen has deleted the comment [id]: a change of it has nowhere to go. One being sent hears that from the server. */
    fun onCommentDeleted(id: Long) {
        when {
            editOf != id -> drafts.remove(editKey(id))
            sending == null -> {
                dropPictures()
                endEdit()
            }
        }
    }

    /** A tap on that line: with several replies, the sheet to take one of them away. */
    fun onContextClicked() {
        if (!isLocked && replies.size > 1) viewState.showReplies(replies)
    }

    fun onReplyRemoved(commentId: Long) {
        if (!isLocked) removeReplies(setOf(commentId))
    }

    private fun removeReplies(ids: Set<Long>) {
        ReplyTexts.withoutReplies(text, selectionStart, selectionEnd, ids)?.let { change(it) }
    }

    //what a tap on a comment has to wait for; it says so, or the tap would look like nothing
    private fun isSending(): Boolean {
        if (sending != null) viewState.showErrorMessage(texts.stillSending)
        return sending != null
    }

    //a picture on its way goes into the text on screen, so the text stays until it is there
    private fun isUploading(): Boolean {
        if (pictures.isRunning) viewState.showErrorMessage(texts.stillUploading)
        return pictures.isRunning
    }

    private fun putAside(next: Long?) {
        keepDraft()
        open(next)
    }

    private fun endEdit() {
        draftKey?.let(drafts::remove)
        open(null)
    }

    //the text of the comment [id], from its draft or the server, or, with null, the new comment's again
    private fun open(id: Long?) {
        editLoad.cancel()
        isEditLoading = false
        previewLoad.cancel()
        preview = null
        forgetMention()
        deleteFiles(pictures.dropFailed())
        error = null
        loadedText = null
        editOf = id
        val draft = draftKey?.let(drafts::get)
        take(draft)
        if (id != null && draft == null) loadEdited(id)
        if (isClosed) viewState.hideKeyboard()
        viewState.showText(text, selectionStart, selectionEnd)
        showPreview(null)
        showState()
    }

    //fresh, not the screen's copy: the server adds the answers a comment got to its text, and an old copy would drop them (Q11 a)
    private fun loadEdited(id: Long) {
        isEditLoading = true
        editLoad.start { commentInteractor.getComment(id).subscribe({ onEditLoaded(it.body.orEmpty()) }, { onEditLoadFailed(id, it) }) }
    }

    private fun onEditLoaded(loaded: String) {
        isEditLoading = false
        text = loaded.withPlainLineBreaks()
        loadedText = text
        selectionStart = text.length
        selectionEnd = text.length
        viewState.showText(text, selectionStart, selectionEnd)
        showPreview(null)
        showState()
        viewState.focusBox()
    }

    private fun onEditLoadFailed(id: Long, cause: Throwable) {
        Log.w(TAG, "the comment to be changed did not load", cause)
        endEdit()
        if ((cause as? ServiceCodeException)?.serviceCode == HTTP_NOT_FOUND) viewState.postFailed(PostFailure(editOf = id, targetGone = true))
        else viewState.showErrorMessage(texts.editNotLoaded)
    }

    ///////////////////////////////////////////////////////////////////////////
    // THE PREVIEW AND THE FULL SCREEN (S9 §6.3, §6.5)
    ///////////////////////////////////////////////////////////////////////////

    /** The eye, which turns the preview on and off, or a tap on the preview; [isTyping]: with the keyboard open for the text. */
    fun onPreviewClicked(isTyping: Boolean) {
        if (preview != null) {
            closePreview()
            return
        }
        if (isLocked || body.isEmpty()) return
        wasTyping = isTyping
        forgetMention()
        showPreview(CommentPreview.Loading)
        loadPreview()
    }

    private fun loadPreview() {
        val body = body
        previewedBody = body
        previewLoad.start {
            interactor.preview(body)
                    .observeOn(Schedulers.computation())
                    .map { result ->
                        if (result !is WriteResult.Done) throw IllegalStateException("the server did not render the text: $result")
                        CommentPreview.Shown(parser.parse(result.value))
                    }
                    .observeOn(AndroidSchedulers.mainThread())
                    .subscribe({ showPreview(it) }, {
                        Log.w(TAG, "the preview failed", it)
                        closePreview()
                        viewState.showErrorMessage(texts.previewFailed)
                    })
        }
    }

    //the text changed under an open preview: it is rendered anew, and the old one stays until then. Not while pictures upload:
    //each of them changes the text, so once, when the last one is done (Q49)
    private fun refreshPreview() {
        if (preview == null || pictures.isRunning || body == previewedBody) return
        //the text was only the replies, and they were taken away
        if (body.isEmpty()) endPreview() else loadPreview()
    }

    private fun closePreview() {
        endPreview()
        if (wasTyping) viewState.focusBox()
    }

    private fun endPreview() {
        if (preview == null) return
        previewLoad.cancel()
        showPreview(null)
    }

    private fun showPreview(shown: CommentPreview?) {
        preview = shown
        showInPlaceOfText()
        //the row about failed ones is not there over the preview
        showPictures()
    }

    private fun showInPlaceOfText() = viewState.showPreview(if (isEditLoading) CommentPreview.TextLoading else preview)

    fun onExpandClicked(isTyping: Boolean) {
        if (!isLocked) changeSize(toFull = true, isTyping)
    }

    /** «Свернуть», or back. */
    fun onCollapseClicked(isTyping: Boolean) = changeSize(toFull = false, isTyping)

    private fun changeSize(toFull: Boolean, isTyping: Boolean) {
        if (isFull == toFull) return
        forgetMention()
        isFull = toFull
        viewState.showFullScreen(toFull)
        //the look that comes has views of its own, which know nothing yet
        viewState.showText(text, selectionStart, selectionEnd)
        showInPlaceOfText()
        showPictures()
        showState()
        if (preview == null && isTyping) viewState.focusBox()
    }

    //a send and a sign-out end both the preview and the full screen
    private fun backToSmallText() {
        previewLoad.cancel()
        if (isFull) {
            isFull = false
            viewState.showFullScreen(false)
        }
        viewState.showText(text, selectionStart, selectionEnd)
        showPreview(null)
    }

    ///////////////////////////////////////////////////////////////////////////
    // THE @ LIST (P15-T1 spec §3.7)
    ///////////////////////////////////////////////////////////////////////////

    //the list for the word the caret stands in; with words selected, or no such word, it closes
    private fun findMention(caret: Int?) {
        val word = caret?.takeIf { it <= text.length }?.let { MentionWord.at(text, it) }
        if (word == mention) return
        //another word than the one the list is open for: its users go at once, not when the new ones come
        if (word?.start != mention?.start) viewState.hideMentions()
        mention = word
        mentionSearch.cancel()
        if (word == null) return

        val query = word.query.lowercase()
        foundUsers[query]?.let {
            showMentions(it)
            return
        }
        mentionSearch.start {
            pause()
                    .andThen(Single.defer {
                        viewState.showMentionsLoading()
                        interactor.searchUsers(word.query)
                    })
                    .subscribe({
                        foundUsers[query] = it
                        showMentions(it)
                    }, {
                        //the list only helps: the nickname can still be typed
                        Log.w(TAG, "the search for users failed", it)
                        viewState.hideMentions()
                    })
        }
    }

    private fun showMentions(users: List<UserBrief>) {
        if (users.isEmpty()) viewState.hideMentions() else viewState.showMentions(users)
    }

    fun onMentionPicked(user: UserBrief) {
        val word = mention ?: return
        change(BbTextEdits.mention(text, word, user.id))
    }

    /** Back closed the list: it stays closed for this word. */
    fun onMentionsClosed() {
        mentionSearch.cancel()
        viewState.hideMentions()
    }

    /** The box lost its focus, or its screen goes. */
    fun onBoxLeft() = forgetMention()

    private fun forgetMention() {
        mention = null
        onMentionsClosed()
    }

    //after the last letter (S9 §3.8)
    private fun pause(): Completable = Completable.timer(PAUSE_MILLIS, TimeUnit.MILLISECONDS, AndroidSchedulers.mainThread())

    ///////////////////////////////////////////////////////////////////////////
    // THE FORMAT BUTTONS (P15-T1 spec §3). A sheet or a dialog leaves the box its selection, so its answer goes to the
    // words that were selected when it opened
    ///////////////////////////////////////////////////////////////////////////

    fun onFormatClicked(button: FormatButton) {
        if (isLocked || preview != null) return
        forgetMention()
        when (button) {
            FormatButton.BOLD -> format(BbFormat.Bold)
            FormatButton.ITALIC -> format(BbFormat.Italic)
            FormatButton.UNDERLINE -> format(BbFormat.Underline)
            FormatButton.STRIKE -> format(BbFormat.Strike)
            FormatButton.QUOTE -> format(BbFormat.Quote)
            FormatButton.LIST -> format(BbFormat.BulletList)
            FormatButton.COLOR -> viewState.showColors(BbTextEdits.colorAt(text, selectionStart, selectionEnd))
            FormatButton.SMILEYS -> viewState.showSmileys()
            FormatButton.SPOILER, FormatButton.CODE, FormatButton.LINK, FormatButton.PICTURE, FormatButton.HEADING,
            FormatButton.MORE -> viewState.showFormatSheet(button)
        }
    }

    fun onColorPicked(hex: String) = format(BbFormat.Color(hex))

    fun onSmileyPicked(code: String) = format(BbFormat.Smiley(code))

    fun onEntryPicked(type: Type, id: Long, name: String) = format(BbFormat.EntryLink(type, id, name))

    fun onEntriesPicked(type: Type, ids: List<Long>) = format(BbFormat.EntryGrid(type, ids))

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
                ask(kind, link.address, link.text)
            }
            FormatKind.SPOILER_LABELLED -> ask(kind, BbTextEdits.spoilerLabelAt(text, selectionStart, selectionEnd))
            FormatKind.SPOILER_BLOCK_LABELLED -> ask(kind, BbTextEdits.blockLabelAt(text, selectionStart, selectionEnd))
            FormatKind.SIZE -> ask(kind, BbTextEdits.sizeAt(text, selectionStart, selectionEnd))
            FormatKind.PICTURE_ADDRESS, FormatKind.VIDEO, FormatKind.POSTER, FormatKind.LINK_POST -> ask(kind, null)
            FormatKind.PICTURE_UPLOAD -> viewState.pickPictures()
            FormatKind.LINK_ENTRY -> viewState.showLinkSheet(isGrid = false)
            FormatKind.ENTRY_GRID -> viewState.showLinkSheet(isGrid = true)
            FormatKind.LINK_USER -> format(BbFormat.At)
        }
    }

    /** The dialog of [kind] was confirmed with [values], which its boxes checked with the same [FormatValues]. */
    fun onFormatAsked(kind: FormatKind, values: List<String>) {
        postLookup.cancel()
        val value = values.first()
        val format = when (kind) {
            FormatKind.LINK_ADDRESS -> FormatValues.address(value)?.let { BbFormat.Link(it, values[1].trim()) }
            FormatKind.PICTURE_ADDRESS -> FormatValues.address(value)?.let { BbFormat.Picture(it) }
            FormatKind.VIDEO -> FormatValues.address(value)?.let { BbFormat.Video(it) }
            FormatKind.POSTER -> FormatValues.address(value)?.let { BbFormat.Poster(it) }
            FormatKind.SIZE -> FormatValues.size(value)?.let { BbFormat.Size(it) }
            FormatKind.SPOILER_LABELLED -> FormatValues.label(value)?.let { BbFormat.LabelledSpoiler(it) }
            FormatKind.SPOILER_BLOCK_LABELLED -> FormatValues.label(value)?.let { BbFormat.SpoilerBlock(it) }
            FormatKind.LINK_POST -> PostAddress.of(value)?.let { BbFormat.Post(it.isComment, it.id) }
            else -> null
        }
        format?.let { format(it) }
    }

    /**
     * The address typed into «Топик или комментарий»: whose post it is shows under the box, or that there is none, which
     * the box does not take. While that is not known, or when it could not be asked, the box takes the address as it is.
     */
    fun onPostAddressChanged(input: String) {
        postLookup.cancel()
        val post = PostAddress.of(input) ?: return
        postLookup.start {
            pause()
                    .andThen(Maybe.defer { if (post.isComment) interactor.lookupComment(post.id) else interactor.lookupTopic(post.id) })
                    .subscribe(
                            { viewState.showAskNote(texts.postBy(post.isComment, it.nickname), isError = false) },
                            { Log.w(TAG, "the lookup of a post failed", it) },
                            { viewState.showAskNote(texts.noPost(post.isComment), isError = true) }
                    )
        }
    }

    private fun ask(kind: FormatKind, vararg values: String?) {
        //a lookup for a dialog that was closed must not answer into this one
        postLookup.cancel()
        viewState.askFor(kind, values.map { it.orEmpty() })
    }

    private fun format(format: BbFormat) {
        if (isLocked) return
        BbTextEdits.apply(text, selectionStart, selectionEnd, format)?.let { change(it) }
    }

    private fun change(edit: BbEdit) {
        pictures.onTextChanged(text, edit.start, edit.end, edit.replacement)
        put(edit)
    }

    //a change of the app's own; the box does not report it back
    private fun put(edit: BbEdit) {
        text = text.replaceRange(edit.start, edit.end, edit.replacement)
        selectionStart = edit.selectionStart
        selectionEnd = edit.selectionEnd
        keepDraft()
        forgetMention()
        showState()
        viewState.replaceText(edit)
        refreshPreview()
    }

    ///////////////////////////////////////////////////////////////////////////
    // THE PICTURES (P15-T1 spec §4.1): one at a time, while the user goes on typing. Each is made ready right before its
    // upload, so only it and the failed ones have a file
    ///////////////////////////////////////////////////////////////////////////

    /** The user picked the pictures at [addresses], for where the caret is. */
    fun onPicturesPicked(addresses: List<String>) {
        val wasRunning = pictures.isRunning
        val tooMany = pictures.add(addresses, BbTextEdits.placeAfter(text, selectionStart, selectionEnd))
        if (tooMany > 0) viewState.showErrorMessage(texts.tooManyPictures(PictureQueue.MAX))
        if (wasRunning) showPictures() else sendNextPicture()
    }

    fun onPicturesRetried() {
        pictures.retry()
        sendNextPicture()
    }

    /** The row's ✕: stops the uploads, or drops the ones that failed. The tags in the text stay. */
    fun onPicturesRemoved() {
        if (pictures.isRunning) {
            upload.cancel()
            deleteFiles(pictures.cancel())
            forgetRun()
        } else deleteFiles(pictures.dropFailed())
        showPictures()
        showState()
        refreshPreview()
    }

    private fun sendNextPicture() {
        val picture = pictures.next()
        sentPercent = 0
        showPictures()
        showState()
        if (picture == null) {
            tellAboutRun()
            refreshPreview()
            return
        }
        upload.start {
            prepared(picture)
                    .flatMap { interactor.upload(it.file, it.mediaType, progressOf(picture)) }
                    .subscribe({ onPictureAnswer(picture, it) }, {
                        //an upload's Single does not fail, so it is the picture itself
                        Log.w(TAG, "a picked picture could not be read", it)
                        onPictureFailed(texts.pictureUnreadable)
                    })
        }
    }

    //a failed one has its file already, unless Android emptied the cache meanwhile
    private fun prepared(picture: PictureQueue.Picture): Single<PreparedPicture> =
            picture.prepared?.takeIf { it.file.exists() }?.let { Single.just(it) }
                    ?: interactor.preparePicture(picture.address).doOnSuccess {
                        picture.prepared = it
                        showPictures()
                    }

    //called on the thread that sends, for every few kilobytes
    private fun progressOf(picture: PictureQueue.Picture): (Long, Long) -> Unit {
        var last = -1
        return { sent, total ->
            val percent = if (total > 0) (sent * 100 / total).toInt() else 0
            if (percent != last) {
                last = percent
                AndroidSchedulers.mainThread().scheduleDirect { onPictureProgress(picture, percent) }
            }
        }
    }

    private fun onPictureProgress(picture: PictureQueue.Picture, percent: Int) {
        if (pictures.current !== picture) return
        val shown = runPercent()
        sentPercent = percent
        if (runPercent() != shown || percent == ALL_SENT) showPictures()
    }

    //by pictures, not bytes: a picture's size is known only once it is made ready
    private fun runPercent(): Int = (pictures.finished * 100 + sentPercent) / pictures.total

    private fun onPictureAnswer(picture: PictureQueue.Picture, result: WriteResult<String>) {
        when (result) {
            is WriteResult.Done -> onPictureSent(picture, result.value)
            is WriteResult.Refused -> onPictureFailed(result.message, stopsRun = result.isLimit)
            is WriteResult.TargetGone -> onPictureFailed(errorMessage(ServiceCodeException(HTTP_NOT_FOUND)))
            is WriteResult.Failed -> onPictureFailed(errorMessage(result.error))
        }
    }

    private fun onPictureSent(picture: PictureQueue.Picture, tag: String) {
        //signed out meanwhile, on a screen in another tab: the text was the other login's (onViewReattached)
        if (drafts.clears != draftsClears) {
            dropPictures()
            return
        }
        deleteFiles(listOf(picture))
        picture.prepared?.takeIf { it.isShrunk }?.let { shrunk += it }
        val place = pictures.finish(tag.length)
        put(BbTextEdits.picture(place, tag, selectionStart, selectionEnd))
        sendNextPicture()
    }

    private fun onPictureFailed(reason: String?, stopsRun: Boolean = false) {
        uploadError = reason
        if (stopsRun) pictures.failAll() else pictures.fail()
        sendNextPicture()
    }

    private fun tellAboutRun() {
        when (shrunk.size) {
            0 -> Unit
            1 -> viewState.showHint(shrunk.first().let { texts.pictureShrunk(it.width, it.height) })
            else -> viewState.showHint(texts.picturesShrunk(shrunk.size))
        }
        //the row says that it failed, this says why; without it a «Повторить» that fails at once looks like nothing
        uploadError?.let { viewState.showErrorMessage(it) }
        forgetRun()
    }

    private fun forgetRun() {
        shrunk.clear()
        uploadError = null
    }

    private fun dropPictures() {
        upload.cancel()
        deleteFiles(pictures.cancel() + pictures.dropFailed())
        forgetRun()
        showPictures()
        showState()
    }

    private fun deleteFiles(pictures: List<PictureQueue.Picture>) = pictures.forEach { it.prepared?.file?.delete() }

    private fun showPictures() {
        val current = pictures.current
        viewState.showPictures(when {
            //the send took the text without them; a refusal brings both back
            sending != null || form.isSending -> null
            current != null -> runPercent().let {
                val number = pictures.finished + 1
                //all of it went out, and the server makes its own copies before it answers (P15-T1 Q41)
                val text = if (sentPercent == ALL_SENT) texts.processing(number, pictures.total)
                else texts.uploading(number, pictures.total, it)
                PictureRow.Sending(text, texts.cancelUpload, current.prepared?.file, it)
            }
            //the preview is the comment as it will be, without them; they wait for the way back to the text (Q47)
            pictures.failedCount > 0 && preview == null -> pictures.failedCount.let { PictureRow.Failed(texts.uploadFailed(it), texts.removeFailed(it)) }
            else -> null
        })
    }

    ///////////////////////////////////////////////////////////////////////////
    // SENDING
    ///////////////////////////////////////////////////////////////////////////

    fun onSendClicked() {
        if (!canSend) return
        when (val target = target) {
            is InputTarget.Comments -> post(target)
            is InputTarget.Form, is InputTarget.Broadcast -> submitForm()
        }
    }

    //the screen sends it together with its fields, and says that it does (onFormStateChanged): the text stays here meanwhile.
    //The keyboard first, as below
    private fun submitForm() {
        forgetMention()
        viewState.hideKeyboard()
        endPreview()
        viewState.submitForm(body)
    }

    /** The screen of the form has a text for it: a draft, or that of the topic to be changed. It comes as the form opens, before anything is typed. */
    fun onFormTextGiven(given: String) {
        text = given
        selectionStart = given.length
        selectionEnd = given.length
        viewState.showText(text, selectionStart, selectionEnd)
        showState()
    }

    /** The screen of the form: its fields, its send and what came of it. */
    fun onFormStateChanged(state: FormState) {
        if (form == state) return
        form = state
        showState()
        showPictures()
    }

    private fun post(comments: InputTarget.Comments) {
        val body = body
        val edited = editOf

        forgetMention()
        //a change is done with the box; after a new comment the user may write the next one (P15-T5 Q12). First: the box can move its
        //selection as it loses the focus, and the full screen's keyboard goes down only while its window is there
        if (edited != null) viewState.hideKeyboard()
        sending = text
        error = null
        text = ""
        selectionStart = 0
        selectionEnd = 0
        backToSmallText()
        showState()
        showPictures()
        viewState.postPending(PendingPost(editOf = edited, body = body))

        //a write's Single does not fail: what it came to is its result (CommentInputInteractor)
        (if (edited == null) interactor.post(comments.id, comments.type, body, isOfftopic) else interactor.edit(edited, body))
                .subscribe(::onPostAnswer) { onPostAnswer(WriteResult.Failed(it)) }
                .addToDisposables()
    }

    private fun onPostAnswer(result: WriteResult<Comment>) {
        val sent = sending ?: return
        val edited = editOf
        sending = null
        if (result is WriteResult.Done) {
            if (edited != null) endEdit() else {
                //the site's editor turns «Оффтоп» off after a send (P15-T1 spec §4)
                isOfftopic = false
                answered = emptyList()
                target.draftKey?.let(drafts::remove)
                //sent without the pictures that failed
                deleteFiles(pictures.dropFailed())
                showState()
            }
            viewState.postDone(PostResult.Comment(result.value, editOf = edited))
            return
        }
        //the comment being changed is gone, and its text has nowhere to go
        if (result is WriteResult.TargetGone && edited != null) {
            endEdit()
            viewState.postFailed(PostFailure(editOf = edited, targetGone = true))
            return
        }

        text = sent
        selectionStart = sent.length
        selectionEnd = sent.length
        //what the server said about the text stays under the box; a request that got no such answer (no connection,
        //a timeout, a server error) is the app's usual message, as for any other request (P15-T1 Q27 a)
        error = refusalText(result)
        if (result is WriteResult.Failed) viewState.showErrorMessage(errorMessage(result.error) ?: notTaken)
        viewState.showText(text, selectionStart, selectionEnd)
        showState()
        showPictures()
        viewState.postFailed(PostFailure(editOf = edited, targetGone = result is WriteResult.TargetGone))
    }

    private val notTaken: String
        get() = if (editOf == null) texts.postNotTaken else texts.editNotTaken

    //the server's words when it gave some; else the app's text for what happened (P15-T1 spec §4.3, Q25)
    private fun refusalText(result: WriteResult<Comment>): String? = when (result) {
        is WriteResult.Refused -> result.message ?: when {
            result.byParameters -> notTaken
            editOf == null -> texts.postRefused(isTopic = (target as? InputTarget.Comments)?.type == CommentableType.TOPIC)
            else -> texts.editRefused
        }
        is WriteResult.TargetGone -> errorMessage(ServiceCodeException(HTTP_NOT_FOUND)) ?: notTaken
        is WriteResult.Failed, is WriteResult.Done -> null
    }

    private fun showState() {
        val length = CommentLimits.length(body)
        val nicknames = replies.map { it.nickname }
        viewState.showState(CommentInputState(
                access = if (isClosed) access else InputAccess.OPEN,
                isLocked = isLocked,
                isPosting = sending != null && editOf == null,
                canSend = canSend,
                canPreview = !isLocked && length > 0,
                canClear = canClear,
                error = if (isForm) form.error else error,
                counter = if (hasLimits && !isLocked && CommentLimits.showsCounter(length)) texts.counter(length, CommentLimits.COMMENT_MAX) else null,
                lengthHint = if (!isLocked && length < form.minLength) texts.tooShort(length, form.minLength) else null,
                isOverLimit = length > CommentLimits.COMMENT_MAX,
                //the mark of a posted comment is not changed with its text (S9 §6.4)
                hasOfftopic = target is InputTarget.Comments && editOf == null,
                isOfftopic = isOfftopic,
                isFormOpen = form.isOpen,
                isEditing = editOf != null || form.isEditing,
                replies = nicknames,
                hasContext = sending == null && (editOf != null || nicknames.isNotEmpty())
        ))
    }

    //the input is part of its screen, not a screen: back is the screen's
    override fun onBackPressed() = Unit

    private companion object {
        const val TAG = "CommentInput"
        const val HTTP_NOT_FOUND = 404
        const val PAUSE_MILLIS = 300L
        const val ALL_SENT = 100
    }
}
