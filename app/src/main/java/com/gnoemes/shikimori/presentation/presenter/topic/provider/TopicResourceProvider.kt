package com.gnoemes.shikimori.presentation.presenter.topic.provider

import com.gnoemes.shikimori.entity.topic.domain.TopicListType

interface TopicResourceProvider {

    fun getListName(type: TopicListType): String

    fun getCommentsMoreText(limit: Int, diff: Int?): String
}