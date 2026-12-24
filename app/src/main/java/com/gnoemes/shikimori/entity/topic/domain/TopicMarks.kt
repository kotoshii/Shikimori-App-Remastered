package com.gnoemes.shikimori.entity.topic.domain

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/** «спойлеры» and «18+» of a collection or a tierlist. The lists of topics have them, a topic's own answer does not. */
@Parcelize
data class TopicMarks(val isSpoiler: Boolean, val isCensored: Boolean) : Parcelable
