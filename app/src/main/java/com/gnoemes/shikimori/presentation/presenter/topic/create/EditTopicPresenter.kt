package com.gnoemes.shikimori.presentation.presenter.topic.create

import android.util.Log
import androidx.annotation.StringRes
import com.arellomobile.mvp.InjectViewState
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.data.local.draft.TopicDraftStore
import com.gnoemes.shikimori.domain.topic.TopicInteractor
import com.gnoemes.shikimori.entity.common.domain.WriteResult
import com.gnoemes.shikimori.entity.common.presentation.LinkRow
import com.gnoemes.shikimori.entity.topic.domain.Topic
import com.gnoemes.shikimori.entity.topic.domain.TopicLink
import com.gnoemes.shikimori.entity.topic.domain.TopicLinkEdit
import com.gnoemes.shikimori.entity.topic.domain.TopicType
import com.gnoemes.shikimori.entity.topic.presentation.TopicDraft
import com.gnoemes.shikimori.presentation.presenter.comment.input.withPlainLineBreaks
import com.gnoemes.shikimori.presentation.presenter.link.LinkRowConverter
import com.gnoemes.shikimori.presentation.view.topic.create.EditTopicView
import io.reactivex.Single
import javax.inject.Inject

/**
 * «Изменение топика». The topic is loaded anew, not taken from its page: the server adds the answers that a topic gets to its text, and
 * an older copy would drop them.
 *
 * Whoever leaves drops the change, and is asked first when there is one (the user, the test of P15-T6 stage 3). It is on the phone only for
 * the time that Android closes the app under the form.
 */
@InjectViewState
class EditTopicPresenter @Inject constructor(
        private val interactor: TopicInteractor,
        private val linkRows: LinkRowConverter,
        drafts: TopicDraftStore,
        texts: NewTopicTexts
) : TopicFormPresenter<EditTopicView>(drafts, texts) {

    var topicId = 0L

    /** Android closed the app under the form, and has brought the form back: it goes on with what the user had in it. */
    var isRestored = false

    //null until it is here with all that the form needs
    private var topic: Topic? = null

    //what the topic had as the form opened; null for a form brought back, where that is not known any more
    private var opened: TopicDraft? = null

    private val topicLoad = loadSlot()
    private val titleLoad = loadSlot()

    override val isOpen: Boolean
        get() = topic != null

    override val isEditing: Boolean
        get() = true

    //in a club both are the club's, and the site's form has neither (P15-T6 Q4, Q6)
    override val hasPlace: Boolean
        get() = topic?.type != TopicType.CLUB_USER

    override val sectionName: String?
        get() = topic?.forumName

    override val isComplete: Boolean
        get() = title.isNotBlank()

    override val isFilled: Boolean
        get() = title.isNotEmpty() || linked != null

    override val refusedText: String
        get() = texts.changeRefused

    override val notTakenText: String
        get() = texts.changeNotTaken

    /** Also «Повторить». */
    override fun initData() {
        titleLoad.cancel()
        topic = null
        if (!isRestored) drafts.putChange(topicId, null)
        viewState.showNotLoaded(null)
        fill("", null, "")
        topicLoad.start {
            interactor.getDetails(topicId).subscribe(this::onTopicLoaded) { onNotLoaded(R.string.topic_edit_not_loaded, it) }
        }
    }

    private fun onTopicLoaded(topic: Topic) {
        val kept = if (isRestored) drafts.getChange(topicId) else null
        when {
            kept != null -> open(topic, kept)
            isNamedByLink(topic) -> loadOwnTitle(topic)
            else -> openLoaded(topic, topic.title)
        }
    }

    //the api has the name of what it is linked to in place of its title (API_COVERAGE.md §5.2). A club's topic has its own
    private fun isNamedByLink(topic: Topic): Boolean = topic.type == TopicType.DEFAULT && topic.linkedId != null

    private fun loadOwnTitle(topic: Topic) = titleLoad.start {
        interactor.getOwnTitle(topicId).subscribe({ openLoaded(topic, it) }) { onNotLoaded(R.string.topic_edit_title_not_loaded, it) }
    }

    private fun openLoaded(topic: Topic, title: String) {
        val loaded = TopicDraft(title, null, linkOf(topic), topic.description.orEmpty().withPlainLineBreaks())
        open(topic, loaded)
        opened = loaded
    }

    private fun open(topic: Topic, form: TopicDraft) {
        this.topic = topic
        opened = null
        viewState.showText(form.text)
        fill(form.title, form.linked, form.text)
    }

    private fun linkOf(topic: Topic): LinkRow? = topic.linked?.let(linkRows::convert)

    //with the reason as a message, so that a retry that fails at once is seen too
    private fun onNotLoaded(@StringRes text: Int, cause: Throwable) {
        Log.e(TAG, "the topic $topicId did not load for a change", cause)
        viewState.showNotLoaded(text)
        errorMessage(cause)?.let(viewState::showErrorMessage)
    }

    //the topic is loaded for whoever is signed in now; the server refuses a change that is not theirs to make
    override fun onSignedOut() {
        isRestored = false
        initData()
    }

    //what the phone has stays there until the form is open
    override fun keep() {
        if (isOpen) drafts.putChange(topicId, form().takeIf { it != opened })
    }

    private fun form() = TopicDraft(title, null, linked, text)

    override fun onCleared() = fill("", null, "")

    override fun send(title: String, body: String): Single<WriteResult<Long>> = interactor.update(topicId, title, body, linkEdit())

    //only what the user has changed: the topic can be linked to something that the form does not show, as to its club
    private fun linkEdit(): TopicLinkEdit {
        val picked = linked?.let(::linkTo)
        return if (picked == topic?.let(::linkOf)?.let(::linkTo)) TopicLinkEdit.Keep else TopicLinkEdit.Set(picked)
    }

    private fun linkTo(row: LinkRow) = TopicLink(row.type, row.id)

    //the topic's page sees the change as it comes back (WrittenTopics)
    override fun onSent(id: Long) = close()

    override fun onLeave() {
        if (isOpen && form() != opened) viewState.askToLeave(true) else close()
    }

    /** «Не сохранять». */
    fun onLeaveConfirmed() {
        viewState.askToLeave(false)
        close()
    }

    private fun close() {
        end()
        drafts.putChange(topicId, null)
        leave()
    }

    private companion object {
        const val TAG = "EditTopic"
    }
}
