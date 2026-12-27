package com.gnoemes.shikimori.data.repository.user

import com.gnoemes.shikimori.data.local.preference.UserSource
import com.gnoemes.shikimori.data.network.SiteApi
import com.gnoemes.shikimori.data.network.UserApi
import com.gnoemes.shikimori.data.repository.club.ClubResponseConverter
import com.gnoemes.shikimori.data.repository.user.converter.*
import com.gnoemes.shikimori.entity.app.domain.Constants
import com.gnoemes.shikimori.entity.club.domain.Club
import com.gnoemes.shikimori.entity.user.domain.*
import com.gnoemes.shikimori.entity.common.domain.Page
import com.gnoemes.shikimori.utils.network.ShikimoriSiteCookies
import com.google.gson.JsonParser
import io.reactivex.Completable
import io.reactivex.Maybe
import io.reactivex.Single
import retrofit2.HttpException
import javax.inject.Inject

class UserRepositoryImpl @Inject constructor(
        private val api: UserApi,
        private val userSource: UserSource,
        private val converter: UserBriefResponseConverter,
        private val detailsConverter: UserDetailsResponseConverter,
        private val historyConverter: UserHistoryConverter,
        private val favoriteConverter: FavoriteListResponseConverter,
        private val clubConverter: ClubResponseConverter,
        private val siteApi: SiteApi,
        private val siteCookies: ShikimoriSiteCookies
) : UserRepository {

    override fun getMyUserId(): Single<Long> =
            Single.just(userSource.getUserId())
                    .flatMap {
                        if (it == Constants.NO_ID) getMyUserBrief().map { it.id }
                        else Single.just(it)
                    }

    //the saved user while signed in, else from the api - also when the saved one cannot be read
    override fun getMyUserBrief(): Single<UserBrief> =
            Maybe.fromCallable<UserBrief> { if (userSource.isSignedIn()) userSource.getUser() else null }
                    .switchIfEmpty(api.getCurrentUserBrief()
                            .map { converter.convertResponse(it)!! }
                            .doOnSuccess { userSource.setUser(it) }
                            .doOnSuccess { userSource.setUserId(it.id) })

    override fun getDetails(id: Long): Single<UserDetails> =
            api.getUserProfile(id)
                    .map(detailsConverter::convertResponse)

    override fun getUserIdByNickname(nickname: String): Single<Long> =
            api.getUserByNickname(nickname)
                    .map { it.id }

    override fun getFriends(id: Long, page: Int, limit: Int): Single<Page<UserBrief>> =
            api.getUserFriends(id, page, limit)
                    .map { Page.exact(it, limit) }
                    .map { it.map(converter::apply) }

    override fun searchUsers(search: String, page: Int, limit: Int): Single<Page<UserBrief>> =
            api.searchUsers(search, page, limit)
                    .map { Page.withExtraRow(it, limit) }
                    .map { it.map(converter::apply) }

    override fun getFavorites(id: Long): Single<FavoriteList> =
            api.getUserFavourites(id)
                    .map(favoriteConverter)

    override fun getClubs(id: Long): Single<List<Club>> =
            api.getUserClubs(id)
                    .map(clubConverter)

    override fun getHistory(id: Long, page: Int, limit: Int): Single<Page<UserHistory>> =
            api.getUserHistory(id, page, limit)
                    .map { Page.withExtraRow(it, limit) }
                    .map { it.map(historyConverter::apply) }

    override fun ignore(id: Long): Completable = api.ignoreUser(id)

    override fun unignore(id: Long): Completable = api.unignoreUser(id)

    override fun addToFriends(id: Long): Completable = api.addToFriends(id)

    override fun removeFriend(id: Long): Completable = api.deleteFriend(id)

    override fun isSignedIn(): Boolean = userSource.isSignedIn()

    override fun getSignedInUserId(): Long? = if (isSignedIn()) userSource.getUserId() else null

    override fun getSignedInUser(): UserBrief? = if (isSignedIn()) userSource.getUser() else null

    override fun isSignedInOnSite(): Single<Boolean> = Single.defer {
        val cookies = siteCookies.header()
        if (cookies == null) Single.just(false)
        else siteApi.whoami(cookies).map { response ->
            val user = response.body()?.takeIf { response.isSuccessful }?.string() ?: throw HttpException(response)
            val json = JsonParser().parse(user)
            check(json.isJsonObject || json.isJsonNull) { "whoami is no user and no null" }
            json.isJsonObject
        }
    }

    override fun setUserStatus(status: UserStatus) = userSource.setUserStatus(status)
}