package com.gnoemes.shikimori.presentation.view.topic.details.adapter

import com.gnoemes.shikimori.presentation.view.search.adapter.CatalogCardLook
import org.junit.Assert.assertEquals
import org.junit.Test

/** The columns of a collection's posters, and their sizes, by the screen's width. */
class TopicPosterGridTest {

    @Test
    fun `three on a phone, two on a narrow one, more on a wide one`() {
        assertEquals(listOf(2, 3, 3, 7), listOf(320, 360, 411, 800).map { TopicPosterGrid(it).columns })
    }

    @Test
    fun `the cards of a phone have the catalog's middle sizes`() {
        assertEquals(CatalogCardLook.MEDIUM, TopicPosterGrid(360).look)
    }
}
