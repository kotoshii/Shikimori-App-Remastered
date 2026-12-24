package com.gnoemes.shikimori.data.repository.user

import com.gnoemes.shikimori.entity.app.domain.Constants
import com.gnoemes.shikimori.entity.club.domain.Club
import com.gnoemes.shikimori.entity.user.domain.*
import com.gnoemes.shikimori.entity.common.domain.Page
import io.reactivex.Completable
import io.reactivex.Single

interface UserRepository {

    fun getMyUserId() : Single<Long>

    fun getMyUserBrief(): Single<UserBrief>

    fun getDetails(id: Long): Single<UserDetails>

    /** A user known only by the nickname (an avatar link in user text); an unknown one fails with 404. */
    fun getUserIdByNickname(nickname: String): Single<Long>

    fun getFriends(id: Long, page: Int, limit: Int): Single<Page<UserBrief>>

    /** Users whose nickname starts with [search], for the comment input's @ list. */
    fun searchUsers(search: String, limit: Int): Single<List<UserBrief>>

    fun getFavorites(id: Long): Single<FavoriteList>

    fun getClubs(id: Long): Single<List<Club>>

    fun getHistory(id: Long, page: Int, limit: Int = Constants.DEFAULT_LIMIT): Single<Page<UserHistory>>

    fun ignore(id: Long): Completable

    fun unignore(id: Long): Completable

    fun addToFriends(id: Long): Completable

    fun removeFriend(id: Long): Completable

    fun isSignedIn(): Boolean

    /** Known without a request; null for a guest. */
    fun getSignedInUserId(): Long?

    /** The same with the nickname and the avatar; null also when what is saved cannot be read. */
    fun getSignedInUser(): UserBrief?

    /**
     * Whether the site itself still knows the user: its login is a cookie, apart from the app's token, and can end before it.
     * Some of what the site alone has is there only for its signed-in users.
     */
    fun isSignedInOnSite(): Single<Boolean>

    fun setUserStatus(status: UserStatus)
}