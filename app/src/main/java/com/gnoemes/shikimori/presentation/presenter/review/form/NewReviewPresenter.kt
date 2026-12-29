package com.gnoemes.shikimori.presentation.presenter.review.form

import com.arellomobile.mvp.InjectViewState
import com.gnoemes.shikimori.data.local.draft.TopicDraftStore
import com.gnoemes.shikimori.domain.review.ReviewInteractor
import com.gnoemes.shikimori.entity.common.domain.WriteResult
import com.gnoemes.shikimori.entity.review.domain.ReviewOpinion
import com.gnoemes.shikimori.entity.review.domain.ReviewedTitle
import com.gnoemes.shikimori.entity.review.presentation.ReviewDraft
import com.gnoemes.shikimori.presentation.view.review.form.ReviewFormView
import io.reactivex.Single
import javax.inject.Inject

/**
 * «Новый отзыв». The form opens with the draft that the phone has for the title, and whoever has changed something in it is asked on the way
 * out whether to keep it, as in a new topic. The title's lists see a new review as they come back (`WrittenTopics`).
 */
@InjectViewState
class NewReviewPresenter @Inject constructor(
        private val interactor: ReviewInteractor,
        drafts: TopicDraftStore,
        texts: ReviewFormTexts,
        rules: ReviewRules
) : ReviewFormPresenter<ReviewFormView>(drafts, texts, rules) {

    lateinit var title: ReviewedTitle

    //the draft that the form opened with
    private var opened: ReviewDraft? = null

    override val isFilled: Boolean
        get() = opinion != FIRST_OPINION

    override val refusedText: String
        get() = texts.refused

    override val notTakenText: String
        get() = texts.notTaken

    override fun initData() {
        val draft = drafts.getReview(title)
        open(draft)
        if (draft != null) viewState.showText(draft.text)
    }

    private fun open(draft: ReviewDraft?) {
        fill(draft?.opinion ?: FIRST_OPINION, draft?.text.orEmpty())
        opened = draft()
    }

    //the form empties, as the input does with its text (CommentInputPresenter)
    override fun onSignedOut() = open(null)

    override fun keep() = drafts.putReview(title, draft())

    //an opinion alone is not worth going on with
    private fun draft(): ReviewDraft? = if (text.isBlank()) null else ReviewDraft(opinion, text)

    override fun onCleared() {
        open(null)
        keep()
    }

    override fun send(body: String): Single<WriteResult<Long>> = interactor.create(title, opinion ?: FIRST_OPINION, body)

    override fun onSent(sent: Long) = close(null)

    override fun onLeave() {
        val draft = draft()
        if (draft == null || draft == opened) close(draft) else viewState.askToLeave(true)
    }

    /** «Сохранить», or, not [isKept], «Удалить». */
    fun onLeaveConfirmed(isKept: Boolean) {
        viewState.askToLeave(false)
        close(if (isKept) draft() else null)
    }

    private fun close(draft: ReviewDraft?) {
        end()
        drafts.putReview(title, draft)
        leave()
    }

    private companion object {
        /** As in the site's form. */
        val FIRST_OPINION = ReviewOpinion.NEUTRAL
    }
}
