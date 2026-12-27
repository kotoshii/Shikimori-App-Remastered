package com.gnoemes.shikimori.data.repository.club

import com.gnoemes.shikimori.entity.club.domain.ClubNumbers
import com.gnoemes.shikimori.entity.common.data.SitePageResponse
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * On real answers, 2026-12-27: `clubs_p1` is the first two of the featured clubs and of the list in `/clubs/p-1.json`,
 * `clubs_p2` the first two clubs of `/clubs/p-2.json`.
 */
class ClubNumbersConverterTest {

    private val converter = ClubNumbersConverter()

    private val firstPage = fixture("clubs_p1")
    private val laterPage = fixture("clubs_p2")

    private fun fixture(name: String): String =
            (javaClass.getResourceAsStream("/club/$name.html") ?: error("no test file"))
                    .bufferedReader(Charsets.UTF_8).readText()

    private fun convert(html: String?, postloader: String? = null) = converter.convert(SitePageResponse(html, postloader))

    @Test
    fun `the first page has the featured clubs apart from the list`() {
        val page = convert(firstPage)
        assertEquals(listOf(1093L, 2046L), page.featured.keys.toList())
        assertEquals(listOf(4241L, 5842L), page.listed.keys.toList())
        assertEquals(ClubNumbers(842, 5458, "morr", "https://img.shikiimg.com/system/users/x32/1.png?1595714910"), page.featured[1093L])
        assertEquals(ClubNumbers(115, 236632, "Stannis", "https://img.shikiimg.com/system/users/x32/292471.png?1517050178"), page.listed[4241L])
    }

    @Test
    fun `the first page says inside its content that there are more`() {
        assertFalse(convert(firstPage).isLast)
    }

    @Test
    fun `a later page has only the list and says apart from it that there are more`() {
        val page = convert(laterPage, "<div class=\"b-postloader collapsed\"></div>")
        assertTrue(page.featured.isEmpty())
        assertEquals(listOf(3197L, 1514L), page.listed.keys.toList())
        assertFalse(page.isLast)
    }

    @Test
    fun `a page with nothing after it is the last one`() {
        assertTrue(convert(laterPage).isLast)
    }

    @Test
    fun `past the last page and with nothing found there are no clubs`() {
        listOf("", null).forEach {
            val page = convert(it)
            assertTrue(page.listed.isEmpty() && page.featured.isEmpty() && page.isLast)
        }
    }

    @Test
    fun `a club whose comments the site leaves out keeps the rest`() {
        val page = convert(laterPage.replaceFirst("<span class=\"number\">45</span>", "<span class=\"number\"></span>"))
        assertNull(page.listed.getValue(3197).comments)
        assertEquals(28, page.listed.getValue(3197).members)
    }

    @Test
    fun `a club without its members or its owner fails the page`() {
        listOf(
                laterPage.replaceFirst("<span class=\"number\">28</span>", "<span class=\"number\"></span>"),
                laterPage.replaceFirst("class=\"number\"", "class=\"count\""),
                laterPage.replaceFirst("b-user16", "b-user")
        ).forEach { html ->
            assertTrue(html != laterPage)
            assertThrows(RuntimeException::class.java) { convert(html) }
        }
    }
}
