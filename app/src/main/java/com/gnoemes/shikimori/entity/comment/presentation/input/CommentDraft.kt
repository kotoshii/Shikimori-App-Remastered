package com.gnoemes.shikimori.entity.comment.presentation.input

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/**
 * A text the user has not sent yet, kept per target while the app runs and in the screen's saved state when
 * Android closes the app in the background (P15-T1 spec §6.3). The selection is `[selectionStart, selectionEnd)`.
 */
@Parcelize
data class CommentDraft(
        val text: String,
        val selectionStart: Int,
        val selectionEnd: Int,
        val isOfftopic: Boolean
) : Parcelable
