package com.gnoemes.shikimori.presentation.presenter.topic.create

import com.gnoemes.shikimori.data.local.draft.TopicDraftStore
import com.gnoemes.shikimori.entity.comment.presentation.input.FormState
import com.gnoemes.shikimori.entity.common.domain.WriteResult
import com.gnoemes.shikimori.entity.common.presentation.LinkRow
import com.gnoemes.shikimori.entity.topic.presentation.TopicFormFields
import com.gnoemes.shikimori.presentation.presenter.comment.input.DraftFormPresenter
import com.gnoemes.shikimori.presentation.view.topic.create.TopicFormView
import io.reactivex.Single

/**
 * The form of a topic (E1): the title and what the topic is linked to are kept here, the text by the comment input under them.
 */
abstract class TopicFormPresenter<View : TopicFormView>(
        drafts: TopicDraftStore,
        protected val texts: NewTopicTexts
) : DraftFormPresenter<View, Long>(drafts) {

    protected var title = ""
        private set
    protected var linked: LinkRow? = null
        private set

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

    /** Gives the topic's id. */
    protected abstract fun send(title: String, body: String): Single<WriteResult<Long>>

    override fun send(body: String): Single<WriteResult<Long>> = send(title.trim(), body)

    override val stillSendingText: String
        get() = texts.stillSending

    /** What the form has from now on. The text goes to the input apart ([TopicFormView.showText]). */
    protected fun fill(title: String, linked: LinkRow?, text: String) {
        this.title = title
        this.linked = linked
        startWith(text)
        viewState.showLinked(linked)
        show()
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
}
