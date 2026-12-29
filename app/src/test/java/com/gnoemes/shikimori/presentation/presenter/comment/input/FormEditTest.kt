package com.gnoemes.shikimori.presentation.presenter.comment.input

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** When a change of a topic or a review is asked about on the way out, and what of it the phone has. */
class FormEditTest {

    private var saved: String? = null
    private val edit = FormEdit({ saved }, { saved = it })

    @Test
    fun `only a change is asked about`() {
        edit.start()
        assertFalse(edit.isChanged(""))

        edit.open("a review")
        assertFalse(edit.isChanged("a review"))
        assertTrue(edit.isChanged("a better review"))
    }

    @Test
    fun `a change is on the phone until the form is done with, and one taken back is not`() {
        edit.start()
        edit.open("a review")

        edit.keep("a better review")
        assertEquals("a better review", saved)
        edit.keep("a review")
        assertNull(saved)

        edit.keep("a better review")
        edit.end()
        assertNull(saved)
    }

    @Test
    fun `a new form knows nothing of an old change`() {
        saved = "an old change"
        edit.start()
        assertNull(edit.kept())
        assertNull(saved)
    }

    @Test
    fun `a form that Android brought back goes on with the change`() {
        saved = "a better review"
        edit.isRestored = true
        edit.start()
        //out of sight again before it has loaded
        edit.keep("")
        assertEquals("a better review", edit.kept())

        edit.open("a review")
        assertTrue(edit.isChanged("a better review"))
        assertFalse(edit.isChanged("a review"))
    }

    @Test
    fun `where nobody knows what was there, it counts as changed`() {
        edit.isRestored = true
        edit.start()
        edit.open(null)
        assertTrue(edit.isChanged("a review"))
    }

    @Test
    fun `loading once more keeps the change of a form brought back only`() {
        saved = "a better review"
        edit.isRestored = true
        edit.start()
        edit.start()
        assertEquals("a better review", saved)

        //signed out
        edit.isRestored = false
        edit.start()
        assertNull(saved)
        assertFalse(edit.isOpen)
    }
}
