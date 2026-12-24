package com.gnoemes.shikimori.presentation.presenter.topic.converter

import com.gnoemes.shikimori.entity.common.presentation.richtext.Block
import org.junit.Assert.assertEquals
import org.junit.Test

/** The groups that become the tabs of a collection. */
class CollectionGroupsTest {

    private val heading = Block.Heading(6, emptyList())

    private fun cards(group: String?) = Block.Cards(emptyList(), null, group = group)

    @Test
    fun `a group is its name and its titles, and one without a name only its titles`() {
        val groups = collectionGroups(listOf(Block.Divider, heading, cards("Первая"), cards(""), heading, cards("Вторая")))

        assertEquals(listOf("Первая", "", "Вторая"), groups.map { it.name })
        assertEquals(listOf(1, null, 4), groups.map { it.nameIndex })
        assertEquals(listOf(2, 3, 5), groups.map { it.cardsIndex })
    }

    @Test
    fun `a heading and posters of the author's own text are no group, nor is that heading a name`() {
        val groups = collectionGroups(listOf(heading, cards(null), heading, cards("")))

        assertEquals(listOf(null), groups.map { it.nameIndex })
        assertEquals(listOf(3), groups.map { it.cardsIndex })
    }
}
