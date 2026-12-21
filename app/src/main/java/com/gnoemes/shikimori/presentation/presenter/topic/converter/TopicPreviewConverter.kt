package com.gnoemes.shikimori.presentation.presenter.topic.converter

import com.gnoemes.shikimori.entity.common.presentation.richtext.Block
import com.gnoemes.shikimori.entity.common.presentation.richtext.Inline
import com.gnoemes.shikimori.entity.common.presentation.richtext.RichText
import com.gnoemes.shikimori.entity.topic.domain.Critique
import com.gnoemes.shikimori.entity.topic.domain.Topic
import com.gnoemes.shikimori.entity.topic.domain.TopicType
import com.gnoemes.shikimori.entity.topic.presentation.TopicPreview
import com.gnoemes.shikimori.presentation.presenter.common.converter.HtmlContentParser
import javax.inject.Inject

/**
 * A topic's preview for its card. But for a critique's scores, the api gives it only inside the topic's HTML, so it is
 * read from what [HtmlContentParser] makes of that; one that is not there, or looks different one day, is left out of
 * the card. Reads no more than the kind needs: a critique's text alone can be 190 thousand characters.
 */
class TopicPreviewConverter @Inject constructor(
        private val parser: HtmlContentParser
) {

    fun convert(topic: Topic): TopicPreview? = when (topic.type) {
        TopicType.NEWS, TopicType.ARTICLE -> picturePreview(parser.parse(topic.footer))
        TopicType.COLLECTION, TopicType.TIERLIST -> convertPosters(topic.descriptionHtml)
        TopicType.CONTEST_STATUS -> contestPreview(parser.parse(topic.descriptionHtml))
        TopicType.CRITIQUE -> scoresPreview(topic.critique)
        else -> null
    }

    /** [html]: the row of posters of a collection or a tierlist, or a text with it. */
    fun convertPosters(html: String?): TopicPreview.Posters? = postersPreview(parser.parse(html))
}

//the functions below are apart from the class so the unit tests can run them without the settings

/**
 * The first item of the wall under the post. The site puts the videos first and shows the same one on its home
 * page (7 of 7 topics with both, 2026-12-18).
 */
internal fun picturePreview(footer: RichText): TopicPreview.Picture? {
    val wall = footer.blocks.filterIsInstance<Block.Wall>().firstOrNull() ?: return null
    wall.videos.forEach { video -> video.thumbnail?.let { return TopicPreview.Picture(it, video.host) } }
    return wall.images.firstOrNull()?.let { TopicPreview.Picture(it.url, null) }
}

/** As on the site's cards: the first two there are (Rails `stars_limit = 2`). */
internal fun scoresPreview(critique: Critique?): TopicPreview.Scores? =
        critique?.scores?.take(2)?.takeIf { it.isNotEmpty() }?.let { TopicPreview.Scores(it) }

internal fun postersPreview(body: RichText): TopicPreview.Posters? {
    val cards = body.blocks.filterIsInstance<Block.Cards>().firstOrNull { it.cards.isNotEmpty() } ?: return null
    //«ещё +119»
    val more = cards.more?.text?.let { NUMBER.find(it) }?.value?.toIntOrNull() ?: 0
    return TopicPreview.Posters(cards.cards.map { it.poster }, more, cards.isSpoiler, cards.isCensored)
}

/**
 * The site writes a contest's facts as pairs of lines, «Число раундов:» and «8», the name first, then
 * «Победители» and the winners, «1. …», when the contest is over.
 */
internal fun contestPreview(body: RichText): TopicPreview.Contest? {
    val lines = body.lines()
    val facts = lines.takeWhile { it != WINNERS }.chunked(2)
    if (facts.any { it.size != 2 || !it[0].endsWith(':') }) return null
    val name = facts.firstOrNull { it[0] == NAME }?.get(1) ?: return null

    return TopicPreview.Contest(
            name,
            facts.filter { it[0] != NAME }.map { (fact, value) -> "$fact $value" },
            lines.dropWhile { it != WINNERS }.drop(1).map { it.replace(PLACE, "") }
    )
}

private fun RichText.lines(): List<String> = blocks.filterIsInstance<Block.Paragraph>().flatMap { paragraph ->
    val lines = mutableListOf(StringBuilder())
    paragraph.inlines.forEach { inline ->
        when (inline) {
            is Inline.LineBreak -> lines += StringBuilder()
            is Inline.Text -> lines.last().append(inline.text)
            else -> Unit
        }
    }
    lines.map { it.toString().replace('\u00A0', ' ').trim() }.filter { it.isNotEmpty() }
}

private const val NAME = "Название:"
private const val WINNERS = "Победители"
private val PLACE = Regex("^\\d+\\.\\s*")
private val NUMBER = Regex("\\d+")
