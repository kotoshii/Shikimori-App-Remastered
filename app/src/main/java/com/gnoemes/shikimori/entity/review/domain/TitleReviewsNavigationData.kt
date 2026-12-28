package com.gnoemes.shikimori.entity.review.domain

import android.os.Parcelable
import com.gnoemes.shikimori.entity.common.domain.Type
import kotlinx.parcelize.Parcelize

/** Opens the reviews of a title. [url]: the title's own page on the site, as the api gives it. */
@Parcelize
data class TitleReviewsNavigationData(
        val type: Type,
        val name: String,
        val url: String
) : Parcelable {

    /** The same list on the site; null for all the reviews. */
    fun siteUrl(opinion: ReviewOpinion?): String = "$url/reviews" + opinion?.let { "/${it.key}" }.orEmpty()
}
