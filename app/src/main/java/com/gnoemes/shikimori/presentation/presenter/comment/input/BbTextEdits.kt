package com.gnoemes.shikimori.presentation.presenter.comment.input

import com.gnoemes.shikimori.entity.comment.presentation.input.BbEdit
import com.gnoemes.shikimori.entity.comment.presentation.input.BbFormat
import com.gnoemes.shikimori.entity.common.domain.Type
import com.gnoemes.shikimori.presentation.view.comment.input.BbTagScanner

/**
 * What the comment input's format buttons do to the text (P15-T1 spec §3). No Android code: tested on the PC.
 *
 * The rules every button shares (§3.1):
 * - an end of the selection inside a tag moves out of it, so no tag is cut;
 * - a format never goes inside itself, which the server's tags do not read: a tap on words that have it already takes
 *   it off (or changes its value: a colour, a size, a label), and pairs of it among the words are dropped first;
 * - a line is wrapped after its marker (`- `, `# `, `> `) and without the spaces around its words;
 * - the same words stay selected; with nothing selected the caret goes between the tags, and after a thing put in.
 */
object BbTextEdits {

    /** The change [format] makes with `[start, end)` selected (equal: a caret); null when it changes nothing. */
    fun apply(text: String, start: Int, end: Int, format: BbFormat): BbEdit? {
        val at = selection(text, start, end)
        return when (format) {
            BbFormat.Bold -> wrapWords(text, at, Tag("b"))
            BbFormat.Italic -> wrapWords(text, at, Tag("i"))
            BbFormat.Underline -> wrapWords(text, at, Tag("u"))
            BbFormat.Strike -> wrapWords(text, at, Tag("s"))
            is BbFormat.Color -> wrapWords(text, at, Tag("color", format.hex))
            is BbFormat.Size -> wrapWords(text, at, Tag("size", format.pixels.toString(), sameTakesOff = false))
            BbFormat.Spoiler -> wrapWords(text, at, InlineSpoiler)
            BbFormat.Code -> wrapWords(text, at, InlineCode)
            BbFormat.Center -> wrapWhole(text, at, Tag("center"))
            BbFormat.Right -> wrapWhole(text, at, Tag("right"))
            is BbFormat.LabelledSpoiler -> wrapWhole(text, at, Tag(LABELLED_SPOILER, format.label, sameTakesOff = false))
            is BbFormat.SpoilerBlock -> wrapLines(text, at, SPOILER_BLOCK, format.label)
            BbFormat.Quote -> wrapLines(text, at, QUOTE, null)
            BbFormat.CodeBlock -> codeBlock(text, at)
            BbFormat.BulletList -> bulletList(text, at)
            is BbFormat.Heading -> heading(text, at, format.level)
            BbFormat.Line -> ruleLine(text, at)
            is BbFormat.Picture -> insert(at.end, "[img]${format.address}[/img]")
            is BbFormat.Video -> insert(at.end, "[video]${format.address}[/video]")
            is BbFormat.Poster -> insert(at.end, "[poster]${format.address}[/poster]")
            is BbFormat.Link -> link(text, at, format)
            is BbFormat.EntryLink -> entryLink(text, at, format)
            is BbFormat.EntryGrid -> insert(at.end, "[${GRIDS.getValue(format.type)} ids=${format.ids.joinToString(",")}]")
            is BbFormat.Post -> insert(at.end, "[${if (format.isComment) "comment" else "topic"}=${format.id}]")
            is BbFormat.Smiley -> insert(at.end, format.code)
            BbFormat.At -> at(text, at.end)
        }
    }

    //apart from the words around it: they are no part of the nickname to come
    private fun at(text: String, place: Int): BbEdit {
        val isApart = place == 0 || text[place - 1].isWhitespace() || text[place - 1] in "(«\""
        val written = if (isApart) "@" else " @"
        val after = if (MentionWord.endOfWord(text, place) > place) " " else ""
        val caret = place + written.length
        return BbEdit(place, place, written + after, caret, caret)
    }

