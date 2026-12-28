package com.gnoemes.shikimori.utils

import androidx.annotation.StringRes
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.entity.club.domain.ClubPart

@get:StringRes
val ClubPart.nameRes: Int
    get() = when (this) {
        ClubPart.TOPICS -> R.string.club_topics
        ClubPart.PICTURES -> R.string.club_pictures
        ClubPart.PAGES -> R.string.club_pages
        ClubPart.ANIME -> R.string.common_anime
        ClubPart.MANGA -> R.string.common_manga
        ClubPart.RANOBE -> R.string.common_ranobe
        ClubPart.CHARACTERS -> R.string.common_characters
        ClubPart.MEMBERS -> R.string.club_members
        ClubPart.CLUBS -> R.string.common_clubs
        ClubPart.COLLECTIONS -> R.string.forum_collection
    }

/** What a part says in its place when it did not load; null for one that comes with the club itself. */
@get:StringRes
val ClubPart.errorRes: Int?
    get() = when (this) {
        ClubPart.TOPICS -> R.string.club_topics_failed
        ClubPart.RANOBE -> R.string.club_ranobe_failed
        ClubPart.CLUBS -> R.string.club_clubs_failed
        ClubPart.COLLECTIONS -> R.string.club_collections_failed
        else -> null
    }
