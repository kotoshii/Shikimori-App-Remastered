package com.gnoemes.shikimori.presentation.presenter.comment.input

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CommentLimitsTest {

    @Test
    fun `the body is the text without spaces and line breaks at its ends`() {
        assertEquals("a\n\nb", CommentLimits.body("  \n a\n\nb \n\t"))
    }

    @Test
    fun `an emoji counts as one character, as the server counts`() {
        assertEquals(3, CommentLimits.length("a\uD83D\uDE00b"))
    }

    @Test
    fun `a body fits from 2 to 10 000 characters`() {
        assertFalse(CommentLimits.fits(0))
        assertFalse(CommentLimits.fits(1))
        assertTrue(CommentLimits.fits(2))
        assertTrue(CommentLimits.fits(10_000))
        assertFalse(CommentLimits.fits(10_001))
    }

    @Test
    fun `one emoji is too short, though Kotlin counts it as two`() {
        assertFalse(CommentLimits.fits(CommentLimits.length(CommentLimits.body(" \uD83D\uDE00 "))))
    }

    @Test
    fun `the counter shows from 90 percent of the limit`() {
        assertFalse(CommentLimits.showsCounter(8_999))
        assertTrue(CommentLimits.showsCounter(9_000))
        assertTrue(CommentLimits.showsCounter(12_000))
    }

    @Test
    fun `a typed change is applied to the presenter's copy`() {
        assertEquals("abXc", "abc".withChange(2, 0, "X"))
        assertEquals("aYc", "abc".withChange(1, 1, "Y"))
        assertEquals("ac", "abc".withChange(1, 1, ""))
        assertEquals("hello", "".withChange(0, 0, "hello"))
    }

    @Test
    fun `a change that does not fit the copy is clamped, not thrown`() {
        assertEquals("abX", "abc".withChange(2, 5, "X"))
        assertEquals("abcX", "abc".withChange(7, 0, "X"))
    }
}
