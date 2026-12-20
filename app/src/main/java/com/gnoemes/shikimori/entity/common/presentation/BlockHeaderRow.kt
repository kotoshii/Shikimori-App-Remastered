package com.gnoemes.shikimori.entity.common.presentation

import androidx.annotation.StringRes

/**
 * The title over a block of a page made as one list. [opens]: the block whose full list a tap on the title opens, and then
 * the title has a ›; null for a title that opens nothing.
 */
data class BlockHeaderRow<Block : Any>(@StringRes val title: Int, val opens: Block? = null)
