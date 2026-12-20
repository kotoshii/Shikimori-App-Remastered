package com.gnoemes.shikimori.presentation.presenter.topic.updates

import com.arellomobile.mvp.InjectViewState
import com.gnoemes.shikimori.data.local.preference.SettingsSource
import com.gnoemes.shikimori.domain.topic.AnimeUpdatesInteractor
import com.gnoemes.shikimori.entity.common.domain.Page
import com.gnoemes.shikimori.entity.common.presentation.SkeletonItem
import com.gnoemes.shikimori.entity.topic.presentation.AnimeUpdateSkeleton
import com.gnoemes.shikimori.entity.topic.presentation.AnimeUpdateViewModel
import com.gnoemes.shikimori.presentation.presenter.base.BasePaginationPresenter
import com.gnoemes.shikimori.presentation.presenter.topic.converter.AnimeUpdateViewModelConverter
import com.gnoemes.shikimori.presentation.view.topic.updates.AnimeUpdatesView
import com.gnoemes.shikimori.utils.appendHostIfNeed
import io.reactivex.Single
import javax.inject.Inject

@InjectViewState
class AnimeUpdatesPresenter @Inject constructor(
        private val interactor: AnimeUpdatesInteractor,
        private val settingsSource: SettingsSource,
        private val converter: AnimeUpdateViewModelConverter
) : BasePaginationPresenter<AnimeUpdateViewModel, AnimeUpdatesView>() {

    //a page of the list can take several of the api's: the api's page that each page of the list starts from
    private val starts = mutableMapOf(1 to 1)

    /** What the list depends on; a guest has no 18+. */
    private data class Choice(val allowsR18: Boolean, val showsEpisodes: Boolean)

    private val choice: Choice
        get() = Choice(settingsSource.allowR18Content, settingsSource.homeSettings.showEpisodes)

    //of the list on screen; null before the first load
    private var loadedWith: Choice? = null

    override val firstLoadRows: List<SkeletonItem> = List(FIRST_LOAD_ROWS) { AnimeUpdateSkeleton }

    override fun loadData() {
        loadedWith = choice.also { viewState.showEpisodesChoice(it.showsEpisodes) }
        super.loadData()
    }

    //18+ or the episodes were switched, or the user signed in or out, while the list was away
    override fun onViewReattached() {
        if (loadedWith != null && loadedWith != choice) loadAnew()
    }

    /** The homepage's own setting: its block follows when the page shows again. */
    fun onEpisodesClicked() {
        val settings = settingsSource.homeSettings
        settingsSource.homeSettings = settings.copy(showEpisodes = !settings.showEpisodes)
        loadAnew()
    }

    override fun getPaginatorRequestFactory(): (Int) -> Single<Page<AnimeUpdateViewModel>> = { page: Int ->
        val start = starts[page]
        //after a refresh that failed the paginator no longer knows that the list has ended, and asks for one page more
        if (start == null) Single.just(Page(emptyList(), isLast = true))
        else interactor.getFrom(start).map { updates ->
            updates.nextPage?.let { starts[page + 1] = it }
            Page(converter.convert(updates.items), isLast = updates.nextPage == null)
        }
    }

    fun onOpenSite() = onOpenWeb("/forum/updates".appendHostIfNeed())

    private companion object {
        const val FIRST_LOAD_ROWS = 8
    }
}