    /**
     * The user picked for [word] goes in its place, with a space after it at the text's end (§3.7): in the text the word ends
     * at a space, at punctuation or at a tag, which need none.
     */
    fun mention(text: String, word: MentionWord, userId: Long): BbEdit {
        val space = if (word.end == text.length) " " else ""
        return replace(Selection(word.start, word.end), "[user=$userId]$space")
    }

    /** Where a picture picked with `[start, end)` selected goes: after the selection, and in no tag (§4.1). */
    fun placeAfter(text: String, start: Int, end: Int): Int = selection(text, start, end).end

    /**
     * An uploaded picture's [tag] at its [place], while the user may be typing anywhere: the same words stay selected, and
     * a caret at the place goes after the tag.
     */
    fun picture(place: Int, tag: String, start: Int, end: Int): BbEdit {
        val isCaret = start == end
        return BbEdit(place, place, tag,
                selectionStart = if (start >= place) start + tag.length else start,
                selectionEnd = if (end > place || isCaret && end == place) end + tag.length else end)
    }

    /** The colour the selection stands in, as it is written there; null outside a colour. */
    fun colorAt(text: String, start: Int, end: Int): String? = valueAt(text, start, end, Tag("color"))

    fun sizeAt(text: String, start: Int, end: Int): String? = valueAt(text, start, end, Tag("size"))

    fun spoilerLabelAt(text: String, start: Int, end: Int): String? = valueAt(text, start, end, Tag(LABELLED_SPOILER))

    /** The label of the block spoiler right around the selected lines; null without one. */
    fun blockLabelAt(text: String, start: Int, end: Int): String? =
            linesAround(text, selectedLines(text, selection(text, start, end)), SPOILER_BLOCK)?.value

    /**
     * What the link dialog opens with: the link the selection stands in, or the selected words as the link's text, when
     * they are on one line (P15-T1 spec §3.4).
     */
    fun linkAt(text: String, start: Int, end: Int): BbFormat.Link {
        val at = selection(text, start, end)
        around(LINK.pairs(text), at)?.let { return linkOf(text, it) }
        val words = grown(LINK.pairs(text), at)
        val chosen = text.substring(words.start, words.end)
        return BbFormat.Link("", if ('\n' in chosen) "" else LINK_TAGS.replace(chosen, "").trim())
    }

    ///////////////////////////////////////////////////////////////////////////
    // THE KINDS OF PAIRS
    ///////////////////////////////////////////////////////////////////////////

    private class Selection(val start: Int, val end: Int) {
        val isCaret: Boolean get() = start == end
    }

    /** An opening tag `[openStart, start)`, the content `[start, end)`, a closing tag `[end, closeEnd)`. */
    private class TagPair(val openStart: Int, val start: Int, val end: Int, val closeEnd: Int, val value: String? = null) {
        fun holds(at: Selection) = start <= at.start && at.end <= end
        fun isInside(at: Selection) = at.start <= openStart && closeEnd <= at.end
        fun touches(at: Selection) = at.start < closeEnd && openStart < at.end
    }

    private interface Wrap {
        fun pairs(text: String): List<TagPair>
        /** The tags around [content], which holds no pair of this kind any more. */
        fun open(content: String): String
        fun close(content: String): String
        val value: String? get() = null
        /** A tap with the value the words have already takes the format off. */
        val sameTakesOff: Boolean get() = true
    }

    /** `[name]…[/name]` or `[name=value]…[/name]`. The server reads it lazily: from an opening tag to the next closing one. */
    private class Tag(private val name: String, override val value: String? = null, override val sameTakesOff: Boolean = true) : Wrap {

