package com.gnoemes.shikimori.presentation.presenter.comment.input

import com.gnoemes.shikimori.entity.comment.presentation.input.BbFormat
import com.gnoemes.shikimori.entity.common.domain.Type
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** A text is written with its selection in it: `‹words›`, or `¦` for a caret. */
class BbTextEditsTest {

    private fun String.parsed(): Triple<String, Int, Int> {
        val caret = indexOf('¦')
        if (caret >= 0) return Triple(replace("¦", ""), caret, caret)
        val start = indexOf('‹')
        return Triple(replace("‹", "").replace("›", ""), start, indexOf('›') - 1)
    }

    private fun tap(before: String, format: BbFormat): String {
        val (text, start, end) = before.parsed()
        val edit = BbTextEdits.apply(text, start, end, format) ?: return before
        val result = text.replaceRange(edit.start, edit.end, edit.replacement)
        return if (edit.selectionStart == edit.selectionEnd) StringBuilder(result).insert(edit.selectionStart, "¦").toString()
        else StringBuilder(result).insert(edit.selectionEnd, "›").insert(edit.selectionStart, "‹").toString()
    }

    private fun check(before: String, format: BbFormat, after: String) = assertEquals(after, tap(before, format))

    //a tap and the same tap again: the text and the selection are back
    private fun checkToggle(before: String, format: BbFormat, after: String) {
        check(before, format, after)
        check(after, format, before)
    }

    @Test
    fun `a wrapped word stays selected, a second tap takes the tags off`() {
        checkToggle("один ‹два› три", BbFormat.Bold, "один [b]‹два›[/b] три")
        checkToggle("‹два›", BbFormat.Strike, "[s]‹два›[/s]")
        checkToggle("‹два›", BbFormat.Spoiler, "||‹два›||")
        checkToggle("‹два›", BbFormat.Code, "`‹два›`")
    }

    @Test
    fun `with nothing selected the caret goes between the tags`() {
        checkToggle("раз ¦", BbFormat.Italic, "раз [i]¦[/i]")
        checkToggle("раз ¦", BbFormat.Spoiler, "раз ||¦||")
        checkToggle("раз ¦", BbFormat.Code, "раз `¦`")
        checkToggle("¦", BbFormat.Center, "[center]¦[/center]")
    }

    @Test
    fun `a caret or a part of the words inside a pair takes the whole pair off`() {
        check("[b]один д¦ва[/b]", BbFormat.Bold, "один д¦ва")
        check("[b]один ‹два› три[/b]", BbFormat.Bold, "один ‹два› три")
        check("[B]один ‹два›\nтри[/B]", BbFormat.Bold, "один ‹два›\nтри")
    }

    @Test
    fun `a selection with the tags in it is the same as one of the words`() {
        check("‹[b]два[/b]›", BbFormat.Bold, "‹два›")
        check("‹[b]два› три[/b]", BbFormat.Bold, "‹два› три")
    }

    @Test
    fun `an end inside a tag moves out of it`() {
        check("[‹i]два[/›i]", BbFormat.Bold, "[b]‹[i]два[/i]›[/b]")
        check("[i¦]два[/i]", BbFormat.Bold, "[i][b]¦[/b]два[/i]")
        check("[i]два[¦/i]", BbFormat.Bold, "[i]два[b]¦[/b][/i]")
    }

    @Test
    fun `a pair of the same kind never ends up inside another`() {
        check("‹один [b]два[/b] три›", BbFormat.Bold, "[b]‹один два три›[/b]")
        check("‹один [b]два› три[/b]", BbFormat.Bold, "[b]‹один два три›[/b]")
        check("‹а ||б|| в›", BbFormat.Spoiler, "||‹а б в›||")
        check("‹а `б` в›", BbFormat.Code, "`‹а б в›`")
    }

    @Test
    fun `other formats inside the words stay`() {
        checkToggle("‹а [i]б[/i]›", BbFormat.Bold, "[b]‹а [i]б[/i]›[/b]")
    }

