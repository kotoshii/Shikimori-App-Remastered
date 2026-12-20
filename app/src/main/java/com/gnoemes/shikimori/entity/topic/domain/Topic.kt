package com.gnoemes.shikimori.entity.topic.domain

import com.gnoemes.shikimori.entity.common.domain.LinkedContent
import com.gnoemes.shikimori.entity.common.domain.Type
import com.gnoemes.shikimori.entity.user.domain.UserBrief
import org.joda.time.DateTime

data class Topic(
        val id: Long,
        val title: String,
        val description: String?,
        val descriptionHtml: String?,
        val footer: String?,
        val dateCreated: DateTime,
        val commentsCount: Long,
        //the api's own name: a topic needs no forum type, so one in a forum the app does not know opens
        //too (BUGS #41)
        val forumName: String,
        /** The topic's page on the site, `<forum>/<id>`, which the site redirects to the full address. */
        val url: String,
        val user: UserBrief,
        val type: TopicType,
        val linkedType: Type,
        /** What the topic is about; a critique's title too, which the api keeps inside the critique. */
        val linked: LinkedContent?,
        /** Only of a critique's topic. */
        val critique: Critique?,
        val isViewed: Boolean,
        val event : TopicEvent,
        val episode : String?
)