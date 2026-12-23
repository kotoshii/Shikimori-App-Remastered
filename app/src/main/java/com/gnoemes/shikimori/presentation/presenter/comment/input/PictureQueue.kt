package com.gnoemes.shikimori.presentation.presenter.comment.input

import com.gnoemes.shikimori.entity.editor.domain.PreparedPicture

/**
 * The pictures on their way into the comment input's text (P15-T1 spec §4.1). They are sent one at a time in the order
 * they were picked, as on the site, and each keeps its own place in the text: where the caret was when it was picked.
 * The place moves with every change of the text, and the pictures of one place end up there in their order, also when
 * an earlier one failed and is sent again later. No Android code: tested on the PC.
 *
 * A run is the pictures sent one after another until none waits; the ones that failed wait for the user after it.
 */
class PictureQueue {

    /** [order]: its number among all the picked ones; [prepared]: the file to send, once it is made. */
    class Picture(val order: Int, val address: String, place: Int) {
        var place: Int = place
            internal set
        var prepared: PreparedPicture? = null
    }

    private val waiting = mutableListOf<Picture>()
    private val failed = mutableListOf<Picture>()
    private var picked = 0

    /** The picture being sent. */
    var current: Picture? = null
        private set

    /** How many pictures the run has, and how many of them are done with, failed or not. */
    var total = 0
        private set
    var finished = 0
        private set

    val isRunning: Boolean
        get() = total > 0

    val failedCount: Int
        get() = failed.size

    /** Puts the pictures at the end, all at one [place]; returns how many were too many ([MAX]). */
    fun add(addresses: List<String>, place: Int): Int {
        val held = waiting.size + failed.size + if (current == null) 0 else 1
        val taken = addresses.take(MAX - held)
        taken.forEach { waiting += Picture(picked++, it, place) }
        total += taken.size
        return addresses.size - taken.size
    }

    /** The next picture to send; null when there is none, and the run is over. */
    fun next(): Picture? {
        current = if (waiting.isEmpty()) null else waiting.removeAt(0)
        if (current == null) endRun()
        return current
    }

    /** The picture being sent goes into the text, as a tag of [tagLength] characters; returns its place. */
    fun finish(tagLength: Int): Int {
        val done = checkNotNull(current)
        current = null
        finished++
        (waiting + failed)
                .filter { it.place > done.place || it.place == done.place && it.order > done.order }
                .forEach { it.place += tagLength }
        return done.place
    }

    /** The picture being sent did not go through: it waits for the user, and the others go on. */
    fun fail() {
        failed += checkNotNull(current)
        current = null
        finished++
    }

    /** The server takes no more for now: the picture being sent and all that wait for their turn wait for the user. */
    fun failAll() {
        failed += checkNotNull(current)
        failed += waiting
        waiting.clear()
        current = null
    }

    /** The failed ones wait to be sent again. */
    fun retry() {
        total += failed.size
        waiting += failed
        waiting.sortBy { it.order }
        failed.clear()
    }

    /** Ends the run; returns the pictures that were not sent. The failed ones stay. */
    fun cancel(): List<Picture> {
        val dropped = waiting + listOfNotNull(current)
        waiting.clear()
        current = null
        endRun()
        return dropped
    }

    fun dropFailed(): List<Picture> = failed.toList().also { failed.clear() }

    /**
     * In [text], `[start, end)` was replaced by [replacement]. A keyboard replaces the whole word for each letter, so
     * only what really differs counts: a place in what is gone moves to its start, one after it moves along, and what
     * is typed right at a place goes after it.
     */
    fun onTextChanged(text: String, start: Int, end: Int, replacement: String) {
        val from = start.coerceIn(0, text.length)
        val gone = text.substring(from, end.coerceIn(from, text.length))
        val sameHead = gone.commonPrefixWith(replacement).length
        val sameTail = gone.drop(sameHead).commonSuffixWith(replacement.drop(sameHead)).length
        val changeStart = from + sameHead
        val changeEnd = from + gone.length - sameTail
        (waiting + failed + listOfNotNull(current)).forEach {
            it.place = when {
                it.place <= changeStart -> it.place
                it.place >= changeEnd -> it.place + replacement.length - gone.length
                else -> changeStart
            }
        }
    }

    private fun endRun() {
        total = 0
        finished = 0
    }

    companion object {
        /** As many as the site's uploader takes at once. */
        const val MAX = 150
    }
}
