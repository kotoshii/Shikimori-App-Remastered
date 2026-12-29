package com.gnoemes.shikimori.presentation.presenter.topic.converter

import com.gnoemes.shikimori.entity.common.domain.Type
import com.gnoemes.shikimori.entity.topic.domain.Topic
import com.gnoemes.shikimori.entity.topic.domain.TopicEvent
import com.gnoemes.shikimori.entity.topic.domain.TopicType
import com.gnoemes.shikimori.entity.user.domain.UserBrief
import com.gnoemes.shikimori.entity.user.domain.UserImage
import com.gnoemes.shikimori.utils.network.SiteAddress
import org.joda.time.DateTime
import org.joda.time.DateTimeZone
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** The buttons of a topic's author and of its club's admin, by the archived site's rules; the addresses are live ones of 2026-12-24. */
class TopicRightsTest {

    private val created = DateTime(2026, 12, 24, 12, 0, DateTimeZone.UTC)
    private val author = UserBrief(AUTHOR, "", null, UserImage(null, null, null, null, null, null, null), created, null, null, null, null, null)

    @Test
    fun `an own topic or news can be deleted within a day`() {
        for (type in listOf(TopicType.DEFAULT, TopicType.NEWS, TopicType.NEWS_LINK_ONLY)) {
            assertTrue(canDelete(topic(type), afterHours = 23))
            assertFalse(canDelete(topic(type), afterHours = 25))
        }
    }

    @Test
    fun `another user's cannot, by an admin of a club neither`() {
        for (type in listOf(TopicType.DEFAULT, TopicType.NEWS, TopicType.REVIEW, TopicType.CLUB_USER)) {
            assertFalse(canDelete(topic(type), userId = OTHER))
        }
        assertFalse(canDelete(topic(TopicType.DEFAULT), userId = OTHER, isClubAdmin = true))
    }

    @Test
    fun `in a club its admin and the author can also later, until it has 2000 comments`() {
        for (userId in listOf(AUTHOR, OTHER)) {
            val isClubAdmin = userId == OTHER
            assertTrue(canDelete(topic(TopicType.CLUB_USER, commentsCount = 1_999), userId, isClubAdmin, afterHours = 1_000))
            assertFalse(canDelete(topic(TopicType.CLUB_USER, commentsCount = 2_000), userId, isClubAdmin, afterHours = 1_000))
            assertTrue(canDelete(topic(TopicType.CLUB_USER, commentsCount = 2_000), userId, isClubAdmin, afterHours = 1))
        }
    }

    @Test
    fun `an own review can be deleted at any time`() {
        assertTrue(canDelete(topic(TopicType.REVIEW), afterHours = 10_000))
        assertFalse(canDelete(topic(TopicType.REVIEW, linkedId = null)))
    }

    @Test
    fun `the topic of an entry cannot be deleted apart from it`() {
        for (type in listOf(TopicType.CRITIQUE, TopicType.COLLECTION, TopicType.ARTICLE, TopicType.TIERLIST, TopicType.CLUB, TopicType.CLUB_PAGE)) {
            assertFalse(type.name, canDelete(topic(type), isClubAdmin = true))
        }
    }

    @Test
    fun `the author changes a topic in the app, and in a club its admin too`() {
        assertTrue(canEditTopic(topic(TopicType.DEFAULT), AUTHOR, isClubAdmin = false))
        assertFalse(canEditTopic(topic(TopicType.DEFAULT), OTHER, isClubAdmin = true))
        assertTrue(canEditTopic(topic(TopicType.CLUB_USER), AUTHOR, isClubAdmin = false))
        assertTrue(canEditTopic(topic(TopicType.CLUB_USER), OTHER, isClubAdmin = true))
        assertFalse(canEditTopic(topic(TopicType.CLUB_USER), OTHER, isClubAdmin = false))
    }

    @Test
    fun `a review is changed in the app by its author alone`() {
        assertTrue(canEditTopic(topic(TopicType.REVIEW), AUTHOR, isClubAdmin = false))
        assertFalse(canEditTopic(topic(TopicType.REVIEW), OTHER, isClubAdmin = true))
        assertFalse(canEditTopic(topic(TopicType.REVIEW, linkedId = null), AUTHOR, isClubAdmin = false))
    }

    @Test
    fun `no topic is changed both in the app and on the site`() {
        for (type in TopicType.values()) {
            assertFalse(type.name, canEditTopic(topic(type), AUTHOR, isClubAdmin = true) && topicEditPage(topic(type)) != null)
        }
    }

    @Test
    fun `each kind is changed on its own page`() {
        assertEquals("${SiteAddress.url}forum/topics/654411/edit", topicEditPage(topic(TopicType.NEWS)))
        assertEquals("${SiteAddress.url}collections/7674/edit", topicEditPage(topic(TopicType.COLLECTION, linkedId = 7674)))
        assertEquals("${SiteAddress.url}articles/507/edit", topicEditPage(topic(TopicType.ARTICLE, linkedId = 507)))
        assertEquals("${SiteAddress.url}tierlists/3320/edit", topicEditPage(topic(TopicType.TIERLIST, linkedId = 3320)))
        assertEquals(
                "https://shikimori.io/animes/52034-oshi-no-ko/critiques/2270/edit",
                topicEditPage(topic(TopicType.CRITIQUE, url = "https://shikimori.io/animes/52034-oshi-no-ko/critiques/2270"))
        )
    }

    @Test
    fun `the others have none`() {
        for (type in listOf(TopicType.DEFAULT, TopicType.CLUB_USER, TopicType.REVIEW, TopicType.ANIME)) assertNull(topicEditPage(topic(type)))
        assertNull(topicEditPage(topic(TopicType.COLLECTION, linkedId = null)))
    }

    private fun canDelete(topic: Topic, userId: Long = AUTHOR, isClubAdmin: Boolean = false, afterHours: Int = 1) =
            canDeleteTopic(topic, userId, isClubAdmin, created.plusHours(afterHours))

    private fun topic(type: TopicType, commentsCount: Long = 0, linkedId: Long? = 1, url: String = "https://shikimori.io/forum/site/654411") = Topic(
            id = 654411, title = "", description = null, descriptionHtml = null, footer = null, dateCreated = created,
            commentsCount = commentsCount, forumName = "", url = url, user = author,
            type = type, linkedType = Type.UNKNOWN, linkedId = linkedId, linked = null, critique = null,
            isViewed = true, event = TopicEvent.NONE, episode = null
    )

    private companion object {
        const val AUTHOR = 5L
        const val OTHER = 7L
    }
}
