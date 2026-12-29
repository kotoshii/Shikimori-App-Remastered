package com.gnoemes.shikimori.presentation.presenter.review.form

import android.util.Log
import com.gnoemes.shikimori.data.local.draft.TopicDraftStore
import com.gnoemes.shikimori.entity.comment.presentation.input.FormState
import com.gnoemes.shikimori.entity.common.presentation.richtext.RichTextState
import com.gnoemes.shikimori.entity.review.domain.ReviewOpinion
import com.gnoemes.shikimori.presentation.presenter.comment.input.DraftFormPresenter
import com.gnoemes.shikimori.presentation.view.review.form.ReviewFormView
import com.gnoemes.shikimori.utils.applySingleSchedulers
import io.reactivex.Single

/** The form of a review (E3): the opinion and «Правила» are kept here, the text by the comment input under them. */
abstract class ReviewFormPresenter<View : ReviewFormView>(
        drafts: TopicDraftStore,
        protected val texts: ReviewFormTexts,
        private val rules: ReviewRules
) : DraftFormPresenter<View, Long>(drafts) {

    /** Null while none is picked. */
    protected var opinion: ReviewOpinion? = null
        private set

    private var areRulesOpen = false

    /** There is something in the screen's own fields to clear. */
    protected abstract val isFilled: Boolean

    override val stillSendingText: String
        get() = texts.stillSending

    override fun onFirstViewAttach() {
        super.onFirstViewAttach()
        Single.fromCallable { RichTextState(rules.get()) }
                .applySingleSchedulers()
                .subscribe(viewState::showRules) { Log.e(TAG, "the rules were not read", it) }
                .addToDisposables()
    }

    /** What the form has from now on. The text goes to the input apart ([ReviewFormView.showText]). */
    protected fun fill(opinion: ReviewOpinion?, text: String) {
        this.opinion = opinion
        startWith(text)
        show()
    }

    override fun show() {
        viewState.showOpinion(opinion, isLocked = isSending)
        super.show()
    }

    override fun formState(): FormState = super.formState().copy(canClear = isFilled, minLength = MIN_LENGTH)

    fun onOpinionPicked(opinion: ReviewOpinion) {
        if (isSending || opinion == this.opinion) return
        this.opinion = opinion
        onChanged()
    }

    fun onRulesClicked() {
        areRulesOpen = !areRulesOpen
        viewState.openRules(areRulesOpen)
    }

    /** The question on the way out is closed, and the user stays. */
    fun onLeaveCancelled() = viewState.askToLeave(false)

    private companion object {
        const val TAG = "ReviewForm"

        /** The server refuses a shorter one (live 2026-12-29). */
        const val MIN_LENGTH = 230
    }
}
