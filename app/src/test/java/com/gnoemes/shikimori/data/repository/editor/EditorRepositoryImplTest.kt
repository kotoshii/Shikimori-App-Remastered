package com.gnoemes.shikimori.data.repository.editor

import com.gnoemes.shikimori.data.network.ShikiEditorApi
import com.gnoemes.shikimori.data.network.UserImageApi
import com.gnoemes.shikimori.data.repository.common.WriteAnswerReader
import com.gnoemes.shikimori.entity.common.domain.WriteResult
import com.gnoemes.shikimori.entity.editor.data.EditorLookupResponse
import com.gnoemes.shikimori.entity.editor.data.PreviewRequest
import com.gnoemes.shikimori.entity.editor.domain.PostAuthor
import com.google.gson.Gson
import io.reactivex.Single
import okhttp3.MediaType
import okhttp3.MultipartBody
import okhttp3.ResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Response
import java.io.File

/** The editor's calls: who wrote a post, from the live answers (2026-12-21), and what an upload sends. */
class EditorRepositoryImplTest {

    private val gson = Gson()

    private fun fixture(name: String): String =
            (javaClass.getResourceAsStream("/comment_input/$name.json") ?: error("no test file"))
                    .bufferedReader(Charsets.UTF_8).readText()

    private var lookupAnswer = ""
    private var sentPart: MultipartBody.Part? = null
    private var sentLinkedType: String? = null

    private val api = object : ShikiEditorApi {
        override fun preview(request: PreviewRequest): Single<Response<ResponseBody>> = error("not used")
        override fun lookup(topicId: Long?, commentId: Long?): Single<EditorLookupResponse> =
                Single.just(gson.fromJson(lookupAnswer, EditorLookupResponse::class.java))
    }

    private val imageApi = object : UserImageApi {
        override fun upload(linkedType: String, image: MultipartBody.Part): Single<Response<ResponseBody>> {
            sentLinkedType = linkedType
            sentPart = image
            return Single.just(Response.success(ResponseBody.create(MediaType.parse("application/json"), fixture("upload_200"))))
        }
    }

    private val repository = EditorRepositoryImpl(api, imageApi, WriteAnswerReader(gson))

    @Test
    fun `a topic's author`() {
        lookupAnswer = fixture("editor_lookup_topic")
        assertEquals(PostAuthor(82468, 40990, "Оффтоп-тян"), repository.lookupTopic(82468).blockingGet())
    }

    @Test
    fun `a comment's author`() {
        lookupAnswer = fixture("editor_lookup_comment")
        assertEquals(PostAuthor(14316804, 1158448, "SΣL"), repository.lookupComment(14316804).blockingGet())
    }

    @Test
    fun `an id the site does not know gives nobody`() {
        lookupAnswer = fixture("editor_lookup_missing")
        assertNull(repository.lookupTopic(999999999).blockingGet())
        assertNull(repository.lookupComment(999999999).blockingGet())
    }

    @Test
    fun `an upload sends the picture under a name of its own, not the user's file name`() {
        val file = File.createTempFile("IMG_20261221_private", ".png").apply { deleteOnExit(); writeBytes(ByteArray(10)) }
        val result = repository.upload(file, "image/png") { _, _ -> }.blockingGet()

        assertEquals(WriteResult.Done("[image=3621569]"), result)
        assertEquals("Comment", sentLinkedType)
        val disposition = sentPart!!.headers()!!.get("Content-Disposition")!!
        assertTrue(disposition, disposition.contains("name=\"image\"") && disposition.contains("filename=\"image.png\""))
    }
}
