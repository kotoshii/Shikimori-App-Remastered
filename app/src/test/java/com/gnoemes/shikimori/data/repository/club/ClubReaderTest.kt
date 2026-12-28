package com.gnoemes.shikimori.data.repository.club

import com.gnoemes.shikimori.entity.club.data.ClubDetailsResponse
import com.gnoemes.shikimori.entity.club.domain.ClubAccess
import com.gnoemes.shikimori.entity.club.domain.ClubCommentPolicy
import com.gnoemes.shikimori.entity.club.domain.ClubPolicy
import com.gnoemes.shikimori.entity.club.domain.ClubRole
import com.gnoemes.shikimori.entity.common.domain.ListStart
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.JsonDeserializer
import com.google.gson.JsonParseException
import org.joda.time.DateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.Reader

/**
 * [club]: the start of a club's answer, in the live order of its fields (`/api/clubs/315` as the test account, 2026-12-24).
 * `club_561`: a guest's `/api/clubs/561` of 2026-12-28, its texts and its lists cut short.
 */
class ClubReaderTest {

    private val reader = ClubReader(Gson())

    private fun club(policy: String, role: String): String = """{"id":315,"name":"Клуб","is_censored":false,"join_policy":"free",
        "comment_policy":$policy,"logo":{"original":"/a.jpg","x48":"/b.jpg"},"description":"текст","description_html":"<b>текст</b>",
        "thread_id":1,"topic_id":1,"user_role":$role,"style_id":2,"members":["""

    private fun read(policy: String, role: String): ClubAccess = reader.readAccess(club(policy, role).reader())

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
        assertEquals(ClubAccess(ClubCommentPolicy.FREE, null), reader.readAccess(broken))
    }

    @Test
    fun `a policy the app does not know shuts nobody out, a role it does not know is in the club`() {
        assertEquals(ClubAccess(ClubCommentPolicy.FREE, null), read("\"friends\"", "null"))
        assertEquals(ClubAccess(ClubCommentPolicy.MEMBERS, ClubRole.MEMBER), read("\"members\"", "\"moderator\""))
    }

    @Test(expected = JsonParseException::class)
    fun `an answer without the role is an error, not a stranger`() {
        reader.readAccess("""{"id":1,"comment_policy":"members"}""".reader())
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

    private fun readFixture(): ClubDetailsResponse {
        val dates = JsonDeserializer<DateTime> { json, _, _ -> DateTime(json.asString) }
        val gson = GsonBuilder().registerTypeAdapter(DateTime::class.java, dates).create()
        val answer = javaClass.getResourceAsStream("/club/club_561.json") ?: error("no test file")
        return ClubReader(gson).read(answer.bufferedReader(Charsets.UTF_8))
    }

    @Test
    fun `a club comes with its texts, and with what the user is in it`() {
        val details = readFixture()
        assertEquals(561L, details.club.id)
        assertEquals("Danganronpa", details.club.name)
        assertEquals(ClubPolicy.FREE, details.club.policyJoin)
        assertEquals(ClubCommentPolicy.FREE, details.club.policyComment)
        assertEquals("https://img.shikiimg.com/system/clubs/main/561.png?1587145873", details.club.image.preview)
        assertEquals("<center>Danganronpa — японская серия детективных видеоигр</center>", details.descriptionHtml)
        assertEquals(198133L, details.topicId)
        assertNull(details.role)
    }

    @Test
    fun `only the start of each list is kept, and all of it is counted`() {
        val details = readFixture()
        assertEquals(20 to 23, details.members.items.size to details.members.total)
        assertEquals(2 to 2, details.animes.items.size to details.animes.total)
        assertEquals(3 to 3, details.mangas.items.size to details.mangas.total)
        assertEquals(20 to 21, details.characters.items.size to details.characters.total)
        assertEquals(12 to 14, details.pictures.items.size to details.pictures.total)

        assertEquals("selfgvtter", details.members.items.first().nickname)
        assertEquals(34103L, details.animes.items.first().id)
        assertEquals(108026L, details.mangas.items.first().id)
        assertEquals("Айко Умэсава", details.characters.items.first().nameRu)
        assertEquals("https://img.shikiimg.com/system/images/preview/160178.webp?1797127963", details.pictures.items.first().preview)
    }

    @Test
    fun `a page that is full does not tell how many there are`() {
        val rows = List(21) { it }
        assertEquals(ListStart(List(20) { it }, null), ListStart.ofPage(rows, pageSize = 21, count = 20))
        assertEquals(ListStart(listOf(0, 1), 2), ListStart.ofPage(rows.take(2), pageSize = 21, count = 20))
        assertEquals(ListStart(List(4) { it }, 6), ListStart.ofPage(rows.take(6), pageSize = 30, count = 4))
    }
}
