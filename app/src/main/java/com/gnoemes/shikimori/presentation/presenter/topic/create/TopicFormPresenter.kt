package com.gnoemes.shikimori.presentation.presenter.topic.create

import android.util.Log
import com.gnoemes.shikimori.data.local.draft.TopicDraftStore
import com.gnoemes.shikimori.entity.app.domain.exceptions.ServiceCodeException
import com.gnoemes.shikimori.entity.comment.presentation.input.FormState
import com.gnoemes.shikimori.entity.common.domain.WriteResult
import com.gnoemes.shikimori.entity.common.presentation.LinkRow
import com.gnoemes.shikimori.entity.topic.presentation.TopicFormFields
import com.gnoemes.shikimori.presentation.presenter.base.BaseNetworkPresenter
import com.gnoemes.shikimori.presentation.view.topic.create.TopicFormView
import io.reactivex.Single

/**
 * The form of a topic (E1): the title and what the topic is linked to are kept here, the text by the comment input under them. The
 * input asks to send, and this sends all of it. What the server says of the topic stays over the form until something in it changes;
 * a send that did not get through is the app's usual message, as the comment input's.
 *
 * What is in the form is on the phone ([TopicDraftStore]) from the moment the screen is out of sight, when Android may close the app,
 * so it is there again after that.
 */
abstract class TopicFormPresenter<View : TopicFormView>(
        protected val drafts: TopicDraftStore,
        protected val texts: NewTopicTexts
) : BaseNetworkPresenter<View>() {

    protected var title = ""
        private set
    protected var linked: LinkRow? = null
        private set

    //as the input has it, for the draft
    protected var text = ""
        private set

    protected var isSending = false
        private set
    private var error: String? = null

    //sent, thrown away or kept by the user's word: the draft is as it should be, and a view that goes after this must not write it
    private var isOver = false

    //the store's clears when the form was filled: another one since means a sign-out
    private var draftClears = 0

    protected abstract val sectionName: String?

    /** The screen's own fields have what a send needs. */
    protected abstract val isComplete: Boolean

    /** False while what the form changes is not here yet. */
    protected open val isOpen: Boolean
        get() = true

    /** The form is of a topic that is there already. */
    protected open val isEditing: Boolean
        get() = false

    /** The topic's section and what it is linked to are the user's to see. */
    protected open val hasPlace: Boolean
        get() = true

    /** There is something in the screen's own fields to clear. */
    protected abstract val isFilled: Boolean

    /** The user has signed out since the form was filled, so what is in it was the other login's. */
    protected abstract fun onSignedOut()

    /** Writes the draft, as the form is now. */
    protected abstract fun keep()

    /** The user has cleared the form, and the input its text. */
    abstract fun onCleared()

    protected abstract fun send(title: String, body: String): Single<WriteResult<Long>>

    /** The server has the topic [id] as it was in the form. */
    protected abstract fun onSent(id: Long)

    /** Said when the server refuses with no words. */
    protected abstract val refusedText: String

    /** Said when the topic was not taken for its parameters, or for no known reason. */
    protected abstract val notTakenText: String

    /** The way back, while nothing is being sent. */
    protected abstract fun onLeave()

    /** What the form has from now on. The text goes to the input apart ([TopicFormView.showText]). */
    protected fun fill(title: String, linked: LinkRow?, text: String) {
        draftClears = drafts.clears
        this.title = title
        this.linked = linked
        this.text = text
        error = null
        viewState.showLinked(linked)
        show()
    }

    override fun onViewReattached() {
        if (drafts.clears != draftClears) onSignedOut()
    }

    override fun detachView(view: View) {
        super.detachView(view)
        if (!isOver && drafts.clears == draftClears) keep()
    }

    private fun show() {
        viewState.showFields(TopicFormFields(title, sectionName, hasPlace, isLocked = isSending))
        viewState.showForm(FormState(
                canSend = isOpen && isComplete,
                canClear = isFilled,
                isOpen = isOpen,
                isEditing = isEditing,
                isSending = isSending,
                error = error
        ))
    }

    protected fun onChanged() {
        error = null
        show()
    }

    fun onTitleChanged(title: String) {
        if (title == this.title) return
        this.title = title
        onChanged()
    }

    fun onLinkedClicked() {
        if (!isSending) viewState.showLinkSheet()
    }

    fun onLinkedPicked(row: LinkRow) = changeLinked(row)

    fun onLinkedRemoved() {
        if (!isSending) changeLinked(null)
    }

    private fun changeLinked(row: LinkRow?) {
        linked = row
        viewState.showLinked(row)
        onChanged()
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
        send(title.trim(), body)
                .subscribe(this::onAnswer) { onAnswer(WriteResult.Failed(it)) }
                .addToDisposables()
    }

    private fun onAnswer(result: WriteResult<Long>) {
        if (result is WriteResult.Done) {
            onSent(result.value)
            return
        }
        Log.e(TAG, "the topic was not sent: $result")
        isSending = false
        if (result is WriteResult.Refused) error = result.message ?: if (result.byParameters) notTakenText else refusedText
        else viewState.showErrorMessage(errorMessage((result as? WriteResult.Failed)?.error ?: ServiceCodeException(HTTP_NOT_FOUND)) ?: notTakenText)
        show()
    }

    //the server may have it already: whoever leaves now does not learn whether the topic is there
    override fun onBackPressed() {
        if (isSending) viewState.showErrorMessage(texts.stillSending) else onLeave()
    }

    /** The question on the way out is closed, and the user stays. */
    fun onLeaveCancelled() = viewState.askToLeave(false)

    protected fun leave() = super.onBackPressed()

    /** The form is done with, and the draft is as it should be. */
    protected fun end() {
        isOver = true
    }

    private companion object {
        const val TAG = "TopicForm"
        const val HTTP_NOT_FOUND = 404
    }
}
