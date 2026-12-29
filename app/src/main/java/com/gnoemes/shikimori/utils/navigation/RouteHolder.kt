package com.gnoemes.shikimori.utils.navigation

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.fragment.app.Fragment
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.entity.anime.domain.ScreenshotsNavigationData
import com.gnoemes.shikimori.entity.app.domain.AppExtras
import com.gnoemes.shikimori.entity.auth.AuthType
import com.gnoemes.shikimori.entity.chronology.ChronologyNavigationData
import com.gnoemes.shikimori.entity.club.domain.ClubBroadcastNavigationData
import com.gnoemes.shikimori.entity.club.domain.ClubListNavigationData
import com.gnoemes.shikimori.entity.common.domain.CommonNavigationData
import com.gnoemes.shikimori.entity.common.domain.Screens
import com.gnoemes.shikimori.entity.forum.domain.ForumType
import com.gnoemes.shikimori.entity.main.BottomScreens
import com.gnoemes.shikimori.entity.rates.presentation.RateNavigationData
import com.gnoemes.shikimori.entity.review.domain.EditReviewNavigationData
import com.gnoemes.shikimori.entity.review.domain.TitleReviewsNavigationData
import com.gnoemes.shikimori.entity.search.presentation.SearchNavigationData
import com.gnoemes.shikimori.entity.series.presentation.EmbeddedPlayerNavigationData
import com.gnoemes.shikimori.entity.series.presentation.ExternalPlayerData
import com.gnoemes.shikimori.entity.series.presentation.SeriesNavigationData
import com.gnoemes.shikimori.entity.tierlist.presentation.TierlistResultsNavigationData
import com.gnoemes.shikimori.entity.topic.domain.TopicListType
import com.gnoemes.shikimori.entity.topic.domain.TopicNavigationData
import com.gnoemes.shikimori.entity.user.presentation.UserHistoryNavigationData
import com.gnoemes.shikimori.entity.contest.domain.ContestNavigationData
import com.gnoemes.shikimori.entity.tierlist.domain.TierlistNavigationData
import com.gnoemes.shikimori.presentation.view.anime.AnimeFragment
import com.gnoemes.shikimori.presentation.view.auth.AuthActivity
import com.gnoemes.shikimori.presentation.view.calendar.CalendarFragment
import com.gnoemes.shikimori.presentation.view.character.CharacterFragment
import com.gnoemes.shikimori.presentation.view.chronology.ChronologyFragment
import com.gnoemes.shikimori.presentation.view.clubs.ClubsFragment
import com.gnoemes.shikimori.presentation.view.clubs.UserClubsFragment
import com.gnoemes.shikimori.presentation.view.clubs.broadcast.ClubBroadcastFragment
import com.gnoemes.shikimori.presentation.view.clubs.details.ClubFragment
import com.gnoemes.shikimori.presentation.view.clubs.list.ClubListFragment
import com.gnoemes.shikimori.presentation.view.favorites.FavoritesFragment
import com.gnoemes.shikimori.presentation.view.forum.ForumFragment
import com.gnoemes.shikimori.presentation.view.friends.FriendsFragment
import com.gnoemes.shikimori.presentation.view.home.HomeFragment
import com.gnoemes.shikimori.presentation.view.manga.MangaFragment
import com.gnoemes.shikimori.presentation.view.person.PersonFragment
import com.gnoemes.shikimori.presentation.view.player.embedded.EmbeddedPlayerActivity
import com.gnoemes.shikimori.presentation.view.player.web.WebPlayerActivity
import com.gnoemes.shikimori.presentation.view.rates.RateFragment
import com.gnoemes.shikimori.presentation.view.review.TitleReviewsFragment
import com.gnoemes.shikimori.presentation.view.review.form.EditReviewFragment
import com.gnoemes.shikimori.presentation.view.review.form.NewReviewFragment
import com.gnoemes.shikimori.presentation.view.screenshots.ScreenshotsActivity
import com.gnoemes.shikimori.presentation.view.search.SearchFragment
import com.gnoemes.shikimori.presentation.view.series.SeriesFragment
import com.gnoemes.shikimori.presentation.view.settings.SettingsActivity
import com.gnoemes.shikimori.presentation.view.similar.SimilarFragment
import com.gnoemes.shikimori.presentation.view.contest.details.ContestFragment
import com.gnoemes.shikimori.presentation.view.contest.list.ContestsFragment
import com.gnoemes.shikimori.presentation.view.tierlist.TierlistFragment
import com.gnoemes.shikimori.presentation.view.tierlist.fillers.TierlistFillersFragment
import com.gnoemes.shikimori.presentation.view.tierlist.list.TierlistsFragment
import com.gnoemes.shikimori.presentation.view.tierlist.results.TierlistResultsFragment
import com.gnoemes.shikimori.presentation.view.topic.create.EditTopicFragment
import com.gnoemes.shikimori.presentation.view.topic.create.NewTopicFragment
import com.gnoemes.shikimori.presentation.view.topic.details.TopicFragment
import com.gnoemes.shikimori.presentation.view.topic.list.TopicListFragment
import com.gnoemes.shikimori.presentation.view.topic.updates.AnimeUpdatesFragment
import com.gnoemes.shikimori.presentation.view.user.UserFragment
import com.gnoemes.shikimori.presentation.view.user.search.UserSearchFragment
import com.gnoemes.shikimori.presentation.view.userhistory.UserHistoryFragment
import com.gnoemes.shikimori.utils.toUri