    @Test
    fun `each line is wrapped on its own, after its marker and without its spaces`() {
        check("‹один\n\n два ›", BbFormat.Bold, "[b]‹один[/b]\n\n [b]два›[/b] ")
        check("[b]‹один[/b]\n\n [b]два›[/b] ", BbFormat.Bold, "‹один\n\n два› ")
        check("‹- один\n# два\n> три›", BbFormat.Bold, "- [b]‹один[/b]\n# [b]два[/b]\n> [b]три›[/b]")
        check("¦# один", BbFormat.Bold, "# [b]¦[/b]один")
    }

    @Test
    fun `lines with no words of the user's are left alone`() {
        check("‹>?c1;2;ник\n[quote]\nтекст\n[/quote]›", BbFormat.Bold, ">?c1;2;ник\n[quote]\n[b]‹текст›[/b]\n[/quote]")
    }

    @Test
    fun `code gets more backticks than it holds`() {
        checkToggle("‹а`б›", BbFormat.Code, "``‹а`б›``")
    }

    @Test
    fun `another colour changes the value, the same one takes it off`() {
        val red = BbFormat.Color("#d30000")
        val blue = BbFormat.Color("#0018f9")
        checkToggle("‹а›", red, "[color=#d30000]‹а›[/color]")
        check("[color=#d30000]‹а›[/color]", blue, "[color=#0018f9]‹а›[/color]")
        check("[color=#d30000]¦[/color]", blue, "[color=#0018f9]¦[/color]")
        check("[color=#d30000]‹а[/color]\n[color=#0018f9]б›[/color]", blue, "[color=#0018f9]‹а[/color]\n[color=#0018f9]б›[/color]")
        check("‹а [color=red]б[/color]›", blue, "[color=#0018f9]‹а б›[/color]")
    }

    @Test
    fun `the colour of the selection is known only when it has one`() {
        fun colorAt(text: String) = text.parsed().let { (words, start, end) -> BbTextEdits.colorAt(words, start, end) }
        assertEquals("#d30000", colorAt("[color=#d30000]а¦[/color]"))
        assertEquals("#d30000", colorAt("[color=#d30000]‹а[/color]\n[color=#d30000]б›[/color]"))
        assertNull(colorAt("[color=#d30000]а[/color] ¦"))
        assertNull(colorAt("‹[color=#d30000]а[/color] б›"))
    }

    @Test
    fun `the same size again changes nothing`() {
        check("‹а›", BbFormat.Size(20), "[size=20]‹а›[/size]")
        check("[size=20]‹а›[/size]", BbFormat.Size(30), "[size=30]‹а›[/size]")
        assertNull(BbTextEdits.apply("[size=20]а[/size]", 9, 10, BbFormat.Size(20)))
    }

    @Test
    fun `one pair holds several lines, whole lines get it on lines of its own`() {
        checkToggle("‹один\nдва›", BbFormat.Center, "[center]\n‹один\nдва›\n[/center]")
        checkToggle("раз ‹один\nдва›", BbFormat.Right, "раз [right]‹один\nдва›[/right]")
        checkToggle("‹один›", BbFormat.Right, "[right]‹один›[/right]")
        check("‹- один›", BbFormat.Center, "[center]\n‹- один›\n[/center]")
        check("- ‹один\n- два›", BbFormat.Center, "[center]\n- ‹один\n- два›\n[/center]")
    }

    @Test
    fun `a labelled spoiler changes its label`() {
        check("‹один›", BbFormat.LabelledSpoiler("Финал"), "[spoiler_v1=Финал]‹один›[/spoiler_v1]")
        check("[spoiler_v1=Финал]‹один›[/spoiler_v1]", BbFormat.LabelledSpoiler("Конец"), "[spoiler_v1=Конец]‹один›[/spoiler_v1]")
        assertEquals("Финал", BbTextEdits.spoilerLabelAt("[spoiler_v1=Финал]один[/spoiler_v1]", 20, 20))
    }

