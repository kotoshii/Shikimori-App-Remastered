package com.gnoemes.shikimori.data.repository.contest

import com.gnoemes.shikimori.data.network.GraphqlApi
import com.gnoemes.shikimori.entity.common.data.graphql.GraphqlRequest
import com.gnoemes.shikimori.entity.contest.data.ContestResponse
import com.gnoemes.shikimori.entity.contest.domain.Contest
import io.reactivex.Single
import org.joda.time.LocalDate
import javax.inject.Inject

class ContestRepositoryImpl @Inject constructor(
        private val api: GraphqlApi
) : ContestRepository {

    //the api has no filter by state, but it gives the started ones first and then the proposing ones, so the first page
    //has them all. 10 is its largest page
    override fun getCurrent(): Single<List<Contest>> =
            api.getContests(GraphqlRequest("{contests(limit:10){id name state startedOn}}"))
                    .map { response ->
                        val today = LocalDate.now()
                        response.data?.contests.orEmpty().map(this::convert).filter { it.isCurrent(today) }
                    }

    private fun convert(it: ContestResponse) = Contest(it.id, it.name, it.state, it.startedOn?.let(LocalDate::parse))
}
