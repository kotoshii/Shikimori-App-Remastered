package com.gnoemes.shikimori.presentation.presenter.settings

import android.util.Log
import com.arellomobile.mvp.InjectViewState
import com.arellomobile.mvp.MvpPresenter
import com.gnoemes.shikimori.data.repository.app.AppUpdateSource
import com.gnoemes.shikimori.entity.app.presentation.UpdateCheckState
import com.gnoemes.shikimori.presentation.view.settings.SettingsInfoView
import com.gnoemes.shikimori.utils.applySingleSchedulers
import com.gnoemes.shikimori.utils.atLeast
import io.reactivex.disposables.Disposable
import javax.inject.Inject

/** «Информация» of the settings: the check for a newer version by hand. */
@InjectViewState
class SettingsInfoPresenter @Inject constructor(
        private val appUpdateSource: AppUpdateSource
) : MvpPresenter<SettingsInfoView>() {

    companion object {
        private const val TAG = "SettingsInfoPresenter"

        //with no network the check fails at once, and a second tap would look as if it did nothing
        private const val MIN_CHECK_MILLIS = 500L
    }

    private var state: UpdateCheckState = UpdateCheckState.Unknown
        set(value) {
            field = value
            viewState.showUpdateState(value)
        }

    private var check: Disposable? = null

    /** Each time the page comes back on screen: the check at the app's start may have ended meanwhile. */
    override fun attachView(view: SettingsInfoView) {
        super.attachView(view)
        if (state == UpdateCheckState.Checking) return

        val known = known()
        //«Установлена последняя версия» and the failure stay until something newer is known
        if (known != null || state is UpdateCheckState.Available) state = known ?: UpdateCheckState.Unknown
    }

    fun onCheckClicked() {
        if (state == UpdateCheckState.Checking) return
        state = UpdateCheckState.Checking

        check = appUpdateSource.checkNow()
                .toSingle { known() ?: UpdateCheckState.Latest }
                .onErrorReturn {
                    Log.w(TAG, "update check failed", it)
                    UpdateCheckState.Failed
                }
                .atLeast(MIN_CHECK_MILLIS)
                .applySingleSchedulers()
                .subscribe { answer -> state = answer }
    }

    private fun known(): UpdateCheckState? = appUpdateSource.getAvailableUpdate()?.let { UpdateCheckState.Available(it) }

    override fun onDestroy() {
        check?.dispose()
        super.onDestroy()
    }
}
