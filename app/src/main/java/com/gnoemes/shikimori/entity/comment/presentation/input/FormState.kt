package com.gnoemes.shikimori.entity.comment.presentation.input

/**
 * What the screen of a form knows, and the input under its fields shows ([InputTarget.Form]).
 *
 * @param canSend the screen's own fields are filled; the input adds its own rule, that there is a text
 * @param canClear something is filled in the screen's own fields; the input adds its own rule, that there is a text
 * @param isSending the form is on its way: nothing in it can be changed
 * @param error why the server refused the last send, over the fields; null for no alert
 */
data class FormState(
        val canSend: Boolean = false,
        val canClear: Boolean = false,
        val isSending: Boolean = false,
        val error: String? = null
)
