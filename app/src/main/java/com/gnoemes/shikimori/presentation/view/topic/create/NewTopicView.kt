package com.gnoemes.shikimori.presentation.view.topic.create

import com.arellomobile.mvp.viewstate.strategy.AddToEndSingleStrategy
import com.arellomobile.mvp.viewstate.strategy.SkipStrategy
import com.arellomobile.mvp.viewstate.strategy.StateStrategyType
import com.gnoemes.shikimori.entity.forum.domain.ForumType

interface NewTopicView : TopicFormView {

    /** «Сохранить черновик?», shown again on a rebuilt view until it is answered; false closes it. */
    @StateStrategyType(AddToEndSingleStrategy::class)
    fun askToKeep(isAsked: Boolean)

    /** The sheet «Раздел». Dropped without a view: it answers a tap. */
    @StateStrategyType(SkipStrategy::class)
    fun showSections(sections: List<ForumType>, picked: ForumType?)
}
