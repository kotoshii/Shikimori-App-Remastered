package com.gnoemes.shikimori.presentation.presenter.topic.create

import android.util.Log
import com.arellomobile.mvp.InjectViewState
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
import com.gnoemes.shikimori.presentation.presenter.base.BaseNetworkPresenter
import com.gnoemes.shikimori.presentation.view.topic.create.NewTopicView
import com.gnoemes.shikimori.utils.NEW_TOPIC_SECTIONS
import javax.inject.Inject

/**
 * A new topic (E1): the title, the section and what it is linked to are kept here, the text by the comment input under them. The
 * input asks to send, and this sends all of it. What the server says of the topic stays over the form until something in it changes;
 * a send that did not get through is the app's usual message, as the comment input's.
 */
@InjectViewState
class NewTopicPresenter @Inject constructor(
        private val interactor: TopicInteractor,
        private val texts: NewTopicTexts
) : BaseNetworkPresenter<NewTopicView>() {

    /** The list that the form was opened from is of this section; null when none is picked yet. */
    var section: ForumType? = null

    private var title = ""
    private var linked: LinkRow? = null
    private var isSending = false
    private var error: String? = null

    override fun initData() = show()

    private fun show() {
        viewState.showFields(NewTopicFields(title, section, isLocked = isSending))
        viewState.showForm(FormState(canSend = title.isNotBlank() && section != null, isSending = isSending, error = error))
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

    fun onTextChanged() {
        if (error != null) onChanged()
    }

    private fun onChanged() {
        error = null
        show()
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
        if (isSending) viewState.showErrorMessage(texts.stillSending) else super.onBackPressed()
    }

    private companion object {
        const val TAG = "NewTopic"
        const val HTTP_NOT_FOUND = 404
    }
}
