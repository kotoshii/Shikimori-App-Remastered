package com.gnoemes.shikimori.entity.club.presentation

import com.gnoemes.shikimori.entity.anime.domain.Screenshot
import com.gnoemes.shikimori.entity.club.domain.ClubPart

/*
 * The rows of a club's page (ClubAdapter), next to the shared ones of a page made as one list.
 */

/** The top of the page. */
data class ClubHeadRow(
        val club: UserClubViewModel,
        val membersCount: Int,
        /** There is a topic where the club is discussed. */
        val hasDiscussion: Boolean,
        /** Of that topic; null until it is known. */
        val commentsCount: Long?,
        val tiles: List<ClubTile>
)

/** What the user can do from the top of the page, in the order there; all but [BROADCAST] open the site. */
enum class ClubTile {
    JOIN,
    LEAVE,
    INVITE,
    CREATE_TOPIC,

    /** Only for the club's admins. */
    BROADCAST
}

/** In the place of an empty description. */
object ClubNoDescriptionRow

/** The first of the club's pictures, four in a line. */
data class ClubPicturesRow(val pictures: List<Screenshot>)

/** The cards of a [part] side by side: titles, characters, members or clubs. [ids]: the cards' own, in their order. */
data class ClubCardsRow(val part: ClubPart, val cards: List<Any>, val ids: List<Long>)

/** What stands in the page until it loads: the top with the description, the title of a part, and its content. */
data class ClubHeadSkeletonRow(val hasTiles: Boolean)
object ClubTitleSkeletonRow
object ClubPicturesSkeletonRow
object ClubPostersSkeletonRow
object ClubAvatarsSkeletonRow
