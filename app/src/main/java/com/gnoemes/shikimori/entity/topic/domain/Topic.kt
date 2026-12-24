package com.gnoemes.shikimori.entity.topic.domain

import com.gnoemes.shikimori.entity.common.domain.LinkedContent
import com.gnoemes.shikimori.entity.common.domain.Type
import com.gnoemes.shikimori.entity.user.domain.UserBrief
import com.google.gson.annotations.SerializedName
import org.joda.time.DateTime

//saved on the device as JSON (HomeCopyStore): fixed names (BUGS #21)
data class Topic(
        @field:SerializedName("id") val id: Long,
        @field:SerializedName("title") val title: String,
        @field:SerializedName("description") val description: String?,
        @field:SerializedName("descriptionHtml") val descriptionHtml: String?,
        @field:SerializedName("footer") val footer: String?,
        @field:SerializedName("dateCreated") val dateCreated: DateTime,
        @field:SerializedName("commentsCount") val commentsCount: Long,
        //the api's own name: a topic needs no forum type, so one in a forum the app does not know opens
        //too (BUGS #41)
        @field:SerializedName("forumName") val forumName: String,
        /** The topic's page on the site; of a critique, a review or a tierlist, their own page. */
        @field:SerializedName("url") val url: String,
        @field:SerializedName("user") val user: UserBrief,
        @field:SerializedName("type") val type: TopicType,
        @field:SerializedName("linkedType") val linkedType: Type,
        /** Of what the topic is about, also when the app has no [linked] for it: a tierlist. */
        @field:SerializedName("linkedId") val linkedId: Long?,
        /** What the topic is about; a critique's title too, which the api keeps inside the critique. */
        @field:SerializedName("linked") val linked: LinkedContent?,
        /** Only of a critique's topic. */
        @field:SerializedName("critique") val critique: Critique?,
        @field:SerializedName("isViewed") val isViewed: Boolean,
        @field:SerializedName("event") val event: TopicEvent,
        @field:SerializedName("episode") val episode: String?,
        /** Only of news: «аниме», «трейлер»… Null in a topic saved before the app read them. */
        @field:SerializedName("tags") val tags: List<String>? = null
) {

    /**
     * Without the texts that a compact card does not show: a critique's alone can be 190 thousand characters. A collection
     * and a tierlist keep their own, as nothing else says that they have spoilers or are 18+.
     */
    fun withoutText(): Topic = copy(
            description = null,
            descriptionHtml = descriptionHtml.takeIf { type == TopicType.COLLECTION || type == TopicType.TIERLIST },
            footer = null
    )
}
