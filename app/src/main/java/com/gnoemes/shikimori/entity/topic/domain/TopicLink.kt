package com.gnoemes.shikimori.entity.topic.domain

import com.gnoemes.shikimori.entity.common.domain.Type

/** What a topic is linked to: a title, a character or a person. The api calls the topic by its name then. */
data class TopicLink(val type: Type, val id: Long)

/** What a change of a topic does with its link. */
sealed class TopicLinkEdit {

    /** Not part of the change: a club's topic is linked to its club. */
    data object Keep : TopicLinkEdit()

    /** Null takes the link off. */
    data class Set(val link: TopicLink?) : TopicLinkEdit()
}
