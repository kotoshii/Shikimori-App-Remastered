package com.gnoemes.shikimori.presentation.presenter.base

import com.gnoemes.shikimori.entity.app.domain.exceptions.BaseException
import com.gnoemes.shikimori.entity.app.domain.exceptions.HiddenListException
import com.gnoemes.shikimori.entity.app.domain.exceptions.NetworkException
import com.gnoemes.shikimori.entity.app.domain.exceptions.ServiceCodeException
import com.gnoemes.shikimori.entity.common.presentation.SkeletonItem
import com.gnoemes.shikimori.presentation.presenter.common.paginator.PageOffsetPaginator
import com.gnoemes.shikimori.presentation.presenter.common.paginator.ViewController
import com.gnoemes.shikimori.presentation.view.base.fragment.BasePaginationView
import com.gnoemes.shikimori.entity.common.domain.Page
import io.reactivex.Single

//TODO rename presenter or add more abstractions to paginator based on type (pageOffset, dateOffset etc.)
abstract class BasePaginationPresenter<Items : Any, View : BasePaginationView> : BaseNetworkPresenter<View>(), ViewController<Items> {

    private var paginator: PageOffsetPaginator<Items>? = null

    //under the header; null while the list has none
    private var shownRows: List<Any>? = null

    /** What the list shows while its first page loads: skeletons of its rows; none - the refresh circle. */
    protected open val firstLoadRows: List<SkeletonItem> = emptyList()

    /** Rows above the list's own, while its first page loads too. An empty or failed list is hidden with them. */
    protected open val headerRows: List<Any> = emptyList()

    /** What the list shows for its [data]: a row for each, unless they are something else than the loaded items. */
    protected open fun rowsOf(data: List<Items>): List<Any> = data

    protected abstract fun getPaginatorRequestFactory(): (Int) -> Single<Page<Items>>

    override fun initData() {
        super.initData()

        loadData()
    }

    protected open fun loadData() {
        if (paginator == null) {
            paginator = PageOffsetPaginator(getPaginatorRequestFactory(), this)
        }

        paginator?.refresh()
    }

    protected open fun destroyPaginator() {
        paginator?.release()
        paginator = null
    }

    /** The same rows under [headerRows] as they are now. */
    protected fun showHeaderAnew() {
        shownRows?.let(this::showUnderHeader)
    }

    private fun showUnderHeader(rows: List<Any>) {
        shownRows = rows
        viewState.showData(headerRows + rows)
    }

    /** Another list in this one's place: its first page with its skeletons, not a refresh over the old rows. */
    protected fun loadAnew() {
        destroyPaginator()
        //the error or the empty view in the old list's place
        showEmptyError(false, null)
        loadData()
    }

    /** The last row went without a load, as one that the user has deleted: the empty view, as after a load that brought none. */
    protected fun showNoRows() {
        paginator?.restart(Page(emptyList(), isLast = true))
        //a refresh that was running is dropped, and its circle stays
        viewState.onHideLoading()
    }

    override fun onDestroy() {
        super.onDestroy()

        destroyPaginator()
    }

    open fun loadNextPage() {
        paginator?.loadNewPage()
    }

    open fun onRefresh() {
        loadData()
    }

    override fun showData(show: Boolean, data: List<Items>) {
        if (show) {
            showUnderHeader(rowsOf(data))
            viewState.hideNetworkView()
        }
        viewState.showContent(show)
    }

    //an empty result empties the list as well as hiding it: hidden with its old rows, the list showed them again
    //when a pull on the empty result brought it back while page 1 loaded (P10-T3 Q22)
    override fun showEmptyView(show: Boolean) {
        if (show) {
            shownRows = null
            viewState.showData(emptyList())
        }
        viewState.showContent(!show)
        if (show) viewState.showEmptyView()
        else viewState.hideEmptyView()
    }

    override fun showRefreshProgress(show: Boolean) {
        if (show) viewState.onShowLoading()
        else viewState.onHideLoading()
    }

    override fun showEmptyProgress(show: Boolean) {
        if (show && firstLoadRows.isNotEmpty()) {
            showUnderHeader(firstLoadRows)
            //hidden behind the error or the empty view until now
            viewState.showContent(true)
            //a pull on that view started the circle by itself: never both
            viewState.onHideLoading()
        } else if (show) viewState.onShowLoading()
        else viewState.onHideLoading()
    }

    override fun showPageProgress(show: Boolean) {
        if (show) viewState.showPageLoading()
        else viewState.hidePageLoading()
    }

    //a refresh of a list on screen: the entries stay and the error is a message, as for a later page; it
    //hid them all behind the error view (BUGS #78)
    override fun showError(throwable: Throwable) = showErrorOverContent(throwable)

    //a later page: the pages shown stay, «Повторить» ends the list, and the error is a message (BUGS #55)
    override fun showPageError(show: Boolean, throwable: Throwable?) {
        if (throwable == null || !takesScreen(throwable)) {
            if (show) viewState.showPageError() else viewState.hidePageError()
        }
        throwable?.let(this::showErrorOverContent)
    }

    //a list its owner hid in the meantime replaces the entries, as on the first page
    override fun takesScreen(throwable: Throwable): Boolean = throwable is HiddenListException

    override fun showEmptyError(show: Boolean, throwable: Throwable?) {
        if ((throwable as? BaseException)?.tag != NetworkException.TAG
                && (throwable as? BaseException)?.tag != ServiceCodeException.TAG
                && (throwable as? BaseException)?.tag != HiddenListException.TAG) {
            if (show) {
                viewState.showEmptyView()
                //the first load's skeletons would stay under it
                viewState.showContent(false)
            }
        }

        if (!show) {
            viewState.hideNetworkView()
            viewState.hideEmptyView()
        }

        throwable?.let { processErrors(it) }
    }

    override fun onAllData() {
        viewState.onAllData()
    }

    //a list its owner hides: a message in its place, not the error view and «Сервер вернул ошибку 403» -
    //a retry cannot help
    override fun processErrors(throwable: Throwable) {
        if (throwable is HiddenListException) viewState.apply {
            hideNetworkView()
            showContent(false)
            showHiddenListView(throwable.guest)
        }
        else super.processErrors(throwable)
    }

}