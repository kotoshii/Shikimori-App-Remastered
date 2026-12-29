package com.gnoemes.shikimori.presentation.presenter.comment.input

import android.content.Context
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.utils.grouped
import javax.inject.Inject

/** The comment input's own words (P15-T1 spec §11, S7-P8). */
class CommentInputTexts @Inject constructor(
        private val context: Context
) {

    /** A post refused with no words: the archived server's answer to a ban, an account under a day old or a closed topic. */
    fun postRefused(isTopic: Boolean): String =
            context.getString(if (isTopic) R.string.comment_input_refused_topic else R.string.comment_input_refused)


    /** A post the server did not take for its parameters («Invalid parameters», P15-T1 Q25), or for no known reason. */
    val postNotTaken: String
        get() = context.getString(R.string.comment_input_not_taken)

    /** «Рассылка»: the comment is there, and is on its way to the club's members. */
    val broadcastSent: String
        get() = context.getString(R.string.club_broadcast_sent)

    /** The server took it as any other comment, as from one who is not an admin of the club any more. */
    val broadcastOnlyComment: String
        get() = context.getString(R.string.club_broadcast_only_comment)

    /** The same two for a comment being changed: the first is what a day after its post comes to (S7-P8). */
    val editRefused: String
        get() = context.getString(R.string.comment_edit_refused)

    val editNotTaken: String
        get() = context.getString(R.string.comment_edit_not_taken)

    /** The comment to be changed did not load. */
    val editNotLoaded: String
        get() = context.getString(R.string.comment_edit_not_loaded)

    //why a tap on a comment's sheet could not be answered now
    val stillSending: String
        get() = context.getString(R.string.comment_input_still_sending)

    val stillLoading: String
        get() = context.getString(R.string.comment_input_still_loading)

    val stillUploading: String
        get() = context.getString(R.string.comment_input_still_uploading)

    val previewFailed: String
        get() = context.getString(R.string.comment_input_preview_failed)

    /** What the lookup of a pasted address found: whose the comment or the topic is. */
    fun postBy(isComment: Boolean, nickname: String): String =
            context.getString(if (isComment) R.string.comment_ask_post_comment else R.string.comment_ask_post_topic, nickname)

    fun noPost(isComment: Boolean): String =
            context.getString(if (isComment) R.string.comment_ask_post_no_comment else R.string.comment_ask_post_no_topic)

    fun uploading(number: Int, total: Int, percent: Int): String =
            if (total == 1) context.getString(R.string.comment_upload_one, percent)
            else context.getString(R.string.comment_upload_several, number, total, percent)

    /** The picture is all sent, its tag has not come yet. */
    fun processing(number: Int, total: Int): String =
            if (total == 1) context.getString(R.string.comment_upload_processing)
            else context.getString(R.string.comment_upload_processing_several, number, total)

    val cancelUpload: String
        get() = context.getString(R.string.comment_upload_cancel)

    fun uploadFailed(count: Int): String =
            if (count == 1) context.getString(R.string.comment_upload_failed)
            else context.getString(R.string.comment_upload_failed_several, count)

    fun removeFailed(count: Int): String =
            context.getString(if (count == 1) R.string.comment_upload_remove else R.string.comment_upload_remove_several)

    /** Why a picture was not even sent: its file cannot be read. */
    val pictureUnreadable: String
        get() = context.getString(R.string.comment_upload_unreadable)

    fun pictureShrunk(width: Int, height: Int): String = context.getString(R.string.comment_upload_shrunk, width, height)

    fun picturesShrunk(count: Int): String = context.getString(R.string.comment_upload_shrunk_several, count)

    fun tooManyPictures(max: Int): String = context.getString(R.string.comment_upload_limit, max)

    /** «9 412 / 10 000»: the thousands apart, as Russian writes them. */
    fun counter(length: Int, max: Int): String =
            context.getString(R.string.comment_input_counter, length.grouped(), max.grouped())

    /** «Не меньше 230 символов: сейчас 110». */
    fun tooShort(length: Int, min: Int): String =
            if (length == 0) context.getString(R.string.comment_input_shortest, min)
            else context.getString(R.string.comment_input_too_short, min, length)
}
