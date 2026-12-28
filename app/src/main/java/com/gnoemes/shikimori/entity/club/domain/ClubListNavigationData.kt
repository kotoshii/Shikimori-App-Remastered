package com.gnoemes.shikimori.entity.club.domain

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/** A [part] of a club's page in full. */
@Parcelize
data class ClubListNavigationData(val clubId: Long, val clubName: String, val part: ClubPart) : Parcelable
