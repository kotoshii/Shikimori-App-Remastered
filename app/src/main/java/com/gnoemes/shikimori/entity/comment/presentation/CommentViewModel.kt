package com.gnoemes.shikimori.entity.comment.presentation

import com.gnoemes.shikimori.entity.comment.domain.CommentableType
import com.gnoemes.shikimori.entity.common.presentation.richtext.RichText
import com.gnoemes.shikimori.entity.topic.presentation.TopicUserViewModel
import org.joda.time.DateTime

/**
 * @param body the text as its author typed it, with its tags: what «Цитировать» quotes
 * @param isBeingDeleted the server has been asked to delete it: faded until the answer
 */
data class CommentViewModel(
        val id: Long,
        val userId: Long,
        val commentableId: Long,
        val commentableType: CommentableType,
        val userData: TopicUserViewModel,
        val dateCreated: DateTime,
        val body: String?,
        val content: RichText,
        val isOfftopic: Boolean,
        val isSummary: Boolean,
        val isEditable: Boolean,
        val isBeingDeleted: Boolean = false
)