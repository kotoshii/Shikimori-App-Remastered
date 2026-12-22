package com.gnoemes.shikimori.presentation.view.comment.input

import com.gnoemes.shikimori.entity.comment.presentation.input.BbFormat
import com.gnoemes.shikimori.entity.common.domain.Type
import com.gnoemes.shikimori.presentation.presenter.comment.input.BbTextEdits
import com.gnoemes.shikimori.presentation.presenter.comment.input.MentionWord
import org.junit.Assert.assertEquals
import org.junit.Test

class BbTagScannerTest {

    //the tinted parts of the whole text, in order
    private fun tinted(text: String): List<String> =
            BbTagScanner.ranges(text, 0, text.length)
                    .sortedBy { it.first }
                    .map { text.substring(it.first, it.last + 1) }

    @Test
    fun `opening and closing tags are tinted, the words between them are not`() {
        assertEquals(listOf("[b]", "[/b]", "[anime=30]", "[/anime]"), tinted("[b]жирный[/b] и [anime=30]Name[/anime]"))
    }

    @Test
    fun `tag names are read in any case, with a value or attributes`() {
        assertEquals(listOf("[URL=https://a.b]", "[/url]", "[quote=c1;2;nick]"), tinted("[URL=https://a.b]x[/url] [quote=c1;2;nick]"))
        assertEquals(listOf("[spoiler_block]", "[image=1 w=100]"), tinted("[spoiler_block] [image=1 w=100]"))
    }

    @Test
    fun `every tag the format buttons write is tinted`() {
        val types = listOf(Type.ANIME, Type.MANGA, Type.RANOBE, Type.CHARACTER, Type.PERSON)
        val formats = types.flatMap { listOf(BbFormat.EntryLink(it, 1, "Имя"), BbFormat.EntryGrid(it, listOf(1, 2))) } + listOf(
                BbFormat.Bold, BbFormat.Italic, BbFormat.Underline, BbFormat.Strike, BbFormat.Color("#d30000"), BbFormat.Size(20),
                BbFormat.Center, BbFormat.Right, BbFormat.LabelledSpoiler("Финал"), BbFormat.SpoilerBlock(null),
                BbFormat.SpoilerBlock("Финал"), BbFormat.Quote, BbFormat.Line, BbFormat.Picture("https://a.b/c.png"),
                BbFormat.Video("https://a.b"), BbFormat.Poster("https://a.b/c.png"), BbFormat.Link("https://a.b", "сайт"),
                BbFormat.Link("https://a.b", ""), BbFormat.Post(true, 1), BbFormat.Post(false, 1))
        formats.forEach { format ->
            val written = BbTextEdits.apply("раз", 0, 3, format)!!.replacement
            val tags = Regex("""\[[^]]+]""").findAll(written).map { it.value }.toList()
            assertEquals("$format", tags, tinted(written))
        }
        assertEquals(listOf("[user=7]"), tinted(BbTextEdits.mention("@ki", MentionWord(0, 3, "ki"), 7).replacement))
    }

    @Test
    fun `brackets that are no tag stay plain, smileys too`() {
        assertEquals(emptyList<String>(), tinted("[bold] [x] :) [b"))
    }

    @Test
    fun `a tag does not run over a line break`() {
        assertEquals(emptyList<String>(), tinted("[url=a\nb]"))
    }

    @Test
    fun `a list item mark is tinted`() {
        assertEquals(listOf("[*]"), tinted("[*]пункт"))
    }

    @Test
    fun `line markers are tinted at a line start only`() {
        assertEquals(listOf("> > - ", "## "), tinted("> > - пункт\n## Заголовок\nтекст - не список"))
    }

    @Test
    fun `a quote's author line is tinted whole`() {
        assertEquals(listOf(">?c1;2;nick"), tinted(">?c1;2;nick\nтекст"))
    }

    @Test
    fun `spoiler bars and backtick runs are tinted`() {
        assertEquals(listOf("||", "||", "```", "`", "`"), tinted("||тайна|| ```\n`код`"))
    }

    @Test
    fun `only the lines that hold the change are scanned`() {
        val text = "[b]a[/b]\n[i]b[/i]\n[u]c[/u]"
        val second = text.indexOf("b[/i]")
        assertEquals(listOf("[i]", "[/i]"),
                BbTagScanner.ranges(text, second, second).sortedBy { it.first }.map { text.substring(it.first, it.last + 1) })
    }
}
