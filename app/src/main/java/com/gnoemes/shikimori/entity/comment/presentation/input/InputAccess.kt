package com.gnoemes.shikimori.entity.comment.presentation.input

import androidx.annotation.StringRes
import com.gnoemes.shikimori.R

/**
 * Whether the user may write a new comment in a place, as the screen that shows the input finds out.
 *
 * @param reason why not: a line says so in the input's place
 */
enum class InputAccess(@StringRes val reason: Int? = null) {
    OPEN,

    /** Not known yet: grey blocks stand in the input's place. */
    LOADING,

    MEMBERS_ONLY(R.string.comment_input_only_members),
    ADMINS_ONLY(R.string.comment_input_only_admins)
}
