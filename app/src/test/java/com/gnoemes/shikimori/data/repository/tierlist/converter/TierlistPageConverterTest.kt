package com.gnoemes.shikimori.data.repository.tierlist.converter

import com.gnoemes.shikimori.entity.common.domain.Type
import com.gnoemes.shikimori.entity.tierlist.domain.Tier
import org.joda.time.DateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * On a real page: `tierlist_2266_1918413` is `/tierlists/2266/1918413`, 2026-12-20, one user's board, without the
 * description, the comments and most of the results and the users.
 */
class TierlistPageConverterTest {

    private val converter = TierlistPageConverter()

    private val url = "https://shikimori.io/tierlists/2266-samoe-uzhasnoe-anime-po-mneniyu-obschestva/1918413"

    private val page: String =
            (javaClass.getResourceAsStream("/tierlist/tierlist_2266_1918413.html") ?: error("no test file"))
                    .bufferedReader(Charsets.UTF_8).readText()

    private val saved = Regex("""(<script id="tl-saved-data"[^>]*>).*?(</script>)""")

    @Test
    fun `the head of the page`() {
        val tierlist = converter.convert(page, url)

        assertEquals(url, tierlist.url)
        assertEquals("Самое ужасное аниме (по мнению общества)", tierlist.name)
        assertEquals("Kissumosh", tierlist.nickname)
        assertEquals(15, tierlist.votesFor)
        assertEquals(5, tierlist.votesAgainst)
        assertEquals(49, tierlist.entriesCount)
        assertEquals(Type.ANIME, tierlist.type)
        assertEquals(DateTime("2026-12-03T00:22:30.933+03:00").millis, tierlist.editedAt?.millis)
    }

    @Test
    fun `the user's board, its tiers in the author's order`() {
        val tierlist = converter.convert(page, url)

        assertTrue(tierlist.isFilled)
        assertEquals(listOf("s", "a", "b", "c", "d"), tierlist.tiers.map { it.key })
        assertEquals("Да, это ужас!", tierlist.tiers.first().name)
        assertEquals(listOf(52299L, 40839L, 39535L, 49596L, 31478L, 37430L, 34566L, 35849L, 35507L), tierlist.tiers.first().entries)
        assertEquals(17, tierlist.pool.size)
        assertEquals(49, tierlist.entries.toSet().size)
    }

    @Test
    fun `a board that is not filled has everything in the pool`() {
        val tierlist = converter.convert(page.replace(saved, "$1{}$2"), url)

        assertFalse(tierlist.isFilled)
        assertEquals(5, tierlist.tiers.size)
        assertEquals(49, tierlist.pool.size)
        assertEquals(52299L, tierlist.pool.first())
    }

    @Test
    fun `a page without a user's board has the name in its heading`() {
        val links = Regex("""<div class="b-breadcrumbs".*?</div>""", RegexOption.DOT_MATCHES_ALL)
        val own = page.replace(links, "").replace(Regex("<h1>.*?</h1>"), "<h1>Работы &lt;ver.РАНОБЭ&gt;</h1>")

        assertEquals("Работы <ver.РАНОБЭ>", converter.convert(own, url).name)
    }

    @Test
    fun `a tierlist that was never edited has no date of it`() {
        assertNull(converter.convert(page.replace("changed_at", "x"), url).editedAt)
    }

    @Test
    fun `a page without a value the app needs fails whole`() {
        listOf("votes-for", "collection-size", "tl-row", "tl-label", "CONTENT_TYPE", "ITEM_IDS", "tl-saved-data").forEach {
            assertThrows(it, IllegalStateException::class.java) { converter.convert(page.replace(it, "x"), url) }
        }
    }

    @Test
    fun `an entry goes to the first tier that names it, and to the pool when none does`() {
        val tiers = listOf(Tier("s", "S", emptyList()), Tier("a", "A", emptyList()))
        //1 is named twice, 9 has left the tierlist, 4 was added since, 5 is in a tier that is gone
        val placed = placeEntries(tiers, listOf(1, 2, 3, 4, 5), mapOf("s" to listOf(2L, 1L, 9L), "a" to listOf(1L), "x" to listOf(5L), "pool" to listOf(3L)))

        assertEquals(listOf(listOf(2L, 1L), emptyList()), placed.tiers.map { it.entries })
        assertEquals(listOf(3L, 4L, 5L), placed.pool)
    }
}
