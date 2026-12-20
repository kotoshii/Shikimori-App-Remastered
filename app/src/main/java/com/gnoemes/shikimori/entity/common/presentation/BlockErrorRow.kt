package com.gnoemes.shikimori.entity.common.presentation

import androidx.annotation.StringRes

/** In the place of a block that did not load, on a page made as one list: what failed, and «Повторить». */
data class BlockErrorRow<Block : Any>(val block: Block, @StringRes val text: Int)
