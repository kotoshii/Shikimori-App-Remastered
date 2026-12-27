package com.gnoemes.shikimori.data.repository.contest

import com.gnoemes.shikimori.data.network.GraphqlApi
import com.gnoemes.shikimori.data.repository.common.EntrySource
import com.gnoemes.shikimori.data.repository.contest.converter.ContestResponseConverter
import com.gnoemes.shikimori.entity.common.data.graphql.GraphqlRequest
import com.gnoemes.shikimori.entity.common.domain.NamedEntry
import com.gnoemes.shikimori.entity.common.domain.Page
import com.gnoemes.shikimori.entity.contest.data.ContestResponse
import com.gnoemes.shikimori.entity.contest.domain.Contest
import com.gnoemes.shikimori.entity.contest.domain.ContestDetails
import io.reactivex.Observable
import io.reactivex.Single
import io.reactivex.schedulers.Schedulers
import org.joda.time.LocalDate
import javax.inject.Inject

class ContestRepositoryImpl @Inject constructor(
        private val api: GraphqlApi,
        private val converter: ContestResponseConverter,
        private val entrySource: EntrySource
) : ContestRepository {

    //the api has no filter by state, but it gives the started ones first and then the proposing ones, so the first page
    //has them all
    override fun getCurrent(): Single<List<Contest>> =
            api.getContests(pagesRequest(listOf(1)))
                    .map { response ->
                        val today = LocalDate.now()
                        response.data?.values.orEmpty().flatten().map(converter::convert).filter { it.isCurrent(today) }
                    }

    //the api's own page is one screen of the list: with it the list would load at every fling
    override fun getContests(page: Int): Single<Page<Contest>> {
        val last = page * API_PAGES
        return Observable.fromIterable((last - API_PAGES + 1..last).chunked(MAX_REQUEST_PAGES))
                .concatMapEager { pages -> getApiPages(pages).subscribeOn(Schedulers.io()).toObservable() }
                .toList()
                .map { parts -> Page.exact(parts.flatten(), API_PAGES * API_PAGE_SIZE).map { it.map(converter::convert) } }
    }

    //an answer with errors has no data: it is not an empty list
    private fun getApiPages(pages: List<Int>): Single<List<ContestResponse>> =
            api.getContests(pagesRequest(pages))
                    .map { response -> pages.flatMap { checkNotNull(response.data?.get("p$it")) { "no contests in the answer" } } }

    //the limit is 2 without one, and a contest with its matches is then too much for one query
    override fun getContest(id: Long): Single<ContestDetails> =
            api.getContests(GraphqlRequest("{contests(ids:[\"$id\"],limit:1){$FIELDS $DETAIL_FIELDS}}"))
                    .map { response -> checkNotNull(response.data?.get("contests")?.firstOrNull()) { "no contest $id in the answer" } }
                    .map(converter::convertDetails)

    override fun getMembers(contest: ContestDetails): Single<Map<Long, NamedEntry>> = Single.defer {
        val type = checkNotNull(contest.contest.memberType) { "an unknown kind of members" }.type
        entrySource.getEntries(type, contest.memberIds, withFacts = true)
    }

    private fun pagesRequest(pages: List<Int>) =
            GraphqlRequest(pages.joinToString(" ", "{", "}") { "p$it:contests(page:$it,limit:$API_PAGE_SIZE){$FIELDS}" })

    private companion object {
        /** The api's largest page. */
        const val API_PAGE_SIZE = 10
        /** One more is over the limit of a request's complexity: 210 of 190 (live, 2026-12-27). */
        const val MAX_REQUEST_PAGES = 2
        /** In a page of the list, which is then as long as the site's. */
        const val API_PAGES = 4
        const val FIELDS = "id name state strategyType memberType startedOn finishedOn"
        const val DETAIL_FIELDS = "matchDuration matchesInterval matchesPerRound descriptionHtml " +
                "rounds{id number name isAdditional state matches{id state leftId rightId leftVotes rightVotes winnerId}}"
    }
}
