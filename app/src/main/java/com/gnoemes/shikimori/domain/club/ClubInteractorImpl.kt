package com.gnoemes.shikimori.domain.club

import com.gnoemes.shikimori.data.repository.club.ClubRepository
import com.gnoemes.shikimori.entity.club.domain.ClubAccess
import com.gnoemes.shikimori.utils.applyErrorHandlerAndSchedulers
import io.reactivex.Single
import javax.inject.Inject

class ClubInteractorImpl @Inject constructor(
        private val repository: ClubRepository
) : ClubInteractor {

    override fun getAccess(id: Long): Single<ClubAccess> =
            repository.getAccess(id)
                    .applyErrorHandlerAndSchedulers()
}
