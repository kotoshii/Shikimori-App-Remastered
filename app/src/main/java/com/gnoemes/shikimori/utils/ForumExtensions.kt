package com.gnoemes.shikimori.utils

import android.content.Context
import android.view.ViewGroup
import android.widget.TextView
import androidx.annotation.AttrRes
import androidx.annotation.ColorRes
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.entity.club.domain.ClubPart
import com.gnoemes.shikimori.entity.forum.domain.ForumType
import com.gnoemes.shikimori.entity.review.domain.ReviewOpinion
import com.gnoemes.shikimori.entity.topic.domain.CritiqueScore
import com.gnoemes.shikimori.entity.topic.domain.TopicEvent
import com.gnoemes.shikimori.entity.topic.domain.TopicListType
import com.gnoemes.shikimori.entity.topic.domain.TopicMarks
import com.gnoemes.shikimori.entity.topic.domain.TopicType
import com.gnoemes.shikimori.entity.topic.presentation.TopicTagViewModel

/** A forum's name, in the forum menu and on a topic's toolbar alike. */
@get:StringRes
val ForumType.nameRes: Int
    get() = when (this) {
        ForumType.ALL -> R.string.forum_all
        ForumType.MY_CLUBS -> R.string.topic_my_feed
        ForumType.NEWS -> R.string.forum_news
        ForumType.ANIME_AND_MANGA -> R.string.forum_animanga
        ForumType.CLUBS -> R.string.forum_clubs
        ForumType.COLLECTIONS -> R.string.forum_collection
        ForumType.CONTESTS -> R.string.forum_contests
        ForumType.COSPLAY -> R.string.forum_cosplay
        ForumType.GAMES -> R.string.forum_games
        ForumType.OFF_TOPIC -> R.string.forum_off_topic
        ForumType.REVIEWS -> R.string.forum_reviews
        ForumType.SITE -> R.string.forum_site
        ForumType.VISUAL_NOVELS -> R.string.forum_vn
        ForumType.ARTICLES -> R.string.forum_articles
        ForumType.TIERLISTS -> R.string.forum_tierlists
        ForumType.CRITIQUES -> R.string.forum_critiques
        ForumType.HIDDEN -> R.string.forum_hidden
        ForumType.PREMODERATION -> R.string.forum_premoderation
    }

/** The sections of the forum where a user may start a topic, in the order of the site's form. The others hold topics of their own kinds. */
val NEW_TOPIC_SECTIONS = listOf(ForumType.ANIME_AND_MANGA, ForumType.SITE, ForumType.OFF_TOPIC, ForumType.VISUAL_NOVELS,
        ForumType.GAMES, ForumType.CONTESTS)

@get:StringRes
val TopicListType.nameRes: Int
    get() = when (this) {
        is TopicListType.Forum -> type.nameRes
        is TopicListType.Hot -> R.string.home_hot_topics
        is TopicListType.Content -> R.string.home_content
        is TopicListType.ClubTopics -> ClubPart.TOPICS.nameRes
        is TopicListType.ClubCollections -> ClubPart.COLLECTIONS.nameRes
    }

/** The site's page with the same list of topics; null for a block of the homepage, which has none. */
val TopicListType.siteUrl: String?
    get() = when (this) {
        is TopicListType.Forum -> type.siteUrl
        is TopicListType.ClubTopics -> ClubPart.TOPICS.siteUrl(clubId)
        is TopicListType.ClubCollections -> ClubPart.COLLECTIONS.siteUrl(clubId)
        is TopicListType.Hot, is TopicListType.Content -> null
    }

/** The site's page of the forum. */
val ForumType.siteUrl: String
    get() = (if (this == ForumType.ALL) "/forum" else "/forum/$type").appendHostIfNeed()

/** A form of the site that the app does not have; [path] needs the id of the user who fills it in. */
class SiteForm(@StringRes val name: Int, val path: (userId: Long) -> String)

/** The site's form for a new topic of a forum, as its own button opens it; null for a forum without a form of its own. */
val ForumType.siteForm: SiteForm?
    get() = when (this) {
        ForumType.NEWS -> SiteForm(R.string.topic_write_news) {
            "/forum/news/new?topic%5Bforum_id%5D=20&topic%5Buser_id%5D=$it&topic%5Btype%5D=Topics::NewsTopic"
        }
        ForumType.CRITIQUES -> SiteForm(R.string.topic_write_critique) {
            "/forum/critiques/new?topic%5Bforum_id%5D=12&topic%5Buser_id%5D=$it"
        }
        ForumType.ARTICLES -> SiteForm(R.string.topic_write_article) { "/articles/new?article%5Buser_id%5D=$it" }
        ForumType.COLLECTIONS -> SiteForm(R.string.topic_create_collection) { "/collections/new?collection%5Buser_id%5D=$it" }
        //the form takes the user from the site's own login
        ForumType.TIERLISTS -> SiteForm(R.string.topic_create_tierlist) { "/tierlists/create" }
        else -> null
    }

/** A critique's score, in the site's words. */
@get:StringRes
val CritiqueScore.Kind.nameRes: Int
    get() = when (this) {
        CritiqueScore.Kind.STORYLINE -> R.string.critique_storyline
        CritiqueScore.Kind.CHARACTERS -> R.string.critique_characters
        CritiqueScore.Kind.ANIMATION -> R.string.critique_animation
        CritiqueScore.Kind.MUSIC -> R.string.critique_music
        CritiqueScore.Kind.OVERALL -> R.string.critique_overall
    }

/** A topic's tag: the text and its colour together. */
class TopicTag(@StringRes val text: Int, @ColorRes val color: Int)

