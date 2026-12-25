package com.gnoemes.shikimori.presentation.presenter.topic.create

import com.arellomobile.mvp.InjectViewState
import com.gnoemes.shikimori.data.local.draft.TopicDraftStore
import com.gnoemes.shikimori.domain.topic.TopicInteractor
import com.gnoemes.shikimori.entity.common.domain.Screens
import com.gnoemes.shikimori.entity.common.domain.WriteResult
import com.gnoemes.shikimori.entity.forum.domain.ForumType
import com.gnoemes.shikimori.entity.topic.domain.TopicLink
import com.gnoemes.shikimori.entity.topic.domain.TopicNavigationData
import com.gnoemes.shikimori.entity.topic.presentation.TopicDraft
import com.gnoemes.shikimori.presentation.view.topic.create.NewTopicView
import com.gnoemes.shikimori.utils.NEW_TOPIC_SECTIONS
import io.reactivex.Single
import javax.inject.Inject

/**
 * «Новый топик». The form opens with the draft that the phone has, and whoever has changed something in it is asked on the way out
 * whether to keep it.
 */
@InjectViewState
class NewTopicPresenter @Inject constructor(
        private val interactor: TopicInteractor,
        drafts: TopicDraftStore,
        texts: NewTopicTexts
) : TopicFormPresenter<NewTopicView>(drafts, texts) {

    /** The list that the form was opened from is of this section; null for the lists of all topics. A draft's own one wins over it. */
    var listSection: ForumType? = null

    private var section: ForumType? = null

    //the draft that the form opened with, and what was in the form then: also the list's section, where the draft had none
    private var openedDraft: TopicDraft? = null
    private var opened: TopicDraft? = null

    override val sectionName: String?
        get() = section?.let(texts::section)

    override val isComplete: Boolean
        get() = title.isNotBlank() && section != null

    override val isFilled: Boolean
        get() = title.isNotEmpty() || linked != null || section != listSection

    override val refusedText: String
        get() = texts.refused

    override val notTakenText: String
        get() = texts.notTaken

    override fun initData() {
        val draft = drafts.get()
        open(draft)
        if (draft != null) viewState.showText(draft.text)
    }

    private fun open(draft: TopicDraft?) {
        section = draft?.section ?: listSection
        fill(draft?.title.orEmpty(), draft?.linked, draft?.text.orEmpty())
        openedDraft = draft
        opened = draft()
    }

    //the form empties, as the input does with its text (CommentInputPresenter)
    override fun onSignedOut() = open(null)

    override fun keep() = drafts.put(draft())

    //null while the user has put nothing in: the list's own section is not theirs
    private fun draft(): TopicDraft? =
            if (title.isBlank() && text.isBlank() && linked == null && section == listSection) null
            else TopicDraft(title, section, linked, text)

    fun onSectionClicked() {
        if (!isSending) viewState.showSections(NEW_TOPIC_SECTIONS, section)
    }

    fun onSectionPicked(section: ForumType) {
        this.section = section
        onChanged()
    }

    /** The form is as one that has just been opened from its list, with no draft. */
    override fun onCleared() {
        open(null)
        drafts.put(null)
    }

    //a send starts only with a section
    override fun send(title: String, body: String): Single<WriteResult<Long>> =
            interactor.create(title, body, checkNotNull(section), linked?.let { TopicLink(it.type, it.id) })

    override fun onSent(id: Long) {
        finish(null)
        //both wait in the router while the app is in the background
        router.replaceScreen(Screens.TOPIC_DETAILS, TopicNavigationData(id, forumName = sectionName))
        router.showSystemMessage(texts.created)
    }

    override fun onLeave() {
        val draft = draft()
        when (draft) {
            opened -> leave(openedDraft)
            null -> leave(null)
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
        leave()
    }

    private fun finish(draft: TopicDraft?) {
        end()
        drafts.put(draft)
    }
}
