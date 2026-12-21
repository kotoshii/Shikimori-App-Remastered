package com.gnoemes.shikimori.data.repository.tierlist.converter

import com.gnoemes.shikimori.entity.topic.domain.TierlistCard
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

/**
 * On a real answer: `forum_tierlists_p1` is the first two cards of `/forum/tierlists/p-1.json`, 2026-12-21, the first with
 * one of its comments.
 */
class TierlistCardsConverterTest {

    private val converter = TierlistCardsConverter()

    private val page: String =
            (javaClass.getResourceAsStream("/tierlist/forum_tierlists_p1.html") ?: error("no test file"))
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
}
