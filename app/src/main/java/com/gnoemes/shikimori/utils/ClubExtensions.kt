package com.gnoemes.shikimori.utils

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.entity.club.domain.ClubPart
import com.gnoemes.shikimori.entity.club.presentation.ClubTile

@get:StringRes
val ClubPart.nameRes: Int
    get() = when (this) {
        ClubPart.TOPICS -> R.string.club_topics
        ClubPart.PICTURES -> R.string.club_pictures
        ClubPart.COMMENTS -> R.string.common_comments
        ClubPart.PAGES -> R.string.club_pages
        ClubPart.ANIME -> R.string.common_anime
        ClubPart.MANGA -> R.string.common_manga
        ClubPart.RANOBE -> R.string.common_ranobe
        ClubPart.CHARACTERS -> R.string.common_characters
        ClubPart.MEMBERS -> R.string.club_members
        ClubPart.CLUBS -> R.string.common_clubs
        ClubPart.COLLECTIONS -> R.string.forum_collection
    }

/** The site's page with the whole part; [clubId]: of the club. Its own pages and its comments are only on the club's page. */
fun ClubPart.siteUrl(clubId: Long): String {
    val list = when (this) {
        ClubPart.TOPICS -> "/topics"
        ClubPart.PICTURES -> "/images"
        ClubPart.COMMENTS, ClubPart.PAGES -> ""
        ClubPart.ANIME -> "/animes"
        ClubPart.MANGA -> "/mangas"
        ClubPart.RANOBE -> "/ranobe"
        ClubPart.CHARACTERS -> "/characters"
        ClubPart.MEMBERS -> "/members"
        ClubPart.CLUBS -> "/clubs"
        ClubPart.COLLECTIONS -> "/collections"
    }
    return "/clubs/$clubId$list".appendHostIfNeed()
}

/** What a part says in its place when it did not load; null for one that comes with the club itself. */
@get:StringRes
val ClubPart.errorRes: Int?
    get() = when (this) {
        ClubPart.TOPICS -> R.string.club_topics_failed
        ClubPart.COMMENTS -> R.string.topic_comments_failed
        ClubPart.RANOBE -> R.string.club_ranobe_failed
        ClubPart.CLUBS -> R.string.club_clubs_failed
        ClubPart.COLLECTIONS -> R.string.club_collections_failed
        else -> null
    }

@get:DrawableRes
val ClubTile.iconRes: Int
    get() = when (this) {
        ClubTile.JOIN -> R.drawable.ic_group_add
        ClubTile.LEAVE -> R.drawable.ic_logout
        ClubTile.INVITE -> R.drawable.ic_add_person
        ClubTile.CREATE_TOPIC -> R.drawable.ic_plus
        ClubTile.BROADCAST -> R.drawable.ic_mail
    }

@get:StringRes
val ClubTile.nameRes: Int
    get() = when (this) {
        ClubTile.JOIN -> R.string.club_tile_join
        ClubTile.LEAVE -> R.string.club_tile_leave
        ClubTile.INVITE -> R.string.club_tile_invite
        ClubTile.CREATE_TOPIC -> R.string.topic_create
        ClubTile.BROADCAST -> R.string.club_broadcast
    }

/** The tile opens a page of the site ([siteForm]), not one of the app. */
val ClubTile.opensSite: Boolean
    get() = this != ClubTile.BROADCAST

/**
 * The page of the site that a tile opens; [clubId]: of the club. Only an admin gets the form of a new topic itself: some clubs let
 * nobody else make topics, the api does not say which, and the form answers 404 there. The club's page has the button when it may
 * be used.
 */
fun ClubTile.siteForm(clubId: Long, isAdmin: Boolean): SiteForm =
        if (this == ClubTile.CREATE_TOPIC && isAdmin) SiteForm(nameRes) {
            "/clubs/$clubId/topics/new?topic%5Bforum_id%5D=10&topic%5Blinked_id%5D=$clubId&topic%5Blinked_type%5D=Club" +
                    "&topic%5Btype%5D=Topics::ClubUserTopic&topic%5Buser_id%5D=$it"
        }
        else SiteForm(nameRes) { "/clubs/$clubId" }
