package com.gnoemes.shikimori.entity.topic.presentation

import com.gnoemes.shikimori.entity.common.presentation.SkeletonItem

/** A topic's card while its list loads; [hasPicture] in a list of news. */
data class TopicCardSkeleton(val index: Int, val hasPicture: Boolean) : SkeletonItem

/** The same for a compact card; [isNews]: no tags, and a title of two lines. */
data class TopicCompactCardSkeleton(val index: Int, val isNews: Boolean) : SkeletonItem
