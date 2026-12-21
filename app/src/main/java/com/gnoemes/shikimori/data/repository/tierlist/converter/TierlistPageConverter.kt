package com.gnoemes.shikimori.data.repository.tierlist.converter

import com.gnoemes.shikimori.entity.common.domain.Type
import com.gnoemes.shikimori.entity.tierlist.domain.Tier
import com.gnoemes.shikimori.entity.tierlist.domain.Tierlist
import com.google.gson.JsonParser
import org.joda.time.DateTime
import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import org.jsoup.nodes.Element
import javax.inject.Inject

/**
 * Reads a tierlist's page on the site, one with a user's board (`/tierlists/<id>/<user id>`). A value that is not there
 * means that the site has changed its HTML: the whole page fails, never half of it. Only the date of the last edit can be
 * missing on a good page.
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
                readName(page),
                card.first(".votes-for").text().toInt(),
                card.first(".votes-against").text().toInt(),
                card.first(".collection-size").text().toInt(),
                card.select(".changed_at time[datetime]").first()?.let { DateTime(it.attr("datetime")) },
                readType(page),
                card.first("header a.name").attr("title").orFail("the board's user"),
                board.tiers,
                board.pool
        )
    }

    //the heading of a page with a user's board is «Тирлист пользователя … «…»»: there the name is in the link to the tierlist
    //itself, which the tierlist's own page does not have
    private fun readName(page: Document): String {
        val link = page.select(".b-breadcrumbs a[href~=^/tierlists/\\d]").first()
        return (if (link != null) link.attr("title") else page.first("h1").text()).orFail("the name")
    }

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

    private fun String?.orFail(what: String): String {
        check(!isNullOrBlank()) { "no $what on the tierlist's page" }
        return trim()
    }

    private companion object {
        val CONTENT_TYPE = Regex("""var CONTENT_TYPE = "(\w+)"""")
        val ENTRY_IDS = Regex("""var ITEM_IDS = \[([^\]]*)\]""")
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
