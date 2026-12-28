package com.gnoemes.shikimori.data.repository.comments

import com.gnoemes.shikimori.entity.comment.domain.Comment
import com.gnoemes.shikimori.entity.comment.domain.CommentableType
import com.gnoemes.shikimori.entity.common.domain.Page
import com.gnoemes.shikimori.entity.common.domain.WriteResult
import io.reactivex.Single

interface CommentRepository {

    fun getList(id : Long, type : CommentableType, page : Int, limit : Int, desc : Int) : Single<Page<Comment>>

    /** One comment; a deleted one fails with 404. */
    fun getComment(id: Long): Single<Comment>

    /** Posts a comment under a topic or on a profile; never fails, a failure is a [WriteResult]. */
    fun create(commentableId: Long, type: CommentableType, body: String, isOfftopic: Boolean): Single<WriteResult<Comment>>

    /**
     * Posts a comment in a club's own topic that every member of the club gets as a private message too; never fails, a failure is a
     * [WriteResult]. From one who is not an admin of the club the server takes it as any other comment ([Comment.isBroadcast]).
     */
    fun broadcast(topicId: Long, body: String): Single<WriteResult<Comment>>

    /** Changes an own comment's text; never fails, a failure is a [WriteResult]. */
    fun update(id: Long, body: String): Single<WriteResult<Comment>>

    /** Deletes a comment; never fails, a failure is a [WriteResult]. */
    fun delete(id: Long): Single<WriteResult<Unit>>
}