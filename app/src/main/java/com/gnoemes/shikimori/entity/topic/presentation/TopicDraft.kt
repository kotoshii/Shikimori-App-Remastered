package com.gnoemes.shikimori.entity.topic.presentation

import com.gnoemes.shikimori.entity.common.presentation.LinkRow
import com.gnoemes.shikimori.entity.forum.domain.ForumType
import com.google.gson.annotations.SerializedName

/** What the form of a topic has in it, with the text as it was typed. A change of a topic has no [section]: it cannot be changed. */
//saved on the device as JSON (TopicDraftStore): fixed names (BUGS #21). A draft outlives an update of the app: a field added later is null in
//an older one
data class TopicDraft(
        @field:SerializedName("title") val title: String,
        @field:SerializedName("section") val section: ForumType?,
        @field:SerializedName("linked") val linked: LinkRow?,
        @field:SerializedName("text") val text: String
)
