package com.gnoemes.shikimori.presentation.view.review.form

import androidx.annotation.StringRes
import com.arellomobile.mvp.viewstate.strategy.AddToEndSingleStrategy
import com.arellomobile.mvp.viewstate.strategy.StateStrategyType

interface EditReviewView : ReviewFormView {

    /** What stands in the form's place until it is open: [text], why it does not open, with «Повторить»; null while the review loads. */
    @StateStrategyType(AddToEndSingleStrategy::class)
    fun showNotLoaded(@StringRes text: Int?)

    /** The question on the way out, shown again on a rebuilt view until it is answered; false closes it. */
    @StateStrategyType(AddToEndSingleStrategy::class)
    fun askToLeave(isAsked: Boolean)
}
