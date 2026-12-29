package com.gnoemes.shikimori.presentation.presenter.review.form

import android.util.Log
import com.arellomobile.mvp.InjectViewState
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.data.local.draft.TopicDraftStore
import com.gnoemes.shikimori.domain.review.ReviewInteractor
import com.gnoemes.shikimori.domain.topic.TopicInteractor
import com.gnoemes.shikimori.entity.comment.presentation.input.ClearQuestion
import com.gnoemes.shikimori.entity.common.domain.WriteResult
import com.gnoemes.shikimori.entity.review.domain.EditReviewNavigationData
import com.gnoemes.shikimori.entity.review.presentation.ReviewDraft
import com.gnoemes.shikimori.entity.topic.domain.Topic
import com.gnoemes.shikimori.presentation.presenter.comment.input.FormEdit
import com.gnoemes.shikimori.presentation.presenter.comment.input.withPlainLineBreaks
import com.gnoemes.shikimori.presentation.view.review.form.EditReviewView
import io.reactivex.Single
import javax.inject.Inject

/**
 * «Изменение отзыва». The text is loaded anew also for the review's own page, which has it: the server adds the answers that a review gets
 * to its text, as a topic's. The opinion comes from where the form was opened. What becomes of the change on the way out: [FormEdit].
 *
 * The review's page and its title's lists see the change as they come back (`WrittenTopics`).
 */
@InjectViewState
class EditReviewPresenter @Inject constructor(
        private val interactor: ReviewInteractor,
        private val topicInteractor: TopicInteractor,
        drafts: TopicDraftStore,
        texts: ReviewFormTexts,
        rules: ReviewRules
) : ReviewFormPresenter<EditReviewView>(drafts, texts, rules) {

    lateinit var data: EditReviewNavigationData

    private val edit = FormEdit({ drafts.getReviewChange(data.review.id) }, { drafts.putReviewChange(data.review.id, it) })

    /** [FormEdit.isRestored]. */
    var isRestored by edit::isRestored

    private val textLoad = loadSlot()

    override val isOpen: Boolean
        get() = edit.isOpen

    override val isEditing: Boolean
        get() = true

    override val clearQuestion: ClearQuestion
        get() = ClearQuestion.REVIEW_EDIT

    override val isFilled: Boolean
        get() = opinion != data.opinion

    override val refusedText: String
        get() = texts.changeRefused

    override val notTakenText: String
        get() = texts.changeNotTaken

    /** Also «Повторить». */
    override fun initData() {
        edit.start()
        viewState.showNotLoaded(null)
        fill(data.opinion, "")
        textLoad.start {
            topicInteractor.getReviewTopic(data.review.id).subscribe(this::onLoaded, this::onNotLoaded) { onNotLoaded(null) }
        }
    }

    private fun onLoaded(topic: Topic) {
        val text = topic.description
        //a review always has one: an answer without it is not to be saved over it
        if (text.isNullOrBlank()) {
            onNotLoaded(null)
            return
        }
        val loaded = ReviewDraft(data.opinion, text.withPlainLineBreaks())
        val form = edit.kept() ?: loaded
        edit.open(loaded)
        viewState.showText(form.text)
        fill(form.opinion, form.text)
    }

    //with the reason as a message, so that a retry that fails at once is seen too
    private fun onNotLoaded(cause: Throwable?) {
        Log.e(TAG, "the review ${data.review.id} did not load for a change", cause)
        viewState.showNotLoaded(R.string.review_edit_not_loaded)
        cause?.let(::errorMessage)?.let(viewState::showErrorMessage)
    }

    //as a topic's (EditTopicPresenter): the server refuses a change that is not theirs to make
    override fun onSignedOut() {
        isRestored = false
        initData()
    }

    override fun keep() = edit.keep(form())

    private fun form() = ReviewDraft(opinion, text)

    //a review is never without an opinion
    override fun onCleared() = fill(data.opinion, "")

    //only an opinion that the user has changed: right after a change, the review's page can still have the old one
    override fun send(body: String): Single<WriteResult<Long>> =
            interactor.update(data.review, opinion.takeIf { it != data.opinion }, body)

    override fun onSent(sent: Long) = close()

    override fun onLeave() {
        if (edit.isChanged(form())) viewState.askToLeave(true) else close()
    }

    /** The question on the way out is closed, and the user stays. */
    fun onLeaveCancelled() = viewState.askToLeave(false)

    /** «Не сохранять». */
    fun onLeaveConfirmed() {
        viewState.askToLeave(false)
        close()
    }

    private fun close() {
        end()
        edit.end()
        leave()
    }

    private companion object {
        const val TAG = "EditReview"
    }
}
