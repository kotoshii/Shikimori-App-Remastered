package com.gnoemes.shikimori.utils

import android.content.Context
import android.text.InputType
import android.view.LayoutInflater
import android.view.WindowManager
import androidx.annotation.StringRes
import androidx.core.widget.doAfterTextChanged
import com.afollestad.materialdialogs.MaterialDialog
import com.afollestad.materialdialogs.callbacks.onCancel
import com.afollestad.materialdialogs.customview.customView
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.databinding.DialogFieldsBinding
import com.gnoemes.shikimori.databinding.LayoutFieldBinding

/**
 * One box of [fieldsDialog].
 *
 * @param note a line under the box
 * @param onTextChanged gets each text typed: for a check that takes time, which answers with [FieldsDialog.showNote]
 * @param error what is wrong with a text, null when the box takes it; stands there instead, in red, after a confirm
 */
class DialogField(
        val value: String = "",
        @StringRes val label: Int? = null,
        @StringRes val placeholder: Int? = null,
        @StringRes val note: Int? = null,
        val inputType: Int = InputType.TYPE_CLASS_TEXT,
        val onTextChanged: ((String) -> Unit)? = null,
        val error: (String) -> Int? = { null }
)

/** What [fieldsDialog] shows. */
class FieldsDialog internal constructor(private val dialog: MaterialDialog, private val boxes: List<FieldBox>) {

    /**
     * What was found out about the text of the box number [index]: a line under it until the text changes. With [isError]
     * the box does not take that text.
     */
    fun showNote(index: Int, note: String, isError: Boolean) = boxes[index].showFound(note, isError)

    fun dismiss() {
        if (dialog.isShowing) dialog.dismiss()
    }
}

/**
 * Shows a dialog that asks for one or more short texts (SPEC §5.5, `Dialog` `fields`): the first box has the cursor,
 * and the keyboard is open. A text that a box does not take keeps the dialog open and says why under the box, until
 * the text changes. [onConfirm] gets the texts in the boxes' order; [onCancelled] hears that the user closed it without them.
 *
 * Android does not bring the dialog back after a rotation: the screen that shows it closes it with its view.
 */
fun Context.fieldsDialog(
        @StringRes title: Int,
        @StringRes text: Int?,
        fields: List<DialogField>,
        @StringRes confirm: Int,
        onConfirm: (List<String>) -> Unit,
        onCancelled: () -> Unit = {}
): FieldsDialog {
    //this context, not the dialog's: the library's own theme has none of the app's colours
    val content = DialogFieldsBinding.inflate(LayoutInflater.from(this))
    content.fieldsText.visibleIf { text != null }
    text?.let { content.fieldsText.setText(it) }
    val boxes = fields.map { FieldBox(LayoutFieldBinding.inflate(LayoutInflater.from(this), content.fields, true), it) }

    val dialog = materialDialog().show {
        title(title)
        customView(view = content.root, scrollable = true)
        noAutoDismiss()
        cancelButton {
            dismiss()
            onCancelled()
        }
        onCancel { onCancelled() }
        positiveButton(res = confirm) {
            val refused = boxes.filterNot { it.check() }
            if (refused.isEmpty()) {
                onConfirm(boxes.map { it.text })
                dismiss()
            } else {
                refused.first().focus()
            }
        }
    }
    boxes.first().focus()
    //after show(), which sets the window's mode itself
    dialog.window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE or
            WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE)
    return FieldsDialog(dialog, boxes)
}

/** A [field] on screen. */
internal class FieldBox(private val binding: LayoutFieldBinding, private val field: DialogField) {

    //what was found wrong with the text after it was typed
    private var foundError: String? = null

    val text: String
        get() = binding.fieldBox.text.toString()

    init {
        binding.fieldLabel.visibleIf { field.label != null }
        field.label?.let { binding.fieldLabel.setText(it) }
        with(binding.fieldBox) {
            inputType = field.inputType
            field.placeholder?.let { setHint(it) }
            setText(field.value)
            setSelection(length())
            doAfterTextChanged {
                foundError = null
                showOwnNote()
                field.onTextChanged?.invoke(it.toString())
            }
        }
        showOwnNote()
    }

    /** Whether the box takes its text; says why under it when not. */
    fun check(): Boolean {
        val error = field.error(text)?.let { binding.root.context.getString(it) } ?: foundError ?: return true
        show(error, isError = true)
        return false
    }

    fun showFound(note: String, isError: Boolean) {
        foundError = note.takeIf { isError }
        show(note, isError)
    }

    fun focus() {
        binding.fieldBox.requestFocus()
    }

    private fun showOwnNote() = show(field.note?.let { binding.root.context.getString(it) }, isError = false)

    private fun show(note: String?, isError: Boolean) {
        binding.fieldBox.isActivated = isError
        binding.fieldNote.visibleIf { note != null }
        binding.fieldNote.text = note
        binding.fieldNote.setTextColor(binding.root.context.colorAttr(if (isError) R.attr.colorError else R.attr.colorOnPrimarySecondary))
    }
}
