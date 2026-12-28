package com.gnoemes.shikimori.presentation.view.topic.create

import com.arellomobile.mvp.viewstate.strategy.AddToEndSingleStrategy
import com.arellomobile.mvp.viewstate.strategy.SkipStrategy
import com.arellomobile.mvp.viewstate.strategy.StateStrategyType
import com.gnoemes.shikimori.entity.common.presentation.LinkRow
import com.gnoemes.shikimori.entity.topic.presentation.TopicFormFields
import com.gnoemes.shikimori.presentation.view.comment.input.InputFormView

interface TopicFormView : InputFormView {

    @StateStrategyType(AddToEndSingleStrategy::class)
    fun showFields(fields: TopicFormFields)

    /** What the topic is linked to; null for nothing. Not one of the fields above: they come with each letter of the title. */
    @StateStrategyType(AddToEndSingleStrategy::class)
    fun showLinked(linked: LinkRow?)

    /** The question on the way out, shown again on a rebuilt view until it is answered; false closes it. */
    @StateStrategyType(AddToEndSingleStrategy::class)
    fun askToLeave(isAsked: Boolean)

    /** The sheet «Связанное». Dropped without a view: it answers a tap. */
    @StateStrategyType(SkipStrategy::class)
    fun showLinkSheet()
}