        override fun pairs(text: String): List<TagPair> {
            val pairs = mutableListOf<TagPair>()
            var open: MatchResult? = null
            for (tag in Regex("""\[(/?)$name(?:=([^\]\n]*))?]""", RegexOption.IGNORE_CASE).findAll(text)) {
                val opened = open
                if (tag.groupValues[1].isEmpty()) {
                    if (opened == null) open = tag
                } else if (opened != null) {
                    pairs += TagPair(opened.range.first, opened.range.last + 1, tag.range.first, tag.range.last + 1, opened.groups[2]?.value)
                    open = null
                }
            }
            return pairs
        }

        override fun open(content: String) = if (value == null) "[$name]" else "[$name=$value]"
        override fun close(content: String) = "[/$name]"
    }

    /** `||…||`, on one line only. */
    private object InlineSpoiler : Wrap {
        override fun pairs(text: String): List<TagPair> = linesOf(text, 0, text.length).flatMap { line ->
            Regex("""\|\|""").findAll(text.substring(line.start, line.end)).map { it.range.first + line.start }.toList()
                    .chunked(2)
                    .filter { it.size == 2 }
                    .map { (open, close) -> TagPair(open, open + 2, close, close + 2) }
        }

        override fun open(content: String) = "||"
        override fun close(content: String) = "||"
    }

    /** Backticks on one line: closed by a run as long as the opening one, so a longer run holds a shorter one. */
    private object InlineCode : Wrap {
        override fun pairs(text: String): List<TagPair> = linesOf(text, 0, text.length)
                .filterNot { isFence(text, it) }
                .flatMap { line ->
                    val runs = Regex("`+").findAll(text.substring(line.start, line.end)).map { it.range }.toList()
                    val pairs = mutableListOf<TagPair>()
                    var i = 0
                    while (i < runs.size) {
                        val close = (i + 1 until runs.size).firstOrNull { runs[it].count() == runs[i].count() }
                        if (close == null) {
                            //an empty pair, as a tap with nothing selected writes it: `‸`
                            if (runs[i].count() == 2) {
                                val at = runs[i].first + line.start
                                pairs += TagPair(at, at + 1, at + 1, at + 2)
                            }
                            i++
                        } else {
                            pairs += TagPair(runs[i].first + line.start, runs[i].last + 1 + line.start,
                                    runs[close].first + line.start, runs[close].last + 1 + line.start)
                            i = close + 1
                        }
                    }
                    pairs
                }

        override fun open(content: String) = "`".repeat((Regex("`+").findAll(content).map { it.value.length }.maxOrNull() ?: 0) + 1)
        override fun close(content: String) = open(content)
    }

    ///////////////////////////////////////////////////////////////////////////
    // AROUND WORDS
    ///////////////////////////////////////////////////////////////////////////

    //each selected line on its own: `||` and backticks are read on one line only, and a line's marker counts only at
    //its start, so the tags go after it
    private fun wrapWords(text: String, at: Selection, wrap: Wrap): BbEdit? {
        val pairs = wrap.pairs(text)
        val grown = grown(pairs, at)
        val words = wordsOf(text, grown)
        if (words.isEmpty()) return atCaret(text, at.end, pairs, wrap)
        if (words.all { isCovered(text, it, pairs) }) return takeOff(text, at, pairs.filter { it.touches(grown) }, wrap)

        val dropped = pairs.filter { it.isInside(grown) }
        return edit(text, words.first().start, words.last().end, dropped.flatMap(::tagsOf) + words.flatMap { part ->
            val content = without(text, part, dropped)
            if (content.isBlank()) emptyList()
            else listOf(before(part.start, wrap.open(content)), after(part.end, wrap.close(content)))
        })
    }

