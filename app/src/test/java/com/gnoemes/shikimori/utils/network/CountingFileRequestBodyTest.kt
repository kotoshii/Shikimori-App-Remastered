package com.gnoemes.shikimori.utils.network

import okio.Buffer
import okio.Okio
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayOutputStream
import java.io.File
import kotlin.random.Random

/** The upload's body: what it counts as sent, and that it can be written again. */
class CountingFileRequestBodyTest {

    private val bytes = Random(7).nextBytes(100_000)

    private val file = File.createTempFile("upload", ".jpg").apply {
        deleteOnExit()
        writeBytes(bytes)
    }

    private val progress = mutableListOf<Pair<Long, Long>>()

    private val body = CountingFileRequestBody(file, null) { sent, total -> progress += sent to total }

    //as OkHttp sends it: a buffered sink over the socket, not an okio Buffer
    private fun send(): ByteArray {
        val out = ByteArrayOutputStream()
        Okio.buffer(Okio.sink(out)).use { body.writeTo(it) }
        return out.toByteArray()
    }

    @Test
    fun `the send counts from 0 to the whole file`() {
        assertArrayEquals(bytes, send())
        assertEquals(0L to 100_000L, progress.first())
        assertEquals(100_000L to 100_000L, progress.last())
        assertTrue(progress.zipWithNext().all { (a, b) -> b.first >= a.first })
    }

    @Test
    fun `the debug log's copy into memory is not counted`() {
        val copy = Buffer()
        body.writeTo(copy)
        assertArrayEquals(bytes, copy.readByteArray())
        assertTrue(progress.isEmpty())
    }

    @Test
    fun `a send made again reads the file again and counts from 0`() {
        send()
        val firstCount = progress.size
        assertArrayEquals(bytes, send())
        assertEquals(0L to 100_000L, progress[firstCount])
        assertEquals(100_000L to 100_000L, progress.last())
    }
}
