package com.gnoemes.shikimori.presentation.presenter.topic.create

import android.util.Log
import com.arellomobile.mvp.InjectViewState
import com.gnoemes.shikimori.data.local.draft.TopicDraftStore
import com.gnoemes.shikimori.domain.topic.TopicInteractor
import com.gnoemes.shikimori.entity.app.domain.exceptions.ServiceCodeException
import com.gnoemes.shikimori.entity.comment.presentation.input.FormState
import com.gnoemes.shikimori.entity.common.domain.Screens
import com.gnoemes.shikimori.entity.common.domain.WriteResult
import com.gnoemes.shikimori.entity.common.presentation.LinkRow
import com.gnoemes.shikimori.entity.forum.domain.ForumType
import com.gnoemes.shikimori.entity.topic.domain.TopicLink
import com.gnoemes.shikimori.entity.topic.domain.TopicNavigationData
import com.gnoemes.shikimori.entity.topic.presentation.NewTopicFields
import com.gnoemes.shikimori.entity.topic.presentation.TopicDraft
import com.gnoemes.shikimori.presentation.presenter.base.BaseNetworkPresenter
import com.gnoemes.shikimori.presentation.view.topic.create.NewTopicView
import com.gnoemes.shikimori.utils.NEW_TOPIC_SECTIONS
import javax.inject.Inject

/**
 * A new topic (E1): the title, the section and what it is linked to are kept here, the text by the comment input under them. The
 * input asks to send, and this sends all of it. What the server says of the topic stays over the form until something in it changes;
 * a send that did not get through is the app's usual message, as the comment input's.
 *
 * What is in the form is a draft on the phone ([TopicDraftStore]) from the moment the screen is out of sight, when Android may close
 * the app, so it is there again after that. Whoever has changed something in the form is asked on the way out whether to keep it.
 */
@InjectViewState
class NewTopicPresenter @Inject constructor(
        private val interactor: TopicInteractor,
        private val drafts: TopicDraftStore,
        private val texts: NewTopicTexts
) : BaseNetworkPresenter<NewTopicView>() {

    /** The list that the form was opened from is of this section; null for the lists of all topics. A draft's own one wins over it. */
    var listSection: ForumType? = null

    private var title = ""
    private var section: ForumType? = null
    private var linked: LinkRow? = null

    //as the input has it, for the draft
    private var text = ""
    private var isSending = false
    private var error: String? = null

    //the draft that the form opened with, and what was in the form then: also the list's section, where the draft had none
    private var openedDraft: TopicDraft? = null
    private var opened: TopicDraft? = null

    //sent, thrown away or kept by the user's word: the draft is as it should be, and a view that goes after this must not write it
    private var isOver = false

    //the store's clears when the form was filled: another one since means a sign-out
    private var draftClears = 0

    override fun initData() {
        val draft = drafts.get()
        fill(draft)
        if (draft != null) viewState.showText(draft.text)
    }

    private fun fill(draft: TopicDraft?) {
        draftClears = drafts.clears
        title = draft?.title.orEmpty()
        section = draft?.section ?: listSection
        linked = draft?.linked
        text = draft?.text.orEmpty()
        openedDraft = draft
        opened = draft()
        viewState.showLinked(linked)
        show()
    }

    //after a sign-out the form was the other login's, so it empties, as the input does with its text (CommentInputPresenter)
    override fun onViewReattached() {
        if (drafts.clears == draftClears) return
        error = null
        fill(null)
    }

    override fun detachView(view: NewTopicView) {
        super.detachView(view)
        if (!isOver && drafts.clears == draftClears) drafts.put(draft())
    }

    //null while the user has put nothing in: the list's own section is not theirs
    private fun draft(): TopicDraft? =
            if (title.isBlank() && text.isBlank() && linked == null && section == listSection) null
            else TopicDraft(title, section, linked, text)

    private fun show() {
        viewState.showFields(NewTopicFields(title, section, isLocked = isSending))
        viewState.showForm(FormState(
                canSend = title.isNotBlank() && section != null,
                canClear = title.isNotEmpty() || linked != null || section != listSection,
                isSending = isSending,
                error = error
        ))
    }

    fun onTitleChanged(title: String) {
        if (title == this.title) return
        this.title = title
        onChanged()
    }

    fun onSectionClicked() {
        if (!isSending) viewState.showSections(NEW_TOPIC_SECTIONS, section)
    }

    fun onSectionPicked(section: ForumType) {
        this.section = section
        onChanged()
    }

    fun onLinkedClicked() {
        if (!isSending) viewState.showLinkSheet()
    }

    fun onLinkedPicked(row: LinkRow) = changeLinked(row)

    fun onLinkedRemoved() {
        if (!isSending) changeLinked(null)
    }

    private fun changeLinked(row: LinkRow?) {
        linked = row
        viewState.showLinked(row)
        onChanged()
    }

    fun onTextChanged(text: String) {
        if (text == this.text) return
        this.text = text
        if (error != null) onChanged()
    }

    private fun onChanged() {
        error = null
        show()
    }

    /** The user has cleared the form: it is as one that has just been opened from its list, with no draft. */
    fun onCleared() {
        error = null
        fill(null)
        drafts.put(null)
    }

    fun onSendClicked(body: String) {
        val section = section ?: return
        if (isSending || title.isBlank()) return
        isSending = true
        error = null
        show()
        //a write's Single does not fail: what it came to is its result
        interactor.create(title.trim(), body, section, linked?.let { TopicLink(it.type, it.id) })
                .subscribe({ onAnswer(section, it) }) { onAnswer(section, WriteResult.Failed(it)) }
                .addToDisposables()
    }

    private fun onAnswer(section: ForumType, result: WriteResult<Long>) {
        if (result is WriteResult.Done) {
            finish(null)
            //both wait in the router while the app is in the background
            router.replaceScreen(Screens.TOPIC_DETAILS, TopicNavigationData(result.value, forumName = texts.section(section)))
            router.showSystemMessage(texts.created)
            return
        }
        Log.e(TAG, "the topic was not created: $result")
        isSending = false
        if (result is WriteResult.Refused) error = result.message ?: if (result.byParameters) texts.notTaken else texts.refused
        else viewState.showErrorMessage(errorMessage((result as? WriteResult.Failed)?.error ?: ServiceCodeException(HTTP_NOT_FOUND)) ?: texts.notTaken)
        show()
    }

    //the server may have it already: whoever leaves now does not learn whether the topic is there
    override fun onBackPressed() {
        val draft = draft()
        when {
            isSending -> viewState.showErrorMessage(texts.stillSending)
            draft == opened -> leave(openedDraft)
            draft == null -> leave(null)
            else -> viewState.askToKeep(true)
        }
    }

    /** «Сохранить», or, with [isKept] false, «Удалить». */
    fun onLeaveConfirmed(isKept: Boolean) {
        viewState.askToKeep(false)
        leave(if (isKept) draft() else null)
    }

    fun onLeaveCancelled() = viewState.askToKeep(false)

    private fun leave(draft: TopicDraft?) {
        finish(draft)
        super.onBackPressed()
    }

    private fun finish(draft: TopicDraft?) {
        isOver = true
        drafts.put(draft)
    }

    private companion object {
        const val TAG = "NewTopic"
        const val HTTP_NOT_FOUND = 404
    }
}
