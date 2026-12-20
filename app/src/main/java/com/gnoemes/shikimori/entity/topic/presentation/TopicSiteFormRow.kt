package com.gnoemes.shikimori.entity.topic.presentation

import androidx.annotation.StringRes

/** The top of a topic list: opens the site's form for a new topic of its kind, which the app does not have. */
data class TopicSiteFormRow(@StringRes val name: Int)
