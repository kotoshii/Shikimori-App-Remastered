package com.gnoemes.shikimori.presentation.presenter.common.converter

import com.gnoemes.shikimori.entity.common.domain.Type
import com.gnoemes.shikimori.entity.common.presentation.richtext.LinkTarget
import com.gnoemes.shikimori.entity.common.presentation.richtext.TopicEntry
import com.gnoemes.shikimori.utils.appendHostIfNeed
import okhttp3.HttpUrl

/** What the site's addresses open in the app: the links of user-written text, and an address the user pastes. */
object SiteLinks {

    /**
     * A link by its address alone: some links carry no ids (BB_CODES.md §8), so a site page is read from its
     * path. [text] is the link's own text, which names a studio.
     */
    fun target(href: String, text: String? = null): LinkTarget? {
        val trimmed = href.trim()
        if (trimmed.isEmpty()) return null
        //the site renders `[url=mailto:…]` as `http://mailto:…` (BB_CODES.md §6)
        if (trimmed.startsWith(BROKEN_MAILTO)) return LinkTarget.Web("mailto:" + trimmed.removePrefix(BROKEN_MAILTO))
        val url = trimmed.appendHostIfNeed()
        val parsed = sitePage(url) ?: return LinkTarget.Web(url)
        val path = parsed.encodedPath()
        ENTITY_PATH.matchEntire(path)?.let { match ->
            val id = match.groupValues[2].toLongOrNull()
            if (id != null) return LinkTarget.Screen(PATH_TYPES.getValue(match.groupValues[1]), id)
        }
        (TOPIC_PATH.matchEntire(path) ?: FORUM_TOPIC_PATH.matchEntire(path) ?: CLUB_TOPIC_PATH.matchEntire(path))?.let { match ->
            match.groupValues[1].toLongOrNull()?.let { return LinkTarget.Screen(Type.TOPIC, it) }
        }
        ENTRY_TOPIC_PATHS.forEach { (pattern, entry) ->
            pattern.matchEntire(path)?.let { match ->
                match.groupValues[1].toLongOrNull()?.let { return LinkTarget.EntryTopic(entry, it, url) }
            }
        }
        TIERLIST_PATH.matchEntire(path)?.let { match ->
            match.groupValues[1].toLongOrNull()?.let { return LinkTarget.Tierlist(it, match.groupValues[2].toLongOrNull()) }
        }
        CONTEST_PATH.matchEntire(path)?.let { match ->
            match.groupValues[1].toLongOrNull()?.let { return LinkTarget.Contest(it, match.groupValues[2].ifEmpty { null }) }
        }
        COMMENT_PATH.matchEntire(path)?.let { match ->
            match.groupValues[1].toLongOrNull()?.let { return LinkTarget.Screen(Type.COMMENT, it) }
        }
        STUDIO_PATH.matchEntire(path)?.let { match ->
            //a bare address shows itself as the text, which is no name
            val name = text?.trim()?.takeIf { it.isNotEmpty() && !it.startsWith("/") && !it.contains("://") }
            match.groupValues[1].toLongOrNull()?.let { return LinkTarget.Studio(it, name) }
        }
        return LinkTarget.Web(url)
    }

    /** [url] in its parts when it is a page of the site, on any of its addresses; else null. */
    fun sitePage(url: String): HttpUrl? = HttpUrl.parse(url)?.takeIf { SHIKIMORI_HOST.matches(it.host()) }

    private val PATH_TYPES = mapOf(
            "animes" to Type.ANIME, "mangas" to Type.MANGA, "ranobe" to Type.RANOBE,
            "characters" to Type.CHARACTER, "people" to Type.PERSON, "clubs" to Type.CLUB
    )

    private val SHIKIMORI_HOST = Regex("(www\\.)?shikimori\\.(io|one|me|org)")
    //a title's, a person's or a club's own page only (a letter before the id is a DMCA prefix); of its sub-pages, a
    //critique, a review and a club's topic are topics (ENTRY_TOPIC_PATHS, CLUB_TOPIC_PATH), the rest open in the browser
    private val ENTITY_PATH = Regex("/(animes|mangas|ranobe|characters|people|clubs)/[a-z]?(\\d+)(-[^/]*)?/?")
    private val FORUM_TOPIC_PATH = Regex("/forum/(?:[^/]+/)+(\\d+)(-[^/]*)?/?")
    private val TOPIC_PATH = Regex("/topics/(\\d+)(-[^/]*)?/?")
    //a club's topic: the site shows it inside the club's page, but it is a topic (`lib/routing.rb` topic_url,
    //`Clubs::ClubTopicsController#show`). The club's pages (`/clubs/<id>/pages/<id>`) have no screen
    private val CLUB_TOPIC_PATH = Regex("/clubs/[^/]+/topics/(\\d+)(-[^/]*)?/?")
    //the pages the site builds from the entry's topic (BB_CODES.md §4); the id is the entry's, not the topic's
    private val ENTRY_TOPIC_PATHS = listOf(
            Regex("/collections/(\\d+)(-[^/]*)?/?") to TopicEntry.COLLECTION,
            Regex("/articles/(\\d+)(-[^/]*)?/?") to TopicEntry.ARTICLE,
            Regex("/(?:animes|mangas|ranobe)/[a-z]?\\d+(?:-[^/]*)?/critiques/(\\d+)/?") to TopicEntry.CRITIQUE,
            Regex("/(?:animes|mangas|ranobe)/[a-z]?\\d+(?:-[^/]*)?/reviews/(\\d+)/?") to TopicEntry.REVIEW
    )
    //its own page, or one with the board of a user, whose id comes last
    private val TIERLIST_PATH = Regex("/tierlists/(\\d+)(?:-[^/]*)?(?:/(\\d+))?/?")
    //its own page, or a round's, also with one of its matches chosen; the bracket (`/grid`) has no screen
    private val CONTEST_PATH = Regex("/contests/(\\d+)(?:-[^/]*)?(?:/rounds/(\\d+a?)(?:/match/\\d+)?)?/?")
    private val COMMENT_PATH = Regex("/comments/(\\d+)/?")
    private val STUDIO_PATH = Regex("/animes/studio/(\\d+)(-[^/]*)?/?")

    private const val BROKEN_MAILTO = "http://mailto:"
}
