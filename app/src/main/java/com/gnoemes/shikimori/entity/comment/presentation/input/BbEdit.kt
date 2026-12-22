package com.gnoemes.shikimori.entity.comment.presentation.input

/**
 * One change of the comment input's text by a format button: `[start, end)` is replaced by [replacement], then
 * `[selectionStart, selectionEnd)` of the new text is selected (P15-T1 spec §3.1). One replacement, not a new text,
 * so the box keeps the marks outside it.
 */
data class BbEdit(
        val start: Int,
        val end: Int,
        val replacement: String,
        val selectionStart: Int,
        val selectionEnd: Int
)
