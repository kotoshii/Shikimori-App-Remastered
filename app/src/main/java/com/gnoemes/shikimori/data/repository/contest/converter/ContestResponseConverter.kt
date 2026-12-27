package com.gnoemes.shikimori.data.repository.contest.converter

import com.gnoemes.shikimori.entity.contest.data.ContestMatchResponse
import com.gnoemes.shikimori.entity.contest.data.ContestResponse
import com.gnoemes.shikimori.entity.contest.data.ContestRoundResponse
import com.gnoemes.shikimori.entity.contest.domain.Contest
import com.gnoemes.shikimori.entity.contest.domain.ContestDetails
import com.gnoemes.shikimori.entity.contest.domain.ContestMatch
import com.gnoemes.shikimori.entity.contest.domain.ContestMatchState
import com.gnoemes.shikimori.entity.contest.domain.ContestOutcome
import com.gnoemes.shikimori.entity.contest.domain.ContestRound
import com.gnoemes.shikimori.entity.contest.domain.ContestSide
import org.joda.time.LocalDate
import javax.inject.Inject
import kotlin.math.roundToInt

class ContestResponseConverter @Inject constructor() {

    fun convert(it: ContestResponse) = Contest(
            it.id,
            it.name,
            it.state,
            it.startedOn?.let(LocalDate::parse),
            it.finishedOn?.let(LocalDate::parse),
            it.system,
            it.memberType
    )

    fun convertDetails(it: ContestResponse) = ContestDetails(
            convert(it),
            it.descriptionHtml,
            it.rounds.orEmpty().map(this::convertRound),
            it.matchDuration,
            it.matchesInterval,
            it.matchesPerRound
    )

    private fun convertRound(it: ContestRoundResponse) =
            ContestRound(it.id, it.number, it.name, it.isAdditional, it.state, it.matches.map(this::convertMatch))

    private fun convertMatch(it: ContestMatchResponse): ContestMatch {
        val (leftPercent, rightPercent) =
                if (it.leftId == null || it.rightId == null || it.leftVotes == null || it.rightVotes == null) null to null
                else percents(it.leftVotes, it.rightVotes)

        return ContestMatch(it.id, convertSide(it, it.leftId, it.leftVotes, leftPercent), convertSide(it, it.rightId, it.rightVotes, rightPercent))
    }

    private fun convertSide(match: ContestMatchResponse, memberId: Long?, votes: Int?, percent: Int?): ContestSide? {
        if (memberId == null) return null
        val outcome = when {
            match.state != ContestMatchState.FINISHED -> null
            match.winnerId == null -> ContestOutcome.DRAW
            match.winnerId == memberId -> ContestOutcome.WON
            else -> ContestOutcome.LOST
        }
        return ContestSide(memberId, outcome, votes, percent)
    }

    /** The two make 100 together; a match without votes has 0 and 0, as on the site. */
    private fun percents(left: Int, right: Int): Pair<Int, Int> {
        if (left + right == 0) return 0 to 0
        val leftPercent = (left * 100f / (left + right)).roundToInt()
        return leftPercent to 100 - leftPercent
    }
}
