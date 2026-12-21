package com.gnoemes.shikimori.data.repository.editor

import com.gnoemes.shikimori.entity.common.domain.WriteResult
import com.gnoemes.shikimori.entity.editor.domain.PostAuthor
import io.reactivex.Maybe
import io.reactivex.Single
import java.io.File

/** The site editor's own calls, for the comment input: pictures, the preview, who wrote a post. */
interface EditorRepository {

    /**
     * Uploads a picture, a JPEG or a PNG ([mediaType]); done gives its tag, `[image=<id>]`. [onProgress]
     * gets the bytes sent and the file's size, on the thread that sends it, from 0 again if the request is sent
     * again. Never fails: a failure is a [WriteResult].
     */
    fun upload(file: File, mediaType: String, onProgress: (sent: Long, total: Long) -> Unit): Single<WriteResult<String>>

    /** The BB text rendered by the server, as HTML; never fails, a failure is a [WriteResult]. */
    fun preview(text: String): Single<WriteResult<String>>

    /** Who wrote a topic; empty for an id the site does not know. */
    fun lookupTopic(id: Long): Maybe<PostAuthor>

    /** Who wrote a comment; empty for an id the site does not know. */
    fun lookupComment(id: Long): Maybe<PostAuthor>
}
