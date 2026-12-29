package com.gnoemes.shikimori.presentation.presenter.comment.input

import com.gnoemes.shikimori.data.local.draft.TopicDraftStore
import com.gnoemes.shikimori.presentation.view.comment.input.InputFormView

/**
 * A form that keeps a draft: what is in it is on the phone ([TopicDraftStore]) from the moment the screen is out of sight, when Android may
 * close the app, so it is there again after that.
 */
abstract class DraftFormPresenter<View : InputFormView, Sent>(
        protected val drafts: TopicDraftStore
) : InputFormPresenter<View, Sent>() {

    //sent, thrown away or kept by the user's word: the draft is as it should be, and a view that goes after this must not write it
    private var isOver = false

    //the store's clears when the form was filled: another one since means a sign-out
    private var draftClears = 0

    /** The user has signed out since the form was filled, so what is in it was the other login's. */
    protected abstract fun onSignedOut()

    /** Writes the draft, as the form is now. */
    protected abstract fun keep()

    override fun startWith(text: String) {
        draftClears = drafts.clears
        super.startWith(text)
    }

    override fun onViewReattached() {
        if (drafts.clears != draftClears) onSignedOut()
    }

    override fun detachView(view: View) {
        super.detachView(view)
        if (!isOver && drafts.clears == draftClears) keep()
    }

    /** The form is done with, and the draft is as it should be. */
    protected fun end() {
        isOver = true
    }
}
