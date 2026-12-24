package com.gnoemes.shikimori.data.repository.tierlist.converter

import com.gnoemes.shikimori.entity.common.domain.Page
import com.gnoemes.shikimori.entity.common.domain.Type
import com.gnoemes.shikimori.entity.tierlist.domain.Tier
import com.gnoemes.shikimori.entity.tierlist.domain.Tierlist
import com.gnoemes.shikimori.entity.tierlist.domain.TierlistFiller
import com.gnoemes.shikimori.entity.tierlist.domain.TierlistFillers
import com.gnoemes.shikimori.entity.tierlist.domain.TierlistResult
import com.gnoemes.shikimori.entity.topic.domain.TopicMarks
import com.google.gson.JsonParser
import org.joda.time.DateTime
import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import org.jsoup.nodes.Element
import javax.inject.Inject

/**
 * Reads a tierlist's page on the site, its own (`/tierlists/<id>`) or one with a user's board (`/tierlists/<id>/<user id>`),
 * and the list of those who have filled it. A value that is not there means that the site has changed its HTML: the whole
 * page fails, never half of it. Only the date of the last edit, the results and the users can be missing on a good page.
 * tools/check_tierlists.py looks for the same places.
 */
class TierlistPageConverter @Inject constructor() {

    /** [url]: the page's own address. */
    fun convert(html: String, url: String): Tierlist {
        val page = Jsoup.parse(html, url)
        //the comments under the tierlist are topics in the markup too
        val card = page.first("article.b-collection-topic")

        val board = placeEntries(readTiers(page), readEntries(page), readSaved(page))

        return Tierlist(
                url,
                page.first("[data-faye*=/topic-]").attr("data-faye").id(TOPIC_ID),
                readName(page),
                TopicMarks(isSpoiler = card.hasTag("spoilers"), isCensored = card.hasTag("censored")),
                card.first(".votes-for").text().toInt(),
                card.first(".votes-against").text().toInt(),
                card.first(".collection-size").text().toInt(),
                card.select(".changed_at time[datetime]").first()?.let { DateTime(it.attr("datetime")) },
                readType(page),
                card.first("header a.name").attr("title").orFail("the board's user"),
                board.tiers,
                board.pool,
                page.select("a.tl-topitem").map(this::readResult),
                fillersCount = if (page.select(PAGE_FILLERS).isEmpty()) 0 else page.first(".tl-fillers .count").text().toInt(),
                fillers = page.select(PAGE_FILLERS).map(this::readFiller)
        )
    }

    /** A page of all the users who have filled a tierlist (`/tierlists/<id>/fillers`). */
    fun convertFillers(html: String): TierlistFillers {
        val list = Jsoup.parse(html).first(".tl-fillers-page")
        val fillers = list.select(".b-user a.avatar").map(this::readFiller)
        return TierlistFillers(list.first(".count").text().toInt(), Page(fillers, isLast = list.select(".pagination a[rel=next]").isEmpty()))
    }

    //the names and the posters here are the site's own: the api has both
    private fun readResult(row: Element) = TierlistResult(
            row.attr("href").id(ENTRY_ID),
            row.select(".tl-badge[data-tier]").associate { it.attr("data-tier") to it.text().toInt() }
    )

    //the page has small pictures. The one for a user without a picture is missing_avatar/x48.png
    private fun readFiller(link: Element) = TierlistFiller(
            link.attr("href").id(BOARD_USER_ID),
            link.attr("title").orFail("a user's name"),
            link.first("img").attr("src").replace(AVATAR_SIZE, "/x160")
    )

    //the heading of a page with a user's board is «Тирлист пользователя … «…»»: there the name is in the link to the tierlist
    //itself, which the tierlist's own page does not have
    private fun readName(page: Document): String {
        val link = page.select(".b-breadcrumbs a[href~=^/tierlists/\\d]").first()
        return (if (link != null) link.attr("title") else page.first("h1").text()).orFail("the name")
    }

    private fun Element.hasTag(tag: String): Boolean = select("> .inner > header .b-anime_status_tag.$tag").isNotEmpty()

    private fun readTiers(page: Document): List<Tier> = page.select("#tl-board .tl-row[data-tier]")
            .map { Tier(it.attr("data-tier"), it.first(".tl-label").text().trim(), emptyList()) }
            .also { check(it.isNotEmpty()) { "no tiers on the tierlist's page" } }

    private fun readType(page: Document): Type = when (val kind = page.script(CONTENT_TYPE)) {
        "anime" -> Type.ANIME
        "manga" -> Type.MANGA
        "ranobe" -> Type.RANOBE
        "character" -> Type.CHARACTER
        "person" -> Type.PERSON
        else -> error("a tierlist of $kind")
    }

    private fun readEntries(page: Document): List<Long> =
            page.script(ENTRY_IDS).split(",").mapNotNull { id -> id.trim().takeIf { it.isNotEmpty() }?.toLong() }

    //{"s": [52299, 40839], "pool": [38853]}; {} for a board that is not filled
    private fun readSaved(page: Document): Map<String, List<Long>> =
            JsonParser().parse(page.first("script#tl-saved-data").data()).asJsonObject.entrySet()
                    .associate { (key, ids) -> key to ids.asJsonArray.map { it.asLong } }

    private fun Document.script(value: Regex): String =
            select("script").asSequence().mapNotNull { value.find(it.data()) }.firstOrNull()?.groupValues?.get(1).orFail("$value")

    private fun Element.first(query: String): Element = checkNotNull(select(query).first()) { "no $query on the tierlist's page" }

    private fun String.id(place: Regex): Long = place.find(this)?.groupValues?.get(1).orFail("$place").toLong()

    private fun String?.orFail(what: String): String {
        check(!isNullOrBlank()) { "no $what on the tierlist's page" }
        return trim()
    }

    private companion object {
        val CONTENT_TYPE = Regex("""var CONTENT_TYPE = "(\w+)"""")
        val ENTRY_IDS = Regex("""var ITEM_IDS = \[([^\]]*)\]""")
        val TOPIC_ID = Regex("""/topic-(\d+)""")
        //a letter can stand before the id: /animes/z38000
        val ENTRY_ID = Regex("""^/[a-z]+/[a-z]?(\d+)""")
        val BOARD_USER_ID = Regex("""^/tierlists/[^/]+/(\d+)$""")
        val AVATAR_SIZE = Regex("""/x\d+(?=[/.])""")
        const val PAGE_FILLERS = ".tl-fillers .b-user a.avatar"
    }
}

internal class PlacedEntries(val tiers: List<Tier>, val pool: List<Long>)

/**
 * Puts the [entries] where the user [saved] them, as the page's own script does: each into the first tier that names it.
 * One that is no longer in the tierlist is left out, and one that the user has not placed, or that was added since, goes to
 * the pool.
 */
internal fun placeEntries(tiers: List<Tier>, entries: List<Long>, saved: Map<String, List<Long>>): PlacedEntries {
    val left = LinkedHashSet(entries)
    fun take(key: String): List<Long> = saved[key].orEmpty().filter { left.remove(it) }

    val placed = tiers.map { it.copy(entries = take(it.key)) }
    return PlacedEntries(placed, take(POOL_KEY) + left)
}

private const val POOL_KEY = "pool"
