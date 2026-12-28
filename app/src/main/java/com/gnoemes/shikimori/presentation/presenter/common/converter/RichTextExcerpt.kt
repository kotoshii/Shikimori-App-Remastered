package com.gnoemes.shikimori.presentation.presenter.common.converter

import com.gnoemes.shikimori.entity.common.presentation.richtext.Block
import com.gnoemes.shikimori.entity.common.presentation.richtext.Inline
import com.gnoemes.shikimori.entity.common.presentation.richtext.RichText
import com.gnoemes.shikimori.entity.common.presentation.richtext.Style

/**
 * The first words of a user's text, for a card that is one button: each block starts a new line, and there are no empty ones. Bold,
 * italic, underlined and crossed-out words stay so, the rest is plain, links too. Pictures, videos and cards of titles are left out. A
 * spoiler is only its label, an [Inline.LabelledSpoiler] with no blocks; the label is empty when the author gave none.
 *
 * [maxLength]: more characters than the card can show.
 */
fun RichText.excerpt(maxLength: Int): List<Inline> = ExcerptWriter(maxLength).apply { write(blocks) }.inlines

private class ExcerptWriter(maxLength: Int) {

    val inlines = ArrayList<Inline>()

    private var left = maxLength

    //the next words start a line
    private var isNewLine = true

    //the `||spoiler||` whose label is already here: it can be of several pieces
    private var lastSpoiler: Int? = null

    fun write(blocks: List<Block>) = blocks.forEach { if (left > 0) write(it) }

    private fun write(block: Block) {
        isNewLine = true
        when (block) {
            is Block.Paragraph -> writeLine(block.inlines)
            is Block.Heading -> writeLine(block.inlines, isBold = true)
            is Block.Quote -> write(block.blocks)
            is Block.Aligned -> write(block.blocks)
            is Block.Spoiler -> writeSpoiler(block.label)
            is Block.BulletList -> block.items.forEach { item ->
                //the mark stands before the item's own words
                val words = item.firstOrNull() as? Block.Paragraph
                if (words != null) {
                    isNewLine = true
                    writeText("• ", Style.PLAIN)
                    writeLine(words.inlines)
                }
                write(if (words != null) item.drop(1) else item)
            }
            is Block.Code -> block.text.lines().forEach {
                isNewLine = true
                writeText(it, Style.PLAIN)
            }
            is Block.Divider, is Block.Images, is Block.VideoCard, is Block.Wall, is Block.Cards, is Block.Ratings, is Block.Ban,
            is Block.Replies, is Block.Poll -> Unit
        }
    }

    private fun writeLine(line: List<Inline>, isBold: Boolean = false) = line.forEach { inline ->
        when (inline) {
            is Inline.Text -> {
                val spoiler = inline.style.spoilers.firstOrNull()
                when {
                    spoiler == null -> writeText(inline.text, if (isBold) inline.style.copy(isBold = true) else inline.style)
                    spoiler != lastSpoiler -> writeSpoiler(emptyList())
                }
                lastSpoiler = spoiler
            }
            is Inline.LineBreak -> isNewLine = true
            is Inline.LabelledSpoiler -> writeSpoiler(inline.label)
            is Inline.Smiley, is Inline.Avatar -> Unit
        }
    }

    private fun writeSpoiler(label: List<Inline>) {
        if (left <= 0) return
        startLine()
        val words = label.filterIsInstance<Inline.Text>().joinToString("") { it.text }.trim()
        inlines.add(Inline.LabelledSpoiler(if (words.isEmpty()) emptyList() else listOf(Inline.Text(words, Style.PLAIN)), emptyList()))
        left -= words.length
    }

    private fun writeText(text: String, style: Style) {
        val words = (if (isNewLine) text.trimStart() else text).take(left)
        if (words.isEmpty()) return
        startLine()
        inlines.add(Inline.Text(words, Style(isBold = style.isBold, isItalic = style.isItalic, isUnderline = style.isUnderline, isStrike = style.isStrike)))
        left -= words.length
    }

    private fun startLine() {
        if (isNewLine && inlines.isNotEmpty()) inlines.add(Inline.LineBreak)
        isNewLine = false
    }
}
