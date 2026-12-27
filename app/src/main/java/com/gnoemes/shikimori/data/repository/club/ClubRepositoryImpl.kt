package com.gnoemes.shikimori.data.repository.club

import com.gnoemes.shikimori.data.network.ClubApi
import com.gnoemes.shikimori.entity.club.domain.Club
import com.gnoemes.shikimori.entity.club.domain.ClubAccess
import com.gnoemes.shikimori.entity.common.domain.Page
import io.reactivex.Single
import javax.inject.Inject

class ClubRepositoryImpl @Inject constructor(
        private val api: ClubApi,
        private val converter: ClubResponseConverter,
        private val accessReader: ClubAccessReader
) : ClubRepository {

    override fun getClubs(search: String?, page: Int, limit: Int): Single<Page<Club>> =
            api.getClubs(search, page, limit)
                    .map { Page.withExtraRow(it, limit) }
                    .map { it.map(converter::apply) }

    //closing the answer early drops the rest of it
    override fun getAccess(id: Long): Single<ClubAccess> =
            api.getClub(id)
                    .map { answer -> answer.use { accessReader.read(it.charStream()) } }
}
