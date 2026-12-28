package com.gnoemes.shikimori.entity.club.domain

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/** Opens «Рассылка» of a club. [topicId]: the club's own topic, where it is a comment. */
@Parcelize
data class ClubBroadcastNavigationData(val topicId: Long, val clubName: String) : Parcelable
