package com.gnoemes.shikimori.presentation.view.topic

import android.content.Context
import com.afollestad.materialdialogs.callbacks.onCancel
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.entity.topic.presentation.DeleteQuestion
import com.gnoemes.shikimori.utils.cancelButton
import com.gnoemes.shikimori.utils.destructiveButton
import com.gnoemes.shikimori.utils.materialDialog

/** Asks before something of the user's is deleted. Gives what closes the dialog with its screen, which is no answer. */
fun Context.deleteDialog(question: DeleteQuestion, onConfirmed: (DeleteQuestion) -> Unit, onCancelled: () -> Unit): () -> Unit {
    val dialog = materialDialog().show {
        title(question.target.title)
        message(R.string.common_delete_message)
        cancelButton { onCancelled() }
        destructiveButton(R.string.common_delete) { onConfirmed(question) }
        onCancel { onCancelled() }
    }
    return { dialog.dismiss() }
}
