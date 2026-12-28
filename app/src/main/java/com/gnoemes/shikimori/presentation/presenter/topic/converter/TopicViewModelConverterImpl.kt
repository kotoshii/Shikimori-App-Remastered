package com.gnoemes.shikimori.presentation.presenter.topic.converter

import android.content.Context
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.data.local.preference.SettingsSource
import com.gnoemes.shikimori.data.local.preference.titleName
import com.gnoemes.shikimori.entity.anime.domain.Anime
import com.gnoemes.shikimori.entity.anime.domain.AnimeDetails
import com.gnoemes.shikimori.entity.common.domain.Image
import com.gnoemes.shikimori.entity.common.domain.LinkedContent
import com.gnoemes.shikimori.entity.common.domain.Type
import com.gnoemes.shikimori.entity.common.presentation.richtext.Block
import com.gnoemes.shikimori.entity.common.presentation.richtext.Card
import com.gnoemes.shikimori.entity.common.presentation.richtext.LinkTarget
import com.gnoemes.shikimori.entity.common.presentation.richtext.RichText
import com.gnoemes.shikimori.entity.manga.domain.Manga
import com.gnoemes.shikimori.entity.manga.domain.MangaDetails
import com.gnoemes.shikimori.entity.review.domain.ReviewOpinion
import com.gnoemes.shikimori.entity.search.presentation.PosterNote
import com.gnoemes.shikimori.entity.search.presentation.SearchItem
import com.gnoemes.shikimori.entity.tierlist.domain.TierlistPreview
import com.gnoemes.shikimori.entity.topic.domain.CritiqueScore
import com.gnoemes.shikimori.entity.topic.domain.TierlistCard
import com.gnoemes.shikimori.entity.topic.domain.Topic
import com.gnoemes.shikimori.entity.topic.domain.TopicMarks
import com.gnoemes.shikimori.entity.topic.domain.TopicType
import com.gnoemes.shikimori.entity.topic.presentation.TopicCardAuthor
import com.gnoemes.shikimori.entity.topic.presentation.TopicCardLinkedViewModel
import com.gnoemes.shikimori.entity.topic.presentation.TopicCardViewModel
import com.gnoemes.shikimori.entity.topic.presentation.TopicGroup
import com.gnoemes.shikimori.entity.topic.presentation.TopicGroupsRow
import com.gnoemes.shikimori.entity.topic.presentation.TopicLinkedRow
import com.gnoemes.shikimori.entity.topic.presentation.TopicLinkedSkeletonRow
import com.gnoemes.shikimori.entity.topic.presentation.TopicOpenSiteRow
import com.gnoemes.shikimori.entity.topic.presentation.TopicOpenTierlistRow
import com.gnoemes.shikimori.entity.topic.presentation.TopicPostEndRow
import com.gnoemes.shikimori.entity.topic.presentation.TopicPostPartRow
import com.gnoemes.shikimori.entity.topic.presentation.TopicPreview
import com.gnoemes.shikimori.entity.topic.presentation.TopicScoresRow
import com.gnoemes.shikimori.entity.topic.presentation.TopicTagViewModel
import com.gnoemes.shikimori.entity.topic.presentation.TopicTagsRow
import com.gnoemes.shikimori.entity.topic.presentation.TopicTitleRow
import com.gnoemes.shikimori.entity.topic.presentation.TopicUserViewModel
import com.gnoemes.shikimori.entity.topic.presentation.TopicViewModel
import com.gnoemes.shikimori.entity.topic.presentation.TopicVotesRow
import com.gnoemes.shikimori.entity.topic.presentation.TopicVotesSkeletonRow
import com.gnoemes.shikimori.entity.topic.presentation.TopicVotesViewModel
import com.gnoemes.shikimori.entity.user.domain.UserBrief
import com.gnoemes.shikimori.presentation.presenter.common.converter.HtmlContentParser
import com.gnoemes.shikimori.presentation.presenter.common.converter.TitleTextConverter
import com.gnoemes.shikimori.utils.date.DateTimeConverter
import com.gnoemes.shikimori.utils.tag
import com.gnoemes.shikimori.utils.tagViewModel
import com.gnoemes.shikimori.utils.tags
import com.gnoemes.shikimori.utils.toViewModel
import javax.inject.Inject

