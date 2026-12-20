package com.gnoemes.shikimori.entity.home.domain

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/** How «Главная» loads. */
@Parcelize
data class HomeSettings(
        val autoRefresh: HomeAutoRefresh = HomeAutoRefresh.MINUTES_30
) : Parcelable
