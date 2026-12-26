package com.gnoemes.shikimori.presentation.presenter.common.converter

import android.content.Context
import android.text.SpannableStringBuilder
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.entity.anime.domain.Anime
import com.gnoemes.shikimori.entity.anime.domain.AnimeType
import com.gnoemes.shikimori.entity.common.domain.AgeRating
import com.gnoemes.shikimori.entity.common.domain.Status
import com.gnoemes.shikimori.entity.manga.domain.Manga
import com.gnoemes.shikimori.entity.manga.domain.MangaType
import com.gnoemes.shikimori.utils.color
import com.gnoemes.shikimori.utils.colorRes
import com.gnoemes.shikimori.utils.colorSpan
import com.gnoemes.shikimori.utils.faint
import com.gnoemes.shikimori.utils.labelRes
import javax.inject.Inject

/**
 * A title's type label and the line under its name on the cards of «Похожее», «Хронология», the list
 * and the catalog, written once: «Онгоинг  •  TV Сериал  •  5/12 эп.», «2019  •  TV Сериал  •  24 эп.»;
 * the catalog's without the type, «2019  •  24 эп.».
 */
class TitleTextConverter @Inject constructor(
        private val context: Context
) {

    /** «TV Сериал», «OVA», «Спецвыпуск»…: the site's words, as on its cards; null for no kind. */
    fun typeLabel(type: AnimeType): String? = type.labelRes?.let { context.getString(it) }

    /** «Манга», «Ранобэ», «Ваншот»…; null for an unknown kind. */
    fun typeLabel(type: MangaType): String? = type.labelRes?.let { context.getString(it) }

    /** «PG-13», «R+»…: the short names of the catalog's filter; null for a title without a rating. */
    fun ratingLabel(rating: AgeRating): String? =
            if (rating == AgeRating.NONE) null
            else context.resources.getStringArray(R.array.age_ratings)[(AgeRating.values().toList() - AgeRating.NONE).indexOf(rating)]

    /**
     * Which parts [describe] writes: the release status with the start year, the type, the episodes or
     * chapters, the score. The catalog leaves out the type, which its poster shows, and lets the user hide the others
     * (P10-T3); the score is only on the topic page.
     */
    data class Parts(
            val statusAndYear: Boolean = true,
            val type: Boolean = true,
            val count: Boolean = true,
            val score: Boolean = false
    ) {
        companion object {
            val ALL = Parts()
        }
    }

    /** Status, start year (as the site shows it), type, episodes; only the [parts] asked for. */
    fun describe(anime: Anime, parts: Parts = Parts.ALL): CharSequence {
        val line = Line()
        if (parts.statusAndYear) {
            line.addStatus(anime.status, true)
            if (anime.status != Status.ONGOING) line.add(anime.dateAired?.year?.toString())
        }
        if (parts.type) line.add(typeLabel(anime.type))

        //a count of 0 is one the api does not know, so it is not shown; an announcement's planned count reads as
        //every other, «12 эп.» - it was a bare «12» (P10-T3 Q15, Q16)
        if (parts.count) {
            val episodeShort = context.getString(R.string.episode_short)
            when {
                anime.type == AnimeType.MOVIE -> Unit
                anime.status == Status.ONGOING -> line.add("${anime.episodesAired}/${anime.episodes.dashIfZero()} $episodeShort")
                anime.episodes != 0 -> line.add("${anime.episodes} $episodeShort")
            }
        }
        if (parts.score) line.add(score(anime.score))
        return line.text
    }

    /** Status, start year, type, chapters; only the [parts] asked for. */
    fun describe(manga: Manga, parts: Parts = Parts.ALL): CharSequence {
        val line = Line()
        if (parts.statusAndYear) {
            line.addStatus(manga.status, false)
            if (manga.status != Status.ONGOING) line.add(manga.dateAired?.year?.toString())
        }
        if (parts.type) line.add(typeLabel(manga.type))

        //as the anime's: 0 chapters is not known, whatever the status (a finished or paused ranobe read «0 глав»),
        //and an announcement's count has its word (P10-T3 Q15, Q16)
        if (parts.count && manga.chapters != 0) line.add(chapters(manga.chapters))
        if (parts.score) line.add(score(manga.score))
        return line.text
    }

    /** «7 из 12 эп.» of a series that airs now, «7 эп.» when its total is not known. */
    fun airedEpisodes(anime: Anime): String = when {
        anime.episodes != 0 -> context.getString(R.string.episode_aired_of, anime.episodesAired, anime.episodes)
        anime.episodesAired != 0 -> context.getString(R.string.episode_count, anime.episodesAired)
        else -> ""
    }

    //0 is a title without a score
    private fun score(score: Double?): String? = score?.takeIf { it > 0 }?.let { "★ $it" }

    private fun chapters(count: Int): String =
            context.resources.getQuantityString(R.plurals.chapters, count, count)

    private fun Int.dashIfZero(): String = if (this == 0) "-" else toString()

    /** Parts joined by a faint «•»; an empty part is skipped. */
    private inner class Line {
        val text = SpannableStringBuilder()

        fun add(part: CharSequence?) {
            if (part.isNullOrEmpty()) return
            //a new divider each time: Android skips the colour of one that is already in the text
            if (text.isNotEmpty()) text.append("  •  ".faint(context))
            text.append(part)
        }

        fun addStatus(status: Status, isAnime: Boolean) {
            val color = status.colorRes ?: return
            add(context.getString(status.labelRes(isAnime)).colorSpan(context.color(color)))
        }
    }
}
