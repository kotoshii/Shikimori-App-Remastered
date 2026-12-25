package com.gnoemes.shikimori.presentation.view.topic.create

import android.os.Bundle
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
import com.gnoemes.shikimori.utils.cancelButton
import com.gnoemes.shikimori.utils.destructiveButton
import com.gnoemes.shikimori.utils.visible
import com.gnoemes.shikimori.utils.visibleIf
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

    //a presenter that is made for a saved screen: Android had closed the app. A rotation keeps the presenter
    private var isRestored = false

    private var waiting: LayoutTopicFormWaitingBinding? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        isRestored = savedInstanceState != null
        super.onCreate(savedInstanceState)
    }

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
        waiting = LayoutTopicFormWaitingBinding.inflate(LayoutInflater.from(parent.context), parent, true).apply {
            failedView.callback = { getPresenter().onRetry() }
            failedView.showButton()
        }
    }

    ///////////////////////////////////////////////////////////////////////////
    // MVP
    ///////////////////////////////////////////////////////////////////////////

    override fun showNotLoaded(text: Int?) {
        with(waiting ?: return) {
            text?.let(failedView::setText)
            failedView.visibleIf { text != null }
            skeletonView.visibleIf { text == null }
            if (text == null) skeletonView.startShimmer() else skeletonView.stopShimmer()
        }
    }

    override fun MaterialDialog.askOnLeave() {
        title(R.string.topic_edit_leave_title)
        message(R.string.topic_edit_leave_message)
        cancelButton { getPresenter().onLeaveCancelled() }
        destructiveButton(R.string.topic_edit_leave) { getPresenter().onLeaveConfirmed() }
    }

    override fun showForm(state: FormState) {
        super.showForm(state)
        if (state.isOpen) waiting?.skeletonView?.stopShimmer()
    }
}