    //one pair for the whole selection: these tags hold several lines. Whole lines get the tags on lines of their own
    //when they are several or start with a marker, which the server reads only at the start of a line
    private fun wrapWhole(text: String, at: Selection, wrap: Wrap): BbEdit? {
        val pairs = wrap.pairs(text)
        val grown = trimmed(text, grown(pairs, at))
        if (grown.isCaret) return atCaret(text, at.end, pairs, wrap)
        if (isCovered(text, grown, pairs)) return takeOff(text, at, pairs.filter { it.touches(grown) }, wrap)

        val dropped = pairs.filter { it.isInside(grown) }.flatMap { tagsWithTheirLines(text, it) }
        val content = text.substring(grown.start, grown.end)
        val lineStart = BbTagScanner.lineStart(text, grown.start)
        val marker = markerEnd(text, lineStart)
        val isWholeLines = isLineEnd(text, grown.end) &&
                (if ('\n' in content) grown.start <= marker else grown.start == lineStart && marker > lineStart)
        val from = if (isWholeLines) lineStart else grown.start
        val lineBreak = if (isWholeLines) "\n" else ""
        return edit(text, grown.start, grown.end, dropped + listOf(
                before(from, wrap.open(content) + lineBreak), after(grown.end, lineBreak + wrap.close(content))))
    }

    //nothing selected, or no words in the selection: an empty pair with the caret in it, or the pair the caret is in
    private fun atCaret(text: String, position: Int, pairs: List<TagPair>, wrap: Wrap): BbEdit? {
        val caret = Selection(position, position)
        around(pairs, caret)?.let { return takeOff(text, caret, listOf(it), wrap) }
        val at = maxOf(position, markerEnd(text, BbTagScanner.lineStart(text, position)))
        val open = wrap.open("")
        return BbEdit(at, at, open + wrap.close(""), at + open.length, at + open.length)
    }

    //the words have the format already: it goes, or takes the new value
    private fun takeOff(text: String, at: Selection, pairs: List<TagPair>, wrap: Wrap): BbEdit? {
        val value = wrap.value
        val others = pairs.filter { value != null && !value.equals(it.value, ignoreCase = true) }
        if (others.isNotEmpty()) return edit(text, at.start, at.end, others.map { Change(it.openStart, it.start, wrap.open("")) })
        if (!wrap.sameTakesOff) return null
        return edit(text, at.start, at.end, pairs.flatMap { tagsWithTheirLines(text, it) })
    }

    private fun around(pairs: List<TagPair>, at: Selection): TagPair? = pairs.firstOrNull { it.holds(at) }

    private fun valueAt(text: String, start: Int, end: Int, tag: Tag): String? {
        val pairs = tag.pairs(text)
        val at = selection(text, start, end)
        around(pairs, at)?.let { return it.value }
        val words = wordsOf(text, grown(pairs, at))
        return if (words.isEmpty() || !words.all { isCovered(text, it, pairs) }) null
        else pairs.filter { it.touches(at) }.map { it.value }.distinct().singleOrNull()
    }

    //a selection that holds one end of a pair takes the whole pair
    private fun grown(pairs: List<TagPair>, at: Selection): Selection {
        var now = at
        while (true) {
            val cut = pairs.firstOrNull { it.touches(now) && !it.holds(now) && !it.isInside(now) } ?: return now
            now = Selection(minOf(now.start, cut.openStart), maxOf(now.end, cut.closeEnd))
        }
    }

    //the parts of the selection to wrap: per line, after its marker, without the spaces around. A quote's author line
    //and a line that is only a block's tag have no words of the user's
    private fun wordsOf(text: String, at: Selection): List<Selection> =
            if (at.isCaret) emptyList()
            else linesOf(text, at.start, at.end)
                    .filterNot { AUTHOR_LINE.matches(text.substring(it.start, it.end)) || BLOCK_TAG_LINE.matches(text.substring(it.start, it.end)) }
                    .map { trimmed(text, Selection(maxOf(at.start, markerEnd(text, it.start)), minOf(at.end, it.end))) }
                    .filterNot { it.isCaret }

    private fun isCovered(text: String, words: Selection, pairs: List<TagPair>): Boolean =
            (words.start until words.end).all { i -> text[i].isWhitespace() || pairs.any { i >= it.openStart && i < it.closeEnd } }

