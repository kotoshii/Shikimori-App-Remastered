package com.gnoemes.shikimori.presentation.presenter.topic.converter

import android.content.Context
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.entity.comment.domain.Comment
import com.gnoemes.shikimori.entity.comment.presentation.CommentViewModel
import com.gnoemes.shikimori.entity.topic.presentation.TopicUserViewModel
import com.gnoemes.shikimori.presentation.presenter.common.converter.HtmlContentParser
import com.gnoemes.shikimori.utils.appendHostIfNeed
import com.gnoemes.shikimori.utils.date.DateTimeConverter
import javax.inject.Inject

class CommentViewModelConverterImpl @Inject constructor(
        private val context: Context,
        private val dateTimeConverter: DateTimeConverter,
        private val parser: HtmlContentParser
) : CommentViewModelConverter {

    override fun apply(t: List<Comment>): List<CommentViewModel> =
            t.map { convertComment(it) }

    override fun convertComment(it: Comment): CommentViewModel {
        val tag = if (it.isOfftopic) context.getString(R.string.topic_tag_offtopic) else null
        val userData = TopicUserViewModel(it.user, dateTimeConverter.convertPostTime(it.dateCreated), tag)
        //a comment's page on the site shows it, a poll in it too (BB_CODES.md §6)
        val content = parser.parse(it.bodyHtml, "/comments/${it.id}".appendHostIfNeed())


        return CommentViewModel(
                it.id,
                it.userId,
                it.commentableId,
                it.commentableType,
                userData,
                it.body,
                content,
                it.isOfftopic,
                it.isSummary,
                it.isEditable
        )
    }
}