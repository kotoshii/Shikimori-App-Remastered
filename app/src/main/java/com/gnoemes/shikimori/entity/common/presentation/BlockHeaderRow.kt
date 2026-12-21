package com.gnoemes.shikimori.entity.common.presentation

import androidx.annotation.StringRes

/**
 * The title over a block of a page made as one list. [opens]: the block whose full list a tap on the title opens, and then
 * the title has a ›; null for a title that opens nothing. [name]: the one in a title such as «Тирлист %s». [count]: how many
 * the block has. [site]: a button at the end of the title that opens the site.
 */
data class BlockHeaderRow<Block : Any>(
        @StringRes val title: Int,
        val opens: Block? = null,
        val name: String? = null,
        val count: Int? = null,
        val site: BlockSiteButton<Block>? = null
)

data class BlockSiteButton<Block : Any>(val block: Block, @StringRes val text: Int)
