package com.gnoemes.shikimori.presentation.presenter.comment.input

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** The queue over a text that changes as the box and the presenter change it; `¦` is the caret. */
class PictureQueueTest {

    private val queue = PictureQueue()
    private var text = ""
    private var caret = 0

    private fun box(marked: String) {
        caret = marked.indexOf('¦')
        text = marked.replace("¦", "")
    }

    private fun shown() = text.substring(0, caret) + "¦" + text.substring(caret)

    private fun pick(vararg names: String) = queue.add(names.toList(), BbTextEdits.placeAfter(text, caret, caret))

    //as the keyboard may do it: the whole word again for each letter
    private fun change(start: Int, end: Int, replacement: String) {
        queue.onTextChanged(text, start, end, replacement)
        text = text.replaceRange(start, end, replacement)
        caret = start + replacement.length
    }

    private fun type(letters: String) = change(caret, caret, letters)

    private fun send(isDone: Boolean = true) {
        val picture = queue.next()!!
        if (!isDone) return queue.fail()
        val tag = "[${picture.address}]"
        val edit = BbTextEdits.picture(queue.finish(tag.length), tag, caret, caret)
        text = text.replaceRange(edit.start, edit.end, edit.replacement)
        assertEquals(edit.selectionStart, edit.selectionEnd)
        caret = edit.selectionStart
    }

    @Test
    fun `the tag goes where the caret was, and the text typed meanwhile stays after it`() {
        box("Вот: ¦ конец")
        pick("a")
        type("раз")
        send()
        assertEquals("Вот: [a]раз¦ конец", shown())
    }

    @Test
    fun `a keyboard that writes the whole word again does not take the place along`() {
        box("Вот¦")
        pick("a")
        change(0, 3, "Воту")
        change(0, 4, "Вотур")
        send()
        assertEquals("Вот[a]ур¦", shown())
    }

    @Test
    fun `the place moves with the text before it and falls to the start of what is deleted`() {
        box("раз два¦")
        pick("a")
        change(0, 0, "ноль ")
        send()
        assertEquals("ноль ¦раз два[a]", shown())

        box("раз два¦ три")
        pick("b")
        change(4, 11, "")
        send()
        assertEquals("раз [b]¦", shown())

        box("раз два¦")
        pick("c")
        change(0, 3, "[b]раз[/b]")
        send()
        assertEquals("[b]раз[/b]¦ два[c]", shown())
    }

    @Test
    fun `the pictures of one pick stand in its order, back to back`() {
        box("x¦y")
        pick("a", "b", "c")
        repeat(3) { send() }
        assertEquals("x[a][b][c]¦y", shown())
        assertNull(queue.next())
    }

    @Test
    fun `a picture that failed goes to its place in the order when it is sent again`() {
        box("x¦")
        pick("a", "b", "c", "d")
        send()
        send(isDone = false)
        send()
        type("y")
        send()
        assertNull(queue.next())
        assertEquals("x[a][c][d]y¦", shown())
        assertEquals(1, queue.failedCount)

        queue.retry()
        send()
        assertEquals("x[a][b][c][d]y¦", shown())
    }

    @Test
    fun `a pick during the run joins it with a place of its own`() {
        box("¦")
        pick("a", "b")
        send()
        type(" и ")
        pick("c")
        assertEquals(3, queue.total)
        send()
        send()
        assertEquals("[a][b] и [c]¦", shown())
    }

    @Test
    fun `the run counts its own pictures, failed ones as done, and ends when none waits`() {
        assertFalse(queue.isRunning)
        pick("a", "b")
        assertTrue(queue.isRunning)
        send(isDone = false)
        assertEquals(1, queue.finished)
        send()
        assertTrue("running until next() says it is over", queue.isRunning)
        assertNull(queue.next())
        assertFalse(queue.isRunning)

        //the failed one waits, the new run does not count it
        pick("c")
        assertEquals(1, queue.total)
        assertEquals(1, queue.failedCount)
        send(isDone = false)
        assertNull(queue.next())
        queue.retry()
        assertEquals(2, queue.total)
        assertEquals(listOf("a", "c"), List(2) { queue.next()!!.address.also { queue.fail() } })
    }

    @Test
    fun `a limit stops the run, and the pictures left go in later, each to its place`() {
        box("раз¦")
        pick("a", "b", "c")
        send()
        queue.next()
        queue.failAll()
        assertNull(queue.next())
        assertFalse(queue.isRunning)
        assertEquals(2, queue.failedCount)

        type(" два")
        queue.retry()
        assertEquals(2, queue.total)
        send()
        send()
        assertNull(queue.next())
        assertEquals("раз[a][b][c] два¦", shown())
    }

    @Test
    fun `a cancel drops the picture being sent and the waiting ones, not the failed ones`() {
        pick("a", "b", "c")
        send(isDone = false)
        queue.next()
        assertEquals(setOf("b", "c"), queue.cancel().map { it.address }.toSet())
        assertFalse(queue.isRunning)
        assertNull(queue.current)
        assertEquals(listOf("a"), queue.dropFailed().map { it.address })
        assertEquals(0, queue.failedCount)
    }

    @Test
    fun `no more than the site takes at once, the failed ones counted`() {
        assertEquals(10, queue.add(List(PictureQueue.MAX + 10) { "$it" }, 0))
        assertEquals(PictureQueue.MAX, queue.total)
        send(isDone = false)
        send()
        assertEquals(1, pick("a", "b"))
    }

    @Test
    fun `a picture is not put into a tag`() {
        box("[b]раз[/¦b] два")
        pick("a")
        send()
        assertEquals("[b]раз[a][/b] два", text)
    }
}
