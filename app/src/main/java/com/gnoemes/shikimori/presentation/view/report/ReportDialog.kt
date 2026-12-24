package com.gnoemes.shikimori.presentation.view.report

import android.content.Context
import android.text.InputType
import com.afollestad.materialdialogs.callbacks.onCancel
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.entity.report.presentation.ReportQuestion
import com.gnoemes.shikimori.utils.DialogField
import com.gnoemes.shikimori.utils.cancelButton
import com.gnoemes.shikimori.utils.fieldsDialog
import com.gnoemes.shikimori.utils.materialDialog

/**
 * Asks before a report goes out: for a reason, which can stay empty, or only to confirm. Gives what closes the dialog with
 * its screen, which is no answer.
 */
fun Context.reportDialog(question: ReportQuestion, onSend: (ReportQuestion) -> Unit, onCancelled: () -> Unit): () -> Unit {
    val action = question.action
    if (action.reasonPrompt != null) {
        val reason = DialogField(question.reason, placeholder = R.string.report_reason,
                inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_SENTENCES,
                onTextChanged = { question.reason = it })
        val dialog = fieldsDialog(action.title, action.reasonPrompt, listOf(reason), R.string.report_send, { onSend(question) }, onCancelled)
        return { dialog.dismiss() }
    }
    val dialog = materialDialog().show {
        title(action.title)
        message(action.atOnceText?.takeIf { question.isAtOnce } ?: R.string.report_to_moderators)
        cancelButton { onCancelled() }
        positiveButton(R.string.report_send) { onSend(question) }
        onCancel { onCancelled() }
    }
    return { dialog.dismiss() }
}
