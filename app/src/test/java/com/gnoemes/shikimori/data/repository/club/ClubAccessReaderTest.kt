package com.gnoemes.shikimori.data.repository.club

import com.gnoemes.shikimori.entity.club.domain.ClubAccess
import com.gnoemes.shikimori.entity.club.domain.ClubCommentPolicy
import com.gnoemes.shikimori.entity.club.domain.ClubRole
import com.google.gson.Gson
import com.google.gson.JsonParseException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.Reader

/** The start of a club's answer, in the live order of its fields (`/api/clubs/315` as the test account, 2026-12-24). */
class ClubAccessReaderTest {

    private val reader = ClubAccessReader(Gson())

    private fun club(policy: String, role: String): String = """{"id":315,"name":"Клуб","is_censored":false,"join_policy":"free",
        "comment_policy":$policy,"logo":{"original":"/a.jpg","x48":"/b.jpg"},"description":"текст","description_html":"<b>текст</b>",
        "thread_id":1,"topic_id":1,"user_role":$role,"style_id":2,"members":["""

    private fun read(policy: String, role: String): ClubAccess = reader.read(club(policy, role).reader())

    @Test
    fun `a member and an admin are told from a user who is not in the club`() {
        assertEquals(ClubAccess(ClubCommentPolicy.FREE, ClubRole.MEMBER), read("\"free\"", "\"member\""))
        assertEquals(ClubAccess(ClubCommentPolicy.MEMBERS, ClubRole.ADMIN), read("\"members\"", "\"admin\""))
        assertEquals(ClubAccess(ClubCommentPolicy.ADMINS, null), read("\"admins\"", "null"))
    }

    @Test
    fun `nothing is read after the role`() {
        val start = club("\"free\"", "null")
        val broken = object : Reader() {
            private val text = start.reader()
            //the reader takes what is there at once, so the end of the text is as far as it may go
            override fun read(buffer: CharArray, offset: Int, length: Int): Int =
                    text.read(buffer, offset, length).also { if (it < 0) error("read into the members") }

            override fun close() = text.close()
        }
        assertEquals(ClubAccess(ClubCommentPolicy.FREE, null), reader.read(broken))
    }

    @Test
    fun `a policy the app does not know shuts nobody out, a role it does not know is in the club`() {
        assertEquals(ClubAccess(ClubCommentPolicy.FREE, null), read("\"friends\"", "null"))
        assertEquals(ClubAccess(ClubCommentPolicy.MEMBERS, ClubRole.MEMBER), read("\"members\"", "\"moderator\""))
    }

    @Test(expected = JsonParseException::class)
    fun `an answer without the role is an error, not a stranger`() {
        reader.read("""{"id":1,"comment_policy":"members"}""".reader())
    }

    @Test
    fun `who may comment`() {
        fun can(policy: ClubCommentPolicy, role: ClubRole?) = ClubAccess(policy, role).canComment
        assertTrue(can(ClubCommentPolicy.FREE, null))
        assertFalse(can(ClubCommentPolicy.MEMBERS, null))
        assertTrue(can(ClubCommentPolicy.MEMBERS, ClubRole.MEMBER))
        assertFalse(can(ClubCommentPolicy.ADMINS, ClubRole.MEMBER))
        assertTrue(can(ClubCommentPolicy.ADMINS, ClubRole.ADMIN))
    }
}
