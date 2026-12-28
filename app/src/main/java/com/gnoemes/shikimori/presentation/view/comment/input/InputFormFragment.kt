package com.gnoemes.shikimori.presentation.view.comment.input

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.entity.comment.presentation.input.FormState
import com.gnoemes.shikimori.entity.comment.presentation.input.InputTarget
import com.gnoemes.shikimori.presentation.presenter.comment.input.InputFormPresenter
import com.gnoemes.shikimori.presentation.view.base.fragment.BaseFragment

/**
 * A screen that is a form. Its page is the comment input as a form (P15-T1's input, [FormInputHost]): its bar, its text and its format
 * row; the screen gives it the fields over the text, and its presenter sends it all.
 */
abstract class InputFormFragment<P : InputFormPresenter<V, *>, V : InputFormView> : BaseFragment<P, V>(), InputFormView, FormInputHost {

    protected open val inputTarget: InputTarget
        get() = InputTarget.Form

    protected val input: CommentInputFragment?
        get() = childFragmentManager.findFragmentById(R.id.formContainer) as? CommentInputFragment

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
