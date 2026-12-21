package com.gnoemes.shikimori.data.repository.editor

import com.gnoemes.shikimori.data.network.ShikiEditorApi
import com.gnoemes.shikimori.data.network.UserImageApi
import com.gnoemes.shikimori.data.repository.common.WriteAnswerReader
import com.gnoemes.shikimori.entity.common.domain.WriteResult
import com.gnoemes.shikimori.entity.editor.data.EditorLookupEntryResponse
import com.gnoemes.shikimori.entity.editor.data.PreviewRequest
import com.gnoemes.shikimori.entity.editor.domain.PostAuthor
import com.gnoemes.shikimori.utils.network.CountingFileRequestBody
import io.reactivex.Maybe
import io.reactivex.Single
import okhttp3.MediaType
import okhttp3.MultipartBody
import java.io.File
import javax.inject.Inject

class EditorRepositoryImpl @Inject constructor(
        private val api: ShikiEditorApi,
        private val imageApi: UserImageApi,
        private val reader: WriteAnswerReader
) : EditorRepository {

    override fun upload(file: File, mediaType: String, onProgress: (sent: Long, total: Long) -> Unit): Single<WriteResult<String>> =
            Single.defer {
                val body = CountingFileRequestBody(file, MediaType.parse(mediaType), onProgress)
                //the server writes the file's name into the picture's `alt`, so it gets none of the user's
                imageApi.upload(LINKED_TYPE, MultipartBody.Part.createFormData(IMAGE_PART, fileName(mediaType), body))
            }
                    .map { response -> reader.read(response, reader::bbcode) }
                    .onErrorReturn(reader::failed)

    override fun preview(text: String): Single<WriteResult<String>> =
            api.preview(PreviewRequest(text))
                    .map { response -> reader.read(response, reader::html) }
                    .onErrorReturn(reader::failed)

    override fun lookupTopic(id: Long): Maybe<PostAuthor> =
            api.lookup(topicId = id)
                    .flatMapMaybe { it.topics?.get(id.toString()).toAuthor() }

    override fun lookupComment(id: Long): Maybe<PostAuthor> =
            api.lookup(commentId = id)
                    .flatMapMaybe { it.comments?.get(id.toString()).toAuthor() }

    private fun EditorLookupEntryResponse?.toAuthor(): Maybe<PostAuthor> {
        val nickname = this?.text?.trim()
        return if (this == null || nickname.isNullOrEmpty()) Maybe.empty()
        else Maybe.just(PostAuthor(id, userId, nickname))
    }

    private fun fileName(mediaType: String): String = if (mediaType == PNG) "image.png" else "image.jpg"

    private companion object {
        const val IMAGE_PART = "image"

        /** Only stored by the server; the site's editor sends `Comment` for every form. */
        const val LINKED_TYPE = "Comment"

        const val PNG = "image/png"
    }
}
