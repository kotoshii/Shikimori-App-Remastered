package com.gnoemes.shikimori.presentation.presenter.user.converter

import com.gnoemes.shikimori.entity.user.domain.UserBrief
import com.gnoemes.shikimori.entity.user.presentation.FriendViewModel
import com.gnoemes.shikimori.utils.date.DateTimeConverter
import javax.inject.Inject

/** Users in a list of them, each with when they were last on the site. */
class UserRowConverter @Inject constructor(
        private val dateConverter: DateTimeConverter
) {

    fun convert(users: List<UserBrief>): List<FriendViewModel> = users.map { user ->
        val lastOnline = dateConverter.convertLastOnline(user.dateLastOnline)
        FriendViewModel(user.id, user.image.x160, user.nickname.trim(), lastOnline.text, lastOnline.isOnline)
    }
}
