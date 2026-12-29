package com.gnoemes.shikimori.presentation.view.topic.create

import android.view.LayoutInflater
import android.view.ViewGroup
import com.afollestad.materialdialogs.MaterialDialog
import com.arellomobile.mvp.presenter.InjectPresenter
import com.arellomobile.mvp.presenter.ProvidePresenter
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.databinding.LayoutTopicFormWaitingBinding
import com.gnoemes.shikimori.entity.app.domain.AppExtras
import com.gnoemes.shikimori.entity.comment.presentation.input.FormState
import com.gnoemes.shikimori.presentation.presenter.topic.create.EditTopicPresenter
import com.gnoemes.shikimori.presentation.view.base.fragment.RouterProvider
import com.gnoemes.shikimori.presentation.view.comment.input.FormWaiting
import com.gnoemes.shikimori.utils.cancelButton
import com.gnoemes.shikimori.utils.destructiveButton
import com.gnoemes.shikimori.utils.visible
import com.gnoemes.shikimori.utils.withArgs

/** «Изменение топика»: the form of a topic that is there already. */
class EditTopicFragment : TopicFormFragment<EditTopicPresenter, EditTopicView>(), EditTopicView {

    @InjectPresenter
    lateinit var editTopicPresenter: EditTopicPresenter

    @ProvidePresenter
    fun providePresenter(): EditTopicPresenter = presenterProvider.get().apply {
        localRouter = (parentFragment as RouterProvider).localRouter
        topicId = requireArguments().getLong(AppExtras.ARGUMENT_TOPIC_ID)
        isRestored = this@EditTopicFragment.isRestored
    }

    companion object {
        private const val LOCKED_ALPHA = 0.5f

        fun newInstance(topicId: Long) = EditTopicFragment().withArgs { putLong(AppExtras.ARGUMENT_TOPIC_ID, topicId) }
    }

    private var waiting: FormWaiting? = null

    override fun onDestroyView() {
        super.onDestroyView()
        waiting = null
    }

    override fun getPresenter(): EditTopicPresenter = editTopicPresenter

    override val formTitle: Int = R.string.topic_edit

    //the design's locked field: grey, with no ▾, and why under it
    override fun createFields(parent: ViewGroup) {
        super.createFields(parent)
        with(fields?.sectionField ?: return) {
            root.isClickable = false
            root.isFocusable = false
            selectLabel.alpha = LOCKED_ALPHA
            selectBox.alpha = LOCKED_ALPHA
            selectBox.setCompoundDrawablesRelative(null, null, null, null)
            selectNote.setText(R.string.topic_edit_section_note)
            selectNote.visible()
        }
    }

    override fun createWaiting(parent: ViewGroup) {
        val views = LayoutTopicFormWaitingBinding.inflate(LayoutInflater.from(parent.context), parent, true)
        waiting = FormWaiting(views.skeletonView, views.failedView) { getPresenter().onRetry() }
    }

    ///////////////////////////////////////////////////////////////////////////
    // MVP
    ///////////////////////////////////////////////////////////////////////////

    override fun showNotLoaded(text: Int?) {
        waiting?.show(text)
    }

    override fun MaterialDialog.askOnLeave() {
        title(R.string.topic_edit_leave_title)
        message(R.string.topic_edit_leave_message)
        cancelButton { getPresenter().onLeaveCancelled() }
        destructiveButton(R.string.topic_edit_leave) { getPresenter().onLeaveConfirmed() }
    }

    override fun showForm(state: FormState) {
        super.showForm(state)
        if (state.isOpen) waiting?.end()
    }
}
