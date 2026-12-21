package com.gnoemes.shikimori.presentation.presenter.topic.converter

import android.content.Context
import androidx.annotation.StringRes
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.data.local.preference.SettingsSource
import com.gnoemes.shikimori.data.local.preference.titleName
import com.gnoemes.shikimori.entity.anime.domain.Anime
import com.gnoemes.shikimori.entity.common.domain.LinkedContent
import com.gnoemes.shikimori.entity.common.domain.Type
import com.gnoemes.shikimori.entity.common.presentation.richtext.RichText
import com.gnoemes.shikimori.entity.manga.domain.Manga
import com.gnoemes.shikimori.entity.tierlist.domain.TierlistPreview
import com.gnoemes.shikimori.entity.topic.domain.TierlistCard
import com.gnoemes.shikimori.entity.topic.domain.Topic
import com.gnoemes.shikimori.entity.topic.domain.TopicType
import com.gnoemes.shikimori.entity.topic.presentation.TopicCardAuthor
import com.gnoemes.shikimori.entity.topic.presentation.TopicCardLinkedViewModel
import com.gnoemes.shikimori.entity.topic.presentation.TopicCardViewModel
import com.gnoemes.shikimori.entity.topic.presentation.TopicContentViewModel
import com.gnoemes.shikimori.entity.topic.presentation.TopicLinkedViewModel
import com.gnoemes.shikimori.entity.topic.presentation.TopicPreview
import com.gnoemes.shikimori.entity.topic.presentation.TopicTagViewModel
import com.gnoemes.shikimori.entity.topic.presentation.TopicUserViewModel
import com.gnoemes.shikimori.entity.topic.presentation.TopicViewModel
import com.gnoemes.shikimori.entity.topic.presentation.TopicVotesViewModel
import com.gnoemes.shikimori.entity.user.domain.UserBrief
import com.gnoemes.shikimori.presentation.presenter.common.converter.HtmlContentParser
import com.gnoemes.shikimori.presentation.presenter.common.converter.TitleTextConverter
import com.gnoemes.shikimori.utils.color
import com.gnoemes.shikimori.utils.date.DateTimeConverter
import com.gnoemes.shikimori.utils.labelRes
import com.gnoemes.shikimori.utils.tag
import com.gnoemes.shikimori.utils.tagViewModel
import com.gnoemes.shikimori.utils.toBold
import com.gnoemes.shikimori.utils.unknownIfZero
import java.util.Locale
import javax.inject.Inject

