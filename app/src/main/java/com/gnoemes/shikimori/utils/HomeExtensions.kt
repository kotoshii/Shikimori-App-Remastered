package com.gnoemes.shikimori.utils

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.entity.home.domain.HomeBlock
import com.gnoemes.shikimori.entity.home.domain.HomeTile

@get:StringRes
val HomeBlock.nameRes: Int
    get() = when (this) {
        HomeBlock.ONGOINGS -> R.string.home_ongoings
        HomeBlock.ACTIVITY -> R.string.home_activity
        HomeBlock.NEWS -> R.string.topic_news
        HomeBlock.HOT_TOPICS -> R.string.home_hot_topics
        HomeBlock.UPDATES -> R.string.home_updates
        HomeBlock.CONTENT -> R.string.home_content
    }

/** What the block says in its place when it did not load. */
@get:StringRes
val HomeBlock.errorRes: Int
    get() = when (this) {
        HomeBlock.ONGOINGS -> R.string.home_ongoings_failed
        HomeBlock.ACTIVITY -> R.string.home_activity_failed
        HomeBlock.NEWS -> R.string.home_news_failed
        HomeBlock.HOT_TOPICS -> R.string.home_hot_topics_failed
        HomeBlock.UPDATES -> R.string.home_updates_failed
        HomeBlock.CONTENT -> R.string.home_content_failed
    }

@get:DrawableRes
val HomeTile.iconRes: Int
    get() = when (this) {
        HomeTile.FORUM -> R.drawable.ic_forum
        HomeTile.CLUBS -> R.drawable.ic_group
        HomeTile.COLLECTIONS -> R.drawable.ic_collection
        HomeTile.CRITIQUES -> R.drawable.ic_critique
        HomeTile.ARTICLES -> R.drawable.ic_article
        HomeTile.CONTESTS -> R.drawable.ic_trophy
        HomeTile.TIERLISTS -> R.drawable.ic_tierlist
        HomeTile.USERS -> R.drawable.ic_users
        HomeTile.RECOMMENDATIONS -> R.drawable.ic_recommend
        HomeTile.TOP_ANIME -> R.drawable.ic_mini_star
    }

@get:StringRes
val HomeTile.nameRes: Int
    get() = when (this) {
        HomeTile.FORUM -> R.string.topic_forum
        HomeTile.CLUBS -> R.string.common_clubs
        HomeTile.COLLECTIONS -> R.string.forum_collection
        HomeTile.CRITIQUES -> R.string.forum_critiques
        HomeTile.ARTICLES -> R.string.forum_articles
        HomeTile.CONTESTS -> R.string.forum_contests
        HomeTile.TIERLISTS -> R.string.forum_tierlists
        HomeTile.USERS -> R.string.common_users
        HomeTile.RECOMMENDATIONS -> R.string.home_recommendations
        HomeTile.TOP_ANIME -> R.string.home_top_anime
    }
