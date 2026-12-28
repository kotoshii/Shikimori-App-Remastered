package com.gnoemes.shikimori.domain.club

import com.gnoemes.shikimori.data.repository.club.ClubRepository
import com.gnoemes.shikimori.entity.app.domain.Constants
import com.gnoemes.shikimori.entity.club.domain.Club
import com.gnoemes.shikimori.entity.club.domain.ClubAccess
import com.gnoemes.shikimori.entity.club.domain.ClubDetails
import com.gnoemes.shikimori.entity.club.domain.ClubNumbersPage
import com.gnoemes.shikimori.entity.common.domain.ListStart
import com.gnoemes.shikimori.entity.common.domain.Page
import com.gnoemes.shikimori.entity.manga.domain.Manga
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

    override fun getRanobe(id: Long): Single<ListStart<Manga>> =
            repository.getRanobe(id)
                    .applyErrorHandlerAndSchedulers()

    override fun getLinkedClubs(id: Long): Single<ListStart<Club>> =
            repository.getLinkedClubs(id)
                    .applyErrorHandlerAndSchedulers()

    override fun getAccess(id: Long): Single<ClubAccess> =
            repository.getAccess(id)
                    .applyErrorHandlerAndSchedulers()
}
