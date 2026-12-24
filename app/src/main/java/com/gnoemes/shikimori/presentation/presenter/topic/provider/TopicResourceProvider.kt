package com.gnoemes.shikimori.presentation.presenter.topic.provider

import com.gnoemes.shikimori.entity.topic.domain.TopicListType

interface TopicResourceProvider {

    val tierlistNamesFailed: String

    /** A comment that is not on the server any more. */
    val commentDeleted: String

    /** «Удалить» came to nothing. */
    val commentNotDeleted: String

    /** The moderators have the report. */
    val reportSent: String

    val reportFailed: String

    fun getListName(type: TopicListType): String

    /** The button that loads the next [limit] of the [left] older comments. */
    fun getCommentsMoreText(limit: Int, left: Int): String
}