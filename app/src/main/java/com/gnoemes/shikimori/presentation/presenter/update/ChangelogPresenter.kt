package com.gnoemes.shikimori.presentation.presenter.update

import android.util.Log
import com.arellomobile.mvp.InjectViewState
import com.arellomobile.mvp.MvpPresenter
import com.gnoemes.shikimori.data.repository.app.AppUpdateSource
import com.gnoemes.shikimori.entity.app.domain.AppUpdate
import com.gnoemes.shikimori.entity.app.presentation.ChangelogState
import com.gnoemes.shikimori.presentation.view.update.ChangelogView
import com.gnoemes.shikimori.utils.applySingleSchedulers
import com.gnoemes.shikimori.utils.atLeast
import io.reactivex.disposables.Disposable
import javax.inject.Inject

/** The release notes sheet: an update's notes, which the check has stored, or the installed version's, loaded here. */
@InjectViewState
class ChangelogPresenter @Inject constructor(
        private val appUpdateSource: AppUpdateSource
) : MvpPresenter<ChangelogView>() {

    companion object {
        private const val TAG = "ChangelogPresenter"

        //with no network «Повторить» fails at once, and the tap would look as if it did nothing
        private const val MIN_RETRY_MILLIS = 500L
    }

    /** The update whose notes to show; null: the installed version's. Set before the view comes. */
    var update: AppUpdate? = null

    private var load: Disposable? = null

    override fun onFirstViewAttach() {
        super.onFirstViewAttach()
        val update = update
        if (update == null) loadInstalled(0) else viewState.showChangelog(ChangelogState.Notes(update.changelog))
    }

    fun onRetryClicked() = loadInstalled(MIN_RETRY_MILLIS)

    private fun loadInstalled(minMillis: Long) {
        load?.dispose()
        viewState.showChangelog(ChangelogState.Loading)

        load = appUpdateSource.getInstalledChangelog()
                .map<ChangelogState> { ChangelogState.Notes(it) }
                .toSingle(ChangelogState.NoRelease)
                .onErrorReturn {
                    Log.w(TAG, "release notes failed", it)
                    ChangelogState.Failed
                }
                .atLeast(minMillis)
                .applySingleSchedulers()
                .subscribe { state -> viewState.showChangelog(state) }
    }

    override fun onDestroy() {
        load?.dispose()
        super.onDestroy()
    }
}
