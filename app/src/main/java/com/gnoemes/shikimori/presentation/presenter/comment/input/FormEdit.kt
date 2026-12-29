package com.gnoemes.shikimori.presentation.presenter.comment.input

/**
 * A form's change of something that is on the server already; [Draft]: all that is in the form. What it changes is loaded anew each time
 * that the form opens.
 *
 * Whoever leaves drops the change, and is asked first when there is one (the user, the test of P15-T6 stage 3). It is on the phone ([read],
 * [write]) only for the time that Android closes the app under the form.
 */
class FormEdit<Draft : Any>(
        private val read: () -> Draft?,
        private val write: (Draft?) -> Unit
) {

    /** Android closed the app under the form, and has brought the form back: it goes on with what the user had in it. */
    var isRestored = false

    /** What the form changes is here. */
    var isOpen = false
        private set

    //null also for a form brought back that does not know it any more
    private var opened: Draft? = null

    /** What the form changes is asked for, also once more. */
    fun start() {
        isOpen = false
        opened = null
        if (!isRestored) write(null)
    }

    /** What the user had made of it before Android closed the app; null for nothing. */
    fun kept(): Draft? = if (isRestored) read() else null

    /** The form has all that it needs. [opened]: what is on the server, null when that is not known. */
    fun open(opened: Draft?) {
        this.opened = opened
        isOpen = true
    }

    /** Leaving would lose something. */
    fun isChanged(form: Draft): Boolean = isOpen && form != opened

    /** The form goes out of sight. What the phone has stays there until the form is open. */
    fun keep(form: Draft) {
        if (isOpen) write(form.takeIf { it != opened })
    }

    /** The form is done with. */
    fun end() = write(null)
}
