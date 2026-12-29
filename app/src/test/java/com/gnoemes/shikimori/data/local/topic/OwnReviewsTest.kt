package com.gnoemes.shikimori.data.local.topic

import com.gnoemes.shikimori.entity.common.domain.Type
import com.gnoemes.shikimori.entity.review.domain.ReviewedTitle
import org.junit.Assert.assertEquals
import org.junit.Test

/** Whether the user's own review of a title is in one of its open lists. */
class OwnReviewsTest {

    private val title = ReviewedTitle(Type.ANIME, 1)
    private val reviews = OwnReviews()
    private val seen = reviews.changes(title).test()

    @Test
    fun `it is known as long as one list has it`() {
        reviews.set("all", title, 10)
        reviews.set("positive", title, 10)
        reviews.set("all", title, null)
        assertEquals(setOf(10L), reviews.of(title))

        reviews.set("positive", title, null)
        assertEquals(emptySet<Long>(), reviews.of(title))
        seen.assertValues(emptySet(), setOf(10L), emptySet())
    }

    @Test
    fun `another title says nothing of this one`() {
        reviews.set("all", ReviewedTitle(Type.MANGA, 1), 10)
        assertEquals(emptySet<Long>(), reviews.of(title))
        seen.assertValues(emptySet())
    }
}
