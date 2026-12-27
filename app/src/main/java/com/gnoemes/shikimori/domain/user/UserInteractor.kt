package com.gnoemes.shikimori.domain.user

import com.gnoemes.shikimori.entity.app.domain.Constants
import com.gnoemes.shikimori.entity.club.domain.Club
import com.gnoemes.shikimori.entity.user.domain.*
import com.gnoemes.shikimori.entity.common.domain.Page
import io.reactivex.Completable
import io.reactivex.Single

interface UserInteractor {
    fun getMyUserId(): Single<Long>

    fun getDetails(id: Long): Single<UserDetails>

    fun getFriends(id: Long, page: Int, limit: Int = Constants.MAX_FRIENDS_LIMIT): Single<Page<UserBrief>>

    /** Users by the nickname, the exact one first. */
    fun searchUsers(search: String, page: Int, limit: Int = Constants.USERS_LIMIT): Single<Page<UserBrief>>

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

    /** Whether the site itself still knows the user (`UserRepository.isSignedInOnSite`). */
    fun isSignedInOnSite(): Single<Boolean>

    /** Signs out: the login on the phone and shikimori's session in the in-app browser. */
    fun signOut(): Completable
}