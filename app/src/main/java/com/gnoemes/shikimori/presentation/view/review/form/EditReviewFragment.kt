package com.gnoemes.shikimori.presentation.view.review.form

import android.view.LayoutInflater
import android.view.ViewGroup
import com.arellomobile.mvp.presenter.InjectPresenter
import com.arellomobile.mvp.presenter.ProvidePresenter
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.databinding.LayoutReviewFormWaitingBinding
import com.gnoemes.shikimori.entity.app.domain.AppExtras
import com.gnoemes.shikimori.entity.comment.presentation.input.FormState
import com.gnoemes.shikimori.entity.review.domain.EditReviewNavigationData
import com.gnoemes.shikimori.presentation.presenter.review.form.EditReviewPresenter
import com.gnoemes.shikimori.presentation.view.base.fragment.RouterProvider
import com.gnoemes.shikimori.presentation.view.comment.input.FormWaiting
import com.gnoemes.shikimori.utils.cancelButton
import com.gnoemes.shikimori.utils.destructiveButton
import com.gnoemes.shikimori.utils.withArgs

/** «Изменение отзыва»: the form of a review that is there already. */
class EditReviewFragment : ReviewFormFragment<EditReviewPresenter, EditReviewView>(), EditReviewView {

    @InjectPresenter
    lateinit var editReviewPresenter: EditReviewPresenter

    @ProvidePresenter
    fun providePresenter(): EditReviewPresenter = presenterProvider.get().apply {
        localRouter = (parentFragment as RouterProvider).localRouter
        data = navigationData
        isRestored = this@EditReviewFragment.isRestored
    }

    companion object {
        fun newInstance(data: EditReviewNavigationData) =
                EditReviewFragment().withArgs { putParcelable(AppExtras.ARGUMENT_EDIT_REVIEW, data) }
    }

    private val navigationData: EditReviewNavigationData
        get() = requireNotNull(requireArguments().getParcelable(AppExtras.ARGUMENT_EDIT_REVIEW))

    private var waiting: FormWaiting? = null

    override fun onDestroyView() {
        super.onDestroyView()
        waiting = null
    }

    override fun getPresenter(): EditReviewPresenter = editReviewPresenter

    override val formTitle: Int = R.string.topic_edit

    override val formSubtitle: String
        get() = navigationData.name

    override fun createWaiting(parent: ViewGroup) {
        val views = LayoutReviewFormWaitingBinding.inflate(LayoutInflater.from(parent.context), parent, true)
        waiting = FormWaiting(views.skeletonView, views.failedView) { getPresenter().onRetry() }
    }

    ///////////////////////////////////////////////////////////////////////////
    // MVP
    ///////////////////////////////////////////////////////////////////////////

    override fun showNotLoaded(text: Int?) {
        waiting?.show(text)
    }

    override fun askToLeave(isAsked: Boolean) = showLeaveQuestion(isAsked, { getPresenter().onLeaveCancelled() }) {
        title(R.string.topic_edit_leave_title)
        message(R.string.review_edit_leave_message)
        cancelButton { getPresenter().onLeaveCancelled() }
        destructiveButton(R.string.topic_edit_leave) { getPresenter().onLeaveConfirmed() }
    }

    override fun showForm(state: FormState) {
        super.showForm(state)
        if (state.isOpen) waiting?.end()
    }
}
