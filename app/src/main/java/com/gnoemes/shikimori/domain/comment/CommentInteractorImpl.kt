package com.gnoemes.shikimori.domain.comment

import com.gnoemes.shikimori.data.repository.comments.CommentRepository
import com.gnoemes.shikimori.entity.comment.domain.Comment
import com.gnoemes.shikimori.entity.comment.domain.CommentableType
import com.gnoemes.shikimori.entity.common.domain.WriteResult
import com.gnoemes.shikimori.utils.applyErrorHandlerAndSchedulers
import com.gnoemes.shikimori.entity.common.domain.Page
import com.gnoemes.shikimori.utils.applySingleSchedulers
import io.reactivex.Single
import javax.inject.Inject

class CommentInteractorImpl @Inject constructor(
        private val repository: CommentRepository
) : CommentInteractor {

    override fun getList(id: Long, type: CommentableType, page: Int, limit: Int, desc: Int): Single<Page<Comment>> =
            repository.getList(id, type, page, limit, desc)
                    .applyErrorHandlerAndSchedulers()

    override fun getComment(id: Long): Single<Comment> =
            repository.getComment(id)
                    .applyErrorHandlerAndSchedulers()

    //the writes fold their errors into the result, so only the threads are set here
    override fun broadcast(topicId: Long, body: String): Single<WriteResult<Comment>> =
            repository.broadcast(topicId, body)
                    .applySingleSchedulers()

    override fun delete(id: Long): Single<WriteResult<Unit>> =
            repository.delete(id)
                    .applySingleSchedulers()
}