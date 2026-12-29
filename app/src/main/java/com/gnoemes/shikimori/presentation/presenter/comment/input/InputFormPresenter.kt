package com.gnoemes.shikimori.presentation.presenter.comment.input

import android.util.Log
import com.gnoemes.shikimori.entity.app.domain.exceptions.ServiceCodeException
import com.gnoemes.shikimori.entity.comment.presentation.input.ClearQuestion
import com.gnoemes.shikimori.entity.comment.presentation.input.FormState
import com.gnoemes.shikimori.entity.common.domain.WriteResult
import com.gnoemes.shikimori.presentation.presenter.base.BaseNetworkPresenter
import com.gnoemes.shikimori.presentation.view.comment.input.InputFormView
import io.reactivex.Single

/**
 * A form with the comment input as its page ([com.gnoemes.shikimori.presentation.view.comment.input.InputFormFragment]). The input asks
 * to send, and this sends all of the form. What the server says of it stays over the form until something in it changes; a send that did
 * not get through is the app's usual message, as the comment input's.
 */
abstract class InputFormPresenter<View : InputFormView, Sent> : BaseNetworkPresenter<View>() {

    //as the input has it
    protected var text = ""
        private set

    protected var isSending = false
        private set
    private var error: String? = null

    /** The screen's own fields have what a send needs. */
    protected open val isComplete: Boolean
        get() = true

    /** False while what the form changes is not here yet. */
    protected open val isOpen: Boolean
        get() = true

    /** The form is of something that is there already. */
    protected open val isEditing: Boolean
        get() = false

    /** What «Очистить» asks. */
    protected open val clearQuestion: ClearQuestion
        get() = ClearQuestion.FORM

    /** Said when the server refuses with no words. */
    protected abstract val refusedText: String

    /** Said when the form was not taken for its parameters, or for no known reason. */
    protected abstract val notTakenText: String

    /** Said to whoever goes back while the form is on its way. */
    protected abstract val stillSendingText: String

    protected abstract fun send(body: String): Single<WriteResult<Sent>>

    /** The server has what was in the form. */
    protected abstract fun onSent(sent: Sent)

    /** The user has cleared the form, and the input its text. */
    abstract fun onCleared()

    /** The way back, while nothing is being sent. */
    protected abstract fun onLeave()

    protected open fun formState() = FormState(
            canSend = isOpen && isComplete,
            isOpen = isOpen,
            isEditing = isEditing,
            isSending = isSending,
            clearQuestion = clearQuestion,
            error = error
    )

    protected open fun show() = viewState.showForm(formState())

    /** The form has [text] from now on, and nothing was sent yet. It goes to the input apart ([InputFormView.showText]). */
    protected open fun startWith(text: String) {
        this.text = text
        error = null
    }

    protected fun onChanged() {
        error = null
        show()
    }

    fun onTextChanged(text: String) {
        if (text == this.text) return
        this.text = text
        if (error != null) onChanged()
    }

    fun onSendClicked(body: String) {
        if (isSending || !isComplete) return
        isSending = true
        error = null
        show()
        //a write's Single does not fail: what it came to is its result
        send(body)
                .subscribe(this::onAnswer) { onAnswer(WriteResult.Failed(it)) }
                .addToDisposables()
    }

    private fun onAnswer(result: WriteResult<Sent>) {
        if (result is WriteResult.Done) {
            onSent(result.value)
            return
        }
        Log.e(TAG, "the form was not sent: $result")
        isSending = false
        if (result is WriteResult.Refused) error = result.message ?: if (result.byParameters) notTakenText else refusedText
        else viewState.showErrorMessage(errorMessage((result as? WriteResult.Failed)?.error ?: ServiceCodeException(HTTP_NOT_FOUND)) ?: notTakenText)
        show()
    }

    //the server may have it already: whoever leaves now does not learn whether it is there
    override fun onBackPressed() {
        if (isSending) viewState.showErrorMessage(stillSendingText) else onLeave()
    }

    protected fun leave() = super.onBackPressed()

    private companion object {
        const val TAG = "InputForm"
        const val HTTP_NOT_FOUND = 404
    }
}
