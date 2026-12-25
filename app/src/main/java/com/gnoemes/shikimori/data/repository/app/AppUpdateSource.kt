package com.gnoemes.shikimori.data.repository.app

import com.gnoemes.shikimori.entity.app.domain.AppUpdate
import io.reactivex.Completable
import io.reactivex.Maybe

/**
 * The update check and what it found. The result is kept, so the changelog dialog and the download
 * work without asking github again - the settings badge can be tapped hours later, possibly offline.
 */
interface AppUpdateSource {

    /**
     * The check at the app's start: [checkNow], and a notification when it finds an update. Does nothing when
     * the check at start is off in settings.
     */
    fun check(): Completable

    /** Asks github for the newest release and keeps it when it is newer than the installed one: [getAvailableUpdate]. */
    fun checkNow(): Completable

    /**
     * The release the last check found, or null when there is none newer than the installed version - also when
     * the one it found has been installed since.
     */
    fun getAvailableUpdate(): AppUpdate?

    /**
     * The release notes of the installed version, asked from github each time. Empty text: a release without notes;
     * no answer: this version was not released, as with a test build.
     */
    fun getInstalledChangelog(): Maybe<String>

    /**
     * Posts the update notification again when this process's check posted it while notifications were
     * off - as on Android 13+ while it asks for the permission - and they are on now. Called whenever the
     * main screen resumes, which it does when the permission dialog closes. Does nothing otherwise, so a
     * notification the user swiped away stays gone.
     */
    fun notifyIfMissed()
}
