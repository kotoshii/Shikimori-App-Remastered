package com.gnoemes.shikimori.data.local.preference.impl

import android.content.SharedPreferences
import com.gnoemes.shikimori.data.local.preference.SettingsSource
import com.gnoemes.shikimori.data.local.preference.UserSource
import com.gnoemes.shikimori.di.app.annotations.SettingsQualifier
import com.gnoemes.shikimori.entity.app.domain.SettingsExtras
import com.gnoemes.shikimori.entity.chronology.ChronologyType
import com.gnoemes.shikimori.entity.rates.domain.RateSwipeAction
import com.gnoemes.shikimori.entity.home.domain.HomeAutoRefresh
import com.gnoemes.shikimori.entity.home.domain.HomeSettings
import com.gnoemes.shikimori.entity.search.domain.CatalogSettings
import com.gnoemes.shikimori.entity.series.domain.PlayerType
import com.gnoemes.shikimori.entity.series.domain.TranslationType
import com.gnoemes.shikimori.utils.putBoolean
import com.gnoemes.shikimori.utils.putInt
import com.gnoemes.shikimori.utils.putString
import com.gnoemes.shikimori.utils.putStringSet
import javax.inject.Inject

class SettingsSourceImpl @Inject constructor(
        @SettingsQualifier private val prefs: SharedPreferences,
        private val userSource: UserSource
) : SettingsSource {

    override val isAutoStatus: Boolean
        get() = prefs.getBoolean(SettingsExtras.IS_AUTO_STATUS, true)

    override val isAutoIncrement: Boolean
        get() = prefs.getBoolean(SettingsExtras.IS_AUTO_INCREMENT, true)

    override val isRussianNaming: Boolean
        get() = prefs.getBoolean(SettingsExtras.IS_ROMADZI_NAMING, true)

    /**
     * Reports false whenever nobody is signed in, whatever is stored.
     *
     * Upstream only hides the toggle when logged out, which leaves a stored `true` in force - a user
     * who enabled r18 and then signed out kept seeing r18 content. Gating the **value** instead
     * covers all three readers at once - `SearchQueryBuilderImpl`, `FilterSourceImpl` and
     * `PosterSourceImpl` - rather than relying on each of them to remember to check.
     *
     * The stored choice is deliberately left alone on sign-out, so signing back in restores it.
     * `PosterSourceImpl` compares this value against the one its cache was built with, so signing
     * out invalidates the poster cache on its own.
     */
    override val allowR18Content: Boolean
        get() = userSource.isSignedIn() && prefs.getBoolean(SettingsExtras.ALLOW_R18_CONTENT, false)

    override val altSourceByDefault: Boolean
        get() = prefs.getBoolean(SettingsExtras.ALT_SOURCE_BY_DEFAULT, false)

    override var isAskForPlayer: Boolean
        get() = prefs.getBoolean(SettingsExtras.IS_REMEMBER_PLAYER, true)
        set(value) = prefs.putBoolean(SettingsExtras.IS_REMEMBER_PLAYER, value)

    override val translationType: TranslationType
        get() {
            val type = prefs.getString(SettingsExtras.TRANSLATION_TYPE, "")
            return TranslationType.values().find { it.isEqualType(type) }
                    ?: TranslationType.VOICE_RU
        }

    override var playerType: PlayerType
        get() {
            val type = prefs.getString(SettingsExtras.PLAYER_TYPE, PlayerType.EMBEDDED.name)!!
            return PlayerType.valueOf(type)
        }
        set(value) = prefs.putString(SettingsExtras.PLAYER_TYPE, value.name)

    override val useLocalTranslationSettings: Boolean
        get() = prefs.getBoolean(SettingsExtras.IS_USE_LOCAL_TRANSLATION_SETTINGS, true)

    override val downloadFolder: String
        get() = prefs.getString(SettingsExtras.DOWNLOAD_FOLDER, "")!!

    override val isExternalBestQuality: Boolean
        get() = prefs.getBoolean(SettingsExtras.IS_BEST_EXTERNAL_QUALITY, false)

    override val rateSwipeToLeftAction: RateSwipeAction
        get() = prefs.getString(SettingsExtras.RATE_SWIPE_TO_LEFT_ACTION, RateSwipeAction.INCREMENT.name)?.let { action ->
            RateSwipeAction.values().find { it.name == action } ?: RateSwipeAction.INCREMENT
        } ?: RateSwipeAction.INCREMENT

    override val rateSwipeToRightAction: RateSwipeAction
        get() = prefs.getString(SettingsExtras.RATE_SWIPE_TO_RIGHT_ACTION, RateSwipeAction.CHANGE.name)?.let { action ->
            RateSwipeAction.values().find { it.name == action } ?: RateSwipeAction.CHANGE
        } ?: RateSwipeAction.CHANGE

    override var chronologyType: ChronologyType
        get() = prefs.getInt(SettingsExtras.CHRONOLOGY_TYPE, ChronologyType.MAIN.ordinal).let { type ->
            ChronologyType.values().find { it.ordinal == type } ?: ChronologyType.MAIN
        }
        set(value) = prefs.putInt(SettingsExtras.CHRONOLOGY_TYPE, value.ordinal)

    override var catalogSettings: CatalogSettings
        get() {
            val default = CatalogSettings()
            return CatalogSettings(
                    columns = prefs.getInt(SettingsExtras.CATALOG_COLUMNS, default.columns)
                            .coerceIn(CatalogSettings.MIN_COLUMNS, CatalogSettings.MAX_COLUMNS),
                    showType = prefs.getBoolean(SettingsExtras.CATALOG_SHOW_TYPE, default.showType),
                    showStatus = prefs.getBoolean(SettingsExtras.CATALOG_SHOW_STATUS, default.showStatus),
                    showCount = prefs.getBoolean(SettingsExtras.CATALOG_SHOW_COUNT, default.showCount),
                    showScore = prefs.getBoolean(SettingsExtras.CATALOG_SHOW_SCORE, default.showScore),
                    showName = prefs.getBoolean(SettingsExtras.CATALOG_SHOW_NAME, default.showName),
                    showYear = prefs.getBoolean(SettingsExtras.CATALOG_SHOW_YEAR, default.showYear),
                    searchAsYouType = prefs.getBoolean(SettingsExtras.CATALOG_SEARCH_AS_YOU_TYPE, default.searchAsYouType)
            )
        }
        //one write for the whole set
        set(value) = prefs.edit()
                .putInt(SettingsExtras.CATALOG_COLUMNS, value.columns)
                .putBoolean(SettingsExtras.CATALOG_SHOW_TYPE, value.showType)
                .putBoolean(SettingsExtras.CATALOG_SHOW_STATUS, value.showStatus)
                .putBoolean(SettingsExtras.CATALOG_SHOW_COUNT, value.showCount)
                .putBoolean(SettingsExtras.CATALOG_SHOW_SCORE, value.showScore)
                .putBoolean(SettingsExtras.CATALOG_SHOW_NAME, value.showName)
                .putBoolean(SettingsExtras.CATALOG_SHOW_YEAR, value.showYear)
                .putBoolean(SettingsExtras.CATALOG_SEARCH_AS_YOU_TYPE, value.searchAsYouType)
                .apply()

    override var homeSettings: HomeSettings
        get() {
            val default = HomeSettings()
            val autoRefresh = prefs.getString(SettingsExtras.HOME_AUTO_REFRESH, null)
            return HomeSettings(
                    isAutoRefreshOn = prefs.getBoolean(SettingsExtras.HOME_AUTO_REFRESH_ON, default.isAutoRefreshOn),
                    autoRefresh = HomeAutoRefresh.values().find { it.name == autoRefresh } ?: default.autoRefresh,
                    showEpisodes = prefs.getBoolean(SettingsExtras.HOME_EPISODE_UPDATES, default.showEpisodes)
            )
        }
        set(value) = prefs.edit()
                .putBoolean(SettingsExtras.HOME_AUTO_REFRESH_ON, value.isAutoRefreshOn)
                .putString(SettingsExtras.HOME_AUTO_REFRESH, value.autoRefresh.name)
                .putBoolean(SettingsExtras.HOME_EPISODE_UPDATES, value.showEpisodes)
                .apply()

    override var seenHostings: Set<String>
        get() = prefs.getStringSet(SettingsExtras.SEEN_HOSTINGS, emptySet()).orEmpty()
        //a copy, because SharedPreferences must not be handed a set it still holds a reference to
        set(value) = prefs.putStringSet(SettingsExtras.SEEN_HOSTINGS, LinkedHashSet(value))

    override val hiddenHostings: Set<String>
        get() = prefs.getStringSet(SettingsExtras.HIDDEN_HOSTINGS, emptySet()).orEmpty()

    override var animeGenres: Set<String>
        get() = prefs.getStringSet(SettingsExtras.ANIME_GENRES_V2, emptySet()).orEmpty()
        set(value) = prefs.putStringSet(SettingsExtras.ANIME_GENRES_V2, LinkedHashSet(value))

    override var mangaGenres: Set<String>
        get() = prefs.getStringSet(SettingsExtras.MANGA_GENRES_V2, emptySet()).orEmpty()
        set(value) = prefs.putStringSet(SettingsExtras.MANGA_GENRES_V2, LinkedHashSet(value))

    override val hideAnime365: Boolean
        get() = prefs.getBoolean(SettingsExtras.HIDE_ANIME_365, false)
}