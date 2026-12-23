package com.gnoemes.shikimori.entity.comment.presentation.input

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/**
 * A text the user has not sent yet, kept per target while the app runs and in the screen's saved state when
 * Android closes the app in the background (P15-T1 spec §6.3). The selection is `[selectionStart, selectionEnd)`.
 *
 * @param replies the comments that «Ответить» put tags into the text for, for their nicknames; a tag may be gone from it since
 * @param editOf the own comment this text is to replace; null for a new one
 */
@Parcelize
data class CommentDraft(
        val text: String,
        val selectionStart: Int,
        val selectionEnd: Int,
        val isOfftopic: Boolean,
        val replies: List<CommentReply> = emptyList(),
        val editOf: Long? = null
) : Parcelable
