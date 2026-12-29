package com.gnoemes.shikimori.data.local.draft

import com.gnoemes.shikimori.entity.review.domain.ReviewOpinion
import com.gnoemes.shikimori.entity.review.presentation.ReviewDraft
import com.google.gson.Gson
import org.junit.Assert.assertEquals
import org.junit.Test

/** As a topic's ([TopicDraftJsonTest]): what this version wrote must read the same in the next ones. */
class ReviewDraftJsonTest {

    private val gson = Gson()

    @Test
    fun `a draft is written with fixed names and reads the same`() {
        val draft = ReviewDraft(ReviewOpinion.NEGATIVE, "Первая строка\n[b]вторая[/b]")
        val saved = """{"opinion":"negative","text":"Первая строка\n[b]вторая[/b]"}"""

        assertEquals(saved, gson.toJson(draft))
        assertEquals(draft, gson.fromJson(saved, ReviewDraft::class.java))
    }
}
