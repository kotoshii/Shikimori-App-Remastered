package com.gnoemes.shikimori.data.repository.comments

import com.gnoemes.shikimori.data.local.topic.WrittenTopics
import com.gnoemes.shikimori.data.network.CommentApi
import com.gnoemes.shikimori.data.network.CommentWriteApi
import com.gnoemes.shikimori.data.repository.common.WriteAnswerReader
import com.gnoemes.shikimori.data.repository.comments.converter.CommentResponseConverter
import com.gnoemes.shikimori.entity.comment.data.CommentCreateBody
import com.gnoemes.shikimori.entity.comment.data.CommentCreateRequest
import com.gnoemes.shikimori.entity.comment.data.CommentUpdateBody
import com.gnoemes.shikimori.entity.comment.data.CommentUpdateRequest
import com.gnoemes.shikimori.entity.comment.domain.Comment
import com.gnoemes.shikimori.entity.comment.domain.CommentableType
import com.gnoemes.shikimori.entity.common.domain.Page
import com.gnoemes.shikimori.entity.common.domain.WriteResult
import io.reactivex.Single
import okhttp3.ResponseBody
import retrofit2.Response
import javax.inject.Inject

class CommentRepositoryImpl @Inject constructor(
        private val api: CommentApi,
        private val writeApi: CommentWriteApi,
        private val reader: WriteAnswerReader,
        private val written: WrittenTopics,
        private val converter: CommentResponseConverter
) : CommentRepository {

    override fun getList(id: Long, type: CommentableType, page: Int, limit: Int, desc: Int): Single<Page<Comment>> =
            api.getComments(id, type.type, page, limit, desc)
                    .map { rows -> Page.withExtraRow(rows, limit) { it.id } }
                    .map { it.map(converter::apply) }

    override fun getComment(id: Long): Single<Comment> =
            api.getComment(id)
                    .map(converter::convertResponse)

    override fun create(commentableId: Long, type: CommentableType, body: String, isOfftopic: Boolean): Single<WriteResult<Comment>> =
            create(CommentCreateRequest(CommentCreateBody(body, commentableId, type, isOfftopic)))

    override fun broadcast(topicId: Long, body: String): Single<WriteResult<Comment>> =
            create(CommentCreateRequest(CommentCreateBody(body, topicId, CommentableType.TOPIC, isOfftopic = false), isBroadcast = true))
                    .doOnSuccess { if (it is WriteResult.Done) written.addChange(topicId) }

    private fun create(request: CommentCreateRequest): Single<WriteResult<Comment>> =
            writeApi.create(request)
                    .map(::readComment)
                    .onErrorReturn(reader::failed)

    override fun update(id: Long, body: String): Single<WriteResult<Comment>> =
            writeApi.update(id, CommentUpdateRequest(CommentUpdateBody(body)))
                    .map(::readComment)
                    .onErrorReturn(reader::failed)

    //an empty answer is a refusal, not a delete (WriteAnswerReader)
    override fun delete(id: Long): Single<WriteResult<Unit>> =
            writeApi.delete(id)
                    .map { response -> reader.read(response) { json -> reader.notice(json)?.let { Unit } } }
                    .onErrorReturn(reader::failed)

    private fun readComment(response: Response<ResponseBody>): WriteResult<Comment> =
            reader.read(response) { json -> reader.comment(json)?.let(converter::convertResponse) }
}