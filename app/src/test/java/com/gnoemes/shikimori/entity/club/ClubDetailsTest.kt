package com.gnoemes.shikimori.entity.club

import com.gnoemes.shikimori.entity.club.domain.Club
import com.gnoemes.shikimori.entity.club.domain.ClubCommentPolicy
import com.gnoemes.shikimori.entity.club.domain.ClubDetails
import com.gnoemes.shikimori.entity.club.domain.ClubPolicy
import com.gnoemes.shikimori.entity.club.domain.ClubRole
import com.gnoemes.shikimori.entity.common.domain.Image
import com.gnoemes.shikimori.entity.common.domain.ListStart
import org.junit.Assert.assertEquals
import org.junit.Test

/** The site's rules of who may ask others into a club (`app/models/abilities/user.rb`, `:invite`). */
class ClubDetailsTest {

    private fun <T> none() = ListStart<T>(emptyList(), 0)

    private fun whoInvites(policy: ClubPolicy): List<String> {
        fun club(role: ClubRole?) = ClubDetails(
                Club(1, "", Image(null, null, null, null), false, policy, ClubCommentPolicy.FREE),
                null, null, role, none(), none(), none(), none(), none())
        return listOfNotNull(
                "stranger".takeIf { club(null).canInvite(isOwner = false) },
                "member".takeIf { club(ClubRole.MEMBER).canInvite(isOwner = false) },
                "admin".takeIf { club(ClubRole.ADMIN).canInvite(isOwner = false) },
                "owner".takeIf { club(ClubRole.ADMIN).canInvite(isOwner = true) }
        )
    }

    @Test
    fun `who may invite follows the club's rule`() {
        assertEquals(listOf("member", "admin", "owner"), whoInvites(ClubPolicy.FREE))
        assertEquals(listOf("member", "admin", "owner"), whoInvites(ClubPolicy.MEMBER_INVITE))
        assertEquals(listOf("admin", "owner"), whoInvites(ClubPolicy.ADMIN_INVITE))
        assertEquals(listOf("owner"), whoInvites(ClubPolicy.OWNER_INVITE))
    }
}
