package com.gnoemes.shikimori

import android.app.Activity
import android.app.Application
import android.util.Log
import com.gnoemes.shikimori.data.local.picture.UploadPictureStore
import com.gnoemes.shikimori.di.app.annotations.BaseHttpClient
import com.gnoemes.shikimori.di.app.component.DaggerAppComponent
import com.gnoemes.shikimori.utils.network.SiteAddress
import dagger.android.*
import io.reactivex.exceptions.UndeliverableException
import io.reactivex.plugins.RxJavaPlugins
import net.danlew.android.joda.JodaTimeAndroid
import okhttp3.OkHttpClient
import java.io.IOException
import javax.inject.Inject

class App : Application(), HasActivityInjector {

    @Inject
    lateinit var dispatchingAndroidInjector: DispatchingAndroidInjector<Activity>

    /**
     * The shared OkHttp client, for what Dagger does not build: the image loader and the file
     * downloads make their own from it with `newBuilder()`, so they share its connections.
     */
    @Inject
    @field:BaseHttpClient
    lateinit var httpClient: OkHttpClient

    @Inject
    lateinit var uploadPictures: UploadPictureStore

    override fun onCreate() {
        super.onCreate()
        SiteAddress.load(this)
        RxJavaPlugins.setErrorHandler(::logUndeliverable)
        JodaTimeAndroid.init(this)
        DaggerAppComponent.builder().create(this).inject(this)
        uploadPictures.clear()
    }

    /**
     * RxJava sends an error here when its subscriber is already gone. That happens routinely in
     * this app: `BaseNetworkPresenter.onDestroy` clears its `CompositeDisposable` while parses are
     * still in flight, so leaving a screen mid-parse orphans the error. With no handler installed
     * RxJava rethrows it on the scheduler thread and the **process dies** - which is why a
     * third-party site changing its html could take the whole app down.
     *
     * Nothing is rethrown here. That is a deliberate departure from RxJava's own recommended
     * handler, which rethrows `NullPointerException` as "likely a bug in the application": in this
     * app the commonest undeliverable NPE is a parser returning null into `map` because a site
     * changed, which is precisely the case this exists to survive.
     *
     * This only affects errors that could **not** be delivered. An error arriving while its screen
     * is alive still goes to `BaseNetworkPresenter.processErrors` and is shown to the user as
     * before - this changes nothing there.
     *
     * Runs on arbitrary threads, so it must only log: no ui, no navigation.
     */
    private fun logUndeliverable(error: Throwable) {
        when (val cause = (error as? UndeliverableException)?.cause ?: error) {
            //expected when a subscription is disposed mid-flight and the socket closes under it
            is IOException, is InterruptedException -> Log.d(TAG_RX, "dropped after dispose: $cause")
            //a parser giving up, or a real bug. Either way it must not kill the app - but be loud,
            //because with the crash gone this log line is the only trace left.
            else -> Log.e(TAG_RX, "undeliverable error, dropped", cause)
        }
    }

    companion object {
        private const val TAG_RX = "RxUndeliverable"
    }

    override fun activityInjector(): AndroidInjector<Activity> = dispatchingAndroidInjector
}