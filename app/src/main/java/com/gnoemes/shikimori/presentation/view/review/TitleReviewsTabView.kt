package com.gnoemes.shikimori.presentation.view.review

import androidx.annotation.StringRes
import com.arellomobile.mvp.viewstate.strategy.SkipStrategy
import com.arellomobile.mvp.viewstate.strategy.StateStrategyType
import com.gnoemes.shikimori.entity.common.presentation.ClosedPageReason
import com.gnoemes.shikimori.presentation.view.base.fragment.BasePaginationView

interface TitleReviewsTabView : BasePaginationView {

    /** In the place of the list: the title is 18+, and the site does not show its reviews to this user. */
    fun showClosed(reason: ClosedPageReason)

    /** In the place of the list: the site has changed its page, so another try would give the same. */
    fun showUnread()

    /** Over the list, which stays as it is. */
    @StateStrategyType(SkipStrategy::class)
    fun showFailure(@StringRes text: Int)
}
