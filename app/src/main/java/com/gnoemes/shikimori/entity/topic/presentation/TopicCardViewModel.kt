package com.gnoemes.shikimori.entity.topic.presentation

import androidx.annotation.ColorRes
import com.gnoemes.shikimori.entity.common.domain.Type
import com.gnoemes.shikimori.entity.topic.domain.Topic
import com.gnoemes.shikimori.entity.topic.domain.TopicMarks
import com.gnoemes.shikimori.entity.topic.domain.TopicType

/**
 * A topic in a list: the design system's TopicCard, the same for every kind of topic. Each part is shown only when the
 * topic has it. A tierlist in the site's list of them is one too, with [id] its own.
 */
data class TopicCardViewModel(
        val id: Long,
        val tags: List<TopicTagViewModel>,
        /** Only in a list of several forums, for a topic without a tag; on a club's page, for the topic of one of its pages. */
        val forum: String?,
        /** Null when the topic is named only by what it is about: [linked] stands in its place. */
        val title: String?,
        val linked: TopicCardLinkedViewModel?,
        val preview: TopicPreview?,
        /** Only of a critique, and of a tierlist in its own lists. */
        val votes: TopicVotesViewModel?,
        val author: TopicCardAuthor,
        val createdDate: String,
        val commentsCount: Long,
        val titleLines: Int = 2,
        /** Of a contest's card that opens the contest and not its topic ([openingContests]). */
        val contestId: Long? = null
) {
    /** Of a collection or a tierlist; a compact card has no preview to know them from. */
    val marks: TopicMarks?
        get() = (preview as? TopicPreview.Posters)?.marks

    val isCensored: Boolean
        get() = marks?.isCensored == true
}

/**
 * For «Контент», where a contest itself is meant and not what is said of it: its card opens the contest, which has a way to its
 * topic. [topics]: those of the cards, in the same order.
 */
fun List<TopicCardViewModel>.openingContests(topics: List<Topic>): List<TopicCardViewModel> = zip(topics) { card, topic ->
    if (topic.type == TopicType.CONTEST) card.copy(contestId = topic.linkedId) else card
}

/** [id] is null when only the nickname is known (`TierlistAuthor`). */
data class TopicCardAuthor(val id: Long?, val nickname: String, val avatar: String?)

/** «новость», «12 эпизод», «спойлеры»… */
data class TopicTagViewModel(val text: String, @ColorRes val color: Int)

/**
 * What a topic is about; [details] is its second text: «2026  •  TV Сериал  •  19 эп.», «Клуб». [id] is null when only the
 * name is known, and then a tap does nothing.
 */
data class TopicCardLinkedViewModel(
        val type: Type,
        val id: Long?,
        val imageUrl: String?,
        val name: String,
        val details: String?
)

data class TopicVotesViewModel(val up: Int, val down: Int)
