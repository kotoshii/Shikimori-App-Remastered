package com.gnoemes.shikimori.entity.common.presentation

import androidx.annotation.StringRes

/**
 * In the place of a block that did not load, on a page made as one list: what failed, and a button for what can help; without an
 * [action] another try would give the same.
 */
data class BlockErrorRow<Block : Any>(val block: Block, @StringRes val text: Int, val action: BlockErrorAction? = BlockErrorAction.RETRY)

enum class BlockErrorAction {
    RETRY,

    /** To the app, or to the site that no longer knows the user. */
    SIGN_IN,

    /** The user's own on the site. */
    OPEN_SITE_SETTINGS
}
