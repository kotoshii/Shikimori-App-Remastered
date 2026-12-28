package com.gnoemes.shikimori.entity.club.data

import com.gnoemes.shikimori.entity.anime.data.AnimeResponse
import com.gnoemes.shikimori.entity.club.domain.ClubRole
import com.gnoemes.shikimori.entity.common.domain.ListStart
import com.gnoemes.shikimori.entity.manga.data.MangaResponse
import com.gnoemes.shikimori.entity.roles.data.CharacterResponse
import com.gnoemes.shikimori.entity.user.data.UserBriefResponse
import com.google.gson.annotations.SerializedName

/** What `ClubReader` takes from the answer of `/api/clubs/:id`: the texts, and only the start of each list. */
class ClubDetailsResponse(
        val club: ClubResponse,
        val descriptionHtml: String?,
        val topicId: Long?,
        val role: ClubRole?,
        val members: ListStart<UserBriefResponse>,
        val animes: ListStart<AnimeResponse>,
        val mangas: ListStart<MangaResponse>,
        val characters: ListStart<CharacterResponse>,
        val pictures: ListStart<ClubPictureResponse>
)

data class ClubPictureResponse(
        @field:SerializedName("original_url") val original: String?,
        @field:SerializedName("preview_url") val preview: String?
)
