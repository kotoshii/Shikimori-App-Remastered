package com.gnoemes.shikimori.di;

import com.gnoemes.shikimori.di.anime.AnimeModule;
import com.gnoemes.shikimori.di.base.scopes.BottomChildScope;
import com.gnoemes.shikimori.di.comment.input.CommentInputModule;
import com.gnoemes.shikimori.di.calendar.CalendarModule;
import com.gnoemes.shikimori.di.character.CharacterModule;
import com.gnoemes.shikimori.di.chronology.ChronologyModule;
import com.gnoemes.shikimori.di.club.ClubModule;
import com.gnoemes.shikimori.di.club.ClubsModule;
import com.gnoemes.shikimori.di.club.UserClubsModule;
import com.gnoemes.shikimori.di.comment.CommentModule;
import com.gnoemes.shikimori.di.favorites.FavoritesModule;
import com.gnoemes.shikimori.di.friends.FriendsModule;
import com.gnoemes.shikimori.di.home.HomeModule;
import com.gnoemes.shikimori.di.link.LinkSheetModule;
import com.gnoemes.shikimori.di.manga.MangaModule;
import com.gnoemes.shikimori.di.person.PersonModule;
import com.gnoemes.shikimori.di.rate.RateModule;
import com.gnoemes.shikimori.di.rate.SeriesAndRatesModule;
import com.gnoemes.shikimori.di.search.FilterModule;
import com.gnoemes.shikimori.di.search.SearchModule;
import com.gnoemes.shikimori.di.series.EpisodeModule;
import com.gnoemes.shikimori.di.series.SeriesModule;
import com.gnoemes.shikimori.di.similar.SimilarModule;
import com.gnoemes.shikimori.di.topic.details.TopicModule;
import com.gnoemes.shikimori.di.contest.ContestInteractorModule;
import com.gnoemes.shikimori.di.contest.ContestModule;
import com.gnoemes.shikimori.di.review.ReviewInteractorModule;
import com.gnoemes.shikimori.di.review.TitleReviewsModule;
import com.gnoemes.shikimori.di.tierlist.TierlistModule;
import com.gnoemes.shikimori.di.tierlist.TierlistsModule;
import com.gnoemes.shikimori.di.topic.TopicInteractorModule;
import com.gnoemes.shikimori.di.topic.list.TopicListModule;
import com.gnoemes.shikimori.di.topic.updates.AnimeUpdatesModule;
import com.gnoemes.shikimori.di.user.UserInteractorModule;
import com.gnoemes.shikimori.di.user.UserModule;
import com.gnoemes.shikimori.di.userhistory.UserHistoryModule;
import com.gnoemes.shikimori.presentation.view.anime.AnimeFragment;
import com.gnoemes.shikimori.presentation.view.calendar.CalendarFragment;
import com.gnoemes.shikimori.presentation.view.character.CharacterFragment;
import com.gnoemes.shikimori.presentation.view.chronology.ChronologyFragment;
import com.gnoemes.shikimori.presentation.view.clubs.ClubsFragment;
import com.gnoemes.shikimori.presentation.view.clubs.UserClubsFragment;
import com.gnoemes.shikimori.presentation.view.clubs.broadcast.ClubBroadcastFragment;
import com.gnoemes.shikimori.presentation.view.clubs.details.ClubFragment;
import com.gnoemes.shikimori.presentation.view.clubs.list.ClubListFragment;
import com.gnoemes.shikimori.presentation.view.favorites.FavoritesFragment;
import com.gnoemes.shikimori.presentation.view.forum.ForumFragment;
import com.gnoemes.shikimori.presentation.view.friends.FriendsFragment;
import com.gnoemes.shikimori.presentation.view.home.HomeFragment;
import com.gnoemes.shikimori.presentation.view.manga.MangaFragment;
import com.gnoemes.shikimori.presentation.view.person.PersonFragment;
import com.gnoemes.shikimori.presentation.view.rates.RateFragment;
import com.gnoemes.shikimori.presentation.view.review.form.EditReviewFragment;
import com.gnoemes.shikimori.presentation.view.search.SearchFragment;
import com.gnoemes.shikimori.presentation.view.search.filter.FilterFragment;
import com.gnoemes.shikimori.presentation.view.search.filter.companies.FilterCompaniesFragment;
import com.gnoemes.shikimori.presentation.view.search.filter.genres.FilterGenresFragment;
import com.gnoemes.shikimori.presentation.view.search.filter.seasons.FilterSeasonsFragment;
import com.gnoemes.shikimori.presentation.view.series.SeriesFragment;
import com.gnoemes.shikimori.presentation.view.series.episodes.EpisodesFragment;
import com.gnoemes.shikimori.presentation.view.common.fragment.EditRateFragment;
import com.gnoemes.shikimori.presentation.view.similar.SimilarFragment;
import com.gnoemes.shikimori.presentation.view.topic.comment.CommentFragment;
import com.gnoemes.shikimori.presentation.view.contest.details.ContestFragment;
import com.gnoemes.shikimori.presentation.view.contest.list.ContestsFragment;
import com.gnoemes.shikimori.presentation.view.review.TitleReviewsFragment;
import com.gnoemes.shikimori.presentation.view.review.TitleReviewsTabFragment;
import com.gnoemes.shikimori.presentation.view.review.form.NewReviewFragment;
import com.gnoemes.shikimori.presentation.view.tierlist.TierlistFragment;
import com.gnoemes.shikimori.presentation.view.tierlist.fillers.TierlistFillersFragment;
import com.gnoemes.shikimori.presentation.view.tierlist.list.TierlistsFragment;
import com.gnoemes.shikimori.presentation.view.tierlist.results.TierlistResultsFragment;
import com.gnoemes.shikimori.presentation.view.topic.create.EditTopicFragment;
import com.gnoemes.shikimori.presentation.view.topic.create.NewTopicFragment;
import com.gnoemes.shikimori.presentation.view.topic.details.CollectionNoteSheet;
import com.gnoemes.shikimori.presentation.view.topic.details.TopicFragment;
import com.gnoemes.shikimori.presentation.view.comment.input.CommentInputFragment;
import com.gnoemes.shikimori.presentation.view.comment.input.SmileySheet;
import com.gnoemes.shikimori.presentation.view.link.LinkSheet;
import com.gnoemes.shikimori.presentation.view.topic.list.TopicListFragment;
import com.gnoemes.shikimori.presentation.view.topic.updates.AnimeUpdatesFragment;
import com.gnoemes.shikimori.presentation.view.user.UserFragment;
import com.gnoemes.shikimori.presentation.view.user.search.UserSearchFragment;
import com.gnoemes.shikimori.presentation.view.userhistory.UserHistoryFragment;

