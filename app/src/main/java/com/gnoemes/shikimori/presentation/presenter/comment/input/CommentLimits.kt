package com.gnoemes.shikimori.presentation.presenter.comment.input

/**
 * The lengths the server takes, checked before a send (P15-T1 spec §4.4). Counted in characters as the server's
 * Ruby counts them (code points): an emoji is one, where Kotlin's `length` counts two.
 */
object CommentLimits {

    const val COMMENT_MIN = 2
    const val COMMENT_MAX = 10_000

    /** The counter shows from 90% of the maximum (P15-T1 Q9 a). */
    private const val COUNTER_FROM = 0.9

    /** What is sent: the text without the spaces and line breaks at its ends, as the site's editor sends it. */
    fun body(text: String): String = text.trim()

    fun length(body: String): Int = body.codePointCount(0, body.length)

    /** The body may be sent: not shorter than the minimum, not longer than [max]. */
    fun fits(length: Int, max: Int = COMMENT_MAX): Boolean = length in COMMENT_MIN..max

    fun showsCounter(length: Int, max: Int = COMMENT_MAX): Boolean = length >= max * COUNTER_FROM
}

/** `\n` alone, as the box keeps them: the server's texts have `\r\n`. */
fun String.withPlainLineBreaks(): String = replace("\r\n", "\n").replace('\r', '\n')

/**
 * The text after a change the box reported (`TextWatcher.onTextChanged`): [before] characters from [start] were
 * replaced by [changed]. The presenter keeps its own copy of the draft this way (P15-T1 spec §6.1). A change that
 * does not fit the copy (it never should) is clamped to it rather than thrown.
 */
fun String.withChange(start: Int, before: Int, changed: String): String {
    val from = start.coerceIn(0, length)
    val to = (start + before).coerceIn(from, length)
    return replaceRange(from, to, changed)
}
