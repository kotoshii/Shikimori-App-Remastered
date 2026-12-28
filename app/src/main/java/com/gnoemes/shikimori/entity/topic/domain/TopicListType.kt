package com.gnoemes.shikimori.entity.topic.domain

import com.gnoemes.shikimori.entity.forum.domain.ForumType
import java.io.Serializable

/** What a list of topics shows: a forum, or a block of the homepage or a part of a club's page in full. */
sealed class TopicListType : Serializable {

    data class Forum(val type: ForumType) : TopicListType()

    /** «Темы дня». */
    data object Hot : TopicListType()

    /** «Контент». */
    data object Content : TopicListType()

    /** A part of the page of the club [clubId]. */
    sealed class OfClub : TopicListType() {
        abstract val clubId: Long
        abstract val clubName: String
    }

    /** Those of the club and of its pages. */
    data class ClubTopics(override val clubId: Long, override val clubName: String) : OfClub()

    /** The collections that the club links to. */
    data class ClubCollections(override val clubId: Long, override val clubName: String) : OfClub()
}
