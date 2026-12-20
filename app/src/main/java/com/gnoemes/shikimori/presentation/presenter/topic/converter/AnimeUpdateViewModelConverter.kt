package com.gnoemes.shikimori.presentation.presenter.topic.converter

import android.content.Context
import com.gnoemes.shikimori.data.local.preference.SettingsSource
import com.gnoemes.shikimori.data.local.preference.titleName
import com.gnoemes.shikimori.entity.topic.domain.AnimeUpdate
import com.gnoemes.shikimori.entity.topic.presentation.AnimeUpdateViewModel
import com.gnoemes.shikimori.presentation.presenter.common.converter.TitleTextConverter
import com.gnoemes.shikimori.utils.date.DateTimeConverter
import com.gnoemes.shikimori.utils.nullIfEmpty
import com.gnoemes.shikimori.utils.tagViewModel
import javax.inject.Inject

class AnimeUpdateViewModelConverter @Inject constructor(
        private val context: Context,
        private val settings: SettingsSource,
        private val titleText: TitleTextConverter,
        private val dateTimeConverter: DateTimeConverter
) {

    fun convert(updates: List<AnimeUpdate>): List<AnimeUpdateViewModel> = updates.map {
        AnimeUpdateViewModel(
                it.id,
                it.anime.id,
                settings.titleName(it.anime),
                it.anime.image.original,
                it.event.tagViewModel(context, it.episode),
                dateTimeConverter.convertDateAgoToString(it.dateCreated),
                listOfNotNull(
                        titleText.typeLabel(it.anime.type),
                        titleText.ratingLabel(it.rating),
                        it.genres.joinToString { genre -> genre.russianName }.nullIfEmpty()
                ).joinToString(" · ").nullIfEmpty()
        )
    }
}
