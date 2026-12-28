package com.gnoemes.shikimori.presentation.presenter.common.converter

import com.gnoemes.shikimori.entity.common.presentation.richtext.Inline
import com.gnoemes.shikimori.entity.common.presentation.richtext.Style
import org.junit.Assert.assertEquals
import org.junit.Test

class RichTextExcerptTest {

    private fun excerpt(html: String, maxLength: Int = 1000) = HtmlContentReader { name, _ -> name }.read(html).excerpt(maxLength)

    //«⏎» between the lines, a spoiler's label in brackets
    private fun words(html: String, maxLength: Int = 1000) = excerpt(html, maxLength).joinToString("") {
        when (it) {
            is Inline.Text -> it.text
            is Inline.LineBreak -> "⏎"
            is Inline.LabelledSpoiler -> "[" + it.label.joinToString("") { word -> (word as Inline.Text).text } + "]"
            else -> error("a picture in the excerpt")
        }
    }

    @Test
    fun `there are no empty lines`() {
        assertEquals("Первая⏎вторая⏎третья", words("""Первая<br class="br"><br class="br"><br>вторая<br> <br>третья<br>"""))
    }

    @Test
    fun `only the plain marks of a text stay`() {
        assertEquals(
                listOf(
                        Inline.Text("жирный", Style(isBold = true)),
                        Inline.Text(" и ", Style.PLAIN),
                        Inline.Text("ссылка", Style.PLAIN)
                ),
                excerpt("""<strong>жирный</strong> и <a class="b-link" href="https://example.com">ссылка</a>""")
        )
    }

    @Test
    fun `quotes and lists are lines of the text`() {
        assertEquals("Цитата⏎Ответ", words("""<blockquote class="b-quote-v2"><div class="quote-content">Цитата</div></blockquote>Ответ"""))
        assertEquals("Плюсы:⏎• сюжет⏎• музыка", words("""Плюсы:<ul class="b-list"><li>сюжет</li><li>музыка</li></ul>"""))
    }

    @Test
    fun `what a spoiler hides is never there`() {
        val inline = """До <span class="b-spoiler_inline to-process" data-dynamic="spoiler_inline" tabindex="0"><span>тайна <b>важная</b></span></span> после"""
        assertEquals("До [] после", words(inline))

        val block = """До<div class="b-spoiler_block to-process" data-dynamic="spoiler_block"><span tabindex="0">концовка</span><div>тайна</div></div>после"""
        assertEquals("До⏎[концовка]⏎после", words(block))
    }

    @Test
    fun `pictures are left out`() {
        assertEquals("До⏎после", words("""До<br><a class="b-image" href="https://example.com/a.jpg"><img src="https://example.com/a.jpg"></a><br>после"""))
    }

    @Test
    fun `a long text is cut`() {
        assertEquals("Перв", words("Первая<br>вторая", maxLength = 4))
        assertEquals("Первая⏎вт", words("Первая<br>вторая<br>третья", maxLength = 8))
    }

    @Test
    fun `a text of pictures has no words`() {
        assertEquals("", words("""<img class="smiley" src="https://shikimori.io/images/smileys/:).gif" alt=":)" title=":)">"""))
    }
}
