package com.gnoemes.shikimori.entity.topic.presentation

import com.gnoemes.shikimori.entity.user.domain.UserBrief

data class TopicUserViewModel(
        val user: UserBrief,
        val createdDate: String,
        /** A comment's mark. */
        val tag: String? = null,
        /** A comment with the mark «рассылка», which can stand next to the other one. */
        val isBroadcast: Boolean = false
)
