package com.gnoemes.shikimori.data.repository.club

import com.gnoemes.shikimori.entity.club.domain.ClubAccess
import com.gnoemes.shikimori.entity.club.domain.ClubCommentPolicy
import com.gnoemes.shikimori.entity.club.domain.ClubRole
import com.google.gson.Gson
import com.google.gson.JsonParseException
import com.google.gson.stream.JsonReader
import com.google.gson.stream.JsonToken
import java.io.Reader
import javax.inject.Inject

/**
 * Finds who may comment in a club, and what the user is in it, in the answer of `/api/clubs/:id`, and stops there: both come
 * before the club's members, which make up nearly all of the answer.
 */
class ClubAccessReader @Inject constructor(
        private val gson: Gson
) {

    fun read(answer: Reader): ClubAccess {
        val json = JsonReader(answer)
        var policy: ClubCommentPolicy? = null
        var role: ClubRole? = null
        val awaited = hashSetOf(COMMENT_POLICY, USER_ROLE)

        json.beginObject()
        while (awaited.isNotEmpty() && json.hasNext()) {
            val name = json.nextName()
            when (name) {
                COMMENT_POLICY -> policy = gson.fromJson<ClubCommentPolicy>(json, ClubCommentPolicy::class.java)
                USER_ROLE -> role = role(json)
                else -> json.skipValue()
            }
            awaited.remove(name)
        }
        //without its role a member would be taken for a stranger
        if (awaited.isNotEmpty()) throw JsonParseException("no $awaited in the club")

        //a policy the app does not know shuts nobody out: the server says no by itself
        return ClubAccess(policy ?: ClubCommentPolicy.FREE, role)
    }

    //in the club, whatever a new role would be called
    private fun role(json: JsonReader): ClubRole? = when {
        json.peek() == JsonToken.NULL -> {
            json.nextNull()
            null
        }
        json.nextString() == ADMIN -> ClubRole.ADMIN
        else -> ClubRole.MEMBER
    }

    private companion object {
        const val COMMENT_POLICY = "comment_policy"
        const val USER_ROLE = "user_role"
        const val ADMIN = "admin"
    }
}
