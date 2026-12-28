package com.gnoemes.shikimori.presentation.presenter.topic.converter

import com.gnoemes.shikimori.entity.anime.domain.AnimeDetails
import com.gnoemes.shikimori.entity.common.domain.Type
import com.gnoemes.shikimori.entity.manga.domain.MangaDetails
import com.gnoemes.shikimori.entity.review.domain.ReviewOpinion
import com.gnoemes.shikimori.entity.tierlist.domain.TierlistPreview
import com.gnoemes.shikimori.entity.topic.domain.TierlistCard
import com.gnoemes.shikimori.entity.topic.domain.Topic
import com.gnoemes.shikimori.entity.topic.domain.TopicMarks
import com.gnoemes.shikimori.entity.topic.presentation.TopicCardViewModel
import com.gnoemes.shikimori.entity.topic.presentation.TopicTagViewModel
import com.gnoemes.shikimori.entity.topic.presentation.TopicLinkedRow
import com.gnoemes.shikimori.entity.topic.presentation.TopicViewModel

/** All read HTML, but for [convertNewsCards] and [convertClubTopics]: not on the main thread. */
interface TopicViewModelConverter {

    /** «в игноре», after a topic's other tags. */
    val ignoredTag: TopicTagViewModel

    /** «положительный»…, after «отзыв». */
    fun convertOpinion(opinion: ReviewOpinion): TopicTagViewModel

    /** «спойлеры» and «18+», after the kind. */
    fun convertMarks(marks: TopicMarks?): List<TopicTagViewModel>

    /** The marks of a collection or a tierlist, from the [topic] of a list: the topic's own answer does not have them. */
    fun marksOf(topic: Topic): TopicMarks?

    /**
     * The topic page's post, with the wall the api sends apart (`html_footer`). [listTitle]: what the list called it, for a
     * topic that its own answer names only by its kind.
     */
    fun convertTopic(topic: Topic, listTitle: String?): TopicViewModel

    /** What a review is about, once it is loaded ([TopicViewModel.reviewed]). */
    fun convertReviewed(anime: AnimeDetails): TopicLinkedRow

    fun convertReviewed(manga: MangaDetails): TopicLinkedRow

    /** The same when it does not load: its name from the review's title, and nothing to open. */
    fun convertReviewedName(topic: Topic, type: Type): TopicLinkedRow

    /**
     * A list's cards. [withForum]: the list mixes forums, so a topic without a tag shows its forum. [tierlists]: what the
     * tierlists among the topics are called, by the topics' ids, for a list that knows it. One that is not there keeps the
     * topic's own title, an 18+ one is «Тирлист 18+».
     */
    fun convertCards(topics: List<Topic>, withForum: Boolean, tierlists: Map<Long, TierlistCard>? = null): List<TopicCardViewModel>

    /** The site's list of tierlists: the same cards, with the tierlists' own ids. */
    fun convertTierlists(tierlists: List<TierlistPreview>): List<TopicCardViewModel>

    /** Compact cards for a block of a page: a title of one line, no preview, and what the topic is about in one line. */
    fun convertCompactCards(topics: List<Topic>): List<TopicCardViewModel>

    /**
     * The topics of one club, on its page and in full: the title in up to two lines, and nothing of the club itself. The topic of one
     * of the club's pages says so, for a page and a topic can have one name.
     */
    fun convertClubTopics(topics: List<Topic>): List<TopicCardViewModel>

    /** Compact cards for a block of news only: the title, without the tag and the linked title it repeats. */
    fun convertNewsCards(topics: List<Topic>): List<TopicCardViewModel>
}
