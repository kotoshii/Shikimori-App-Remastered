package com.gnoemes.shikimori.presentation.view.topic.details

import com.arellomobile.mvp.viewstate.strategy.AddToEndSingleStrategy
import com.arellomobile.mvp.viewstate.strategy.SkipStrategy
import com.arellomobile.mvp.viewstate.strategy.StateStrategyType
import com.gnoemes.shikimori.entity.comment.presentation.input.InputTarget
import com.gnoemes.shikimori.presentation.view.base.fragment.BaseFragmentView

interface TopicView : BaseFragmentView {

    /** The whole page in reading order, the post's rows then the comments' (TopicPresenter.showRows); the last is shown again on a rebuilt view. */
    @StateStrategyType(AddToEndSingleStrategy::class)
    fun showRows(rows: List<Any>)

    /** Back to the post, for a link to this topic in its own text; a tap, so not replayed. */
    @StateStrategyType(SkipStrategy::class)
    fun scrollToTop()

    /** The comment input under the list, once the post is here (P15-T1, Q19 a); it shows itself only while signed in. */
    @StateStrategyType(AddToEndSingleStrategy::class)
    fun showCommentInput(target: InputTarget)

    /** Down to the last comment: the one just posted (P15-T1 Q24 a). */
    @StateStrategyType(SkipStrategy::class)
    fun scrollToEnd()

}
