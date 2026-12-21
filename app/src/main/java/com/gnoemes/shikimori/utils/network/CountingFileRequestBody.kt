package com.gnoemes.shikimori.utils.network

import okhttp3.MediaType
import okhttp3.RequestBody
import okio.Buffer
import okio.BufferedSink
import okio.Okio
import java.io.File

/**
 * A file as a request body that tells how much of it went out, for the upload's progress.
 *
 * The body can be written more than once, so each write opens the file again and counts from 0:
 * the rate limiter sends a request again after a 429, the authenticator after a 401. A debug build's
 * log also copies the whole body into memory before the send; that write goes into an okio [Buffer]
 * and is not counted. The real send writes into the socket's buffered sink, never a [Buffer]
 * (OkHttp 3.10.0 `CallServerInterceptor`).
 *
 * [onProgress] gets the bytes sent and the file's size, on the thread that sends the request, never the main one.
 */
class CountingFileRequestBody(
        private val file: File,
        private val contentType: MediaType?,
        private val onProgress: (sent: Long, total: Long) -> Unit
) : RequestBody() {

    override fun contentType(): MediaType? = contentType

    override fun contentLength(): Long = file.length()

    override fun writeTo(sink: BufferedSink) {
        val counted = sink !is Buffer
        val total = contentLength()
        var sent = 0L
        if (counted) onProgress(sent, total)
        Okio.source(file).use { source ->
            while (true) {
                val read = source.read(sink.buffer(), SEGMENT)
                if (read == -1L) break
                sink.emitCompleteSegments()
                sent += read
                if (counted) onProgress(sent, total)
            }
        }
    }

    private companion object {
        const val SEGMENT = 8192L
    }
}
