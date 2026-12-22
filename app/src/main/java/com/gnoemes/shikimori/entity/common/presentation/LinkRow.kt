package com.gnoemes.shikimori.entity.common.presentation

import android.os.Parcelable
import com.gnoemes.shikimori.entity.common.domain.Type
import kotlinx.parcelize.Parcelize

/**
 * A title, a character or a person found by the link sheet (`LinkSheet`). [line] is under the [name]: a title's kind and
 * year, the other name of a character or a person. [isPicked] is null where one row is picked, not several.
 */
@Parcelize
data class LinkRow(
        val type: Type,
        val id: Long,
        val name: String,
        val line: String?,
        val posterUrl: String?,
        val isPicked: Boolean? = null
) : Parcelable

/** A result's place while the search runs. */
object LinkSkeletonRow

/** The link sheet as the user left it, for the time Android closes the app in the background. */
@Parcelize
data class LinkSheetState(
        val type: Type,
        val text: String,
        val picked: List<LinkRow>
) : Parcelable
