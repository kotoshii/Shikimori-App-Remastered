package com.gnoemes.shikimori.entity.app.domain

object SettingsExtras {

    ////////////////////////////////////////////////////////////////////////
    // USER
    ////////////////////////////////////////////////////////////////////////
    const val USER_BRIEF = "USER_BRIEF"
    const val USER_STATUS = "USER_STATUS"
    const val USER_ID = "USER_ID"
    const val ANIME_365_TOKEN = "ANIME_365_TOKEN"
    const val HIDE_ANIME_365 = "HIDE_ANIME_365"

    ////////////////////////////////////////////////////////////////////////
    // GENERAL
    ////////////////////////////////////////////////////////////////////////
    const val IS_ROMADZI_NAMING = "IS_ROMADZI_NAMING"
    const val ALLOW_R18_CONTENT = "ALLOW_R18_CONTENT"
    const val ALT_SOURCE_BY_DEFAULT = "ALT_SOURCE_BY_DEFAULT"
    const val DOWNLOAD_FOLDER = "DOWNLOAD_FOLDER"
    //SiteAddress. Not in the backup: a restored domain would not be checked, and can be a dead one
    const val SITE_DOMAIN = "SITE_DOMAIN"
    const val IS_AUTO_INCREMENT = "IS_AUTO_INCREMENT"
    const val IS_AUTO_STATUS = "IS_AUTO_STATUS"
    const val TRANSLATION_TYPE = "TRANSLATION_TYPE"
    const val PLAYER_TYPE = "PLAYER_TYPE"
    const val IS_REMEMBER_PLAYER = "IS_REMEMBER_PLAYER"
    const val IS_USE_LOCAL_TRANSLATION_SETTINGS = "IS_USE_LOCAL_TRANSLATION_SETTINGS"
    const val IS_BEST_EXTERNAL_QUALITY = "IS_BEST_EXTERNAL_QUALITY"
    const val RATE_SWIPE_TO_LEFT_ACTION = "RATE_SWIPE_TO_LEFT_ACTION"
    const val RATE_SWIPE_TO_RIGHT_ACTION = "RATE_SWIPE_TO_RIGHT_ACTION"
    const val BACKUP_SETTINGS = "BACKUP_SETTINGS"

    ////////////////////////////////////////////////////////////////////////
    // PLAYER
    ////////////////////////////////////////////////////////////////////////
    const val PLAYER_IS_GESTURES_ENABLED = "PLAYER_IS_GESTURES_ENABLED"
    const val PLAYER_IS_VOLUME_BRIGHTNESS_GESTURES_ENABLED = "PLAYER_IS_VOLUME_BRIGHTNESS_GESTURES_ENABLED"
    const val PLAYER_IS_VOLUME_AND_BRIGHTNESS_INVERTED = "PLAYER_IS_VOLUME_AND_BRIGHTNESS_INVERTED"
    const val PLAYER_IS_FORWARD_REWIND_SLIDE = "PLAYER_IS_FORWARD_REWIND_SLIDE"
    const val PLAYER_IS_OPEN_LANDSCAPE = "PLAYER_IS_OPEN_LANDSCAPE"
    const val PLAYER_FORWARD_REWIND_OFFSET = "PLAYER_FORWARD_REWIND_OFFSET"
    const val PLAYER_FORWARD_REWIND_OFFSET_BIG = "PLAYER_FORWARD_REWIND_OFFSET_BIG"
    //the two skips until the user sets their own, in ms
    const val PLAYER_FORWARD_REWIND_OFFSET_DEFAULT = 10000L
    const val PLAYER_FORWARD_REWIND_OFFSET_BIG_DEFAULT = 90000L
    const val PLAYER_IS_ZOOM_PROPORTIONAL = "PLAYER_ZOOM_TYPE"
    const val PLAYER_IS_AUTO_PIP = "PLAYER_AUTO_PIP"

    ////////////////////////////////////////////////////////////////////////
    // OTHER
    ////////////////////////////////////////////////////////////////////////
    //the latest release, kept so the changelog dialog and the download work without asking github
    //again - the settings badge can be tapped long after the check that set it
    const val NEW_VERSION_TAG = "NEW_VERSION_TAG"
    const val NEW_VERSION_CHANGELOG = "NEW_VERSION_CHANGELOG"
    const val NEW_VERSION_APK_URL = "NEW_VERSION_APK_URL"

    const val CHECK_UPDATES_ON_START = "CHECK_UPDATES_ON_START"

    //where kodik currently serves stream links from, see KodikParser
    const val KODIK_LINKS_PATH = "KODIK_LINKS_PATH"

    //every hosting the app has shown, so the filter screen can offer them; and the ones hidden
    const val SEEN_HOSTINGS = "SEEN_HOSTINGS"
    //added by hand rather than met while browsing - only these can be deleted, since one the app
    //keeps meeting would simply come back
    const val MANUAL_HOSTINGS = "MANUAL_HOSTINGS"
    const val HIDDEN_HOSTINGS = "HIDDEN_HOSTINGS"

    /** Accumulated v2 genre vocabularies, see GenreVocabularySource. */
    const val ANIME_GENRES_V2 = "ANIME_GENRES_V2"
    const val MANGA_GENRES_V2 = "MANGA_GENRES_V2"

    const val CHRONOLOGY_TYPE = "CHRONOLOGY_TYPE"

    //«Поиск»'s «Отображение» sheet (CatalogSettings): not on the settings screen
    const val CATALOG_COLUMNS = "CATALOG_COLUMNS"
    const val CATALOG_SHOW_TYPE = "CATALOG_SHOW_TYPE"
    const val CATALOG_SHOW_STATUS = "CATALOG_SHOW_STATUS"
    const val CATALOG_SHOW_COUNT = "CATALOG_SHOW_COUNT"
    const val CATALOG_SHOW_SCORE = "CATALOG_SHOW_SCORE"
    const val CATALOG_SHOW_NAME = "CATALOG_SHOW_NAME"
    const val CATALOG_SHOW_YEAR = "CATALOG_SHOW_YEAR"
    const val CATALOG_SEARCH_AS_YOU_TYPE = "CATALOG_SEARCH_AS_YOU_TYPE"

    //«Настройки главной» (HomeSettings): not on the settings screen
    const val HOME_AUTO_REFRESH_ON = "HOME_AUTO_REFRESH_ON"
    const val HOME_AUTO_REFRESH = "HOME_AUTO_REFRESH"
    const val HOME_EPISODE_UPDATES = "HOME_EPISODE_UPDATES"

    const val SORT_KEY_PART = "rate_sort"
    const val ORDER_KEY_PART = "rate_order"
}