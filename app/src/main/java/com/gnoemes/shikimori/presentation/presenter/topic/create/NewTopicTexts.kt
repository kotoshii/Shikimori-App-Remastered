package com.gnoemes.shikimori.presentation.presenter.topic.create

import android.content.Context
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.entity.forum.domain.ForumType
import com.gnoemes.shikimori.utils.nameRes
import javax.inject.Inject

/** The words of a topic's form. */
class NewTopicTexts @Inject constructor(
        private val context: Context
) {

    val created: String
        get() = context.getString(R.string.topic_created)

    /** Refused with no words: the archived server's answer to a ban, and to an account under a week old. */
    val refused: String
        get() = context.getString(R.string.topic_create_refused)

    /** Not taken for its parameters («Invalid parameters»), or for no known reason. */
    val notTaken: String
        get() = context.getString(R.string.topic_create_failed)

    /** The same two for a change of a topic. Its author may always change it, so with no words it is a ban. */
    val changeRefused: String
        get() = context.getString(R.string.topic_edit_refused)

    val changeNotTaken: String
        get() = context.getString(R.string.topic_edit_failed)

    val stillSending: String
        get() = context.getString(R.string.topic_create_still_sending)

    fun section(section: ForumType): String = context.getString(section.nameRes)
}
