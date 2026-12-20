package com.gnoemes.shikimori.entity.home.presentation

import androidx.annotation.ColorRes
import com.gnoemes.shikimori.entity.common.domain.Type

/** «Моя активность» under its title: one card. [progress]: only of a title in the user's list. */
data class ActivityRow(
        val type: Type,
        val id: Long,
        val name: String,
        val imageUrl: String?,
        /** «Просмотрен 13-й эпизод · 12 нояб., 19:46». */
        val entry: String,
        val progress: Progress?
) {

    /** [text]: «13 / 28 эп.». [total]: 0 when it is not known, and then there is no bar. [color]: of the list status. */
    data class Progress(val text: String, val done: Int, val total: Int, @ColorRes val color: Int)
}

/** In the card's place when the history has no title. */
object ActivityEmptyRow

/** The same card while its block loads. */
object ActivitySkeletonRow
