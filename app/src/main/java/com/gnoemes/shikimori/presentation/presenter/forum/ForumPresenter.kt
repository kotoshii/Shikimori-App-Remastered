package com.gnoemes.shikimori.presentation.presenter.forum

import com.arellomobile.mvp.InjectViewState
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.data.local.draft.TopicDraftStore
import com.gnoemes.shikimori.domain.user.UserInteractor
import com.gnoemes.shikimori.entity.common.domain.Screens
import com.gnoemes.shikimori.entity.common.presentation.ListDividerItem
import com.gnoemes.shikimori.entity.forum.domain.ForumType
import com.gnoemes.shikimori.entity.forum.presentation.ForumRow
import com.gnoemes.shikimori.entity.topic.domain.TopicListType
import com.gnoemes.shikimori.entity.topic.presentation.NewTopicRow
import com.gnoemes.shikimori.presentation.presenter.base.BaseNetworkPresenter
import com.gnoemes.shikimori.presentation.view.forum.ForumView
import com.gnoemes.shikimori.utils.siteUrl
import javax.inject.Inject

/** The forum's sections, in the groups of the site's menu, under the button for a new topic. The list is the app's own: no request. */
@InjectViewState
class ForumPresenter @Inject constructor(
        private val userInteractor: UserInteractor,
        private val drafts: TopicDraftStore
) : BaseNetworkPresenter<ForumView>() {

    override fun initData() = showRows()

    //the user can have signed in or out meanwhile, or is back from the form, and the button can have another word
    override fun onViewReattached() = showRows()

    private fun showRows() = viewState.showRows(if (userInteractor.isSignedIn()) listOf(NewTopicRow(isStarted = drafts.has())) + ROWS else ROWS)

    fun onNewTopicClicked() = router.navigateTo(Screens.NEW_TOPIC)

    fun onForumClicked(type: ForumType) = router.navigateTo(Screens.TOPICS, TopicListType.Forum(type))

    fun onOpenSite() = onOpenWeb(ForumType.ALL.siteUrl)

    private companion object {
        //tools/check_forums.py reads the forums from here and checks that each one opens. «Моя лента» (my_clubs) and
        //«Косплей» (cosplay) are left out while the api refuses their lists
        val ROWS = listOf(
                ForumRow(ForumType.ALL, R.drawable.ic_forum),
                ListDividerItem,
                ForumRow(ForumType.ANIME_AND_MANGA, R.drawable.ic_tv),
                ForumRow(ForumType.SITE, R.drawable.ic_global),
                ForumRow(ForumType.OFF_TOPIC, R.drawable.ic_message_outline),
                ForumRow(ForumType.VISUAL_NOVELS, R.drawable.ic_book),
                ForumRow(ForumType.GAMES, R.drawable.ic_game),
                ListDividerItem,
                ForumRow(ForumType.NEWS, R.drawable.ic_news),
                ForumRow(ForumType.CRITIQUES, R.drawable.ic_critique),
                ForumRow(ForumType.REVIEWS, R.drawable.ic_reviews),
                ForumRow(ForumType.CONTESTS, R.drawable.ic_trophy),
                ForumRow(ForumType.COLLECTIONS, R.drawable.ic_collection),
                ForumRow(ForumType.ARTICLES, R.drawable.ic_article),
                ForumRow(ForumType.CLUBS, R.drawable.ic_group),
                ForumRow(ForumType.TIERLISTS, R.drawable.ic_tierlist)
        )
    }
}
