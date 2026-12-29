package com.gnoemes.shikimori.presentation.view.comment.input

import androidx.annotation.StringRes
import com.facebook.shimmer.ShimmerFrameLayout
import com.gnoemes.shikimori.presentation.view.common.widget.NetworkErrorView
import com.gnoemes.shikimori.utils.visibleIf

/**
 * What stands in the place of a form until what it changes is here ([FormInputHost.createWaiting]): grey fields and lines while that loads,
 * and why it did not load, with «Повторить».
 */
class FormWaiting(
        private val skeletonView: ShimmerFrameLayout,
        private val failedView: NetworkErrorView,
        onRetry: () -> Unit
) {

    init {
        failedView.callback = { onRetry() }
        failedView.showButton()
    }

    /** [notLoaded]: why it did not; null while it loads. */
    fun show(@StringRes notLoaded: Int?) {
        notLoaded?.let(failedView::setText)
        failedView.visibleIf { notLoaded != null }
        skeletonView.visibleIf { notLoaded == null }
        if (notLoaded == null) skeletonView.startShimmer() else skeletonView.stopShimmer()
    }

    /** The form is open. */
    fun end() = skeletonView.stopShimmer()
}
