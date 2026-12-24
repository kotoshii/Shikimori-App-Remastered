package com.gnoemes.shikimori.presentation.presenter.topic.converter

import com.gnoemes.shikimori.entity.common.domain.Type
import com.gnoemes.shikimori.entity.common.presentation.richtext.LinkTarget
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** What the topic page calls its topic, and what a review is about, from the api's answers of 2026-12-23. */
class TopicNamesTest {

    @Test
    fun `a topic keeps its own title`() {
        assertEquals("formative wound", topicTitle("formative wound", "Обсуждение коллекции"))
    }

    @Test
    fun `one named only by its kind takes the list's title`() {
        assertEquals("formative wound", topicTitle("Обсуждение коллекции", "formative wound"))
        assertEquals("formative wound", topicTitle("", "formative wound"))
    }

    @Test
    fun `without a better one its kind is its title`() {
        assertEquals("Обсуждение статьи", topicTitle("Обсуждение статьи", null))
        assertEquals("Обсуждение статьи", topicTitle("Обсуждение статьи", ""))
        assertNull(topicTitle("", null))
    }

    @Test
    fun `a review's address says what it is about`() {
        assertEquals(LinkTarget.Screen(Type.ANIME, 50612), reviewedTitle("https://shikimori.io/animes/50612-dr-stone-ryuusui/reviews/141933"))
        assertEquals(LinkTarget.Screen(Type.ANIME, 16201), reviewedTitle("https://shikimori.io/animes/z16201-aku-no-hana/reviews/1"))
        assertEquals(LinkTarget.Screen(Type.MANGA, 108407), reviewedTitle("https://shikimori.io/mangas/108407-kanojo-okarishimasu/reviews/2"))
        assertEquals(LinkTarget.Screen(Type.RANOBE, 9), reviewedTitle("https://shikimori.io/ranobe/9-x/reviews/3"))
        //a topic without an address of its own
        assertNull(reviewedTitle("https://shikimori.io/forum/reviews/651736"))
    }

    @Test
    fun `a club page's address says whose page it is`() {
        //topic 635083, whose `linked_id` is the page's
        assertEquals(2046L, pageClub("https://shikimori.io/clubs/2046-sobranie-kollektsiy-shikimori/pages/5640-tirlisty"))
        assertEquals(4241L, pageClub("https://shikimori.io/clubs/4241-podval-stannisa/pages/3989-x"))
        assertEquals(315L, pageClub("https://shikimori.io/clubs/315/pages/12"))
        assertNull(pageClub("https://shikimori.io/clubs/5724-initsiativnyy-klub/topics/639707-o-sebe-2"))
        assertNull(pageClub("https://shikimori.io/forum/clubs/635083"))
    }

    @Test
    fun `the name in a review's title`() {
        assertEquals("Доктор Стоун: Рюсуй", reviewedName("Отзыв на аниме «Доктор Стоун: Рюсуй»"))
        assertEquals("Аниме «в кавычках»", reviewedName("Отзыв на аниме «Аниме «в кавычках»»"))
        assertEquals("Dr. Stone: Ryuusui", reviewedName("Dr. Stone: Ryuusui"))
    }
}
