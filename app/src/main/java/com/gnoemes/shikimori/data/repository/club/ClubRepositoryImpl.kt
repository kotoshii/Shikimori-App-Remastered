package com.gnoemes.shikimori.data.repository.club

import com.gnoemes.shikimori.data.network.ClubApi
import com.gnoemes.shikimori.data.network.SiteApi
import com.gnoemes.shikimori.data.repository.common.AnimeResponseConverter
import com.gnoemes.shikimori.data.repository.common.CharacterResponseConverter
import com.gnoemes.shikimori.data.repository.common.MangaResponseConverter
import com.gnoemes.shikimori.data.repository.common.SiteLogin
import com.gnoemes.shikimori.data.repository.user.converter.UserBriefResponseConverter
import com.gnoemes.shikimori.entity.anime.domain.Anime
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
import com.gnoemes.shikimori.entity.roles.domain.Character
import com.gnoemes.shikimori.entity.user.domain.UserBrief
import com.gnoemes.shikimori.utils.appendHostIfNeed
import com.gnoemes.shikimori.utils.loadSideBySide
import io.reactivex.Observable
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

    override fun getFirstRanobe(id: Long): Single<ListStart<Manga>> =
            api.getRanobe(id, page = 1)
                    .map { ListStart.ofPage(it, TITLES_PAGE, ClubReader.ROW_ITEMS).map(mangaConverter::apply) }

    override fun getFirstLinkedClubs(id: Long): Single<ListStart<Club>> =
            api.getLinkedClubs(id, page = 1)
                    .map { ListStart.ofPage(it, LINKED_CLUBS_PAGE, ClubReader.ROW_ITEMS).map(converter::apply) }

    override fun getAnimes(id: Long, page: Int): Single<Page<Anime>> =
            joinPages(page, TITLES_PAGE) { api.getAnimes(id, it) }
                    .map { it.map(animeConverter::apply) }

    override fun getMangas(id: Long, page: Int): Single<Page<Manga>> =
            joinPages(page, TITLES_PAGE) { api.getMangas(id, it) }
                    .map { it.map(mangaConverter::apply) }

    override fun getRanobe(id: Long, page: Int): Single<Page<Manga>> =
            joinPages(page, TITLES_PAGE) { api.getRanobe(id, it) }
                    .map { it.map(mangaConverter::apply) }

    override fun getCharacters(id: Long, page: Int): Single<Page<Character>> =
            joinPages(page, TITLES_PAGE) { api.getCharacters(id, it) }
                    .map { it.map(characterConverter::apply) }

    override fun getMembers(id: Long, page: Int): Single<Page<UserBrief>> =
            api.getMembers(id, page, MEMBERS_PAGE)
                    .map { Page.withExtraRow(it, MEMBERS_PAGE).map(userConverter::apply) }

    override fun getLinkedClubs(id: Long, page: Int): Single<Page<Club>> =
            joinPages(page, LINKED_CLUBS_PAGE) { api.getLinkedClubs(id, it) }
                    .map { it.map(converter::apply) }

    override fun getPictures(id: Long, page: Int): Single<Page<Screenshot>> =
            api.getPictures(id, page, PICTURES_PAGE)
                    .map { Page.withExtraRow(it, PICTURES_PAGE).map { rows -> rows.map(::convertPicture) } }

    //closing the answer early drops the rest of it
    override fun getAccess(id: Long): Single<ClubAccess> =
            api.getClub(id)
                    .map { answer -> answer.use { reader.readAccess(it.charStream()) } }

    private companion object {
        /** The api's own pages, whatever the limit. */
        const val TITLES_PAGE = 20
        const val LINKED_CLUBS_PAGE = 21

        /** The api's largest pages. */
        const val MEMBERS_PAGE = 100
        const val PICTURES_PAGE = 100
    }
}

private const val API_PAGES = 3

/**
 * A page of a list out of three of the api's, which have [size] rows each: one of those is about two screens, and the list would load
 * at every fling. The other two are asked for only after a full first one; most clubs do not have so many.
 */
internal fun <T> joinPages(page: Int, size: Int, load: (page: Int) -> Single<List<T>>): Single<Page<T>> {
    val first = (page - 1) * API_PAGES + 1
    return load(first).flatMap { rows ->
        if (rows.size < size) Single.just(Page(rows, isLast = true))
        else Observable.range(first + 1, API_PAGES - 1)
                .loadSideBySide(load)
                .map { others -> Page.exact(rows + others.flatten(), size * API_PAGES) }
    }
}
