package com.gnoemes.shikimori.presentation.presenter.comment.input

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** `¦` is the caret. */
class MentionWordTest {

    private fun query(text: String): String? = MentionWord.at(text.replace("¦", ""), text.indexOf('¦'))?.query

    @Test
    fun `the word starts at its @`() {
        assertEquals("k", query("@k¦"))
        assertEquals("ki", query("Спасибо, @ki¦"))
        assertEquals(MentionWord(1, 4, "ki"), MentionWord.at("(@ki)", 4))
        assertEquals("ki", query("раз\n@ki¦"))
        assertEquals("ki", query("«@ki¦"))
        assertEquals("ki", query("\"@ki¦"))
        listOf("[b]@ki¦[/b]", "[color=#d30000]@ki¦", "[/b]@ki¦", "[user=7]@ki¦", "да!@ki¦", ">@ki¦").forEach { assertEquals(it, "ki", query(it)) }
    }

    @Test
    fun `the word is the same wherever the caret is in it`() {
        listOf("@¦kira", "@ki¦ra", "@kira¦").forEach {
            assertEquals(it, "kira", query("Спасибо, $it, пока"))
            assertEquals(it, MentionWord(5, 10, "kira"), MentionWord.at("[b]и @kira[/b]", 5 + it.indexOf('¦')))
        }
        assertEquals("ki_ra-", query("@ki¦_ra- да"))
    }

    @Test
    fun `tags and punctuation after the caret are not in the word`() {
        listOf("[b]и @ki¦[/b]", "[b]и @k¦i[/b]", "||раз @ki¦||", "||раз @k¦i||", "(@k¦i)", "«@k¦i»", "@k¦i.", "@k¦i!!", "@k¦i: да", "@ki¦@ra", "@ki¦\nra")
                .forEach { assertEquals(it, "ki", query(it)) }
        assertEquals("k.i", query("@k¦.i."))
    }

    @Test
    fun `no word without a letter, after a space, in an address, in code or at a spoiler's start`() {
        assertNull(query("¦"))
        assertNull(query("@¦"))
        assertNull(query("¦@ki"))
        assertNull(query("@ki ¦"))
        assertNull(query("@ki\n¦"))
        assertNull(query("me@ki¦"))
        assertNull(query("https://a.b/@ki¦"))
        assertNull(query("`@ki¦`"))
        assertNull(query("||@ki¦||"))
    }

    @Test
    fun `a word longer than any nickname is not one`() {
        val longest = "a".repeat(MentionWord.MAX_QUERY)
        assertEquals(longest, query("@$longest¦"))
        assertNull(query("@${longest}a¦"))
        assertEquals(longest, query("@a¦${longest.drop(1)}"))
        assertNull(query("@a¦$longest"))
    }
}
