package com.gnoemes.shikimori.presentation.view.topic.create

import com.arellomobile.mvp.viewstate.strategy.SkipStrategy
import com.arellomobile.mvp.viewstate.strategy.StateStrategyType
import com.gnoemes.shikimori.entity.forum.domain.ForumType

interface NewTopicView : TopicFormView {

    /** The sheet «Раздел». Dropped without a view: it answers a tap. */
    @StateStrategyType(SkipStrategy::class)
    fun showSections(sections: List<ForumType>, picked: ForumType?)
}
