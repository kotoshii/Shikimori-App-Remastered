package com.gnoemes.shikimori.entity.club.domain

/** What a club lets the signed-in user do in its topics; [role] is null for one who is not in the club. */
data class ClubAccess(val policyComment: ClubCommentPolicy, val role: ClubRole?) {

    val canComment: Boolean
        get() = when (policyComment) {
            ClubCommentPolicy.FREE -> true
            ClubCommentPolicy.MEMBERS -> role != null
            ClubCommentPolicy.ADMINS -> isAdmin
        }

    /** The club's admins may delete any comment in its topics. */
    val isAdmin: Boolean
        get() = role == ClubRole.ADMIN
}
