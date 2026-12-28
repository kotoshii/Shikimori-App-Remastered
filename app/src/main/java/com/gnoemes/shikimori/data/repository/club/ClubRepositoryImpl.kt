package com.gnoemes.shikimori.data.repository.club

import com.gnoemes.shikimori.data.network.ClubApi
import com.gnoemes.shikimori.data.network.SiteApi
import com.gnoemes.shikimori.data.repository.common.AnimeResponseConverter
import com.gnoemes.shikimori.data.repository.common.CharacterResponseConverter
import com.gnoemes.shikimori.data.repository.common.MangaResponseConverter
import com.gnoemes.shikimori.data.repository.common.SiteLogin
import com.gnoemes.shikimori.data.repository.user.converter.UserBriefResponseConverter
import com.gnoemes.shikimori.entity.anime.domain.Screenshot
import com.gnoemes.shikimori.entity.club.data.ClubDetailsResponse
import com.gnoemes.shikimori.entity.club.data.ClubPictureResponse
import com.gnoemes.shikimori.entity.club.domain.Club
import com.gnoemes.shikimori.entity.club.domain.ClubAccess
import com.gnoemes.shikimori.entity.club.domain.ClubDetails
import com.gnoemes.shikimori.entity.club.domain.ClubNumbersPage
import com.gnoemes.shikimori.entity.common.domain.ListStart
import com.gnoemes.shikimori.entity.common.domain.Page
import com.gnoemes.shikimori.entity.manga.domain.Manga
import com.gnoemes.shikimori.utils.appendHostIfNeed
import io.reactivex.Single
import javax.inject.Inject

class ClubRepositoryImpl @Inject constructor(
        private val api: ClubApi,
        private val siteApi: SiteApi,
        private val siteLogin: SiteLogin,
        private val converter: ClubResponseConverter,
        private val numbersConverter: ClubNumbersConverter,
        private val reader: ClubReader,
        private val animeConverter: AnimeResponseConverter,
        private val mangaConverter: MangaResponseConverter,
        private val characterConverter: CharacterResponseConverter,
        private val userConverter: UserBriefResponseConverter
) : ClubRepository {

    override fun getClubs(search: String?, page: Int, limit: Int): Single<Page<Club>> =
            api.getClubs(search, page, limit)
                    .map { Page.withExtraRow(it, limit) }
                    .map { it.map(converter::apply) }

    override fun getNumbers(search: String?, page: Int): Single<ClubNumbersPage> =
            Single.defer { siteApi.getClubs(page, search, siteLogin.cookies()) }
                    .map(numbersConverter::convert)

    override fun getClub(id: Long): Single<ClubDetails> =
            api.getClub(id)
                    .map { answer -> answer.use { reader.read(it.charStream()) } }
                    .map(::convertDetails)

    private fun convertDetails(response: ClubDetailsResponse) = ClubDetails(
            checkNotNull(converter.convertResponse(response.club)),
            response.descriptionHtml,
            response.topicId,
            response.role,
            response.members.map(userConverter::apply),
            response.animes.map(animeConverter::apply),
            response.mangas.map(mangaConverter::apply),
            response.characters.map(characterConverter::apply),
            response.pictures.map { it.map(::convertPicture) }
    )

    private fun convertPicture(response: ClubPictureResponse) =
            Screenshot(response.original?.appendHostIfNeed(), response.preview?.appendHostIfNeed())

    override fun getRanobe(id: Long): Single<ListStart<Manga>> =
            api.getRanobe(id)
                    .map { ListStart.ofPage(it, RANOBE_PAGE, ClubReader.ROW_ITEMS).map(mangaConverter::apply) }

    override fun getLinkedClubs(id: Long): Single<ListStart<Club>> =
            api.getLinkedClubs(id)
                    .map { ListStart.ofPage(it, LINKED_CLUBS_PAGE, ClubReader.ROW_ITEMS).map(converter::apply) }

    //closing the answer early drops the rest of it
    override fun getAccess(id: Long): Single<ClubAccess> =
            api.getClub(id)
                    .map { answer -> answer.use { reader.readAccess(it.charStream()) } }

    private companion object {
        const val RANOBE_PAGE = 20
        const val LINKED_CLUBS_PAGE = 21
    }
}
