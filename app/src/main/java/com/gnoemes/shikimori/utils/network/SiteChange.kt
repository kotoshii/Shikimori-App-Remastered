package com.gnoemes.shikimori.utils.network

import android.content.Context
import android.content.Intent
import com.gnoemes.shikimori.data.local.services.impl.DownloadService
import com.gnoemes.shikimori.di.app.annotations.BaseHttpClient
import io.reactivex.android.schedulers.AndroidSchedulers
import okhttp3.OkHttpClient
import javax.inject.Inject
import kotlin.system.exitProcess

/** Moves the app to another domain of the site ([SiteAddress]): it closes and opens again at its first screen, in a new process. */
class SiteChange @Inject constructor(
        private val context: Context,
        private val siteCookies: ShikimoriSiteCookies,
        @BaseHttpClient private val httpClient: OkHttpClient
) {

    /** On the main thread. The app's own login stays; the one on the site goes, as its cookies belong to the old domain. */
    fun moveTo(domain: String) {
        //first, while the old domain is the one in use
        siteCookies.forget()
        SiteAddress.save(context, domain)

        val downloads = DownloadService.cancelAll()
        //of every client, as all are made from this one: a download that waits for its server would hold the restart
        httpClient.dispatcher().cancelAll()
        downloads.observeOn(AndroidSchedulers.mainThread())
                .subscribe { restart() }
    }

    private fun restart() {
        val firstScreen = context.packageManager.getLaunchIntentForPackage(context.packageName)!!.component
        //Android opens it in a new process, as this one ends before it could
        context.startActivity(Intent.makeRestartActivityTask(firstScreen))
        exitProcess(0)
    }
}
