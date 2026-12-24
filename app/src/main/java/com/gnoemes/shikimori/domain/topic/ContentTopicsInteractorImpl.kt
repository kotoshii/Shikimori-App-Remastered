package com.gnoemes.shikimori.domain.topic

import com.gnoemes.shikimori.data.repository.contest.ContestRepository
import com.gnoemes.shikimori.data.repository.topic.TopicRepository
import com.gnoemes.shikimori.entity.forum.domain.ForumType
import com.gnoemes.shikimori.entity.topic.domain.Topic
import com.gnoemes.shikimori.utils.applyErrorHandlerAndSchedulers
import io.reactivex.Observable
import io.reactivex.Single
import io.reactivex.functions.Function4
import io.reactivex.schedulers.Schedulers
import javax.inject.Inject

/**
 * The api gives the critiques newest first, but the articles and the collections by their last comment. So the newest of
 * those are looked for in the first pages: the 12 newest collections were among the first 113 on 2026-12-20.
 */
class ContentTopicsInteractorImpl @Inject constructor(
        private val topics: TopicRepository,
        private val contests: ContestRepository
) : ContentTopicsInteractor {

    override fun getNewest(): Single<List<Topic>> =
            Single.zip(
                    getContests(),
                    topics.getFirst(ForumType.CRITIQUES, 1).subscribeOn(Schedulers.io()),
                    getPages(ForumType.ARTICLES, limit = 5, pages = 1),
                    getPages(ForumType.COLLECTIONS, limit = 30, pages = 2),
                    Function4<List<Topic>, List<Topic>, List<Topic>, List<Topic>, List<Topic>> { contests, critiques, articles, collections ->
                        contests + listOf(critiques, articles, collections).mapNotNull { kind -> kind.maxByOrNull { it.dateCreated } }
                    })
                    .applyErrorHandlerAndSchedulers()

    override fun getAll(): Single<List<Topic>> =
            Single.zip(
                    getContests(),
                    getPages(ForumType.CRITIQUES, limit = CRITIQUES_PAGE, pages = 1),
                    getPages(ForumType.ARTICLES, limit = 5, pages = 2),
                    getPages(ForumType.COLLECTIONS, limit = 30, pages = 5),
                    Function4<List<Topic>, List<Topic>, List<Topic>, List<Topic>, Single<List<Topic>>> { contests, critiques, articles, collections ->
                        getLines(critiques, 1, articles, collections).map { contests + it }
                    })
                    .flatMap { it }
                    .applyErrorHandlerAndSchedulers()

    /** [critiques]: those of the pages up to [critiquesPage]. */
    private fun getLines(critiques: List<Topic>, critiquesPage: Int, articles: List<Topic>, collections: List<Topic>): Single<List<Topic>> {
        val lines = ContentLines(critiques, articles, collections)
        if (!lines.needsMoreCritiques) return Single.just(lines.all)

        return topics.getList(critiquesPage + 1, CRITIQUES_PAGE, ForumType.CRITIQUES).flatMap { page ->
            if (page.isLast) Single.just(lines.all)
            else getLines((critiques + page.items).distinctBy { it.id }, critiquesPage + 1, articles, collections)
        }
    }

    //the pages load at once. A comment written meanwhile moves its topic to the first page and another one to the next: the
    //same topic can come twice
    private fun getPages(type: ForumType, limit: Int, pages: Int): Single<List<Topic>> =
            Observable.range(1, pages)
                    .concatMapEager { topics.getList(it, limit, type).subscribeOn(Schedulers.io()).toObservable() }
                    .toList()
                    .map { loaded -> loaded.flatMap { it.items }.distinctBy { it.id } }

    //a contest's topic is titled «Обсуждение турнира» in the api: the name is the contest's own
    private fun getContests(): Single<List<Topic>> =
            contests.getCurrent()
                    .subscribeOn(Schedulers.io())
                    .flatMapObservable { Observable.fromIterable(it) }
                    .concatMapMaybe { contest -> topics.getContestTopic(contest.id).map { it.copy(title = contest.name) } }
                    .toList()

    private companion object {
        const val CRITIQUES_PAGE = 3
    }
}
