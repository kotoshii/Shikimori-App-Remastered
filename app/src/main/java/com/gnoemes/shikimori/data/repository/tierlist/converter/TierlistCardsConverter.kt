package com.gnoemes.shikimori.data.repository.tierlist.converter

import com.gnoemes.shikimori.entity.topic.domain.TierlistCard
import org.jsoup.Jsoup
import org.jsoup.nodes.Element
import javax.inject.Inject

/**
 * Reads the names and the votes in a page of the site's forum «Тирлисты». A card without one of them means that the
 * site has changed its HTML: the whole page fails, never half of it. tools/check_tierlists.py looks for the same places.
 */
class TierlistCardsConverter @Inject constructor() {

    /** The cards by the ids of their topics. */
    fun convert(html: String?): Map<Long, TierlistCard> =
            Jsoup.parseBodyFragment(html.orEmpty()).select("article.b-topic").associate { article ->
                //the comments under a card have names and headers of their own, outside its .inner
                article.id().toLong() to TierlistCard(
                        article.textOf("> .inner > header a.name"),
                        article.textOf("> .inner .votes-for").toInt(),
                        article.textOf("> .inner .votes-against").toInt()
                )
            }

    private fun Element.textOf(query: String): String {
        val text = select(query).first()?.text()?.trim()
        check(!text.isNullOrEmpty()) { "no $query in the tierlist's card ${id()}" }
        return text
    }
}
