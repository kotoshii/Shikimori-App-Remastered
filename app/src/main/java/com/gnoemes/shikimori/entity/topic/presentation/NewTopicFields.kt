package com.gnoemes.shikimori.entity.topic.presentation

import com.gnoemes.shikimori.entity.forum.domain.ForumType

/** The fields over the text of a new topic; [isLocked] while it is being sent. */
data class NewTopicFields(
        val title: String,
        val section: ForumType?,
        val isLocked: Boolean
)
