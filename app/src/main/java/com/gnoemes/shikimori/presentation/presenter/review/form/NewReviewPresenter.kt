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
 * «Новый отзыв». Nothing is asked on the way out: the text stays on the phone, and the button that opened the form then says «Продолжить
 * отзыв». The title's lists see a new review as they come back (`WrittenTopics`).
 */
@InjectViewState
class NewReviewPresenter @Inject constructor(
        private val interactor: ReviewInteractor,
        drafts: TopicDraftStore,
        texts: ReviewFormTexts,
        rules: ReviewRules
) : ReviewFormPresenter<ReviewFormView>(drafts, texts, rules) {

    lateinit var title: ReviewedTitle

    override val isFilled: Boolean
        get() = opinion != FIRST_OPINION

    override val refusedText: String
        get() = texts.refused

    override val notTakenText: String
        get() = texts.notTaken

    override fun initData() {
        val draft = drafts.getReview(title)
        fill(draft?.opinion ?: FIRST_OPINION, draft?.text.orEmpty())
        if (draft != null) viewState.showText(draft.text)
    }

    //the form empties, as the input does with its text (CommentInputPresenter)
    override fun onSignedOut() = fill(FIRST_OPINION, "")

    override fun keep() = drafts.putReview(title, draft())

    //an opinion alone is not worth going on with
    private fun draft(): ReviewDraft? = if (text.isBlank()) null else ReviewDraft(opinion, text)

    override fun onCleared() {
        fill(FIRST_OPINION, "")
        keep()
    }

    override fun send(body: String): Single<WriteResult<Long>> = interactor.create(title, opinion ?: FIRST_OPINION, body)

    override fun onSent(sent: Long) = close(null)

    override fun onLeave() = close(draft())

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
