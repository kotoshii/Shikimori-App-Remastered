package com.gnoemes.shikimori.entity.topic.domain

import com.gnoemes.shikimori.entity.forum.domain.ForumType
import java.io.Serializable

/** What a list of topics shows: a forum, or a block of the homepage in full. */
sealed class TopicListType : Serializable {

    data class Forum(val type: ForumType) : TopicListType()

    /** «Темы дня». */
    data object Hot : TopicListType()

    /** «Контент». */
    data object Content : TopicListType()
}
