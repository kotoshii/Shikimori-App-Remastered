package com.gnoemes.shikimori.data.repository.tierlist.converter

import com.gnoemes.shikimori.entity.common.domain.Type
import com.gnoemes.shikimori.entity.tierlist.domain.Tier
import com.gnoemes.shikimori.entity.tierlist.domain.TierlistFiller
import com.gnoemes.shikimori.entity.topic.domain.TopicMarks
import org.joda.time.DateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * On real pages: `tierlist_2266_1918413` is `/tierlists/2266/1918413`, 2026-12-20, one user's board, without the
 * description, the comments and most of the results and the users; `tierlist_552_fillers` is `/tierlists/552/fillers`,
 * 2026-12-21, two of its users, the second without a picture.
 */
class TierlistPageConverterTest {

    private val converter = TierlistPageConverter()

    private val url = "https://shikimori.io/tierlists/2266-samoe-uzhasnoe-anime-po-mneniyu-obschestva/1918413"

    private val page = read("tierlist_2266_1918413")
    private val fillers = read("tierlist_552_fillers")

    private fun read(name: String): String =
            (javaClass.getResourceAsStream("/tierlist/$name.html") ?: error("no test file")).bufferedReader(Charsets.UTF_8).readText()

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
    fun `the marks are the tags of the tierlist itself`() {
        val tag = """<div class="b-anime_status_tag collection" data-text="тирлист"></div>"""
        fun marks(html: String) = converter.convert(html, url).marks

        assertEquals(TopicMarks(isSpoiler = false, isCensored = false), marks(page))
        assertEquals(TopicMarks(isSpoiler = true, isCensored = false),
                marks(page.replace(tag, "$tag<div class=\"b-anime_status_tag spoilers\" data-text=\"спойлеры\"></div>")))
        assertEquals(TopicMarks(isSpoiler = false, isCensored = true),
                marks(page.replace(tag, "$tag<div class=\"b-anime_status_tag censored\" data-text=\"18+\"></div>")))
    }

    @Test
    fun `the topic, the results and those who have filled it`() {
        val tierlist = converter.convert(page, url)

        assertEquals(642610L, tierlist.topicId)
        assertEquals(listOf(52299L, 40839L, 22319L), tierlist.results.map { it.id })
        assertEquals(listOf("s" to 167, "a" to 89, "b" to 115, "c" to 83, "d" to 60), tierlist.results.first().counts.toList())
        assertEquals(675, tierlist.fillersCount)
        assertEquals(3, tierlist.fillers.size)
        assertEquals(TierlistFiller(1918413, "Kissumosh", "https://img.shikiimg.com/system/users/x160/1918413.png?1797778639"),
                tierlist.fillers.first())
    }

    @Test
    fun `a letter before the id of a result is not a part of it`() {
        assertEquals(52299L, converter.convert(page.replace("/animes/52299\"", "/animes/z52299-solo\""), url).results.first().id)
    }

    @Test
    fun `a tierlist that nobody has filled has no results and no users`() {
        val tierlist = converter.convert(page.replace("tl-topitem\"", "x\"").replace("tl-fillers", "x"), url)

        assertTrue(tierlist.results.isEmpty())
        assertTrue(tierlist.fillers.isEmpty())
        assertEquals(0, tierlist.fillersCount)
    }

    @Test
    fun `a page of all the users who have filled it`() {
        val list = converter.convertFillers(fillers)

        assertEquals(1294, list.count)
        assertFalse(list.page.isLast)
        assertEquals(listOf(
                TierlistFiller(1574486, "K.F", "https://img.shikiimg.com/system/users/x160/1574486.png?1736524690"),
                TierlistFiller(1915854, "Chtotoktoto_ask", "https://img.shikiimg.com/assets/globals/missing_avatar/x160.png")
        ), list.page.items)
        assertTrue(converter.convertFillers(fillers.replace("rel=\"next\"", "")).page.isLast)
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
        listOf("votes-for", "collection-size", "tl-row", "tl-label", "CONTENT_TYPE", "ITEM_IDS", "tl-saved-data", "data-faye").forEach {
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