object RouteHolder {

    fun createFragment(screenKey: String?, data: Any?): Fragment? {
        return when (screenKey) {
            BottomScreens.RATES -> RateFragment.newInstance(data as? RateNavigationData)
            BottomScreens.CALENDAR -> CalendarFragment.newInstance()
            BottomScreens.SEARCH -> SearchFragment.newInstance(data as? SearchNavigationData)
            BottomScreens.MAIN -> HomeFragment.newInstance()
            BottomScreens.MORE -> UserFragment.newInstance()
            Screens.ANIME_DETAILS -> AnimeFragment.newInstance(data as Long)
            Screens.MANGA_DETAILS -> MangaFragment.newInstance(data as CommonNavigationData)
            Screens.CHARACTER_DETAILS -> CharacterFragment.newInstance(data as Long)
            Screens.PERSON_DETAILS -> PersonFragment.newInstance(data as Long)
            Screens.TOPIC_DETAILS -> TopicFragment.newInstance(data as TopicNavigationData)
            Screens.USER_DETAILS -> UserFragment.newInstance(data as Long)
            Screens.FORUM -> ForumFragment.newInstance()
            Screens.TOPICS -> TopicListFragment.newInstance(data as TopicListType)
            Screens.NEW_TOPIC -> NewTopicFragment.newInstance(data as? ForumType)
            Screens.EDIT_TOPIC -> EditTopicFragment.newInstance(data as Long)
            Screens.TIERLISTS -> TierlistsFragment.newInstance()
            Screens.TIERLIST -> TierlistFragment.newInstance(data as TierlistNavigationData)
            Screens.TIERLIST_RESULTS -> TierlistResultsFragment.newInstance(data as TierlistResultsNavigationData)
            Screens.TIERLIST_FILLERS -> TierlistFillersFragment.newInstance(data as TierlistNavigationData)
            Screens.CONTESTS -> ContestsFragment.newInstance()
            Screens.CONTEST -> ContestFragment.newInstance(data as ContestNavigationData)
            Screens.ANIME_UPDATES -> AnimeUpdatesFragment.newInstance()
            Screens.SERIES -> SeriesFragment.newInstance(data as SeriesNavigationData)
            Screens.CLUBS -> ClubsFragment.newInstance()
            Screens.CLUB_DETAILS -> ClubFragment.newInstance(data as Long)
            Screens.CLUB_LIST -> ClubListFragment.newInstance(data as ClubListNavigationData)
            Screens.CLUB_BROADCAST -> ClubBroadcastFragment.newInstance(data as ClubBroadcastNavigationData)
            Screens.USER_SEARCH -> UserSearchFragment.newInstance()
            Screens.USER_FRIENDS -> FriendsFragment.newInstance(data as Long)
            Screens.USER_CLUBS -> UserClubsFragment.newInstance(data as Long)
            Screens.USER_HISTORY -> UserHistoryFragment.newInstance(data as UserHistoryNavigationData)
            Screens.USER_FAVORITES -> FavoritesFragment.newInstance(data as Long)
            Screens.SIMILAR -> SimilarFragment.newInstance(data as CommonNavigationData)
            Screens.CHRONOLOGY -> ChronologyFragment.newInstance(data as ChronologyNavigationData)
            Screens.TITLE_REVIEWS -> TitleReviewsFragment.newInstance(data as TitleReviewsNavigationData)
            Screens.NEW_REVIEW -> NewReviewFragment.newInstance(data as TitleReviewsNavigationData)
            Screens.EDIT_REVIEW -> EditReviewFragment.newInstance(data as EditReviewNavigationData)
            else -> null
        }
    }

    fun createActivityIntent(context: Context?, screenKey: String?, data: Any?): Intent? {
        return when (screenKey) {
            Screens.AUTHORIZATION -> AuthActivity.shikimoriAuth(context, data as AuthType)
            //TODO check settings to open in internal on external browser
            Screens.WEB -> Intent(Intent.ACTION_VIEW, Uri.parse(data as String))
            Screens.SETTINGS -> Intent(context, SettingsActivity::class.java)
            Screens.WEB_PLAYER -> Intent(context, WebPlayerActivity::class.java).apply { putExtra(AppExtras.ARGUMENT_URL, data as? String) }
            Screens.EMBEDDED_PLAYER -> Intent(context, EmbeddedPlayerActivity::class.java).apply { putExtra(AppExtras.ARGUMENT_PLAYER_DATA, data as EmbeddedPlayerNavigationData) }
            Screens.EXTERNAL_PLAYER -> (data as? ExternalPlayerData)?.let { video ->
                Intent(Intent.ACTION_VIEW).apply {
                    setDataAndType(video.url.toUri(), video.mimeType)
                    //MX Player's extra: each name followed by its value
                    putExtra("headers", video.headers.flatMap { listOf(it.key, it.value) }.toTypedArray())
                }
            }
            Screens.SHARE -> Intent.createChooser(Intent(Intent.ACTION_SEND).apply { type = "text/plain"; putExtra(Intent.EXTRA_TEXT, data?.toString()) }, context!!.getString(R.string.common_share))
            Screens.SCREENSHOTS -> ScreenshotsActivity.newIntent(context, data as ScreenshotsNavigationData)
            else -> null
        }
    }
}