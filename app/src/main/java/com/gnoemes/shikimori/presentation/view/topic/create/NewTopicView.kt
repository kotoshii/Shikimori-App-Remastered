package com.gnoemes.shikimori.presentation.view.topic.create

import com.arellomobile.mvp.viewstate.strategy.AddToEndSingleStrategy
import com.arellomobile.mvp.viewstate.strategy.SkipStrategy
import com.arellomobile.mvp.viewstate.strategy.StateStrategyType
import com.gnoemes.shikimori.entity.comment.presentation.input.FormState
import com.gnoemes.shikimori.entity.forum.domain.ForumType
import com.gnoemes.shikimori.entity.topic.presentation.NewTopicFields
import com.gnoemes.shikimori.presentation.view.base.activity.BaseNetworkView

interface NewTopicView : BaseNetworkView {

    @StateStrategyType(AddToEndSingleStrategy::class)
    fun showFields(fields: NewTopicFields)

    /** What the text's input shows of the form: the send button, the way of a send, the alert. */
    @StateStrategyType(AddToEndSingleStrategy::class)
    fun showForm(state: FormState)

    /** The sheet «Раздел». Dropped without a view: it answers a tap. */
    @StateStrategyType(SkipStrategy::class)
    fun showSections(sections: List<ForumType>, picked: ForumType?)
}
