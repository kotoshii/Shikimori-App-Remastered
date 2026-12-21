package com.gnoemes.shikimori.presentation.view.tierlist.adapter

import org.junit.Assert.assertEquals
import org.junit.Test

/** A screen of 1000, a name of 40 with 10 around it. */
class TierNameTest {

    private fun top(tierTop: Float, tierBottom: Float) = TierName.top(tierTop, tierBottom, screen = 1000f, height = 40f, padding = 10f)

    @Test
    fun `it stands in the middle of the tier, also when a part of it is past the screen`() {
        assertEquals(280f, top(100f, 500f), 0f)
        assertEquals(-120f, top(-300f, 100f), 0f)
        assertEquals(1080f, top(900f, 1300f), 0f)
    }

    @Test
    fun `in a tier taller than the screen it stays in the part on the screen`() {
        assertEquals(480f, top(-700f, 1300f), 0f)
        assertEquals(480f, top(-300f, 1700f), 0f)
    }

    @Test
    fun `it leaves the screen with a tall tier`() {
        assertEquals(-20f, top(-1970f, 30f), 0f)
        assertEquals(980f, top(970f, 2970f), 0f)
    }
}
