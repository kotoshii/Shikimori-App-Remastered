package com.gnoemes.shikimori.entity.topic.presentation

import com.gnoemes.shikimori.entity.common.presentation.richtext.LinkTarget

/** The topic page's post. */
data class TopicViewModel(
        val id: Long,
        /** In reading order (TopicPageRows.kt). */
        val rows: List<Any>,
        val commentsCount: Long,
        /** The title a review is about, to be loaded into the place of [TopicLinkedSkeletonRow]. */
        val reviewed: LinkTarget.Screen?
)
