package com.gnoemes.shikimori.entity.tierlist.presentation

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/** «Топ участников» in full, as the tierlist's page has loaded it. [url]: that page on the site. */
@Parcelize
data class TierlistResultsNavigationData(val results: List<TierlistResultRow>, val url: String) : Parcelable
