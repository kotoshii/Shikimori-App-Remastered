package com.gnoemes.shikimori.presentation.view.comment.input

import android.content.Context
import android.text.InputType
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.entity.comment.presentation.input.FormatKind
import com.gnoemes.shikimori.presentation.presenter.comment.input.FormatValues
import com.gnoemes.shikimori.presentation.presenter.comment.input.PostAddress
import com.gnoemes.shikimori.utils.DialogField
import com.gnoemes.shikimori.utils.FieldsDialog
import com.gnoemes.shikimori.utils.fieldsDialog

/**
 * Shows what a [kind] of format asks for before it is written (S9 §3.3, the canvas's `i-ask-…` frames), filled with
 * [values], one per box; null for a kind that asks for nothing. [onConfirm] gets the texts the boxes took,
 * [onPostChanged] the address of a topic or a comment as it is typed.
 */
fun Context.formatDialog(
        kind: FormatKind,
        values: List<String>,
        onPostChanged: (String) -> Unit,
        onConfirm: (List<String>) -> Unit
): FieldsDialog? {
    fun value(index: Int) = values.getOrElse(index) { "" }

    fun address(label: Int? = null, placeholder: Int? = null) = DialogField(value(0), label, placeholder,
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_URI,
            error = { text ->
                when {
                    text.isBlank() -> R.string.comment_ask_address_empty
                    FormatValues.address(text) == null -> R.string.comment_ask_address_error
                    else -> null
                }
            })

    fun show(title: Int, text: Int?, vararg fields: DialogField) =
            fieldsDialog(title, text, fields.toList(), R.string.comment_ask_insert, onConfirm)

    return when (kind) {
        FormatKind.LINK_ADDRESS -> show(R.string.comment_link_address, null,
                address(label = R.string.comment_ask_address),
                DialogField(value(1), R.string.comment_ask_link_text, R.string.comment_ask_link_text_placeholder,
                        R.string.comment_ask_link_text_note))
        FormatKind.PICTURE_ADDRESS -> show(R.string.comment_ask_picture, null, address(placeholder = R.string.comment_ask_picture_placeholder))
        FormatKind.VIDEO -> show(R.string.comment_video, R.string.comment_ask_video_text, address(placeholder = R.string.comment_ask_video_placeholder))
        FormatKind.POSTER -> show(R.string.comment_poster, R.string.comment_ask_poster_text, address(placeholder = R.string.comment_ask_picture_placeholder))
        FormatKind.SIZE -> show(R.string.comment_size, R.string.comment_ask_size_text,
                DialogField(value(0), inputType = InputType.TYPE_CLASS_NUMBER,
                        error = { text -> if (FormatValues.size(text) == null) R.string.comment_ask_size_error else null }))
        FormatKind.SPOILER_LABELLED, FormatKind.SPOILER_BLOCK_LABELLED -> show(R.string.comment_ask_spoiler_label, null,
                DialogField(value(0), note = R.string.comment_ask_spoiler_label_note,
                        inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_SENTENCES,
                        error = { text ->
                            when {
                                text.isBlank() -> R.string.comment_ask_spoiler_label_empty
                                FormatValues.label(text) == null -> R.string.comment_ask_spoiler_label_error
                                else -> null
                            }
                        }))
        FormatKind.LINK_POST -> show(R.string.comment_link_post, R.string.comment_ask_post_text,
                DialogField(value(0), placeholder = R.string.comment_ask_address,
                        inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_URI,
                        onTextChanged = onPostChanged,
                        error = { text ->
                            when {
                                text.isBlank() -> R.string.comment_ask_address_empty
                                PostAddress.of(text) == null -> R.string.comment_ask_post_error
                                else -> null
                            }
                        }))
        else -> null
    }
}
