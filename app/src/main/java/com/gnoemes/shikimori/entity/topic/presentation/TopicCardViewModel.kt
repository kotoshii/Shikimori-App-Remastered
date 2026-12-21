package com.gnoemes.shikimori.entity.topic.presentation

import androidx.annotation.ColorRes
import com.gnoemes.shikimori.entity.common.domain.Type
import com.gnoemes.shikimori.entity.user.domain.UserBrief

/**
 * A topic in a list: the design system's TopicCard, the same for every kind of topic. Each part is shown only when the
 * topic has it.
 */
data class TopicCardViewModel(
        val id: Long,
        val tags: List<TopicTagViewModel>,
        /** Only in a list of several forums, for a topic without a tag. */
        val forum: String?,
        /** Null when the topic is named only by what it is about: [linked] stands in its place. */
        val title: String?,
        val linked: TopicCardLinkedViewModel?,
        val preview: TopicPreview?,
        /** Only of a critique, and of a tierlist in its own forum. */
        val votes: TopicVotesViewModel?,
        val user: UserBrief,
        val createdDate: String,
        val commentsCount: Long,
        val titleLines: Int = 2
) {
    /** Only a collection or a tierlist says so. */
    val isCensored: Boolean
        get() = (preview as? TopicPreview.Posters)?.isCensored == true
}

/** «новость», «12 эпизод», «спойлеры»… */
data class TopicTagViewModel(val text: String, @ColorRes val color: Int)

/** What a card's topic is about; [details] is its second text: «2026  •  TV Сериал  •  19 эп.», «Клуб». */
data class TopicCardLinkedViewModel(
        val type: Type,
        val id: Long,
        val imageUrl: String?,
        val name: String,
        val details: String?
)

data class TopicVotesViewModel(val up: Int, val down: Int)