    @Test
    fun `a block takes whole lines, its tags on lines of their own`() {
        checkToggle("раз\nо‹ди›н\nдва", BbFormat.SpoilerBlock(null), "раз\n[spoiler_block]\nо‹ди›н\n[/spoiler_block]\nдва")
        checkToggle("‹один›", BbFormat.SpoilerBlock(null), "[spoiler_block]\n‹один›\n[/spoiler_block]")
        check("о‹дин\nд›ва\nтри", BbFormat.Quote, "[quote]\nо‹дин\nд›ва\n[/quote]\nтри")
        check("‹один\n›два", BbFormat.Quote, "[quote]\n‹один›\n[/quote]\nдва")
        check("‹один\n›два", BbFormat.CodeBlock, "```\n‹один›\n```\nдва")
    }

    @Test
    fun `a block spoiler's label is added, changed and taken off with it`() {
        check("[spoiler_block]\nа¦\n[/spoiler_block]", BbFormat.SpoilerBlock("Финал"), "[spoiler_block=Финал]\nа¦\n[/spoiler_block]")
        check("[spoiler_block=Финал]\nа¦\n[/spoiler_block]", BbFormat.SpoilerBlock(null), "а¦")
        assertEquals("Финал", BbTextEdits.blockLabelAt("[spoiler_block=Финал]\nа\n[/spoiler_block]", 22, 22))
        assertNull(BbTextEdits.blockLabelAt("а", 0, 1))
    }

    @Test
    fun `a block with nothing selected starts empty, on lines of its own`() {
        checkToggle("¦", BbFormat.SpoilerBlock(null), "[spoiler_block]\n¦\n[/spoiler_block]")
        check("раз¦", BbFormat.SpoilerBlock(null), "раз\n[spoiler_block]\n¦\n[/spoiler_block]")
        check("раз¦", BbFormat.SpoilerBlock("Финал"), "раз\n[spoiler_block=Финал]\n¦\n[/spoiler_block]")
        check("¦раз", BbFormat.SpoilerBlock(null), "[spoiler_block]\n¦\n[/spoiler_block]\nраз")
        checkToggle("¦", BbFormat.CodeBlock, "```\n¦\n```")
        check("раз¦\nдва", BbFormat.CodeBlock, "раз\n```\n¦\n```\nдва")
        checkToggle("¦", BbFormat.Quote, "[quote]\n¦\n[/quote]")
        check("раз¦", BbFormat.Quote, "раз\n[quote]\n¦\n[/quote]")
        check("раз¦два", BbFormat.Quote, "раз\n[quote]\n¦\n[/quote]\nдва")
    }

    @Test
    fun `a code block is never cut by another`() {
        checkToggle("‹а\nб›", BbFormat.CodeBlock, "```\n‹а\nб›\n```")
        check("```js\nа\nб¦\nв\n```", BbFormat.CodeBlock, "а\nб¦\nв")
        check("‹```\nа\n```›", BbFormat.CodeBlock, "‹а›")
        check("‹а\n```\nб\n```›", BbFormat.CodeBlock, "```\n‹а\nб›\n```")
    }

    @Test
    fun `a list's marker goes on the lines that lack it, and off when all have it`() {
        checkToggle("‹один\nдва›", BbFormat.BulletList, "- ‹один\n- два›")
        check("‹- один\nдва›", BbFormat.BulletList, "‹- один\n- два›")
        checkToggle("¦", BbFormat.BulletList, "- ¦")
        check("‹один\n\nдва›", BbFormat.BulletList, "- ‹один\n\n- два›")
    }

    @Test
    fun `a heading's level is set, changed, and taken off by the same level`() {
        checkToggle("оди¦н", BbFormat.Heading(2), "## оди¦н")
        check("# один¦", BbFormat.Heading(3), "### один¦")
        check("‹# один\nдва›", BbFormat.Heading(1), "‹# один\n# два›")
        checkToggle("¦", BbFormat.Heading(1), "# ¦")
    }

    @Test
    fun `a heading's marker goes after a list's`() {
        checkToggle("- один¦", BbFormat.Heading(3), "- ### один¦")
        check("- # один¦", BbFormat.Heading(2), "- ## один¦")
        checkToggle("## один¦", BbFormat.BulletList, "- ## один¦")
    }

    @Test
    fun `a line stands alone, the caret goes under it`() {
        check("раз¦", BbFormat.Line, "раз\n[hr]\n¦")
        check("раз\n¦\nдва", BbFormat.Line, "раз\n[hr]\n¦два")
        check("раз¦два", BbFormat.Line, "раз\n[hr]\n¦два")
    }

