package com.gnoemes.shikimori.data.repository.club

import com.gnoemes.shikimori.data.network.ClubApi
import com.gnoemes.shikimori.entity.club.domain.ClubAccess
import io.reactivex.Single
import javax.inject.Inject

class ClubRepositoryImpl @Inject constructor(
        private val api: ClubApi,
        private val accessReader: ClubAccessReader
) : ClubRepository {

    //closing the answer early drops the rest of it
    override fun getAccess(id: Long): Single<ClubAccess> =
            api.getClub(id)
                    .map { answer -> answer.use { accessReader.read(it.charStream()) } }
}
