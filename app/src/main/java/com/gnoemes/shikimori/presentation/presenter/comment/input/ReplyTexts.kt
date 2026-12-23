package com.gnoemes.shikimori.presentation.presenter.comment.input

import com.gnoemes.shikimori.entity.comment.presentation.input.BbEdit
import com.gnoemes.shikimori.entity.comment.presentation.input.CommentReply
import com.gnoemes.shikimori.entity.comment.presentation.input.QuoteSource
import com.gnoemes.shikimori.presentation.view.comment.input.BbTagScanner

/** What «Ответить» and «Цитировать» write (P15-T1 spec §3.10). No Android code: tested on the PC. */
object ReplyTexts {

    /**
     * The tag of [reply] where the caret is, as the site's editors write it: `[comment=1;2], `. On a line of its own after a text,
     * whose line is not cut in two; beside the tags of other replies it stays on theirs. A heading or a list that follows keeps
     * the start of its line, where alone the server reads it. Null when the text answers that comment already.
     */
    fun reply(text: String, start: Int, end: Int, reply: CommentReply): BbEdit? {
        if (TAG.findAll(text).any { it.commentId == reply.commentId }) return null
        val at = BbTextEdits.placeAfter(text, start, end)
        //a tap into the box can put the caret into the tag of another reply, or before its comma
        val caret = TAG.findAll(text).map { it.range }.find { at > it.first && at <= it.last }?.let { it.last + 1 } ?: at
        val before = text.substring(BbTagScanner.lineStart(text, caret), caret)
        val isFree = ONLY_TAGS.matches(before)
        val place = if (isFree) caret else BbTagScanner.lineEnd(text, caret)
        val gap = when {
            !isFree -> "\n"
            before.isEmpty() || before.last().isWhitespace() -> ""
            else -> " "
        }
        val after = if (LINE_MARKER.containsMatchIn(text.substring(place))) "\n" else " "
        val written = "$gap[comment=${reply.commentId};${reply.userId}],$after"
        return BbEdit(place, place, written, place + written.length, place + written.length)
    }

    /** Those of [known] that [text] has a tag of, in the text's order. */
    fun repliesIn(text: String, known: List<CommentReply>): List<CommentReply> {
        if (known.isEmpty()) return emptyList()
        return TAG.findAll(text).map { it.commentId }.distinct().mapNotNull { id -> known.find { it.commentId == id } }.toList()
    }

    /**
     * Takes the tags of the comments [ids] out of [text], each with its comma, and with its line when nothing else is on it; the
     * same words stay selected. Null when there are none.
     */
    fun withoutReplies(text: String, start: Int, end: Int, ids: Set<Long>): BbEdit? {
        val dropped = BooleanArray(text.length)
        TAG.findAll(text).filter { it.commentId in ids }.forEach { tag -> tag.range.forEach { dropped[it] = true } }
        if (true !in dropped) return null

        var line = 0
        while (line <= text.length) {
            val lineEnd = BbTagScanner.lineEnd(text, line)
            val places = line until lineEnd
            if (places.any { dropped[it] } && places.all { dropped[it] || text[it].isWhitespace() }) {
                places.forEach { dropped[it] = true }
                //the line break before it, or, for the first line, the one after it
                val lineBreak = if (line > 0 && !dropped[line - 1]) line - 1 else lineEnd
                if (lineBreak < text.length) dropped[lineBreak] = true
            }
            line = lineEnd + 1
        }

        val first = dropped.indexOf(true)
        val last = dropped.lastIndexOf(true)
        fun moved(position: Int) = position - (0 until position).count { dropped[it] }
        return BbEdit(first, last + 1, (first..last).filterNot { dropped[it] }.joinToString("") { text[it].toString() }, moved(start), moved(end))
    }

    /**
     * Puts [quoted], the words of [source], at the end of [text], and the caret on the line after them; null when nothing of
     * them is left to quote. The tags stand on lines of their own: with the words right after the tag, the server does not read
     * a heading in the first line (its preview, 2026-12-23).
     */
    fun quote(text: String, source: QuoteSource, quoted: String): BbEdit? {
        val words = cleaned(quoted)
        if (words.isEmpty()) return null
        val gap = if (text.isEmpty() || text.endsWith('\n')) "" else "\n"
        val author = "${if (source.isComment) "c" else "t"}${source.id};${source.userId};${source.nickname}"
        val written = "$gap[quote=$author]\n$words\n[/quote]\n"
        val caret = text.length + written.length
        return BbEdit(text.length, text.length, written, caret, caret)
    }

    //without what the server adds or forbids: its list of answers, a moderator's tags; and without whom the comment itself
    //answered, or the quote would tell them too
    private fun cleaned(quoted: String): String {
        val words = quoted.withPlainLineBreaks().replace(SERVICE_TAGS, "").replace(PICTURE_PLACE, "").trim()
        return words.substring(leading(words, REPLY).lastOrNull()?.range?.let { it.last + 1 } ?: 0).trim()
    }

    //the matches that stand one after another at the start of the text
    private fun leading(text: String, tag: Regex): List<MatchResult> =
            generateSequence(tag.matchAt(text, 0)) { tag.matchAt(text, it.range.last + 1) }.toList()

    private val MatchResult.commentId: Long?
        get() = groupValues[1].toLongOrNull()

    private const val TAG_FORM = """\[comment=(\d+)[^\]\n]*](?:[^\[\n]*\[/comment])?,?[ \t]*"""
    private val TAG = Regex(TAG_FORM, RegexOption.IGNORE_CASE)
    private val ONLY_TAGS = Regex("""(?:$TAG_FORM)*\s*""", RegexOption.IGNORE_CASE)

    //with its comma: a mention that belongs to the sentence stays. A reply to the topic itself is written the same way
    private val REPLY = Regex("""\[(comment|topic)=\d+[^\]\n]*](?:[^\[\n]*\[/\1])?,\s*""", RegexOption.IGNORE_CASE)

    private val SERVICE_TAGS = Regex("""\n*\[replies=[\d,]+]|\[ban=\d+]|\[broadcast]""", RegexOption.IGNORE_CASE)

    //what stands in rendered text for a smiley or an avatar (RichTextRenderer)
    private const val PICTURE_PLACE = "\uFFFC"

    private val LINE_MARKER = Regex("""^(?:#{1,5} |> |>\?|[-+*] |```)""")
}
