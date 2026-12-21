package com.gnoemes.shikimori.data.repository.tierlist.converter

import com.gnoemes.shikimori.entity.tierlist.domain.TierlistAuthor
import com.gnoemes.shikimori.entity.tierlist.domain.TierlistPreview
import com.gnoemes.shikimori.entity.topic.domain.TierlistCard
import org.joda.time.DateTime
import org.jsoup.Jsoup
import org.jsoup.nodes.Element
import javax.inject.Inject

/**
 * Reads the cards of the site's forum «Тирлисты» and of its list of all tierlists. A card without one of its values means
 * that the site has changed its HTML: the whole page fails, never half of it. tools/check_tierlists.py looks for the same
 * places.
 */
class TierlistCardsConverter @Inject constructor() {

    /** The names and the votes in a page of the forum, by the ids of the tierlists' topics. */
    fun convert(html: String?): Map<Long, TierlistCard> =
            Jsoup.parseBodyFragment(html.orEmpty()).select("article.b-topic").associate { article ->
                //the comments under a card have names and headers of their own, outside its .inner
                article.id().toLong() to TierlistCard(
                        article.textOf("> .inner > header a.name"),
                        article.textOf("> .inner .votes-for").toInt(),
                        article.textOf("> .inner .votes-against").toInt()
                )
            }

    /** The tierlists in a page of the list. */
    fun convertList(html: String?): List<TierlistPreview> =
            Jsoup.parseBodyFragment(html.orEmpty()).select("article.b-collection-topic").map { article ->
                val avatar = article.first("header a.poster img").attr("src")
                TierlistPreview(
                        article.id().toLong(),
                        article.textOf("header a.name"),
                        TierlistAuthor(
                                AVATAR_ID.find(avatar)?.groupValues?.get(1)?.toLong(),
                                article.first("[itemprop=author] meta[itemprop=name]").attr("content"),
                                avatar
                        ),
                        article.textOf(".votes-for").toInt(),
                        article.textOf(".votes-against").toInt(),
                        article.textOf(".b-status-line .comments").toLong(),
                        DateTime(article.first(".created_at time[datetime]").attr("datetime")),
                        article.first(".collection-row").outerHtml()
                )
            }

    private fun Element.textOf(query: String): String {
        val text = first(query).text().trim()
        check(text.isNotEmpty()) { "an empty $query in the tierlist's card ${id()}" }
        return text
    }

    private fun Element.first(query: String): Element = checkNotNull(select(query).first()) { "no $query in the tierlist's card ${id()}" }

    private companion object {
        //«/system/users/x48/675459.png?1779750061»; one for everybody without a picture is «/missing_avatar/x48.png»
        val AVATAR_ID = Regex("""/users/x\d+/(\d+)\.""")
    }
}
