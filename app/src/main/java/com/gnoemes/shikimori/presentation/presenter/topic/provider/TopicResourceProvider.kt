package com.gnoemes.shikimori.presentation.presenter.topic.provider

import com.gnoemes.shikimori.entity.topic.domain.TopicListType

interface TopicResourceProvider {

    val tierlistNamesFailed: String

    /** A comment that is not on the server any more. */
    val commentDeleted: String

    fun getListName(type: TopicListType): String

    fun getCommentsMoreText(limit: Int, diff: Int?): String
}