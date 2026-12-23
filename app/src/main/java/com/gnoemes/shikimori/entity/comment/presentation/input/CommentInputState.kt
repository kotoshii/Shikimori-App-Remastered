package com.gnoemes.shikimori.entity.comment.presentation.input

/**
 * The comment input's look apart from its text (S9 §3.2, §3.7, §5), one kept view command.
 *
 * @param isSending a send runs: the box is empty and locked
 * @param canSend the send button works: a text of an allowed length, no send running and no picture being uploaded
 * @param canPreview «Предпросмотр» works: there is a text to show
 * @param error the refusal or failure under the box, with the error ring; null when there is none
 * @param counter «9 412 / 10 000» once the text passes 90% of the limit (P15-T1 spec §4.4); null below it
 * @param isOverLimit the counter is in the error colour
 * @param hasOfftopic the place has the «Оффтоп» toggle; [isOfftopic] is its state
 */
data class CommentInputState(
        val isSending: Boolean,
        val canSend: Boolean,
        val canPreview: Boolean,
        val error: String?,
        val counter: String?,
        val isOverLimit: Boolean,
        val hasOfftopic: Boolean,
        val isOfftopic: Boolean
)