    @Test
    fun `a picture by its address goes after the selection`() {
        check("‹раз› два", BbFormat.Picture("https://a.b/c.png"), "раз[img]https://a.b/c.png[/img]¦ два")
        check("¦", BbFormat.Video("https://youtu.be/x"), "[video]https://youtu.be/x[/video]¦")
        check("¦", BbFormat.Poster("https://a.b/c.png"), "[poster]https://a.b/c.png[/poster]¦")
    }

    @Test
    fun `a link takes the place of the selected words`() {
        check("‹раз› два", BbFormat.Link("https://a.b", "раз"), "[url=https://a.b]раз[/url]¦ два")
        check("раз ¦", BbFormat.Link("https://a.b", ""), "раз [url]https://a.b[/url]¦")
        check("‹раз\nдва›", BbFormat.Link("https://a.b", "три"), "раз\nдва[url=https://a.b]три[/url]¦")
        check("а [url=https://a.b]ра¦з[/url] б", BbFormat.Link("https://c.d", "два"), "а [url=https://c.d]два[/url]¦ б")
    }

    @Test
    fun `the link dialog opens with what is there`() {
        fun linkAt(text: String) = text.parsed().let { (words, start, end) -> BbTextEdits.linkAt(words, start, end) }
        assertEquals(BbFormat.Link("", "раз"), linkAt("‹раз› два"))
        assertEquals(BbFormat.Link("", ""), linkAt("‹раз\nдва›"))
        assertEquals(BbFormat.Link("https://a.b", "раз"), linkAt("[url=https://a.b]р¦аз[/url]"))
        assertEquals(BbFormat.Link("https://a.b", ""), linkAt("[url]https://¦a.b[/url]"))
        assertEquals(BbFormat.Link("", "а раз"), linkAt("‹а [url=https://a.b]раз[/url]›"))
    }

    @Test
    fun `a selection dragged from its end works the same`() {
        assertEquals(BbTextEdits.apply("раз", 0, 3, BbFormat.Bold), BbTextEdits.apply("раз", 3, 0, BbFormat.Bold))
    }

    @Test
    fun `addresses, labels and sizes the server can read`() {
        assertEquals("https://a.b/c", FormatValues.address(" a.b/c "))
        assertEquals("http://a.b", FormatValues.address("http://a.b"))
        assertEquals("/animes/1", FormatValues.address("/animes/1"))
        listOf("", "a b", "a[b]", "a\"b").forEach { assertNull(it, FormatValues.address(it)) }
        assertEquals("Финал", FormatValues.label(" Финал "))
        listOf("", " ", "а]", "[а").forEach { assertNull(it, FormatValues.label(it)) }
        assertEquals(35, FormatValues.size("35"))
        listOf("", "0", "36", "а").forEach { assertNull(it, FormatValues.size(it)) }
    }

    private val naruto = BbFormat.EntryLink(Type.ANIME, 20, "Наруто")

    @Test
    fun `an entry's link takes the selected words, without the spaces around them, or the name`() {
        check("раз ¦", naruto, "раз [anime=20]Наруто[/anime]¦")
        check("смотри‹ это › два", naruto, "смотри [anime=20]это[/anime]¦  два")
        check("¦", BbFormat.EntryLink(Type.PERSON, 1, "Миура"), "[person=1]Миура[/person]¦")
    }

    @Test
    fun `words an entry's link cannot hold stay before it`() {
        check("‹раз\nдва› три", naruto, "раз\nдва[anime=20]Наруто[/anime]¦ три")
        check("‹раз [manga=1]› три", naruto, "раз [manga=1][anime=20]Наруто[/anime]¦ три")
        check("‹раз [url]a.b[/url]› три", naruto, "раз [url]a.b[/url][anime=20]Наруто[/anime]¦ три")
    }

