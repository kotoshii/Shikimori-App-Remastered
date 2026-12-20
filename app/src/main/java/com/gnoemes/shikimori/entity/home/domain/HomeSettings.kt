package com.gnoemes.shikimori.entity.home.domain

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/** How «Главная» loads, set in its «Настройки главной» sheet. */
@Parcelize
data class HomeSettings(
        /** Off: only a pull or ⟳ loads it again. The chosen [autoRefresh] is kept. */
        val isAutoRefreshOn: Boolean = true,
        val autoRefresh: HomeAutoRefresh = HomeAutoRefresh.HOURS_3,
        /** «Обновления аниме» has every new episode too, in the block and in its full list. */
        val showEpisodes: Boolean = false
) : Parcelable
