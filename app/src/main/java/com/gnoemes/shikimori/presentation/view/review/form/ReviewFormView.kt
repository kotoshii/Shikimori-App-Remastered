package com.gnoemes.shikimori.presentation.view.review.form

import com.arellomobile.mvp.viewstate.strategy.AddToEndSingleStrategy
import com.arellomobile.mvp.viewstate.strategy.StateStrategyType
import com.gnoemes.shikimori.entity.common.presentation.richtext.RichTextState
import com.gnoemes.shikimori.entity.review.domain.ReviewOpinion
import com.gnoemes.shikimori.presentation.view.comment.input.InputFormView

interface ReviewFormView : InputFormView {

    /** «Категория отзыва»; null for none. */
    @StateStrategyType(AddToEndSingleStrategy::class)
    fun showOpinion(opinion: ReviewOpinion?, isLocked: Boolean)

    /** What «Правила» holds. */
    @StateStrategyType(AddToEndSingleStrategy::class)
    fun showRules(text: RichTextState)

    @StateStrategyType(AddToEndSingleStrategy::class)
    fun openRules(isOpen: Boolean)

    /** The question on the way out, shown again on a rebuilt view until it is answered; false closes it. */
    @StateStrategyType(AddToEndSingleStrategy::class)
    fun askToLeave(isAsked: Boolean)
}
