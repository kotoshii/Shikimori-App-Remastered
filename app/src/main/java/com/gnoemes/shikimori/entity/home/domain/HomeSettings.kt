package com.gnoemes.shikimori.entity.home.domain

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/** How «Главная» loads, set in its «Настройки главной» sheet. */
@Parcelize
data class HomeSettings(
        val autoRefresh: HomeAutoRefresh = HomeAutoRefresh.MINUTES_30,
        /** «Обновления аниме» has every new episode too, in the block and in its full list. */
        val showEpisodes: Boolean = false
) : Parcelable
