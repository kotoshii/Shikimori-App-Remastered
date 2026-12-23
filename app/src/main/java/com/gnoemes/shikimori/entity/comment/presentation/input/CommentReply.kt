package com.gnoemes.shikimori.entity.comment.presentation.input

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/**
 * A comment that the new one answers («Ответить»). Its tag in the text, `[comment=1;2], `, is what is sent (`ReplyTexts.reply`);
 * the tag has only numbers, so the line over the box shows the [nickname] (P15-T1 Q67).
 */
@Parcelize
data class CommentReply(val commentId: Long, val userId: Long, val nickname: String) : Parcelable
