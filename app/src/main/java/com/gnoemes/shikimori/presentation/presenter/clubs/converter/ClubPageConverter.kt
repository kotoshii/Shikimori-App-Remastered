package com.gnoemes.shikimori.presentation.presenter.clubs.converter

import com.gnoemes.shikimori.entity.club.domain.Club
import com.gnoemes.shikimori.entity.club.domain.ClubDetails
import com.gnoemes.shikimori.entity.club.domain.ClubPart
import com.gnoemes.shikimori.entity.club.presentation.ClubCardsRow
import com.gnoemes.shikimori.entity.club.presentation.ClubPartContent
import com.gnoemes.shikimori.entity.club.presentation.ClubPicturesRow
import com.gnoemes.shikimori.entity.club.presentation.UserClubViewModel
import com.gnoemes.shikimori.entity.comment.domain.Comment
import com.gnoemes.shikimori.entity.common.domain.ListStart
import com.gnoemes.shikimori.entity.common.presentation.AvatarTileViewModel
import com.gnoemes.shikimori.entity.manga.domain.Manga
import com.gnoemes.shikimori.entity.manga.domain.MangaType
import com.gnoemes.shikimori.entity.search.domain.CatalogSettings
import com.gnoemes.shikimori.entity.search.presentation.SearchItem
import com.gnoemes.shikimori.entity.topic.domain.Topic
import com.gnoemes.shikimori.entity.topic.domain.TopicNavigationData
import com.gnoemes.shikimori.entity.topic.presentation.TopicCardViewModel
import com.gnoemes.shikimori.entity.user.domain.UserBrief
import com.gnoemes.shikimori.presentation.presenter.search.converter.SearchViewModelConverter
import com.gnoemes.shikimori.presentation.presenter.topic.converter.CommentViewModelConverter
import com.gnoemes.shikimori.presentation.presenter.topic.converter.TopicViewModelConverter
import com.gnoemes.shikimori.utils.date.DateTimeConverter
import javax.inject.Inject

/** What stands under the titles of a club's page, and the cards of its titles in full. Some of it reads HTML: not on the main thread. */
class ClubPageConverter @Inject constructor(
        private val clubConverter: UserClubViewModelConverter,
        private val titleConverter: SearchViewModelConverter,
        private val topicConverter: TopicViewModelConverter,
        private val commentConverter: CommentViewModelConverter,
        private val dateTimeConverter: DateTimeConverter
) {

    fun convertClub(club: Club): UserClubViewModel = clubConverter.apply(listOf(club)).first()

    /** The parts that come with the club itself. */
    fun convertParts(details: ClubDetails): Map<ClubPart, ClubPartContent> = mapOf(
            ClubPart.PICTURES to ClubPartContent(
                    if (details.pictures.items.isEmpty()) emptyList() else listOf(ClubPicturesRow(details.pictures.items)),
                    details.pictures.total),
            ClubPart.ANIME to convertPosterRow(ClubPart.ANIME, details.animes),
            ClubPart.MANGA to convertPosterRow(ClubPart.MANGA, details.mangas),
            ClubPart.CHARACTERS to convertPosterRow(ClubPart.CHARACTERS, details.characters),
            ClubPart.MEMBERS to convertCards(ClubPart.MEMBERS, details.members.map { it.map(::convertMember) }) { it.id }
    )

    fun convertRanobe(ranobe: ListStart<Manga>): ClubPartContent = convertPosterRow(ClubPart.RANOBE, ranobe)

    fun convertLinkedClubs(clubs: ListStart<Club>): ClubPartContent =
            convertCards(ClubPart.CLUBS, clubs.map(clubConverter::apply)) { it.id }

    fun convertTopics(topics: ListStart<Topic>): ClubPartContent =
            ClubPartContent(topicConverter.convertClubTopics(topics.items), topics.total, pagesOf(topics.items))

    /** With a title of two lines, as the club's topics. */
    fun convertCollections(topics: List<Topic>): ClubPartContent = ClubPartContent(
            topicConverter.convertCompactCards(topics).map { it.copy(titleLines = TITLE_LINES) },
            total = null,
            topics = pagesOf(topics)
    )

    /** The newest come first, and stand last, as in the topic. How many there are is the topic's to say. */
    fun convertComments(comments: List<Comment>): ClubPartContent = ClubPartContent(commentConverter.apply(comments).asReversed(), total = null)

    /** What the page of [topic] opens with. */
    fun pageOf(topic: Topic) = TopicNavigationData(topic, topicConverter.marksOf(topic))

    private fun pagesOf(topics: List<Topic>): Map<Long, TopicNavigationData> = topics.associate { it.id to pageOf(it) }

    /** Titles or characters. */
    fun convertPosters(entries: List<Any>): List<SearchItem> = entries.flatMap(::convertPoster)

    private fun convertPosterRow(part: ClubPart, entries: ListStart<Any>): ClubPartContent =
            convertCards(part, entries.map(::convertPosters)) { it.id }

    private fun convertPoster(entry: Any): List<SearchItem> {
        val isNamedByPart = entry is Manga && entry.type in KINDS_NAMED_BY_PART
        return titleConverter.convert(listOf(entry), if (isNamedByPart) LOOK_WITHOUT_KIND else LOOK, statuses = emptyMap())
    }

    private fun convertMember(user: UserBrief) = AvatarTileViewModel(
            user.id, user.nickname.trim(), user.image.x160, dateTimeConverter.convertLastOnline(user.dateLastOnline).isOnline)

    private fun <T : Any> convertCards(part: ClubPart, cards: ListStart<T>, idOf: (T) -> Long) = ClubPartContent(
            if (cards.items.isEmpty()) emptyList() else listOf(ClubCardsRow(part, cards.items, cards.items.map(idOf))),
            cards.total
    )

    private companion object {
        const val TITLE_LINES = 2

        /** «Манга» over a row of manga says it already, «Ранобэ» over the ranobe too. */
        val KINDS_NAMED_BY_PART = setOf(MangaType.MANGA, MangaType.LIGHT_NOVEL)

        val LOOK = CatalogSettings(showStatus = false, showCount = false)
        val LOOK_WITHOUT_KIND = LOOK.copy(showType = false)
    }
}
