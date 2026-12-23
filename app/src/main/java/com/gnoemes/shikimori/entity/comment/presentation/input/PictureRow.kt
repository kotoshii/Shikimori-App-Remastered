package com.gnoemes.shikimori.entity.comment.presentation.input

import java.io.File

/** The comment input's row about the pictures being uploaded (S9 §3.6): one for all of them. */
sealed class PictureRow {

    abstract val text: String

    /** What its ✕ does, for TalkBack. */
    abstract val remove: String

    /**
     * The upload runs: [picture] is the one being sent, null until it is made ready; [percent] of 100 is how much of them
     * all went out.
     */
    data class Sending(override val text: String, override val remove: String, val picture: File?, val percent: Int) : PictureRow()

    /** The upload ended, and one picture or more did not go through. */
    data class Failed(override val text: String, override val remove: String) : PictureRow()
}
