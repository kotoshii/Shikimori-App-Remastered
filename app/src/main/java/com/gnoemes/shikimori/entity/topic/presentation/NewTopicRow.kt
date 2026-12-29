package com.gnoemes.shikimori.entity.topic.presentation

/**
 * The top of «Форум» and of a list that a user may start a topic in: opens the app's own form. [isStarted]: the user has begun one, and it
 * waits on the phone, one for all the sections.
 */
data class NewTopicRow(val isStarted: Boolean)