/** «новость», «коллекция»…; null for a kind without a tag. */
val TopicType.tag: TopicTag?
    get() = when (this) {
        TopicType.NEWS, TopicType.NEWS_LINK_ONLY -> TopicTag(R.string.topic_tag_news, R.color.topic_news)
        TopicType.COLLECTION -> TopicTag(R.string.topic_tag_collection, R.color.topic_collection)
        TopicType.TIERLIST -> TopicTag(R.string.topic_tag_tierlist, R.color.topic_collection)
        TopicType.COSPLAY -> TopicTag(R.string.topic_tag_cosplay, R.color.topic_cosplay)
        //the site's words: a critique is a «рецензия», a review an «отзыв»
        TopicType.CRITIQUE -> TopicTag(R.string.topic_tag_review, R.color.topic_review)
        TopicType.REVIEW -> TopicTag(R.string.topic_tag_summary, R.color.topic_opinion)
        TopicType.ARTICLE -> TopicTag(R.string.topic_tag_article, R.color.topic_article)
        TopicType.CONTEST, TopicType.CONTEST_STATUS -> TopicTag(R.string.topic_tag_contest, R.color.topic_contest)
        else -> null
    }

val ReviewOpinion.tag: TopicTag
    get() = when (this) {
        ReviewOpinion.POSITIVE -> TopicTag(R.string.topic_tag_positive, R.color.topic_positive)
        ReviewOpinion.NEUTRAL -> TopicTag(R.string.topic_tag_neutral, R.color.topic_neutral)
        ReviewOpinion.NEGATIVE -> TopicTag(R.string.topic_tag_negative, R.color.topic_negative)
    }

/** «Положительный»: of one review, on its card. */
@get:StringRes
val ReviewOpinion.nameRes: Int
    get() = when (this) {
        ReviewOpinion.POSITIVE -> R.string.review_positive
        ReviewOpinion.NEUTRAL -> R.string.review_neutral
        ReviewOpinion.NEGATIVE -> R.string.review_negative
    }

/** «Положительные»: the list of such reviews; null is all of them. */
@get:StringRes
val ReviewOpinion?.listNameRes: Int
    get() = when (this) {
        null -> R.string.reviews_all
        ReviewOpinion.POSITIVE -> R.string.reviews_positive
        ReviewOpinion.NEUTRAL -> R.string.reviews_neutral
        ReviewOpinion.NEGATIVE -> R.string.reviews_negative
    }

@get:DrawableRes
val ReviewOpinion.iconRes: Int
    get() = when (this) {
        ReviewOpinion.POSITIVE -> R.drawable.ic_thumb_up
        ReviewOpinion.NEUTRAL -> R.drawable.ic_minus
        ReviewOpinion.NEGATIVE -> R.drawable.ic_thumb_down
    }

/** Its colour as text and icon on the app's own background; [tag] has the one under white letters. */
@get:AttrRes
val ReviewOpinion.textColorAttr: Int
    get() = when (this) {
        ReviewOpinion.POSITIVE -> R.attr.colorOpinionPositive
        ReviewOpinion.NEUTRAL -> R.attr.colorOpinionNeutral
        ReviewOpinion.NEGATIVE -> R.attr.colorOpinionNegative
    }

val TopicMarks.tags: List<TopicTag>
    get() = listOfNotNull(
            TopicTag(R.string.topic_tag_spoilers, R.color.topic_spoilers).takeIf { isSpoiler },
            TopicTag(R.string.topic_tag_censored, R.color.topic_censored).takeIf { isCensored }
    )

fun TopicTag.toViewModel(context: Context) = TopicTagViewModel(context.getString(text), color)

/** One more tag in a row of them. */
fun ViewGroup.addTag(tag: TopicTagViewModel) = addView((inflate(R.layout.item_type_tag) as TextView).apply { bindTag(tag) })

/** A tag in a view of TypeTagStyle; null hides it. */
fun TextView.bindTag(tag: TopicTagViewModel?) {
    visibleIf { tag != null }
    if (tag == null) return
    text = tag.text
    backgroundTintList = context.colorStateList(tag.color)
}

/** «Обсуждение 20» on a chip that opens a topic; without the number while it is not known. */
fun TextView.bindDiscussion(commentsCount: Long?) {
    val discussion = context.getString(R.string.common_discussion)
    text = if (commentsCount == null) discussion
    else "$discussion ".colorSpan(context.colorAttr(R.attr.colorOnSurface))
            .append(commentsCount.grouped().colorSpan(context.colorAttr(R.attr.colorOnPrimarySecondary)))
}

/** «анонс», «релиз»…: what a generated news says happened to its title, shown in place of [TopicType.tag]. */
val TopicEvent.tag: TopicTag?
    get() = when (this) {
        TopicEvent.ANONS -> TopicTag(R.string.topic_tag_anons, R.color.status_anons)
        TopicEvent.ONGOING -> TopicTag(R.string.topic_tag_ongoing, R.color.status_ongoing)
        TopicEvent.RELEASED -> TopicTag(R.string.topic_tag_release, R.color.topic_release)
        TopicEvent.EPISODE -> TopicTag(R.string.topic_tag_episode, R.color.topic_new_episode)
        TopicEvent.NONE -> null
    }

/** The tag as it is shown: a new episode's says which one, «12 эпизод». */
fun TopicEvent.tagViewModel(context: Context, episode: String?): TopicTagViewModel? = tag?.let {
    val text = context.getString(it.text)
    val isNumbered = this == TopicEvent.EPISODE && !episode.isNullOrBlank()
    TopicTagViewModel(if (isNumbered) "$episode $text" else text, it.color)
}
