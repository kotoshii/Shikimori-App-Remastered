package com.gnoemes.shikimori.domain.comment

import com.gnoemes.shikimori.data.local.picture.UploadPictureStore
import com.gnoemes.shikimori.data.repository.comments.CommentRepository
import com.gnoemes.shikimori.data.repository.editor.EditorRepository
import com.gnoemes.shikimori.data.repository.user.UserRepository
import com.gnoemes.shikimori.entity.comment.domain.Comment
import com.gnoemes.shikimori.entity.comment.domain.CommentableType
import com.gnoemes.shikimori.entity.common.domain.WriteResult
import com.gnoemes.shikimori.entity.editor.domain.PostAuthor
import com.gnoemes.shikimori.entity.editor.domain.PreparedPicture
import com.gnoemes.shikimori.entity.user.domain.UserBrief
import com.gnoemes.shikimori.utils.applyErrorHandlerAndSchedulers
import com.gnoemes.shikimori.utils.applySingleSchedulers
import io.reactivex.Maybe
import io.reactivex.Single
import java.io.File
import javax.inject.Inject

class CommentInputInteractorImpl @Inject constructor(
        private val comments: CommentRepository,
        private val editor: EditorRepository,
        private val users: UserRepository,
        private val pictures: UploadPictureStore
) : CommentInputInteractor {

    //the writes fold their errors into the result, so only the threads are set here
    override fun post(commentableId: Long, type: CommentableType, body: String, isOfftopic: Boolean): Single<WriteResult<Comment>> =
            comments.create(commentableId, type, body, isOfftopic)
                    .applySingleSchedulers()

    override fun edit(id: Long, body: String): Single<WriteResult<Comment>> =
            comments.update(id, body)
                    .applySingleSchedulers()

    override fun preparePicture(address: String): Single<PreparedPicture> =
            pictures.prepare(address)
                    .applySingleSchedulers()

    override fun upload(file: File, mediaType: String, onProgress: (sent: Long, total: Long) -> Unit): Single<WriteResult<String>> =
            editor.upload(file, mediaType, onProgress)
                    .applySingleSchedulers()

    override fun preview(text: String): Single<WriteResult<String>> =
            editor.preview(text)
                    .applySingleSchedulers()

    override fun searchUsers(search: String): Single<List<UserBrief>> =
            users.searchUsers(search, page = 1, limit = USER_SEARCH_LIMIT)
                    .map { it.items }
                    .applyErrorHandlerAndSchedulers()

    override fun lookupTopic(id: Long): Maybe<PostAuthor> =
            editor.lookupTopic(id)
                    .applyErrorHandlerAndSchedulers()

    override fun lookupComment(id: Long): Maybe<PostAuthor> =
            editor.lookupComment(id)
                    .applyErrorHandlerAndSchedulers()

    private companion object {
        /** As many as the site's @ list gets: it asks for 7, and the api adds a row when there are more. */
        const val USER_SEARCH_LIMIT = 8
    }
}
