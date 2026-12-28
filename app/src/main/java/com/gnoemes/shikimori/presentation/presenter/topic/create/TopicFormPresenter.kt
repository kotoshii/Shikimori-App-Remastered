package com.gnoemes.shikimori.presentation.presenter.topic.create

import com.gnoemes.shikimori.data.local.draft.TopicDraftStore
import com.gnoemes.shikimori.entity.comment.presentation.input.FormState
import com.gnoemes.shikimori.entity.common.domain.WriteResult
import com.gnoemes.shikimori.entity.common.presentation.LinkRow
import com.gnoemes.shikimori.entity.topic.presentation.TopicFormFields
import com.gnoemes.shikimori.presentation.presenter.comment.input.InputFormPresenter
import com.gnoemes.shikimori.presentation.view.topic.create.TopicFormView
import io.reactivex.Single

/**
 * The form of a topic (E1): the title and what the topic is linked to are kept here, the text by the comment input under them.
 *
 * What is in the form is on the phone ([TopicDraftStore]) from the moment the screen is out of sight, when Android may close the app,
 * so it is there again after that.
 */
abstract class TopicFormPresenter<View : TopicFormView>(
        protected val drafts: TopicDraftStore,
        protected val texts: NewTopicTexts
) : InputFormPresenter<View, Long>() {

    protected var title = ""
        private set
    protected var linked: LinkRow? = null
        private set

    //sent, thrown away or kept by the user's word: the draft is as it should be, and a view that goes after this must not write it
    private var isOver = false

    //the store's clears when the form was filled: another one since means a sign-out
    private var draftClears = 0

    protected abstract val sectionName: String?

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

    /** Gives the topic's id. */
    protected abstract fun send(title: String, body: String): Single<WriteResult<Long>>

    override fun send(body: String): Single<WriteResult<Long>> = send(title.trim(), body)

    override val stillSendingText: String
        get() = texts.stillSending

    /** What the form has from now on. The text goes to the input apart ([TopicFormView.showText]). */
    protected fun fill(title: String, linked: LinkRow?, text: String) {
        draftClears = drafts.clears
        this.title = title
        this.linked = linked
        startWith(text)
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

    override fun show() {
        viewState.showFields(TopicFormFields(title, sectionName, hasPlace, isLocked = isSending))
        super.show()
    }

    override fun formState(): FormState =
            super.formState().copy(canSend = isOpen && isComplete, canClear = isFilled, isOpen = isOpen, isEditing = isEditing)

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

    /** The question on the way out is closed, and the user stays. */
    fun onLeaveCancelled() = viewState.askToLeave(false)

    /** The form is done with, and the draft is as it should be. */
    protected fun end() {
        isOver = true
    }
}