import dagger.Module;
import dagger.android.ContributesAndroidInjector;

@Module
public interface FragmentInjectionModule {

    @BottomChildScope
    @ContributesAndroidInjector(modules = CalendarModule.class)
    CalendarFragment calendarFragmentInjector();

    @BottomChildScope
    @ContributesAndroidInjector(modules = CharacterModule.class)
    CharacterFragment characterFragmentInjector();

    @BottomChildScope
    @ContributesAndroidInjector(modules = PersonModule.class)
    PersonFragment personFragmentInjector();

    @BottomChildScope
    @ContributesAndroidInjector(modules = {AnimeModule.class})
    AnimeFragment animeFragmentInjector();

    @BottomChildScope
    @ContributesAndroidInjector(modules = RateModule.class)
    RateFragment ratesFragment();

    @BottomChildScope
    @ContributesAndroidInjector(modules = SearchModule.class)
    SearchFragment searchFragment();

    @BottomChildScope
    @ContributesAndroidInjector(modules = HomeModule.class)
    HomeFragment homeFragment();

    @BottomChildScope
    @ContributesAndroidInjector(modules = UserInteractorModule.class)
    ForumFragment forumFragment();

    @BottomChildScope
    @ContributesAndroidInjector(modules = TopicListModule.class)
    TopicListFragment topicListFragment();

    @BottomChildScope
    @ContributesAndroidInjector(modules = AnimeUpdatesModule.class)
    AnimeUpdatesFragment animeUpdatesFragment();

    @BottomChildScope
    @ContributesAndroidInjector(modules = TopicModule.class)
    TopicFragment topicFragment();

    @BottomChildScope
    @ContributesAndroidInjector(modules = TopicInteractorModule.class)
    NewTopicFragment newTopicFragment();

    @BottomChildScope
    @ContributesAndroidInjector(modules = TopicInteractorModule.class)
    EditTopicFragment editTopicFragment();

    //the comment input, a child fragment of the screens that show it (P15-T1)
    @BottomChildScope
    @ContributesAndroidInjector(modules = CommentInputModule.class)
    CommentInputFragment commentInputFragment();

    @BottomChildScope
    @ContributesAndroidInjector
    SmileySheet smileySheet();

    @BottomChildScope
    @ContributesAndroidInjector
    CollectionNoteSheet collectionNoteSheet();

