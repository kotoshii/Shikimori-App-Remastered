package com.gnoemes.shikimori.presentation.view.topic.create

import com.arellomobile.mvp.viewstate.strategy.AddToEndSingleStrategy
import com.arellomobile.mvp.viewstate.strategy.OneExecutionStateStrategy
import com.arellomobile.mvp.viewstate.strategy.SkipStrategy
import com.arellomobile.mvp.viewstate.strategy.StateStrategyType
import com.gnoemes.shikimori.entity.comment.presentation.input.FormState
import com.gnoemes.shikimori.entity.common.presentation.LinkRow
import com.gnoemes.shikimori.entity.topic.presentation.TopicFormFields
import com.gnoemes.shikimori.presentation.view.base.activity.BaseNetworkView

interface TopicFormView : BaseNetworkView {

    @StateStrategyType(AddToEndSingleStrategy::class)
    fun showFields(fields: TopicFormFields)

    /** What the topic is linked to; null for nothing. Not one of the fields above: they come with each letter of the title. */
    @StateStrategyType(AddToEndSingleStrategy::class)
    fun showLinked(linked: LinkRow?)

    /** What the text's input shows of the form: the send button, the way of a send, the alert. */
    @StateStrategyType(AddToEndSingleStrategy::class)
    fun showForm(state: FormState)

    /** A text that the form opens with, for the input under the fields. Once: the input has it from then on. */
    @StateStrategyType(OneExecutionStateStrategy::class)
    fun showText(text: String)

    /** The question on the way out, shown again on a rebuilt view until it is answered; false closes it. */
    @StateStrategyType(AddToEndSingleStrategy::class)
    fun askToLeave(isAsked: Boolean)

    /** The sheet «Связанное». Dropped without a view: it answers a tap. */
    @StateStrategyType(SkipStrategy::class)
    fun showLinkSheet()
}
