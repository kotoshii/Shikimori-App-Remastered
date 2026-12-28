package com.gnoemes.shikimori.domain.comment

import com.gnoemes.shikimori.entity.app.domain.Constants
import com.gnoemes.shikimori.entity.comment.domain.Comment
import com.gnoemes.shikimori.entity.comment.domain.CommentableType
import com.gnoemes.shikimori.entity.common.domain.Page
import com.gnoemes.shikimori.entity.common.domain.WriteResult
import io.reactivex.Single

interface CommentInteractor {

    fun getList(id: Long, type: CommentableType, page: Int, limit: Int = Constants.COMMENTS_LIMIT, desc: Int = 1): Single<Page<Comment>>

    /** One comment, for the sheet a mention of it opens; a deleted one fails with 404. */
    fun getComment(id: Long): Single<Comment>

    /**
     * A comment in a club's own topic that every member of the club gets as a private message too. Never fails: what it came to is a
     * [WriteResult]. From one who is not an admin of the club the server takes it as any other comment ([Comment.isBroadcast]).
     */
    fun broadcast(topicId: Long, body: String): Single<WriteResult<Comment>>

    /** Never fails: what it came to is a [WriteResult]. */
    fun delete(id: Long): Single<WriteResult<Unit>>
}