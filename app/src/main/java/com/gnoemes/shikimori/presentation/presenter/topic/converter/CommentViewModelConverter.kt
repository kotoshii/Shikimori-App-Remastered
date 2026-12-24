package com.gnoemes.shikimori.presentation.presenter.topic.converter

import com.gnoemes.shikimori.entity.comment.domain.Comment
import com.gnoemes.shikimori.entity.comment.presentation.CommentViewModel
import io.reactivex.functions.Function

interface CommentViewModelConverter : Function<List<Comment>, List<CommentViewModel>> {

    fun convertComment(it : Comment) : CommentViewModel

    /** The [comment] with the «оффтоп» mark, or without it. */
    fun withMark(comment: CommentViewModel, isOfftopic: Boolean): CommentViewModel
}