package com.gnoemes.shikimori.data.repository.tierlist.converter

import com.gnoemes.shikimori.entity.tierlist.domain.TierlistAuthor
import com.gnoemes.shikimori.entity.tierlist.domain.TierlistPreview
import com.gnoemes.shikimori.entity.topic.domain.TierlistCard
import org.joda.time.DateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

/**
 * On real answers, 2026-12-21: `forum_tierlists_p1` is the first two cards of `/forum/tierlists/p-1.json`, the first with one
 * of its comments; `catalog_page` is four cards of `/tierlists/catalog_page`: of characters, of anime, one with spoilers and
 * an 18+ one, which only a user signed in on the site gets.
 */
class TierlistCardsConverterTest {

    private val converter = TierlistCardsConverter()

    private val page: String = fixture("forum_tierlists_p1")
    private val list: String = fixture("catalog_page")

    private fun fixture(name: String): String =
            (javaClass.getResourceAsStream("/tierlist/$name.html") ?: error("no test file"))
                    .bufferedReader(Charsets.UTF_8).readText()

    @Test
    fun `every card gives its name and votes by the topic's id`() {
        assertEquals(mapOf(
                642610L to TierlistCard("Самое ужасное аниме (по мнению общества)", 15, 5),
                651734L to TierlistCard("Самое ожидаемое аниме 2027 года", 4, 0)
        ), converter.convert(page))
    }

    @Test
    fun `past the last page there are no cards`() {
        assertEquals(emptyMap<Long, TierlistCard>(), converter.convert(null))
    }

    @Test
    fun `a card without its votes fails the page`() {
        assertThrows(IllegalStateException::class.java) { converter.convert(page.replaceFirst("votes-for", "votes")) }
    }

    // The list of all tierlists

    @Test
    fun `every card of the list is read whole`() {
        val tierlists = converter.convertList(list)
        assertEquals(listOf(1126L, 1800L, 2032L, 2944L), tierlists.map { it.id })

        with(tierlists.first()) {
            assertEquals("Поцеловать, Жениться, Убить", name)
            assertEquals(TierlistAuthor(675459, "Eraclea", "https://img.shikiimg.com/system/users/x48/675459.png?1779750061"), author)
            assertEquals(listOf(181, 20), listOf(votesFor, votesAgainst))
            assertEquals(77L, commentsCount)
            assertEquals(DateTime("2026-07-04T16:51:18.054+03:00").millis, dateCreated.millis)
        }
    }

    @Test
    fun `an author without a picture has no id`() {
        val noPicture = list.replaceFirst("https://img.shikiimg.com/system/users/x48/675459.png?1779750061",
                "https://shikimori.io/assets/globals/missing_avatar/x48.png")
        val author = converter.convertList(noPicture).first().author
        assertEquals(TierlistAuthor(null, "Eraclea", "https://shikimori.io/assets/globals/missing_avatar/x48.png"), author)
    }

    @Test
    fun `a list where nothing was found is empty`() {
        assertEquals(emptyList<TierlistPreview>(), converter.convertList("\n"))
    }

    @Test
    fun `a card of the list without one of its values fails the page`() {
        listOf("votes-for", "class=\"comments\"", "created_at", "collection-row", "itemprop=\"author\"", "class=\"poster\"").forEach { place ->
            assertThrows(place, IllegalStateException::class.java) { converter.convertList(list.replaceFirst(place, "x")) }
        }
    }
}
