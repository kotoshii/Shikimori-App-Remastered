package com.gnoemes.shikimori.entity.comment.presentation.input

/**
 * The comment input's look apart from its text (S9 §3.2, §3.7, §5), one kept view command.
 *
 * @param access anything but [InputAccess.OPEN] stands in the place of the whole input
 * @param isLocked a send runs, or the comment to be changed is being loaded: the box takes no typing. It is empty meanwhile,
 * but in a form the text stays
 * @param isPosting the lock is for a new comment on its way: the keyboard stays open for the next one
 * @param canSend the send button works: a text of an allowed length, no send running and no picture being uploaded
 * @param canPreview «Предпросмотр» works: there is a text to show
 * @param canClear «Очистить» of the full-screen look and of a form works: there is something to clear
 * @param error the refusal or failure under the box, with the error ring, or in a form's alert; null when there is none
 * @param counter «9 412 / 10 000» once the text passes 90% of the limit (P15-T1 spec §4.4); null below it
 * @param lengthHint «Не меньше 230 символов: сейчас 110», in the counter's place, until the text is long enough for its form
 * ([FormState.minLength]); null when it is
 * @param isOverLimit the counter is in the error colour
 * @param hasOfftopic the place has the «Оффтоп» toggle; [isOfftopic] is its state
 * @param isFormOpen a form has what it is for; until then its screen's waiting view is in its place ([FormState.isOpen])
 * @param isEditing the text is an own comment being changed, or the form changes something: send is ✓
 * @param replies the nicknames of those a new comment answers, by the tags in its text
 * @param hasContext the line over the box says what the text is: a change of a comment, or an answer
 */
data class CommentInputState(
        val access: InputAccess,
        val isLocked: Boolean,
        val isPosting: Boolean,
        val canSend: Boolean,
        val canPreview: Boolean,
        val canClear: Boolean,
        val error: String?,
        val counter: String?,
        val lengthHint: String?,
        val isOverLimit: Boolean,
        val hasOfftopic: Boolean,
        val isOfftopic: Boolean,
        val isFormOpen: Boolean,
        val isEditing: Boolean,
        val replies: List<String>,
        val hasContext: Boolean
)
