package com.gnoemes.shikimori.presentation.presenter.topic.converter

import com.gnoemes.shikimori.entity.common.presentation.richtext.Block
import com.gnoemes.shikimori.entity.common.presentation.richtext.Card

/** A collection's group in the collection's text. */
internal class CollectionGroup(
        /** Empty when it has none. */
        val name: String,
        /** The block with its name. */
        val nameIndex: Int?,
        /** The block with its titles. */
        val cardsIndex: Int,
        val cards: List<Card>
)

/** The groups among a collection's [blocks]; a heading or posters of the author's own text are none. */
internal fun collectionGroups(blocks: List<Block>): List<CollectionGroup> = blocks.mapIndexedNotNull { index, block ->
    val name = (block as? Block.Cards)?.group ?: return@mapIndexedNotNull null
    val nameIndex = (index - 1).takeIf { name.isNotEmpty() && blocks.getOrNull(it) is Block.Heading }
    CollectionGroup(name, nameIndex, index, block.cards)
}