    private fun trimmed(text: String, at: Selection): Selection {
        var start = at.start
        var end = maxOf(at.end, start)
        while (start < end && text[start].isWhitespace()) start++
        while (end > start && text[end - 1].isWhitespace()) end--
        return Selection(start, end)
    }

    private fun without(text: String, part: Selection, dropped: List<TagPair>): String {
        val tags = dropped.flatMap(::tagsOf)
        return (part.start until part.end).filter { i -> tags.none { i >= it.start && i < it.end } }.map { text[it] }.joinToString("")
    }

    private fun tagsOf(pair: TagPair) = listOf(Change(pair.openStart, pair.start, ""), Change(pair.end, pair.closeEnd, ""))

    //a tag alone on its line goes with the line
    private fun tagsWithTheirLines(text: String, pair: TagPair): List<Change> {
        val openAlone = isLineStart(text, pair.openStart) && pair.start < text.length && text[pair.start] == '\n'
        val closeAlone = isLineEnd(text, pair.closeEnd) && isLineStart(text, pair.end) && pair.end > 0
        val openEnd = if (openAlone) pair.start + 1 else pair.start
        val closeStart = if (closeAlone) maxOf(pair.end - 1, openEnd) else pair.end
        return listOf(Change(pair.openStart, openEnd, ""), Change(closeStart, pair.closeEnd, ""))
    }

    ///////////////////////////////////////////////////////////////////////////
    // AROUND LINES
    ///////////////////////////////////////////////////////////////////////////

    //the selected lines whole, each tag on a line of its own, as the site's editor does (its wrapLine). With nothing
    //selected the site takes the caret's line in; here the block starts empty (P15-T1 Q33)
    private fun wrapLines(text: String, at: Selection, name: String, value: String?): BbEdit? {
        val lines = selectedLines(text, at)
        val open = if (value == null) "[$name]" else "[$name=$value]"
        linesAround(text, lines, name)?.let {
            return when (value) {
                null -> edit(text, at.start, at.end, tagsWithTheirLines(text, it))
                it.value -> null
                else -> edit(text, at.start, at.end, listOf(Change(it.openStart, it.start, open)))
            }
        }
        if (at.isCaret) return emptyBlock(text, at.start, open, "[/$name]")
        //a selection that reaches the next line's start would hold the closing tag, and a second tap would not see the pair
        return edit(text, at.start, minOf(at.end, lines.end), listOf(before(lines.start, "$open\n"), after(lines.end, "\n[/$name]")))
    }

    //the tag lines right above and right below the lines
    private fun linesAround(text: String, lines: Selection, name: String): TagPair? {
        if (lines.start == 0 || lines.end == text.length) return null
        val above = Selection(BbTagScanner.lineStart(text, lines.start - 1), lines.start - 1)
        val below = Selection(lines.end + 1, BbTagScanner.lineEnd(text, lines.end + 1))
        val open = Regex("""\[$name(?:=([^\n]*))?]""", RegexOption.IGNORE_CASE).matchEntire(text.substring(above.start, above.end)) ?: return null
        if (!text.substring(below.start, below.end).equals("[/$name]", ignoreCase = true)) return null
        return TagPair(above.start, above.end, below.start, below.end, open.groups[1]?.value)
    }

    //on lines of its own, the caret on the empty one between the tags
    private fun emptyBlock(text: String, position: Int, open: String, close: String): BbEdit {
        val before = if (isLineStart(text, position)) "" else "\n"
        val after = if (isLineEnd(text, position)) "" else "\n"
        val caret = position + before.length + open.length + 1
        return BbEdit(position, position, "$before$open\n\n$close$after", caret, caret)
    }

