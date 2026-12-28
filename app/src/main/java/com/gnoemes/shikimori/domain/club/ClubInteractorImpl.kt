package com.gnoemes.shikimori.domain.club

import com.gnoemes.shikimori.data.repository.club.ClubRepository
import com.gnoemes.shikimori.entity.anime.domain.Anime
import com.gnoemes.shikimori.entity.anime.domain.Screenshot
import com.gnoemes.shikimori.entity.app.domain.Constants
import com.gnoemes.shikimori.entity.club.domain.Club
import com.gnoemes.shikimori.entity.club.domain.ClubAccess
import com.gnoemes.shikimori.entity.club.domain.ClubDetails
import com.gnoemes.shikimori.entity.club.domain.ClubNumbersPage
import com.gnoemes.shikimori.entity.common.domain.ListStart
import com.gnoemes.shikimori.entity.common.domain.Page
import com.gnoemes.shikimori.entity.manga.domain.Manga
import com.gnoemes.shikimori.entity.roles.domain.Character
import com.gnoemes.shikimori.entity.user.domain.UserBrief
import com.gnoemes.shikimori.utils.applyErrorHandlerAndSchedulers
import io.reactivex.Single
import javax.inject.Inject

class ClubInteractorImpl @Inject constructor(
        private val repository: ClubRepository
) : ClubInteractor {

    override fun getClubs(search: String?, page: Int): Single<Page<Club>> =
            repository.getClubs(search, page, Constants.CLUBS_LIMIT)
                    .applyErrorHandlerAndSchedulers()

    override fun getNumbers(search: String?, page: Int): Single<ClubNumbersPage> =
            repository.getNumbers(search, page)
                    .applyErrorHandlerAndSchedulers()

    override fun getClub(id: Long): Single<ClubDetails> =
            repository.getClub(id)
                    .applyErrorHandlerAndSchedulers()

    override fun getFirstRanobe(id: Long): Single<ListStart<Manga>> =
            repository.getFirstRanobe(id)
                    .applyErrorHandlerAndSchedulers()

    override fun getFirstLinkedClubs(id: Long): Single<ListStart<Club>> =
            repository.getFirstLinkedClubs(id)
                    .applyErrorHandlerAndSchedulers()

    override fun getAnimes(id: Long, page: Int): Single<Page<Anime>> =
            repository.getAnimes(id, page)
                    .applyErrorHandlerAndSchedulers()

    override fun getMangas(id: Long, page: Int): Single<Page<Manga>> =
            repository.getMangas(id, page)
                    .applyErrorHandlerAndSchedulers()

    override fun getRanobe(id: Long, page: Int): Single<Page<Manga>> =
            repository.getRanobe(id, page)
                    .applyErrorHandlerAndSchedulers()

    override fun getCharacters(id: Long, page: Int): Single<Page<Character>> =
            repository.getCharacters(id, page)
                    .applyErrorHandlerAndSchedulers()

    override fun getMembers(id: Long, page: Int): Single<Page<UserBrief>> =
            repository.getMembers(id, page)
                    .applyErrorHandlerAndSchedulers()

    override fun getLinkedClubs(id: Long, page: Int): Single<Page<Club>> =
            repository.getLinkedClubs(id, page)
                    .applyErrorHandlerAndSchedulers()

    override fun getPictures(id: Long, page: Int): Single<Page<Screenshot>> =
            repository.getPictures(id, page)
                    .applyErrorHandlerAndSchedulers()

    override fun getAccess(id: Long): Single<ClubAccess> =
            repository.getAccess(id)
                    .applyErrorHandlerAndSchedulers()
}
