package com.gnoemes.shikimori.presentation.view.review.form

import com.afollestad.materialdialogs.MaterialDialog
import com.arellomobile.mvp.presenter.InjectPresenter
import com.arellomobile.mvp.presenter.ProvidePresenter
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.entity.app.domain.AppExtras
import com.gnoemes.shikimori.entity.review.domain.TitleReviewsNavigationData
import com.gnoemes.shikimori.presentation.presenter.review.form.NewReviewPresenter
import com.gnoemes.shikimori.presentation.view.base.fragment.RouterProvider
import com.gnoemes.shikimori.utils.withArgs

/** «Новый отзыв». */
class NewReviewFragment : ReviewFormFragment<NewReviewPresenter, ReviewFormView>() {

    @InjectPresenter
    lateinit var newReviewPresenter: NewReviewPresenter

    @ProvidePresenter
    fun providePresenter(): NewReviewPresenter = presenterProvider.get().apply {
        localRouter = (parentFragment as RouterProvider).localRouter
        title = navigationData.title
    }

    companion object {
        fun newInstance(data: TitleReviewsNavigationData) =
                NewReviewFragment().withArgs { putParcelable(AppExtras.ARGUMENT_TITLE_REVIEWS, data) }
    }

    private val navigationData: TitleReviewsNavigationData
        get() = requireNotNull(requireArguments().getParcelable(AppExtras.ARGUMENT_TITLE_REVIEWS))

    override fun getPresenter(): NewReviewPresenter = newReviewPresenter

    override val formTitle: Int = R.string.review_new

    override val formSubtitle: String
        get() = navigationData.name

    override fun MaterialDialog.askOnLeave() = askToKeep(R.string.review_new_keep_message) { getPresenter().onLeaveConfirmed(it) }
}
