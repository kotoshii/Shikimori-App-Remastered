package com.gnoemes.shikimori.entity.comment.presentation.input

/**
 * What the screen of a form knows, and the input under its fields shows ([InputTarget.Form], [InputTarget.Broadcast]).
 *
 * @param canSend the screen's own fields are filled; the input adds its own rule, that there is a text
 * @param canClear something is filled in the screen's own fields; the input adds its own rule, that there is a text
 * @param isOpen what the form changes is here; until then the screen's own waiting view stands in the place of all but the bar
 * (`FormInputHost.createWaiting`)
 * @param isEditing the form changes something that is on the server already: send is ✓
 * @param isSending the form is on its way: nothing in it can be changed
 * @param clearQuestion what «Очистить» asks of the form
 * @param minLength the shortest text that the server takes, in characters; the input says how many there are until there are enough
 * @param error why the server refused the last send, over the fields; null for no alert
 */
data class FormState(
        val canSend: Boolean = false,
        val canClear: Boolean = false,
        val isOpen: Boolean = true,
        val isEditing: Boolean = false,
        val isSending: Boolean = false,
        val clearQuestion: ClearQuestion = ClearQuestion.FORM,
        val minLength: Int = 0,
        val error: String? = null
)
