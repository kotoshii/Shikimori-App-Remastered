package com.gnoemes.shikimori.entity.comment.presentation.input

import android.os.Parcelable
import com.gnoemes.shikimori.entity.comment.domain.CommentableType
import kotlinx.parcelize.Parcelize

/**
 * What the comment input writes to, given by the screen that shows it (P15-T1 spec §2). A dialog's messages are added by
 * their first screen (P15-T1 Q22 a).
 */
sealed class InputTarget : Parcelable {

    /** The draft kept for this target while the app runs (spec §6.3); null when the screen itself keeps the text. */
    abstract val draftKey: String?

    /** A topic's comments (`TOPIC`, the topic's id) or a profile's wall (`USER`, the owner's id). */
    @Parcelize
    data class Comments(val type: CommentableType, val id: Long) : InputTarget() {
        override val draftKey: String
            get() = if (type == CommentableType.USER) "wall:$id" else "topic:$id"
    }

    /**
     * The text of a form that has fields of its own, such as a new topic: the input is the screen's whole page, with those
     * fields over the text, and the screen sends it all (`FormInputHost`).
     */
    @Parcelize
    data object Form : InputTarget() {
        override val draftKey: String?
            get() = null
    }

    /**
     * A club's «Рассылка»: a page as a [Form]'s, sent by its screen too. But the text goes as a comment in the club's own topic,
     * [topicId]: it has a comment's limits, and its draft is kept as the comments' are.
     */
    @Parcelize
    data class Broadcast(val topicId: Long) : InputTarget() {
        override val draftKey: String
            get() = "broadcast:$topicId"
    }
}
