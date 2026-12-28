package com.gnoemes.shikimori.presentation.view.comment.input

import com.arellomobile.mvp.viewstate.strategy.AddToEndSingleStrategy
import com.arellomobile.mvp.viewstate.strategy.OneExecutionStateStrategy
import com.arellomobile.mvp.viewstate.strategy.StateStrategyType
import com.gnoemes.shikimori.entity.comment.presentation.input.FormState
import com.gnoemes.shikimori.presentation.view.base.activity.BaseNetworkView

/** A form with the comment input as its page ([InputFormFragment]). */
interface InputFormView : BaseNetworkView {

    /** What the text's input shows of the form: the send button, the way of a send, the alert. */
    @StateStrategyType(AddToEndSingleStrategy::class)
    fun showForm(state: FormState)

    /** A text that the form opens with, for the input under the fields. Once: the input has it from then on. */
    @StateStrategyType(OneExecutionStateStrategy::class)
    fun showText(text: String)
}
