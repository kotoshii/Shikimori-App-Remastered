package com.gnoemes.shikimori.entity.topic.presentation

/**
 * The fields over the text of a topic; [section] is its name, null for none yet. [hasPlace]: the section and what the topic is linked
 * to are there; a club's topic has neither. [isLocked] while the topic is being sent.
 */
data class TopicFormFields(
        val title: String,
        val section: String?,
        val hasPlace: Boolean,
        val isLocked: Boolean
)
