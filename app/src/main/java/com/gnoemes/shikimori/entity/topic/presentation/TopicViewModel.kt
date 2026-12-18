package com.gnoemes.shikimori.entity.topic.presentation

/** The topic page's post. */
data class TopicViewModel(
        val id: Long,
        val userData: TopicUserViewModel,
        val contentData: TopicContentViewModel,
        val commentsCount : Long,
        val linked: TopicLinkedViewModel?
)