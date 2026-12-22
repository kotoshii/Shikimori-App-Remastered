package com.gnoemes.shikimori.utils

import android.content.Context
import android.text.InputType
import android.view.LayoutInflater
import android.view.WindowManager
import androidx.annotation.StringRes
import androidx.core.widget.doAfterTextChanged
import com.afollestad.materialdialogs.MaterialDialog
import com.afollestad.materialdialogs.customview.customView
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.databinding.DialogFieldsBinding
import com.gnoemes.shikimori.databinding.LayoutFieldBinding

/**
 * One box of [fieldsDialog].
 *
 * @param note a line under the box
 * @param error what is wrong with a text, null when the box takes it; stands there instead, in red, after a confirm
 */
class DialogField(
        val value: String = "",
        @StringRes val label: Int? = null,
        @StringRes val placeholder: Int? = null,
        @StringRes val note: Int? = null,
        val inputType: Int = InputType.TYPE_CLASS_TEXT,
        val error: (String) -> Int? = { null }
)

/**
 * Shows a dialog that asks for one or more short texts (SPEC §5.5, `Dialog` `fields`): the first box has the cursor,
 * and the keyboard is open. A text that a box does not take keeps the dialog open and says why under the box, until
 * the text changes. [onConfirm] gets the texts in the boxes' order.
 *
 * Android does not bring the dialog back after a rotation: the screen that shows it closes it with its view.
 */
fun Context.fieldsDialog(
        @StringRes title: Int,
        @StringRes text: Int?,
        fields: List<DialogField>,
        @StringRes confirm: Int,
        onConfirm: (List<String>) -> Unit
): MaterialDialog {
    //this context, not the dialog's: the library's own theme has none of the app's colours
    val content = DialogFieldsBinding.inflate(LayoutInflater.from(this))
    content.fieldsText.visibleIf { text != null }
    text?.let { content.fieldsText.setText(it) }
    val boxes = fields.map { field -> LayoutFieldBinding.inflate(LayoutInflater.from(this), content.fields, true).also { it.setUp(field) } }

    val dialog = materialDialog().show {
        title(title)
        customView(view = content.root, scrollable = true)
        noAutoDismiss()
        cancelButton { dismiss() }
        positiveButton(res = confirm) {
            val texts = boxes.map { it.fieldBox.text.toString() }
            val errors = fields.mapIndexed { index, field -> field.error(texts[index]) }
            if (errors.all { it == null }) {
                onConfirm(texts)
                dismiss()
            } else {
                boxes.forEachIndexed { index, box -> box.showNote(fields[index], errors[index]) }
                boxes[errors.indexOfFirst { it != null }].fieldBox.requestFocus()
            }
        }
    }
    boxes.first().fieldBox.requestFocus()
    //after show(), which sets the window's mode itself
    dialog.window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE or
            WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE)
    return dialog
}

private fun LayoutFieldBinding.setUp(field: DialogField) {
    fieldLabel.visibleIf { field.label != null }
    field.label?.let { fieldLabel.setText(it) }
    with(fieldBox) {
        inputType = field.inputType
        field.placeholder?.let { setHint(it) }
        setText(field.value)
        setSelection(length())
        doAfterTextChanged { showNote(field, error = null) }
    }
    showNote(field, error = null)
}

private fun LayoutFieldBinding.showNote(field: DialogField, @StringRes error: Int?) {
    val note = error ?: field.note
    fieldBox.isActivated = error != null
    fieldNote.visibleIf { note != null }
    note?.let { fieldNote.setText(it) }
    fieldNote.setTextColor(root.context.colorAttr(if (error != null) R.attr.colorError else R.attr.colorOnPrimarySecondary))
}
