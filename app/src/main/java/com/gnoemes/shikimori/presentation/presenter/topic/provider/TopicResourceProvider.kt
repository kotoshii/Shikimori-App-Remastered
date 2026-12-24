package com.gnoemes.shikimori.presentation.presenter.topic.provider

import com.gnoemes.shikimori.entity.topic.domain.TopicListType
import com.gnoemes.shikimori.entity.topic.presentation.DeleteTarget

interface TopicResourceProvider {

    val tierlistNamesFailed: String

    val ignoredTopicsFailed: String

    /** A review's opinion and votes did not load again. */
    val reviewFailed: String

    /** The moderators have the report. */
    val reportSent: String

    val reportFailed: String

    /** The topic is ignored now, or not any more. */
    fun getIgnored(isIgnored: Boolean): String

    /** It is not on the server any more. */
    fun getDeleted(target: DeleteTarget): String

    /** «Удалить» came to nothing. */
    fun getNotDeleted(target: DeleteTarget): String

    fun getListName(type: TopicListType): String

    /** The button that loads the next [limit] of the [left] older comments. */
    fun getCommentsMoreText(limit: Int, left: Int): String
}