package com.gnoemes.shikimori.presentation.presenter.comment.input

import com.gnoemes.shikimori.entity.comment.presentation.input.BbEdit
import com.gnoemes.shikimori.entity.comment.presentation.input.CommentReply
import com.gnoemes.shikimori.entity.comment.presentation.input.QuoteSource
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ReplyTextsTest {

    private val first = CommentReply(10, 1, "nick1")
    private val second = CommentReply(20, 2, "nick2")
    private val comment = QuoteSource(isComment = true, id = 10, userId = 1, nickname = "nick1")

    private fun quoted(text: String, words: String, source: QuoteSource = comment): String? =
            ReplyTexts.quote(text, source, words)?.let {
                val result = text.replaceRange(it.start, it.end, it.replacement)
                assertEquals("the caret is at the end", result.length, it.selectionStart)
                assertEquals(it.selectionStart, it.selectionEnd)
                result
            }

    //the text with `|` for the caret, or for each end of what is selected
    private fun edited(marked: String, change: (text: String, start: Int, end: Int) -> BbEdit?): String? {
        val start = marked.indexOf('|')
        val end = marked.lastIndexOf('|').let { if (it == start) it else it - 1 }
        val text = marked.replace("|", "")
        val edit = change(text, start, end) ?: return null
        val result = StringBuilder(text.replaceRange(edit.start, edit.end, edit.replacement))
        if (edit.selectionEnd != edit.selectionStart) result.insert(edit.selectionEnd, '|')
        return result.insert(edit.selectionStart, '|').toString()
    }

    private fun replied(marked: String, reply: CommentReply = first) = edited(marked) { text, start, end -> ReplyTexts.reply(text, start, end, reply) }

    private fun without(marked: String, vararg ids: Long) = edited(marked) { text, start, end -> ReplyTexts.withoutReplies(text, start, end, ids.toSet()) }

    @Test
    fun `a reply goes to the caret`() {
        assertEquals("[comment=10;1], |", replied("|"))
        assertEquals("[comment=10;1], |hi", replied("|hi"))
        assertEquals("hi\n[comment=10;1], |", replied("hi\n|"))
        assertEquals("hi\n[comment=10;1], |\nthere", replied("hi\n|\nthere"))
    }

    @Test
    fun `in a text it stays on the caret's line, a space after the word before it`() {
        assertEquals("hi [comment=10;1], |", replied("hi|"))
        assertEquals("hi [comment=10;1], |", replied("hi |"))
        assertEquals("hi, [comment=10;1], |you\nnext", replied("hi, |you\nnext"))
        assertEquals("a [comment=10;1], |- b", replied("a |- b"))
    }

    @Test
    fun `selected words stay before it`() {
        assertEquals("hi [comment=10;1], |", replied("|hi|"))
    }

    @Test
    fun `replies stand side by side`() {
        assertEquals("[comment=20;2], [comment=10;1], |", replied("[comment=20;2], |"))
        assertEquals("[comment=20;2], [comment=10;1], |", replied("[comment=20;2],|"))
        assertEquals("[comment=20;2], [comment=10;1], |hi", replied("[comment=20;2], |hi"))
        assertEquals("[comment=20;2], hi [comment=10;1], |", replied("[comment=20;2], hi|"))
    }

    @Test
    fun `a caret inside another reply goes after it`() {
        assertEquals("[comment=20;2], [comment=10;1], |hi", replied("[comment=2|0;2], hi"))
        assertEquals("[comment=20;2], [comment=10;1], |hi", replied("[comment=20;2]|, hi"))
        assertEquals("[comment=10;1], |[comment=20;2], hi", replied("|[comment=20;2], hi"))
    }

    @Test
    fun `what is read only at the start of a line stays there`() {
        listOf("# head", "> quote", ">?c1;2;nick", "- item", "+ item", "* item", "```\ncode\n```").forEach {
            assertEquals("[comment=10;1],\n|$it", replied("|$it"))
        }
        listOf("#tag", "-5", "*bold*").forEach { assertEquals("[comment=10;1], |$it", replied("|$it")) }
    }

    @Test
    fun `a comment answered in the text already is not answered twice`() {
        assertNull(replied("[comment=10;1], hi|"))
        assertNull(replied("hi\n[comment=10]nick1[/comment], |"))
        assertEquals("[comment=100;1], [comment=10;1], |", replied("[comment=100;1], |"))
    }

    @Test
    fun `the replies are read from the text, in its order`() {
        val known = listOf(first, second)
        assertEquals(listOf(second, first), ReplyTexts.repliesIn("[comment=20;2], a\n[comment=10;1], b [comment=20;2]", known))
        assertEquals(listOf(first), ReplyTexts.repliesIn("[comment=10;1], [comment=30;3], hi", known))
        assertEquals(emptyList<CommentReply>(), ReplyTexts.repliesIn("[comment=10;1, hi", known))
        assertEquals(emptyList<CommentReply>(), ReplyTexts.repliesIn("[comment=10;1], hi", emptyList()))
    }

    @Test
    fun `a removed reply takes its comma, and its line when that is empty then`() {
        assertEquals("hi|", without("[comment=10;1], hi|", 10))
        assertEquals("|", without("[comment=10;1], |", 10))
        assertEquals("hi|", without("hi\n[comment=10;1], |", 10))
        assertEquals("|# head", without("[comment=10;1],\n|# head", 10))
        assertEquals("a\nb|", without("a\n[comment=10;1], \nb|", 10))
        assertEquals("a\n\nb|", without("a\n\n[comment=10;1], b|", 10))
        assertEquals("hi there|", without("hi [comment=10;1], there|", 10))
    }

    @Test
    fun `one of several replies can be removed, or all of them`() {
        assertEquals("[comment=20;2], hi|", without("[comment=10;1], [comment=20;2], hi|", 10))
        assertEquals("[comment=10;1], a|b|", without("[comment=10;1], a|b|\n[comment=20;2], ", 20))
        assertEquals("a\nb|", without("[comment=10;1], a\n[comment=20;2], b|", 10, 20))
        assertEquals("|", without("[comment=10;1], \n[comment=20;2], |", 10, 20))
        assertNull(without("[comment=20;2], hi|", 10))
    }

    @Test
    fun `a quote goes to the end, on lines of its own`() {
        assertEquals("[quote=c10;1;nick1]\nwords\n[/quote]\n", quoted("", "words"))
        assertEquals("text\n[quote=c10;1;nick1]\nwords\n[/quote]\n", quoted("text", "words"))
        assertEquals("text\n[quote=c10;1;nick1]\nwords\n[/quote]\n", quoted("text\n", "words"))
    }

    @Test
    fun `words of the topic's post name the topic`() {
        assertEquals("[quote=t5;6;author]\nwords\n[/quote]\n", quoted("", "words", QuoteSource(false, 5, 6, "author")))
    }

    @Test
    fun `the server's line breaks become plain ones`() {
        assertEquals("[quote=c10;1;nick1]\na\nb\n[/quote]\n", quoted("", "a\r\nb\r\n"))
    }

    @Test
    fun `a quote leaves out the list of answers, moderators' tags and whom the comment answered`() {
        assertEquals("[quote=c10;1;nick1]\nwords\n[/quote]\n", quoted("", "words\r\n\r\n[replies=11,12]"))
        assertEquals("[quote=c10;1;nick1]\nwords\n[/quote]\n", quoted("", "[broadcast]words\n\n[ban=7]"))
        assertEquals("[quote=c10;1;nick1]\nwords\n[/quote]\n", quoted("", "[comment=3;4], [comment=5;6], words"))
        assertEquals("[quote=c10;1;nick1]\nwords\n[/quote]\n", quoted("", "[topic=3;4], words"))
        assertEquals("[quote=c10;1;nick1]\nwords\n[/quote]\n", quoted("", "[comment=3;4]nick[/comment],\n words"))
    }

    @Test
    fun `a mention inside the words stays in the quote`() {
        assertEquals("[quote=c10;1;nick1]\n[comment=3;4] is right\n[/quote]\n", quoted("", "[comment=3;4] is right"))
        assertEquals("[quote=c10;1;nick1]\nsee [comment=3;4], yes\n[/quote]\n", quoted("", "see [comment=3;4], yes"))
    }

    @Test
    fun `a smiley in selected words leaves nothing behind`() {
        assertEquals("[quote=c10;1;nick1]\nha\n[/quote]\n", quoted("", "ha\uFFFC"))
    }

    @Test
    fun `nothing to quote changes nothing`() {
        assertNull(quoted("text", " \r\n[replies=11]"))
        assertNull(quoted("text", "[comment=3;4], "))
    }
}
