package com.gnoemes.shikimori.data.repository.club

import com.gnoemes.shikimori.entity.club.domain.ClubNumbers
import com.gnoemes.shikimori.entity.club.domain.ClubNumbersPage
import com.gnoemes.shikimori.entity.common.data.SitePageResponse
import com.gnoemes.shikimori.utils.appendHostIfNeed
import org.jsoup.Jsoup
import org.jsoup.nodes.Element
import javax.inject.Inject

/**
 * Reads a page of the site's list of clubs. A club without one of its values means that the site has changed its HTML: the
 * whole page fails, never half of it. tools/check_clubs.py looks for the same places.
 */
class ClubNumbersConverter @Inject constructor() {

    fun convert(response: SitePageResponse): ClubNumbersPage {
        val page = Jsoup.parseBodyFragment(response.content.orEmpty())
        //«Избранные» and «Все клубы», only on the first page of all clubs
        val featured = if (page.select(".subheadline").size > 1) page.first(".b-clubs").clubs() else emptyMap()
        return ClubNumbersPage(
                featured,
                page.clubs() - featured.keys,
                //the first page of all clubs has it among its clubs
                isLast = response.postloader.isNullOrBlank() && page.select(".b-postloader").isEmpty()
        )
    }

    private fun Element.clubs(): Map<Long, ClubNumbers> = select(".b-club").associate { club ->
        val (members, comments) = club.select(".info .grouped .number").also { check(it.size == 2) { "${it.size} numbers in the club ${club.id()}" } }
        val owner = club.first(".info.author .b-user16 a[title]")
        club.id().toLong() to ClubNumbers(
                members.number().toInt(),
                comments.number().takeIf { it.isNotEmpty() }?.toInt(),
                owner.attr("title"),
                owner.first("img").largestPicture().appendHostIfNeed()
        )
    }

    //«5 458»
    private fun Element.number(): String = text().filterNot { it.isWhitespace() }

    //«…/x32/1.png?1595714910 2x»
    private fun Element.largestPicture(): String = attr("srcset").substringBefore(' ').ifEmpty { attr("src") }

    private fun Element.first(query: String): Element = checkNotNull(select(query).first()) { "no $query in ${tagName()} ${id()}" }
}