    @BottomChildScope
    @ContributesAndroidInjector(modules = LinkSheetModule.class)
    LinkSheet linkSheet();

    @BottomChildScope
    @ContributesAndroidInjector(modules = TierlistsModule.class)
    TierlistsFragment tierlistsFragment();

    @BottomChildScope
    @ContributesAndroidInjector(modules = TierlistModule.class)
    TierlistFragment tierlistFragment();

    @BottomChildScope
    @ContributesAndroidInjector
    TierlistResultsFragment tierlistResultsFragment();

    @BottomChildScope
    @ContributesAndroidInjector(modules = TopicInteractorModule.class)
    TierlistFillersFragment tierlistFillersFragment();

    @BottomChildScope
    @ContributesAndroidInjector(modules = ContestInteractorModule.class)
    ContestsFragment contestsFragment();

    @BottomChildScope
    @ContributesAndroidInjector(modules = ContestModule.class)
    ContestFragment contestFragment();

    @BottomChildScope
    @ContributesAndroidInjector
    TitleReviewsFragment titleReviewsFragment();

    @BottomChildScope
    @ContributesAndroidInjector(modules = TitleReviewsModule.class)
    TitleReviewsTabFragment titleReviewsTabFragment();

    @BottomChildScope
    @ContributesAndroidInjector(modules = ReviewInteractorModule.class)
    NewReviewFragment newReviewFragment();

    @BottomChildScope
    @ContributesAndroidInjector(modules = {ReviewInteractorModule.class, TopicInteractorModule.class})
    EditReviewFragment editReviewFragment();

    @BottomChildScope
    @ContributesAndroidInjector(modules = EpisodeModule.class)
    EpisodesFragment episodeFragment();

    //the sheet a tap on a mention of a comment opens, over any screen with user text (P8-T4)
    @BottomChildScope
    @ContributesAndroidInjector(modules = CommentModule.class)
    CommentFragment commentFragment();

    //the list entry's sheet reads the entry itself (BUGS #83)
    @BottomChildScope
    @ContributesAndroidInjector(modules = SeriesAndRatesModule.class)
    EditRateFragment editRateFragment();

    @BottomChildScope
    @ContributesAndroidInjector(modules = MangaModule.class)
    MangaFragment mangaFragment();

    @BottomChildScope
    @ContributesAndroidInjector(modules = UserModule.class)
    UserFragment userFragment();

    @BottomChildScope
    @ContributesAndroidInjector(modules = UserInteractorModule.class)
    UserSearchFragment userSearchFragment();

    @BottomChildScope
    @ContributesAndroidInjector(modules = FriendsModule.class)
    FriendsFragment friendsFragment();

    @BottomChildScope
    @ContributesAndroidInjector(modules = ClubsModule.class)
    ClubsFragment clubsFragment();

    @BottomChildScope
    @ContributesAndroidInjector(modules = ClubModule.class)
    ClubFragment clubFragment();

    @BottomChildScope
    @ContributesAndroidInjector(modules = ClubModule.class)
    ClubListFragment clubListFragment();

    @BottomChildScope
    @ContributesAndroidInjector(modules = CommentModule.class)
    ClubBroadcastFragment clubBroadcastFragment();

    @BottomChildScope
    @ContributesAndroidInjector(modules = UserClubsModule.class)
    UserClubsFragment userClubsFragment();

    @BottomChildScope
    @ContributesAndroidInjector(modules = UserHistoryModule.class)
    UserHistoryFragment userHistoryFragment();

    @BottomChildScope
    @ContributesAndroidInjector(modules = FavoritesModule.class)
    FavoritesFragment favoritesFragment();

    @ContributesAndroidInjector(modules = FilterModule.class)
    FilterFragment filterFragment();

    @ContributesAndroidInjector(modules = FilterModule.class)
    FilterGenresFragment filterGenresFragment();

    @ContributesAndroidInjector(modules = FilterModule.class)
    FilterSeasonsFragment filterSeasonsFragment();

    @ContributesAndroidInjector(modules = FilterModule.class)
    FilterCompaniesFragment filterCompaniesFragment();

    @BottomChildScope
    @ContributesAndroidInjector(modules = SeriesModule.class)
    SeriesFragment seriesFragment();

    @BottomChildScope
    @ContributesAndroidInjector(modules = SimilarModule.class)
    SimilarFragment similarFragment();

    @BottomChildScope
    @ContributesAndroidInjector(modules = ChronologyModule.class)
    ChronologyFragment chronologyFragment();
}
