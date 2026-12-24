package com.gnoemes.shikimori.data.local.home

import android.content.Context
import android.util.AtomicFile
import com.gnoemes.shikimori.entity.anime.domain.Anime
import com.gnoemes.shikimori.entity.club.domain.Club
import com.gnoemes.shikimori.entity.common.domain.LinkedContent
import com.gnoemes.shikimori.entity.home.domain.HomeContent
import com.gnoemes.shikimori.entity.home.domain.HomeCopy
import com.gnoemes.shikimori.entity.home.domain.HomeViewer
import com.gnoemes.shikimori.entity.manga.domain.Manga
import com.gnoemes.shikimori.entity.roles.domain.Character
import com.gnoemes.shikimori.entity.roles.domain.Person
import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import io.reactivex.Completable
import io.reactivex.Maybe
import io.reactivex.schedulers.Schedulers
import java.io.File
import java.io.FileNotFoundException
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

/**
 * The last «Главная», in one file of the cache folder. Android may delete it to free space, and then the page loads as on
 * the first run.
 *
 * Only the app that wrote the file reads it. After an update the classes can have other fields, and Gson leaves a field that
 * the file lacks null, also where Kotlin allows none.
 */
@Singleton
class HomeCopyStore @Inject constructor(
        private val context: Context,
        gson: Gson
) {

    private class SavedCopy(
            @field:SerializedName("installed_at") val installedAt: Long,
            @field:SerializedName("copy") val copy: HomeCopy
    )

    private val gson = gson.forHomeCopy()
    private val file = AtomicFile(File(context.cacheDir, "home.json"))

    //changes with every install of an update, a build of the same version too
    private val installedAt: Long
        get() = context.packageManager.getPackageInfo(context.packageName, 0).lastUpdateTime

    /** Nothing when the last one was loaded for someone else. */
    fun get(viewer: HomeViewer): Maybe<HomeCopy> =
            Maybe.fromCallable<HomeCopy> { read()?.takeIf { it.viewer == viewer } }
                    .subscribeOn(Schedulers.io())

    //on one thread, so that the last one asked for is the one that stays
    fun save(copy: HomeCopy): Completable =
            Completable.fromAction { write(copy) }
                    .subscribeOn(Schedulers.single())

    @Synchronized
    private fun read(): HomeCopy? {
        val json = try {
            String(file.readFully())
        } catch (e: FileNotFoundException) {
            return null
        }
        return gson.fromJson(json, SavedCopy::class.java)?.takeIf { it.installedAt == installedAt }?.copy
    }

    @Synchronized
    private fun write(copy: HomeCopy) {
        val json = gson.toJson(SavedCopy(installedAt, copy))
        val stream = file.startWrite()
        try {
            stream.write(json.toByteArray())
            file.finishWrite(stream)
        } catch (e: IOException) {
            file.failWrite(stream)
            throw e
        }
    }
}

internal fun Gson.forHomeCopy(): Gson = newBuilder()
        .registerTypeAdapter(HomeContent::class.java, SubclassJsonAdapter<HomeContent>(mapOf(
                "titles" to HomeContent.Titles::class.java,
                "topics" to HomeContent.Topics::class.java,
                "updates" to HomeContent.Updates::class.java,
                "activity" to HomeContent.Activity::class.java
        )))
        .registerTypeAdapter(LinkedContent::class.java, SubclassJsonAdapter<LinkedContent>(mapOf(
                "anime" to Anime::class.java,
                "manga" to Manga::class.java,
                "character" to Character::class.java,
                "person" to Person::class.java,
                "club" to Club::class.java
        )))
        .create()