    //a fence inside a code block ends it, so inside a block, or with all of it selected, the block goes; a block among
    //the selected lines is merged into the new one
    private fun codeBlock(text: String, at: Selection): BbEdit? {
        val fences = linesOf(text, 0, text.length).filter { isFence(text, it) }
        val blocks = fences.chunked(2).filter { it.size == 2 }
                .map { (open, close) -> TagPair(open.start, open.end, close.start, close.end) }
        val lines = grown(blocks, selectedLines(text, at))
        blocks.firstOrNull { it.holds(lines) || (it.openStart == lines.start && it.closeEnd == lines.end) }
                ?.let { return edit(text, at.start, at.end, tagsWithTheirLines(text, it)) }

        if (at.isCaret) return emptyBlock(text, at.start, FENCE, FENCE)
        return edit(text, at.start, minOf(at.end, lines.end), blocks.filter { it.isInside(lines) }.flatMap { tagsWithTheirLines(text, it) } +
                listOf(before(lines.start, "$FENCE\n"), after(lines.end, "\n$FENCE")))
    }

    ///////////////////////////////////////////////////////////////////////////
    // AT THE START OF LINES
    ///////////////////////////////////////////////////////////////////////////

    //a heading's marker goes after a list's. The site shows the `#` of `- # x` as text (its preview, 2026-12-22), and the
    //input writes both all the same (P15-T1 Q30)

    private fun bulletList(text: String, at: Selection): BbEdit? {
        val lines = markedLines(text, at)
        val isOn = lines.isNotEmpty() && lines.all { markerOf(text, it, LIST) > 0 }
        return edit(text, at.start, at.end, lines.mapNotNull {
            val marker = markerOf(text, it, LIST)
            when {
                isOn -> Change(it.start, it.start + marker, "")
                marker == 0 -> before(it.start, "- ")
                else -> null
            }
        })
    }

    private fun heading(text: String, at: Selection, level: Int): BbEdit? {
        val marker = "#".repeat(level) + " "
        val markers = markedLines(text, at).map {
            val start = it.start + markerOf(text, it, LIST)
            Selection(start, start + markerOf(text, Selection(start, it.end), HEADING))
        }
        val isOn = markers.isNotEmpty() && markers.all { text.substring(it.start, it.end) == marker }
        return edit(text, at.start, at.end, markers.map { Change(it.start, it.end, if (isOn) "" else marker) })
    }

    //the lines a marker goes on: the ones with a text; with none (an empty line under the caret), all of them. A quote's
    //author line is never changed
    private fun markedLines(text: String, at: Selection): List<Selection> {
        val selected = selectedLines(text, at)
        val lines = linesOf(text, selected.start, selected.end).filterNot { AUTHOR_LINE.matches(text.substring(it.start, it.end)) }
        return lines.filterNot { text.substring(it.start, it.end).isBlank() }.ifEmpty { lines }
    }

    private fun markerOf(text: String, line: Selection, marker: Regex): Int =
            marker.find(text.substring(line.start, line.end))?.value?.length ?: 0

    ///////////////////////////////////////////////////////////////////////////
    // PUT IN
    ///////////////////////////////////////////////////////////////////////////

    private fun insert(at: Int, inserted: String) = replace(Selection(at, at), inserted)

    //the caret after what is put in
    private fun replace(at: Selection, written: String) =
            BbEdit(at.start, at.end, written, at.start + written.length, at.start + written.length)

    //on a line of its own, the caret on the line after it
    private fun ruleLine(text: String, at: Selection): BbEdit {
        val place = at.end
        val before = if (isLineStart(text, place)) "" else "\n"
        val hasNextLine = place < text.length && text[place] == '\n'
        val inserted = before + "[hr]" + if (hasNextLine) "" else "\n"
        val caret = place + inserted.length + if (hasNextLine) 1 else 0
        return BbEdit(place, place, inserted, caret, caret)
    }

