package com.gnoemes.shikimori.entity.topic.presentation

import com.gnoemes.shikimori.entity.common.presentation.SkeletonItem

/** A row of «Обновления аниме»: the design system's UpdateRow. A tap opens the title. */
data class AnimeUpdateViewModel(
        val id: Long,
        val animeId: Long,
        val name: String,
        val imageUrl: String?,
        val tag: TopicTagViewModel?,
        val createdDate: String,
        /** «TV Сериал · PG-13 · Экшен, Фэнтези»; null when nothing of it is known, as of a new announcement. */
        val details: String?
)

/** The same row while its list or its block loads. */
object AnimeUpdateSkeleton : SkeletonItem
