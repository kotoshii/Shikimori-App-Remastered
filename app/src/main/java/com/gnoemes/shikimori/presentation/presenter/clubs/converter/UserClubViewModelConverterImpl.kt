package com.gnoemes.shikimori.presentation.presenter.clubs.converter

import android.content.Context
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.data.local.preference.SettingsSource
import com.gnoemes.shikimori.entity.club.domain.Club
import com.gnoemes.shikimori.entity.club.domain.ClubCommentPolicy
import com.gnoemes.shikimori.entity.club.domain.ClubPolicy
import com.gnoemes.shikimori.entity.club.presentation.UserClubViewModel
import javax.inject.Inject

class UserClubViewModelConverterImpl @Inject constructor(
        private val context: Context,
        private val settingsSource: SettingsSource
) : UserClubViewModelConverter {

    override fun apply(t: List<Club>): List<UserClubViewModel> {
        val isCensoredAllowed = settingsSource.allowR18Content
        return t.map { convertClub(it, isCensoredAllowed) }
    }

    private fun convertClub(club: Club, isCensoredAllowed: Boolean): UserClubViewModel {
        val rule = getLocalizedPolicy(club.policyJoin, club.policyComment)
        return UserClubViewModel(
                club.id,
                club.image.preview ?: club.image.original,
                club.name.trim(),
                if (club.isCensored) context.getString(R.string.club_censored_rule, rule) else rule,
                club.isCensored && !isCensoredAllowed
        )
    }

    private fun getLocalizedPolicy(join: ClubPolicy, disc: ClubCommentPolicy): String {
        return when {
            join == ClubPolicy.FREE && disc == ClubCommentPolicy.FREE -> context.getString(R.string.club_free)
            join == ClubPolicy.FREE -> context.getString(R.string.club_free_join)
            disc == ClubCommentPolicy.FREE -> context.getString(R.string.club_free_discussion)
            else -> context.getString(R.string.club_invite)
        }
    }
}