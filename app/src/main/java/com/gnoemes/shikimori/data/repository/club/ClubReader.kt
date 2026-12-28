package com.gnoemes.shikimori.data.repository.club

import com.gnoemes.shikimori.entity.anime.data.AnimeResponse
import com.gnoemes.shikimori.entity.club.data.ClubDetailsResponse
import com.gnoemes.shikimori.entity.club.data.ClubPictureResponse
import com.gnoemes.shikimori.entity.club.data.ClubResponse
import com.gnoemes.shikimori.entity.club.domain.ClubAccess
import com.gnoemes.shikimori.entity.club.domain.ClubCommentPolicy
import com.gnoemes.shikimori.entity.club.domain.ClubRole
import com.gnoemes.shikimori.entity.common.domain.ListStart
import com.gnoemes.shikimori.entity.manga.data.MangaResponse
import com.gnoemes.shikimori.entity.roles.data.CharacterResponse
import com.gnoemes.shikimori.entity.user.data.UserBriefResponse
import com.google.gson.Gson
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.google.gson.JsonParseException
import com.google.gson.stream.JsonReader
import java.io.Reader
import javax.inject.Inject

/**
 * Reads the answer of `/api/clubs/:id` as it comes. It has every member and every picture of the club, up to 10 MB, and only a
 * small part of that is ever shown.
 */
class ClubReader @Inject constructor(
        private val gson: Gson
) {

    /** The club with the first [ROW_ITEMS] of each of its lists and the first [PICTURES] pictures; the rest is only counted. */
    fun read(answer: Reader): ClubDetailsResponse {
        val json = JsonReader(answer)
        //the short fields, which come first
        val head = JsonObject()
        var members = none<UserBriefResponse>()
        var animes = none<AnimeResponse>()
        var mangas = none<MangaResponse>()
        var characters = none<CharacterResponse>()
        var pictures = none<ClubPictureResponse>()

        json.beginObject()
        while (json.hasNext()) {
            when (val name = json.nextName()) {
                //the source of the text, as long as the text itself
                "description" -> json.skipValue()
                "members" -> members = readStart(json, UserBriefResponse::class.java, ROW_ITEMS)
                "animes" -> animes = readStart(json, AnimeResponse::class.java, ROW_ITEMS)
                "mangas" -> mangas = readStart(json, MangaResponse::class.java, ROW_ITEMS)
                "characters" -> characters = readStart(json, CharacterResponse::class.java, ROW_ITEMS)
                "images" -> pictures = readStart(json, ClubPictureResponse::class.java, PICTURES)
                else -> head.add(name, gson.fromJson<JsonElement>(json, JsonElement::class.java))
            }
        }
        json.endObject()

        return ClubDetailsResponse(
                gson.fromJson(head, ClubResponse::class.java),
                head.value("description_html")?.asString,
                head.value("topic_id")?.asLong,
                roleOf(head),
                members, animes, mangas, characters, pictures
        )
    }

    /**
     * Only who may comment in the club, and what the user is in it, and stops there: both come before the club's members, which
     * make up nearly all of the answer.
     */
    fun readAccess(answer: Reader): ClubAccess {
        val json = JsonReader(answer)
        val found = JsonObject()
        val awaited = hashSetOf(COMMENT_POLICY, USER_ROLE)

        json.beginObject()
        while (awaited.isNotEmpty() && json.hasNext()) {
            val name = json.nextName()
            if (awaited.remove(name)) found.add(name, gson.fromJson<JsonElement>(json, JsonElement::class.java))
            else json.skipValue()
        }
        if (awaited.isNotEmpty()) throw JsonParseException("no $awaited in the club")

        //a policy the app does not know shuts nobody out: the server says no by itself
        val policy = gson.fromJson(found.get(COMMENT_POLICY), ClubCommentPolicy::class.java) ?: ClubCommentPolicy.FREE
        return ClubAccess(policy, roleOf(found))
    }

    private fun <T> readStart(json: JsonReader, type: Class<T>, limit: Int): ListStart<T> {
        val items = ArrayList<T>()
        var total = 0
        json.beginArray()
        while (json.hasNext()) {
            if (total < limit) items.add(gson.fromJson<T>(json, type)) else json.skipValue()
            total++
        }
        json.endArray()
        return ListStart(items, total)
    }

    private fun <T> none() = ListStart<T>(emptyList(), 0)

    /** In the club, whatever a new role would be called. */
    private fun roleOf(club: JsonObject): ClubRole? {
        //without its role a member would be taken for a stranger
        if (!club.has(USER_ROLE)) throw JsonParseException("no $USER_ROLE in the club")
        return when (club.value(USER_ROLE)?.asString) {
            null -> null
            ADMIN -> ClubRole.ADMIN
            else -> ClubRole.MEMBER
        }
    }

    private fun JsonObject.value(name: String): JsonElement? = get(name)?.takeUnless { it.isJsonNull }

    companion object {
        /** As many as a sideways row of the club's page has. */
        const val ROW_ITEMS = 20

        /** Three rows of four. */
        const val PICTURES = 12

        private const val COMMENT_POLICY = "comment_policy"
        private const val USER_ROLE = "user_role"
        private const val ADMIN = "admin"
    }
}