    //inside a link: that link is changed. A selection of several lines stays, and the link goes after it (§3.4)
    private fun link(text: String, at: Selection, link: BbFormat.Link): BbEdit {
        val written = if (link.text.isEmpty()) "[url]${link.address}[/url]" else "[url=${link.address}]${link.text}[/url]"
        val pairs = LINK.pairs(text)
        val replaced = around(pairs, at)?.let { Selection(it.openStart, it.closeEnd) } ?: grown(pairs, at)
        val isOneLine = '\n' !in text.substring(replaced.start, replaced.end) || around(pairs, at) != null
        val from = if (isOneLine) replaced.start else replaced.end
        return replace(Selection(from, replaced.end), written)
    }

    //the selected words become the link's text, without the spaces around them: the server does not take a text that
    //starts with one, goes over a line or holds a link (§3.8). Such words stay, and the link goes after them with the
    //name. Inside a link to an entry that link is changed
    private fun entryLink(text: String, at: Selection, link: BbFormat.EntryLink): BbEdit {
        val tag = ENTRIES.getValue(link.type)
        val name = link.name.trim().replace('\n', ' ')
        fun written(words: String) = "[$tag=${link.id}]$words[/$tag]"

        val entries = entryLinks(text)
        around(entries, at)?.let { return replace(Selection(it.openStart, it.closeEnd), written(name)) }

        val links = entries + LINK.pairs(text)
        val words = trimmed(text, at)
        val chosen = text.substring(words.start, words.end)
        val canHold = chosen.isNotEmpty() && '\n' !in chosen && !ENTRY_TAG.containsMatchIn(chosen) &&
                links.none { it.holds(at) || it.touches(at) }
        if (canHold) return replace(words, written(chosen))
        return insert(around(links, at)?.closeEnd ?: grown(links, at).end, written(name))
    }

    private fun entryLinks(text: String): List<TagPair> = ENTRY_LINK.findAll(text).map {
        val words = it.groups[2]!!.range
        TagPair(it.range.first, words.first, words.last + 1, it.range.last + 1)
    }.toList()

    private fun linkOf(text: String, pair: TagPair): BbFormat.Link {
        val content = text.substring(pair.start, pair.end)
        val address = pair.value ?: return BbFormat.Link(content, "")
        return BbFormat.Link(address, content)
    }

    ///////////////////////////////////////////////////////////////////////////
    // THE SELECTION AND THE LINES
    ///////////////////////////////////////////////////////////////////////////

    //an end inside a tag moves out, so the tag is whole; a caret goes to the side where the tag's words are
    private fun selection(text: String, start: Int, end: Int): Selection {
        val from = minOf(start, end).coerceIn(0, text.length)
        val to = maxOf(start, end).coerceIn(0, text.length)
        if (from == to) {
            val tag = BbTagScanner.tagAround(text, from) ?: return Selection(from, from)
            val caret = if (text.startsWith("[/", tag.first)) tag.first else tag.last + 1
            return Selection(caret, caret)
        }
        return Selection(BbTagScanner.tagAround(text, from)?.first ?: from, BbTagScanner.tagAround(text, to)?.let { it.last + 1 } ?: to)
    }

    //whole lines, from the first selected one to the last; a last line the selection only reaches the start of is out
    private fun selectedLines(text: String, at: Selection): Selection {
        val end = if (!at.isCaret && isLineStart(text, at.end)) at.end - 1 else at.end
        return Selection(BbTagScanner.lineStart(text, at.start), BbTagScanner.lineEnd(text, maxOf(end, at.start)))
    }

    private fun linesOf(text: String, start: Int, end: Int): List<Selection> {
        val lines = mutableListOf<Selection>()
        var from = BbTagScanner.lineStart(text, start)
        while (true) {
            val to = BbTagScanner.lineEnd(text, from)
            lines += Selection(from, to)
            if (to >= end) return lines
            from = to + 1
        }
    }

    private fun markerEnd(text: String, lineStart: Int): Int =
            lineStart + (LINE_MARKERS.find(text.substring(lineStart, BbTagScanner.lineEnd(text, lineStart)))?.value?.length ?: 0)

