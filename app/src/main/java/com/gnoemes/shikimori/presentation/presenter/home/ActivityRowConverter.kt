package com.gnoemes.shikimori.presentation.presenter.home

import android.content.Context
import android.text.Html
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.data.local.preference.SettingsSource
import com.gnoemes.shikimori.data.local.preference.titleName
import com.gnoemes.shikimori.entity.anime.domain.Anime
import com.gnoemes.shikimori.entity.common.domain.LinkedContent
import com.gnoemes.shikimori.entity.home.domain.LastActivity
import com.gnoemes.shikimori.entity.home.presentation.ActivityRow
import com.gnoemes.shikimori.entity.manga.domain.Manga
import com.gnoemes.shikimori.entity.rates.domain.UserRate
import com.gnoemes.shikimori.utils.badgeColorRes
import com.gnoemes.shikimori.utils.date.DateTimeConverter
import javax.inject.Inject

class ActivityRowConverter @Inject constructor(
        private val context: Context,
        private val settings: SettingsSource,
        private val dateTimeConverter: DateTimeConverter
) {

    fun convert(activity: LastActivity): ActivityRow {
        val title = activity.title
        //the api's sentence, with a score in <b>
        val action = Html.fromHtml(activity.entry.description).toString()
        return ActivityRow(
                title.linkedType,
                title.linkedId,
                settings.titleName(title),
                title.imageUrl,
                "$action · ${dateTimeConverter.convertDayMonthTime(activity.entry.dateCreated)}",
                activity.rate?.let { convertProgress(title, it) }
        )
    }

    private fun convertProgress(title: LinkedContent, rate: UserRate): ActivityRow.Progress? {
        val status = rate.status ?: return null
        val isAnime = title is Anime
        val done = (if (isAnime) rate.episodes else rate.chapters) ?: 0
        val total = when (title) {
            is Anime -> title.episodes
            is Manga -> title.chapters
            else -> 0
        }
        val text =
                if (total > 0) context.getString(if (isAnime) R.string.episode_progress else R.string.chapter_progress, done, total)
                else context.getString(if (isAnime) R.string.episode_count else R.string.chapter_count, done)
        return ActivityRow.Progress(text, done, total, status.badgeColorRes)
    }
}