class TopicViewModelConverterImpl @Inject constructor(
        private val context: Context,
        private val dateTimeConverter: DateTimeConverter,
        private val parser: HtmlContentParser,
        private val settings: SettingsSource,
        private val titleText: TitleTextConverter,
        private val previews: TopicPreviewConverter
) : TopicViewModelConverter {

    override val ignoredTag: TopicTagViewModel
        get() = TopicTagViewModel(context.getString(R.string.topic_tag_ignored), R.color.topic_ignored)

    override fun convertOpinion(opinion: ReviewOpinion): TopicTagViewModel = opinion.tag.toViewModel(context)

    override fun convertMarks(marks: TopicMarks?): List<TopicTagViewModel> = marks?.tags.orEmpty().map { it.toViewModel(context) }

    override fun marksOf(topic: Topic): TopicMarks? = when (topic.type) {
        TopicType.COLLECTION, TopicType.TIERLIST -> (previews.convert(topic) as? TopicPreview.Posters)?.marks
        else -> null
    }

    override fun convertTopic(topic: Topic, listTitle: String?): TopicViewModel {
        val isReview = topic.type == TopicType.REVIEW
        val reviewed = reviewedTitle(topic)
        val rows = ArrayList<Any>()

        rows.add(TopicUserViewModel(topic.user, dateTimeConverter.convertPostTime(topic.dateCreated)))

        val tags = listOfNotNull(convertTag(topic))
        val ownTags = topic.tags.orEmpty().filter { it.isNotBlank() }
        if (tags.isNotEmpty() || ownTags.isNotEmpty()) rows.add(TopicTagsRow(tags, ownTags, isOpinionLoading = isReview))

        if (!isNamedByLinked(topic) && reviewed == null) {
            topicTitle(topic.title, listTitle)?.let { rows.add(TopicTitleRow(it)) }
        }
        if (reviewed != null) rows.add(TopicLinkedSkeletonRow)
        else topic.linked?.let { rows.add(TopicLinkedRow(convertPageLinked(it))) }

        val scores = topic.critique?.scores.orEmpty()
        if (scores.isNotEmpty()) {
            val (overall, others) = scores.partition { it.kind == CritiqueScore.Kind.OVERALL }
            rows.add(TopicScoresRow(overall.firstOrNull()?.value, others))
        }
        topic.critique?.let { rows.add(TopicVotesRow(TopicVotesViewModel(it.votesFor, it.votesAgainst))) }
        if (isReview) rows.add(TopicVotesSkeletonRow)
        if (topic.type == TopicType.COLLECTION) rows.add(TopicOpenSiteRow)
        if (topic.type == TopicType.TIERLIST && topic.linkedId != null) rows.add(TopicOpenTierlistRow)

        addText(rows, topic, hasScores = scores.isNotEmpty())
        rows.add(TopicPostEndRow(gapUnder(rows.last(), TEXT_GAP_DP)))

        return TopicViewModel(topic.id, rows, topic.commentsCount, reviewed)
    }

    /** The post, and the image and video wall the api cuts from its end (BB_CODES.md §5). */
    private fun addText(rows: MutableList<Any>, topic: Topic, hasScores: Boolean) {
        val body = parser.parse(topic.descriptionHtml, topic.url).blocks
                //the site puts a critique's scores into its text too
                .filterNot { hasScores && it is Block.Ratings }
        val text = RichText(body + parser.parse(topic.footer, topic.url).blocks)
        val isCollection = topic.type == TopicType.COLLECTION
        //one group needs no tabs: its name stands over its posters
        val groups = if (isCollection) collectionGroups(text.blocks).takeIf { it.size > 1 }.orEmpty() else emptyList()
        val inTabs = groups.flatMapTo(HashSet()) { listOfNotNull(it.nameIndex, it.cardsIndex) }

        text.blocks.forEachIndexed { index, block ->
            if (index in inTabs) {
                if (rows.none { it is TopicGroupsRow }) {
                    rows.add(TopicGroupsRow(groups.map { convertGroup(text, it) }, 0, gapUnder(rows.last(), TEXT_GAP_DP)))
                }
                return@forEachIndexed
            }
            if (isCollection && block is Block.Cards) {
                block.cards.mapNotNullTo(rows) { convertPoster(it) }
                return@forEachIndexed
            }
            val gap = when {
                index == 0 || (isCollection && block is Block.Heading) -> gapUnder(rows.last(), TEXT_GAP_DP)
                index == body.size -> WALL_GAP_DP
                else -> null
            }
            rows.add(TopicPostPartRow(text, index, gap))
        }
    }

    /** [gapDp] to what is drawn: some rows have empty space of their own at the bottom. */
    private fun gapUnder(row: Any, gapDp: Int): Int = when (row) {
        //a chip is drawn 32 dp high in its 48
        is TopicVotesRow, is TopicVotesSkeletonRow, is TopicOpenSiteRow, is TopicOpenTierlistRow -> gapDp - 8
        //the posters of a group follow its tabs
        is SearchItem, is TopicGroupsRow -> gapDp - 4
        else -> gapDp
    }

    /** The tab cuts a long name, so the whole name stands over the posters. */
    private fun convertGroup(text: RichText, group: CollectionGroup): TopicGroup {
        val name = group.nameIndex?.let { TopicPostPartRow(text, it, TEXT_GAP_DP) }
        return TopicGroup(
                group.name.ifEmpty { context.getString(R.string.collection_no_group) },
                listOfNotNull(name) + group.cards.mapNotNull { convertPoster(it) }
        )
    }

    //the kind («Манга») is no longer in the site's cards (2,665 of 2,665 had none, 2026-12-23)
    private fun convertPoster(card: Card): SearchItem? {
        val target = card.target as? LinkTarget.Screen ?: return null
        return SearchItem(
                target.id,
                target.type,
                Image(card.poster, null, null, null),
                card.title,
                typeText = null,
                //an empty line keeps the cards of a row the same height; characters and people have no line
                description = if (target.type == Type.CHARACTER || target.type == Type.PERSON) null else card.year?.toString().orEmpty(),
                score = null,
                status = null,
                note = card.note?.let { PosterNote(it, hasPicture = it.contains(PICTURE_CLASS)) }
        )
    }

    private fun reviewedTitle(topic: Topic): LinkTarget.Screen? =
            if (topic.type == TopicType.REVIEW) reviewedTitle(topic.url) else null

    override fun convertReviewed(anime: AnimeDetails): TopicLinkedRow = TopicLinkedRow(convertPageLinked(Anime(
            anime.id, anime.name, anime.nameRu, anime.image, anime.url, anime.type, anime.score, anime.status,
            anime.episodes, anime.episodesAired, anime.dateAired, anime.dateReleased
    )))

    override fun convertReviewed(manga: MangaDetails): TopicLinkedRow = TopicLinkedRow(convertPageLinked(Manga(
            manga.id, manga.name, manga.nameRu, manga.image, manga.url, manga.type, manga.score, manga.status,
            manga.volumes, manga.chapters, manga.dateAired, manga.dateReleased
    )))

    override fun convertReviewedName(topic: Topic, type: Type): TopicLinkedRow =
            TopicLinkedRow(TopicCardLinkedViewModel(type, null, null, reviewedName(topic.title), null))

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
                tags = listOfNotNull(convertTag(TopicType.TIERLIST)) + convertMarks(preview?.marks),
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

    override fun convertClubTopics(topics: List<Topic>): List<TopicCardViewModel> = topics.map { topic ->
        convertTitleCard(topic, forum = context.getString(R.string.topic_club_page).takeIf { topic.type == TopicType.CLUB_PAGE })
    }

    override fun convertNewsCards(topics: List<Topic>): List<TopicCardViewModel> =
            topics.map { convertTitleCard(it, forum = null) }

    private fun convertTitleCard(topic: Topic, forum: String?) = TopicCardViewModel(
            topic.id,
            tags = emptyList(),
            forum = forum,
            title = topic.title,
            linked = null,
            preview = null,
            votes = null,
            author = convertAuthor(topic.user),
            createdDate = dateTimeConverter.convertDateAgoToString(topic.dateCreated),
            commentsCount = topic.commentsCount
    )

    private fun convertCard(topic: Topic, withForum: Boolean, isCompact: Boolean = false): TopicCardViewModel {
        //a compact card needs it too: only the preview knows that a collection or a tierlist has spoilers or is 18+
        val preview = previews.convert(topic)
        val tags = listOfNotNull(convertTag(topic)) + convertMarks((preview as? TopicPreview.Posters)?.marks)
        val isNamedByLinked = isNamedByLinked(topic)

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

    private fun isNamedByLinked(topic: Topic) = topic.linked != null && topic.type in NAMED_BY_LINKED

    private fun convertAuthor(user: UserBrief) = TopicCardAuthor(user.id, user.nickname, user.avatar)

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

    /** What the topic is about, on its page: a title has its facts and its score. */
    private fun convertPageLinked(linked: LinkedContent): TopicCardLinkedViewModel {
        val parts = TitleTextConverter.Parts(score = true)
        val details = when {
            linked.linkedType == Type.CLUB -> context.getString(R.string.topic_linked_club)
            linked is Anime -> titleText.describe(linked, parts).toString()
            linked is Manga -> titleText.describe(linked, parts).toString()
            else -> null
        }
        return TopicCardLinkedViewModel(linked.linkedType, linked.linkedId, linked.imageUrl, settings.titleName(linked), details)
    }

    //what happened to the title first, else the kind of topic
    private fun convertTag(topic: Topic): TopicTagViewModel? =
            topic.event.tagViewModel(context, topic.episode)
                    ?: convertTag(topic.type)

    private fun convertTag(type: TopicType): TopicTagViewModel? =
            type.tag?.toViewModel(context)

    private companion object {
        /** The kinds whose title in the api is only the name of what they are about (P15-T2 Q56 a). */
        val NAMED_BY_LINKED = setOf(TopicType.NEWS_LINK_ONLY, TopicType.CRITIQUE, TopicType.CLUB, TopicType.ANIME,
                TopicType.MANGA, TopicType.RANOBE, TopicType.CHARACTER, TopicType.PERSON)

        const val TEXT_GAP_DP = 16
        const val WALL_GAP_DP = 12

        /** In a note's HTML; a smiley is an `<img>` too, but no picture. */
        const val PICTURE_CLASS = "b-image"
    }
}