    private fun isLineStart(text: String, position: Int) = position == 0 || text[position - 1] == '\n'

    private fun isLineEnd(text: String, position: Int) = position == text.length || text[position] == '\n'

    private fun isFence(text: String, line: Selection) = text.startsWith(FENCE, line.start) && line.end - line.start >= FENCE.length

    ///////////////////////////////////////////////////////////////////////////
    // ONE REPLACEMENT
    ///////////////////////////////////////////////////////////////////////////

    /** `[start, end)` becomes [text]; [isAfter]: a thing put in right where the selection ends stands after it. */
    private class Change(val start: Int, val end: Int, val text: String, val isAfter: Boolean = false)

    private fun before(position: Int, text: String) = Change(position, position, text)

    private fun after(position: Int, text: String) = Change(position, position, text, isAfter = true)

    /** All the [changes] as one replacement, with the words of `[start, end)` still selected. Null when nothing changes. */
    private fun edit(text: String, start: Int, end: Int, changes: List<Change>): BbEdit? {
        //at one place: first what is put in, then what is taken out after it (the sort keeps equal ones in order)
        val sorted = changes.filter { it.end > it.start || it.text.isNotEmpty() }.sortedWith(compareBy({ it.start }, { it.end }))
        if (sorted.isEmpty()) return null

        val from = sorted.first().start
        val to = sorted.map { it.end }.maxOrNull() ?: from
        val result = StringBuilder()
        var done = from
        for (change in sorted) {
            result.append(text, done, change.start).append(change.text)
            done = change.end
        }
        result.append(text, done, to)
        if (result.toString() == text.substring(from, to)) return null

        return BbEdit(from, to, result.toString(), moved(start, sorted), moved(end, sorted))
    }

    private fun moved(position: Int, changes: List<Change>): Int = position + changes.map {
        when {
            it.isAfter && it.start == position -> 0
            it.end <= position -> it.text.length - (it.end - it.start)
            it.start < position -> it.start + it.text.length - position
            else -> 0
        }
    }.sum()

    private const val LABELLED_SPOILER = "spoiler_v1"
    private const val SPOILER_BLOCK = "spoiler_block"
    private const val QUOTE = "quote"
    private const val FENCE = "```"

    private val ENTRIES = mapOf(
            Type.ANIME to "anime", Type.MANGA to "manga", Type.RANOBE to "ranobe",
            Type.CHARACTER to "character", Type.PERSON to "person"
    )
    private val GRIDS = mapOf(
            Type.ANIME to "animes", Type.MANGA to "mangas", Type.RANOBE to "ranobe",
            Type.CHARACTER to "characters", Type.PERSON to "people"
    )

    //an entry's tag also stands alone, `[anime=1]`, so a closing one belongs to the last opening one before it
    private val ENTRY_LINK = Regex("""\[(anime|manga|ranobe|character|person)=\d+[^\]\n]*]((?:(?!\[\1).)*?)\[/\1]""", RegexOption.IGNORE_CASE)
    private val ENTRY_TAG = Regex("""\[(?:anime|manga|ranobe|character|person)\b""", RegexOption.IGNORE_CASE)

    private val LINK = Tag("url")
    private val LINK_TAGS = Regex("""\[/?url(?:=[^\]\n]*)?]""", RegexOption.IGNORE_CASE)
    private val LINE_MARKERS = Regex("""^(?:> )*(?:[-+*] )?(?:#{1,5} )?""")
    private val LIST = Regex("""^[-+*] """)
    private val HEADING = Regex("""^#{1,5} """)
    private val AUTHOR_LINE = Regex(""">\?.*""")
    private val BLOCK_TAG_LINE = Regex("""\[/?(?:quote|spoiler|spoiler_block|spoiler_v1|center|right|list|div|hr)(?:[= ][^\]]*)?]|```.*""", RegexOption.IGNORE_CASE)
}
