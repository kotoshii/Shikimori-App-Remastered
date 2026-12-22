package com.gnoemes.shikimori.presentation.presenter.comment.input

import android.content.Context
import com.gnoemes.shikimori.R
import java.text.NumberFormat
import java.util.Locale
import javax.inject.Inject

/** The comment input's own words (P15-T1 spec §11, S7-P8). */
class CommentInputTexts @Inject constructor(
        private val context: Context
) {

    private val numbers = NumberFormat.getIntegerInstance(Locale("ru"))

    /** A post refused with no words: the archived server's answer to a ban or an account under a day old. */
    val postRefused: String
        get() = context.getString(R.string.comment_input_refused)

    /** A post the server did not take for its parameters («Invalid parameters», P15-T1 Q25), or for no known reason. */
    val postNotTaken: String
        get() = context.getString(R.string.comment_input_not_taken)

    /** What the lookup of a pasted address found: whose the comment or the topic is. */
    fun postBy(isComment: Boolean, nickname: String): String =
            context.getString(if (isComment) R.string.comment_ask_post_comment else R.string.comment_ask_post_topic, nickname)

    fun noPost(isComment: Boolean): String =
            context.getString(if (isComment) R.string.comment_ask_post_no_comment else R.string.comment_ask_post_no_topic)

    /** «9 412 / 10 000»: the thousands apart, as Russian writes them. */
    fun counter(length: Int, max: Int): String =
            context.getString(R.string.comment_input_counter, numbers.format(length), numbers.format(max))
}