    @Test
    fun `inside a link to an entry that link is changed, inside another link nothing is lost`() {
        check("раз [manga=1]Бер¦серк[/manga] два", naruto, "раз [anime=20]Наруто[/anime]¦ два")
        check("[url=a.b]са¦йт[/url] два", naruto, "[url=a.b]сайт[/url][anime=20]Наруто[/anime]¦ два")
        //a tag that stands alone does not reach to the next closing one
        check("[anime=1] ра¦з [anime=2]два[/anime]", naruto, "[anime=1] ра[anime=20]Наруто[/anime]¦з [anime=2]два[/anime]")
    }

    @Test
    fun `a grid, a post and a smiley go after the selection`() {
        check("‹раз› два", BbFormat.EntryGrid(Type.ANIME, listOf(30, 32)), "раз[animes ids=30,32]¦ два")
        check("¦", BbFormat.EntryGrid(Type.PERSON, listOf(1)), "[people ids=1]¦")
        check("¦", BbFormat.Post(isComment = true, id = 5), "[comment=5]¦")
        check("¦", BbFormat.Post(isComment = false, id = 6), "[topic=6]¦")
        check("раз¦", BbFormat.Smiley(":very sad:"), "раз:very sad:¦")
    }

    @Test
    fun `an @ stands apart from the words around it`() {
        check("¦", BbFormat.At, "@¦")
        check("раз ¦", BbFormat.At, "раз @¦")
        check("раз¦", BbFormat.At, "раз @¦")
        check("(¦)", BbFormat.At, "(@¦)")
        check("¦раз", BbFormat.At, "@¦ раз")
        check("ра¦з", BbFormat.At, "ра @¦ з")
        check("[b]¦[/b]", BbFormat.At, "[b] @¦[/b]")
        check("раз ¦, два", BbFormat.At, "раз @¦, два")
        check("раз!¦", BbFormat.At, "раз! @¦")
    }

    private fun pick(before: String): String {
        val (text, caret) = before.parsed()
        val edit = BbTextEdits.mention(text, MentionWord.at(text, caret)!!, 7)
        assertEquals(edit.selectionStart, edit.selectionEnd)
        return StringBuilder(text.replaceRange(edit.start, edit.end, edit.replacement)).insert(edit.selectionStart, "¦").toString()
    }

    @Test
    fun `a picked user takes the place of the word, with a space after it at the text's end only`() {
        assertEquals("раз [user=7] ¦", pick("раз @ki¦"))
        assertEquals("раз [user=7]¦ два", pick("раз @ki¦ два"))
        assertEquals("([user=7]¦)", pick("(@ki¦)"))
        assertEquals("раз [user=7]¦, два", pick("раз @k¦i, два"))
        assertEquals("[b][user=7]¦[/b]", pick("[b]@ki¦[/b]"))
        assertEquals("раз [user=7]¦\nдва", pick("раз @ki¦\nдва"))
        assertEquals("раз [user=7]¦ два", pick("раз @k¦ira два"))
    }

    private fun putPicture(before: String, place: Int): String {
        val (text, start, end) = before.parsed()
        val edit = BbTextEdits.picture(place, "[image=1]", start, end)
        val result = StringBuilder(text.replaceRange(edit.start, edit.end, edit.replacement))
        return if (edit.selectionStart == edit.selectionEnd) result.insert(edit.selectionStart, "¦").toString()
        else result.insert(edit.selectionEnd, "›").insert(edit.selectionStart, "‹").toString()
    }

    @Test
    fun `an uploaded picture leaves the selection on its words, a caret at its place goes after it`() {
        assertEquals("раз [image=1]¦два", putPicture("раз ¦два", 4))
        assertEquals("раз [image=1]два¦", putPicture("раз два¦", 4))
        assertEquals("¦раз [image=1]два", putPicture("¦раз два", 4))
        assertEquals("‹раз›[image=1] два", putPicture("‹раз› два", 3))
        assertEquals("раз [image=1]‹два›", putPicture("раз ‹два›", 4))
        assertEquals("‹раз [image=1]два›", putPicture("‹раз два›", 4))
        assertEquals(3, BbTextEdits.placeAfter("раз два", 0, 3))
        assertEquals("[b]раз".length, BbTextEdits.placeAfter("[b]раз[/b]", 7, 7))
    }
}
