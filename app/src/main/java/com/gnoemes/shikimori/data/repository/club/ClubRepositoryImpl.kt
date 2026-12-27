package com.gnoemes.shikimori.data.repository.club

import com.gnoemes.shikimori.data.network.ClubApi
import com.gnoemes.shikimori.data.network.SiteApi
import com.gnoemes.shikimori.data.repository.common.SiteLogin
import com.gnoemes.shikimori.entity.club.domain.Club
import com.gnoemes.shikimori.entity.club.domain.ClubAccess
import com.gnoemes.shikimori.entity.club.domain.ClubNumbersPage
import com.gnoemes.shikimori.entity.common.domain.Page
import io.reactivex.Single
import javax.inject.Inject

class ClubRepositoryImpl @Inject constructor(
        private val api: ClubApi,
        private val siteApi: SiteApi,
        private val siteLogin: SiteLogin,
        private val converter: ClubResponseConverter,
        private val numbersConverter: ClubNumbersConverter,
        private val accessReader: ClubAccessReader
) : ClubRepository {

    override fun getClubs(search: String?, page: Int, limit: Int): Single<Page<Club>> =
            api.getClubs(search, page, limit)
                    .map { Page.withExtraRow(it, limit) }
                    .map { it.map(converter::apply) }

    override fun getNumbers(search: String?, page: Int): Single<ClubNumbersPage> =
            Single.defer { siteApi.getClubs(page, search, siteLogin.cookies()) }
                    .map(numbersConverter::convert)

    //closing the answer early drops the rest of it
    override fun getAccess(id: Long): Single<ClubAccess> =
            api.getClub(id)
                    .map { answer -> answer.use { accessReader.read(it.charStream()) } }
}
