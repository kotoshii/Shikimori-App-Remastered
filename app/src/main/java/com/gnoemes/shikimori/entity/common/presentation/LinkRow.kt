package com.gnoemes.shikimori.entity.common.presentation

import android.os.Parcelable
import com.gnoemes.shikimori.entity.common.domain.Type
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

/**
 * A title, a character or a person found by the link sheet (`LinkSheet`). [line] is under the [name]: a title's kind and
 * year, the other name of a character or a person. [isPicked] is null where one row is picked, not several.
 */
//saved on the device as JSON (TopicDraftStore): fixed names (BUGS #21)
@Parcelize
data class LinkRow(
        @field:SerializedName("type") val type: Type,
        @field:SerializedName("id") val id: Long,
        @field:SerializedName("name") val name: String,
        @field:SerializedName("line") val line: String?,
        @field:SerializedName("poster_url") val posterUrl: String?,
        @field:SerializedName("is_picked") val isPicked: Boolean? = null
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
