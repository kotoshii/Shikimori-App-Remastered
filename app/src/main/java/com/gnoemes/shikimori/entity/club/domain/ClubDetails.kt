package com.gnoemes.shikimori.entity.club.domain

import com.gnoemes.shikimori.entity.anime.domain.Anime
import com.gnoemes.shikimori.entity.anime.domain.Screenshot
import com.gnoemes.shikimori.entity.common.domain.ListStart
import com.gnoemes.shikimori.entity.manga.domain.Manga
import com.gnoemes.shikimori.entity.roles.domain.Character
import com.gnoemes.shikimori.entity.user.domain.UserBrief

/** A club as its own page has it. */
data class ClubDetails(
        val club: Club,
        val descriptionHtml: String?,
        /** The topic where the club is discussed. */
        val topicId: Long?,
        /** What the signed-in user is in the club; null for one who is not in it. */
        val role: ClubRole?,
        /** The newest first. */
        val members: ListStart<UserBrief>,
        val animes: ListStart<Anime>,
        /** Without the ranobe: the api has them apart. */
        val mangas: ListStart<Manga>,
        val characters: ListStart<Character>,
        val pictures: ListStart<Screenshot>
) {

    /** Whether the user may ask others into the club; the site's own rule (`Ability`, `:invite`). */
    fun canInvite(isOwner: Boolean): Boolean = role != null && when (club.policyJoin) {
        ClubPolicy.FREE, ClubPolicy.MEMBER_INVITE -> true
        ClubPolicy.ADMIN_INVITE -> role == ClubRole.ADMIN
        ClubPolicy.OWNER_INVITE -> isOwner
    }
}
