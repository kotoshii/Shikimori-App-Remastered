package com.gnoemes.shikimori.presentation.view.comment.input

import android.view.ViewGroup
import androidx.annotation.StringRes
import com.gnoemes.shikimori.entity.comment.presentation.input.FormState

/**
 * A screen whose whole page is the comment input, with fields of its own over the text (`InputTarget.Form`, `Broadcast`): the form of a
 * topic, a club's «Рассылка». The input is a child fragment that fills the screen's layout. It has the bar, the text with its preview and
 * pictures, and the format row; the screen has the fields, the send and what came of it, and tells the input with
 * `CommentInputFragment.showForm`. A topic's draft is the screen's too: it gives the kept one with `showFormText`. [InputFormFragment]
 * is such a screen, but for its fields.
 */
interface FormInputHost {

    @get:StringRes
    val formTitle: Int

    /** Under the title; null for none. */
    val formSubtitle: String?
        get() = null

    /** What the empty box says. */
    @get:StringRes
    val formHint: Int

    /** Puts the screen's fields into [parent], where they scroll together with the text. Called for each new view. */
    fun createFields(parent: ViewGroup)

    /**
     * Puts what stands in the form's place until it is open ([FormState.isOpen]) into [parent], under the bar: for a screen that loads
     * what its form changes. Called for each new view.
     */
    fun createWaiting(parent: ViewGroup) = Unit

    /** The text as it is now, for the screen to keep: after each change, and again with a new view of the input. */
    fun onFormTextChanged(text: String)

    /** The send button, with [text] as it goes to the server. */
    fun onFormSend(text: String)

    /** The user has cleared the form: the text is gone, and the screen's fields go with it. */
    fun onFormCleared()

    /** The bar's way back. */
    fun onFormLeave()
}
