package com.gnoemes.shikimori.entity.topic.presentation

/** The fields over the text of a topic; [section] is its name, null for none yet. [isLocked] while the topic is being sent. */
data class TopicFormFields(
        val title: String,
        val section: String?,
        val isLocked: Boolean
)
