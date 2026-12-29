package com.gnoemes.shikimori.presentation.view.comment.input

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.StringRes
import com.afollestad.materialdialogs.MaterialDialog
import com.afollestad.materialdialogs.WhichButton
import com.afollestad.materialdialogs.callbacks.onCancel
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.entity.comment.presentation.input.FormState
import com.gnoemes.shikimori.entity.comment.presentation.input.InputTarget
import com.gnoemes.shikimori.presentation.presenter.comment.input.InputFormPresenter
import com.gnoemes.shikimori.presentation.view.base.fragment.BaseFragment
import com.gnoemes.shikimori.utils.destructiveButton
import com.gnoemes.shikimori.utils.inputMethodManager
import com.gnoemes.shikimori.utils.materialDialog

/**
 * A screen that is a form. Its page is the comment input as a form (P15-T1's input, [FormInputHost]): its bar, its text and its format
 * row; the screen gives it the fields over the text, and its presenter sends it all.
 */
abstract class InputFormFragment<P : InputFormPresenter<V, *>, V : InputFormView> : BaseFragment<P, V>(), InputFormView, FormInputHost {

    protected open val inputTarget: InputTarget
        get() = InputTarget.Form

    protected val input: CommentInputFragment?
        get() = childFragmentManager.findFragmentById(R.id.formContainer) as? CommentInputFragment

    /** The presenter is made for a saved screen: Android had closed the app. A rotation keeps the presenter. */
    protected var isRestored = false
        private set

    private var leaveDialog: MaterialDialog? = null

    //before the presenter is made
    override fun onCreate(savedInstanceState: Bundle?) {
        isRestored = savedInstanceState != null
        super.onCreate(savedInstanceState)
    }

    override fun onDestroyView() {
        leaveDialog?.dismiss()
        leaveDialog = null
        super.onDestroyView()
    }

    //without fragment_base: the bar is the input's
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? =
            inflater.inflate(getFragmentLayout(), container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        //once: the fragment manager brings the input back by itself
        if (input == null) {
            childFragmentManager.beginTransaction()
                    .add(R.id.formContainer, CommentInputFragment.newInstance(inputTarget))
                    .commitNow()
        }
    }

    override fun getFragmentLayout(): Int = R.layout.fragment_new_topic

    /**
     * The question on the way out of the form; not [isAsked]: it closes. [build]: its words and buttons, [onStay]: a tap beside it. The
     * keyboard goes down, and the caret stays for whoever goes back to the text.
     */
    protected fun showLeaveQuestion(isAsked: Boolean, onStay: () -> Unit, build: MaterialDialog.() -> Unit) {
        leaveDialog?.dismiss()
        leaveDialog = null
        if (!isAsked) return
        view?.let { context?.inputMethodManager()?.hideSoftInputFromWindow(it.windowToken, 0) }
        leaveDialog = context?.materialDialog()?.show {
            build()
            onCancel { onStay() }
        }
    }

    /** The question of a new thing, whose draft can stay on the phone; [text]: what the user can go on with. */
    protected fun MaterialDialog.askToKeep(@StringRes text: Int, onAnswered: (isKept: Boolean) -> Unit) {
        title(R.string.topic_new_keep_title)
        message(text)
        destructiveButton(R.string.common_delete, WhichButton.NEGATIVE) { onAnswered(false) }
        positiveButton(R.string.topic_new_keep) { onAnswered(true) }
    }

    ///////////////////////////////////////////////////////////////////////////
    // THE FORM'S INPUT
    ///////////////////////////////////////////////////////////////////////////

    override fun onFormTextChanged(text: String) = getPresenter().onTextChanged(text)

    override fun onFormSend(text: String) = getPresenter().onSendClicked(text)

    override fun onFormCleared() = getPresenter().onCleared()

    override fun onFormLeave() = getPresenter().onBackPressed()

    ///////////////////////////////////////////////////////////////////////////
    // MVP
    ///////////////////////////////////////////////////////////////////////////

    override fun showForm(state: FormState) {
        input?.showForm(state)
    }

    override fun showText(text: String) {
        input?.showFormText(text)
    }
}
