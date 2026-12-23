package com.gnoemes.shikimori.data.network

import com.gnoemes.shikimori.entity.editor.data.EditorLookupResponse
import com.gnoemes.shikimori.entity.editor.data.PreviewRequest
import io.reactivex.Single
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

/** The calls the site's own editor makes, for the comment input. */
interface ShikiEditorApi {

    /**
     * Renders BB text to HTML and stores nothing: 200 `{html, JS_EXPORTS}`. A POST, since a long text
     * does not fit in an address; it passes the site's CSRF check only with the login token.
     */
    @POST("/api/shiki_editor/preview")
    fun preview(@Body request: PreviewRequest): Single<Response<ResponseBody>>

    /**
     * Who wrote a topic or a comment, by id; one id at a time here. Not in the api docs, needs no login.
     * An unknown id answers 200 with null in its place.
     */
    @GET("/api/shiki_editor")
    fun lookup(@Query("topic") topicId: Long? = null,
               @Query("comment") commentId: Long? = null): Single<EditorLookupResponse>
}