class TopicViewModelConverterImpl @Inject constructor(
        private val context: Context,
        private val dateTimeConverter: DateTimeConverter,
        private val parser: HtmlContentParser,
        private val settings: SettingsSource,
        private val titleText: TitleTextConverter,
        private val previews: TopicPreviewConverter
) : TopicViewModelConverter {

    override fun convertTopic(it: Topic): TopicViewModel {
        val createdDate = dateTimeConverter.convertDateAgoToString(it.dateCreated)

        val tag = convertTag(it)

        val userViewModel = TopicUserViewModel(it.user, createdDate, tag?.text, tag?.let { context.color(it.color) })
        //the post, and the image and video wall the api cuts from its end (BB_CODES.md §5)
        val content = RichText(parser.parse(it.descriptionHtml, it.url).blocks + parser.parse(it.footer, it.url).blocks)
        val contentViewModel = TopicContentViewModel(it.title, content)

        return TopicViewModel(
                it.id,
                userViewModel,
                contentViewModel,
                it.commentsCount,
                convertLinked(it.linked)
        )
    }

    override fun convertCards(topics: List<Topic>, withForum: Boolean, tierlists: Map<Long, TierlistCard>?): List<TopicCardViewModel> =
            topics.map { topic ->
                val card = convertCard(topic, withForum)
                if (tierlists == null) card else nameTierlist(card, tierlists[topic.id])
            }

    private fun nameTierlist(card: TopicCardViewModel, tierlist: TierlistCard?): TopicCardViewModel = when {
        tierlist != null -> card.copy(title = tierlist.name, votes = TopicVotesViewModel(tierlist.votesFor, tierlist.votesAgainst))
        //the site names an 18+ one only to its signed-in users
        card.isCensored -> card.copy(title = context.getString(R.string.tierlist_censored))
        else -> card
    }

    override fun convertTierlists(tierlists: List<TierlistPreview>): List<TopicCardViewModel> = tierlists.map {
        val preview = previews.convertPosters(it.postersHtml)
        TopicCardViewModel(
                it.id,
                tags = listOfNotNull(convertTag(TopicType.TIERLIST)) + convertMarks(preview),
                forum = null,
                title = it.name,
                linked = null,
                preview = preview,
                votes = TopicVotesViewModel(it.votesFor, it.votesAgainst),
                author = TopicCardAuthor(it.author.id, it.author.nickname, it.author.avatar),
                createdDate = dateTimeConverter.convertDateAgoToString(it.dateCreated),
                commentsCount = it.commentsCount
        )
    }

    override fun convertCompactCards(topics: List<Topic>): List<TopicCardViewModel> =
            topics.map { convertCard(it, withForum = true, isCompact = true) }

    override fun convertNewsCards(topics: List<Topic>): List<TopicCardViewModel> = topics.map {
        TopicCardViewModel(
                it.id,
                tags = emptyList(),
                forum = null,
                title = it.title,
                linked = null,
                preview = null,
                votes = null,
                author = convertAuthor(it.user),
                createdDate = dateTimeConverter.convertDateAgoToString(it.dateCreated),
                commentsCount = it.commentsCount
        )
    }

    private fun convertCard(topic: Topic, withForum: Boolean, isCompact: Boolean = false): TopicCardViewModel {
        //a compact card needs it too: only the preview knows that a collection or a tierlist has spoilers or is 18+
        val preview = previews.convert(topic)
        val tags = listOfNotNull(convertTag(topic)) + convertMarks(preview as? TopicPreview.Posters)
        val isNamedByLinked = topic.linked != null && topic.type in NAMED_BY_LINKED

        return TopicCardViewModel(
                topic.id,
                tags,
                topic.forumName.takeIf { withForum && tags.isEmpty() },
                topic.title.takeUnless { isNamedByLinked },
                topic.linked?.let { convertCardLinked(it, isNamedByLinked, isCompact) },
                preview.takeUnless { isCompact },
                topic.critique?.let { TopicVotesViewModel(it.votesFor, it.votesAgainst) },
                convertAuthor(topic.user),
                dateTimeConverter.convertDateAgoToString(topic.dateCreated),
                topic.commentsCount,
                titleLines = if (isCompact) 1 else 2
        )
    }

    private fun convertAuthor(user: UserBrief) = TopicCardAuthor(user.id, user.nickname, user.avatar)

    /** «спойлеры» and «18+» of a collection or a tierlist. */
    private fun convertMarks(posters: TopicPreview.Posters?): List<TopicTagViewModel> = listOfNotNull(
            TopicTagViewModel(context.getString(R.string.topic_tag_spoilers), R.color.topic_spoilers)
                    .takeIf { posters?.isSpoiler == true },
            TopicTagViewModel(context.getString(R.string.topic_tag_censored), R.color.topic_censored)
                    .takeIf { posters?.isCensored == true }
    )

    //the line about the title has plain text: colour on a card is only in its tags and its preview
    private fun convertCardLinked(linked: LinkedContent, isNamedByLinked: Boolean, isCompact: Boolean): TopicCardLinkedViewModel {
        val details = when {
            linked.linkedType == Type.CLUB -> context.getString(R.string.topic_linked_club)
            !isNamedByLinked -> null
            linked is Anime -> if (isCompact) titleText.typeLabel(linked.type) else titleText.describe(linked).toString()
            linked is Manga -> if (isCompact) titleText.typeLabel(linked.type) else titleText.describe(linked).toString()
            else -> null
        }
        return TopicCardLinkedViewModel(linked.linkedType, linked.linkedId, linked.imageUrl, settings.titleName(linked), details)
    }

    /** The title block of the topic page. */
    private fun convertLinked(linked: LinkedContent?): TopicLinkedViewModel? = when (linked) {
        null -> null
        is Anime -> TopicLinkedViewModel(linked.linkedType, linked.linkedId, linked.imageUrl, settings.titleName(linked),
                line(R.string.details_type, String.format(context.getString(R.string.type_pattern_without_duration),
                        titleText.typeLabel(linked.type) ?: linked.type.type.uppercase(Locale.getDefault()), linked.episodes.unknownIfZero())),
                line(R.string.details_season, dateTimeConverter.convertAnimeSeasonToString(linked.dateAired)),
                line(R.string.details_status, context.getString(linked.status.labelRes(true))))
        is Manga -> TopicLinkedViewModel(linked.linkedType, linked.linkedId, linked.imageUrl, settings.titleName(linked),
                line(R.string.details_type, String.format(context.getString(R.string.type_pattern_manga),
                        titleText.typeLabel(linked.type).orEmpty(), linked.volumes.unknownIfZero(), linked.chapters.unknownIfZero())),
                line(R.string.details_season, dateTimeConverter.convertAnimeSeasonToString(linked.dateAired)),
                line(R.string.details_status, context.getString(linked.status.labelRes(false))))
        else -> TopicLinkedViewModel(linked.linkedType, linked.linkedId, linked.imageUrl, settings.titleName(linked))
    }

    //«Тип: TV (12 эп.)»: the label in bold
    private fun line(@StringRes label: Int, value: String): CharSequence =
            context.getString(label).toBold().append(" ").append(value)

    //what happened to the title first, else the kind of topic
    private fun convertTag(topic: Topic): TopicTagViewModel? =
            topic.event.tagViewModel(context, topic.episode)
                    ?: convertTag(topic.type)

    private fun convertTag(type: TopicType): TopicTagViewModel? =
            type.tag?.let { TopicTagViewModel(context.getString(it.text), it.color) }

    private companion object {
        /** The kinds whose title in the api is only the name of what they are about (P15-T2 Q56 a). */
        val NAMED_BY_LINKED = setOf(TopicType.NEWS_LINK_ONLY, TopicType.CRITIQUE, TopicType.CLUB, TopicType.ANIME,
                TopicType.MANGA, TopicType.RANOBE, TopicType.CHARACTER, TopicType.PERSON)
    }
}
