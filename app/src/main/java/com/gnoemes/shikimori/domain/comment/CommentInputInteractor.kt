package com.gnoemes.shikimori.domain.comment

import com.gnoemes.shikimori.entity.comment.domain.Comment
import com.gnoemes.shikimori.entity.comment.domain.CommentableType
import com.gnoemes.shikimori.entity.common.domain.WriteResult
import com.gnoemes.shikimori.entity.editor.domain.PostAuthor
import com.gnoemes.shikimori.entity.user.domain.UserBrief
import io.reactivex.Maybe
import io.reactivex.Single
import java.io.File

/**
 * The comment input's calls (P15-T1). The writes never fail: what they came to is a [WriteResult],
 * the same for every place the input is shown. The reads fail as the app's other requests do.
 */
interface CommentInputInteractor {

    fun post(commentableId: Long, type: CommentableType, body: String, isOfftopic: Boolean): Single<WriteResult<Comment>>

    fun edit(id: Long, body: String): Single<WriteResult<Comment>>

    /** Done gives the picture's tag, `[image=<id>]`; [onProgress] is called on a background thread. */
    fun upload(file: File, mediaType: String, onProgress: (sent: Long, total: Long) -> Unit): Single<WriteResult<String>>

    /** Done gives the HTML the server rendered. */
    fun preview(text: String): Single<WriteResult<String>>

    /** The @ list: users whose nickname starts with [search]. */
    fun searchUsers(search: String): Single<List<UserBrief>>

    fun lookupTopic(id: Long): Maybe<PostAuthor>

    fun lookupComment(id: Long): Maybe<PostAuthor>
}
