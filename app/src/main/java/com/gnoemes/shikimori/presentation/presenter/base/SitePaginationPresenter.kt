package com.gnoemes.shikimori.presentation.presenter.base

import android.util.Log
import com.gnoemes.shikimori.entity.common.domain.Page
import com.gnoemes.shikimori.presentation.view.base.fragment.BasePaginationView
import io.reactivex.Single

/**
 * Made for a list whose pages the rest api does not have: the site's own, or GraphQL's. Past its last page the site gives the
 * last one again, and a page can come that cannot be read: the site has changed its HTML, or GraphQL answers with errors and no
 * data. A list of the rest api loses nothing by it (`BaseSearchListPresenter`).
 */
abstract class SitePaginationPresenter<Items : Any, View : BasePaginationView> : BasePaginationPresenter<Items, View>() {

    private var lastPage = Int.MAX_VALUE

    protected abstract fun loadPage(page: Int): Single<Page<Items>>

    final override fun getPaginatorRequestFactory(): (Int) -> Single<Page<Items>> = { page: Int ->
        //after a refresh that failed the paginator no longer knows that the list has ended, and asks for one page more
        if (page > lastPage) Single.just(Page(emptyList(), isLast = true))
        else loadPage(page).doOnSuccess { lastPage = if (it.isLast) page else Int.MAX_VALUE }
    }

    //a page that could not be read has no message, and it is not an empty list: the error view with «Повторить»
    override fun showEmptyError(show: Boolean, throwable: Throwable?) {
        if (!show || throwable == null || errorMessage(throwable) != null) {
            super.showEmptyError(show, throwable)
            return
        }
        Log.e("SiteList", "${javaClass.simpleName}: the first page was not read", throwable)
        viewState.showContent(false)
        viewState.showNetworkView()
    }
}
