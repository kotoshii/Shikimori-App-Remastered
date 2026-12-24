package com.gnoemes.shikimori.presentation.presenter.topic.converter

import com.gnoemes.shikimori.entity.common.domain.Type
import com.gnoemes.shikimori.entity.common.presentation.richtext.LinkTarget
import com.gnoemes.shikimori.presentation.presenter.common.converter.SiteLinks

/* What the topic page calls its topic, and what the topic says of its title or its club only in words or in its address. */

/** The site's names for a topic without one: «Обсуждение статьи». The api sends one now and then for a topic that has its own. */
private val KIND_NAMES = setOf("Обсуждение статьи", "Обсуждение коллекции", "Обсуждение клуба", "Обсуждение страницы", "Обсуждение тирлиста")

private val CLUB_PAGE_PATH = Regex("/clubs/(\\d+)(?:-[^/]*)?/pages/[^/]+/?")

/** What the page calls the topic; [listTitle] is what the list called it. Null when neither says anything. */
internal fun topicTitle(title: String, listTitle: String?): String? {
    val hasOwnName = title.isNotBlank() && title !in KIND_NAMES
    return (if (hasOwnName) title else listTitle?.ifBlank { null } ?: title).ifBlank { null }
}

/** The title a review is about, from the review's address: the api says it nowhere else (P15-T2 C2-4). */
internal fun reviewedTitle(reviewUrl: String): LinkTarget.Screen? =
        (SiteLinks.target(reviewUrl.substringBefore("/reviews/")) as? LinkTarget.Screen)
                ?.takeIf { it.type == Type.ANIME || it.type == Type.MANGA || it.type == Type.RANOBE }

/** The club of a club's page, from the address of the page's topic: the api links that topic to the page alone. */
internal fun pageClub(pageUrl: String): Long? =
        SiteLinks.sitePage(pageUrl)?.let { CLUB_PAGE_PATH.matchEntire(it.encodedPath()) }?.groupValues?.get(1)?.toLongOrNull()

/** «Наруто» of «Отзыв на аниме «Наруто»»; a title written another way stays whole. */
internal fun reviewedName(topicTitle: String): String =
        topicTitle.substringAfter('«', "").substringBeforeLast('»', "").ifBlank { topicTitle }
