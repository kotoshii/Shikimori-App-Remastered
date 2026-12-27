package com.gnoemes.shikimori.entity.contest.domain

import org.joda.time.LocalDate

/** A contest with its rounds. Its members are only ids: their names are the api's (`NamedEntry`). */
data class ContestDetails(
        val contest: Contest,
        val descriptionHtml: String?,
        /** In their order: 1, 2, 2a, 3… */
        val rounds: List<ContestRound>,
        /** Days that a match goes on. */
        val matchDuration: Int?,
        /** Days from the start of some matches of a round to the start of its next ones. */
        val matchesInterval: Int?,
        /** How many matches of a round start on one day. */
        val matchesPerRound: Int?
) {

    val memberIds: List<Long>
        get() = rounds.flatMap { it.matches }.flatMap { listOfNotNull(it.left, it.right) }.map { it.memberId }.distinct()

    /** The one that is voted on now. */
    val currentRound: ContestRound?
        get() = rounds.find { it.state == ContestRoundState.STARTED }

    val lastFinishedRound: ContestRound?
        get() = rounds.lastOrNull { it.state == ContestRoundState.FINISHED }

    /** Whether there are standings after [round]. */
    fun hasStandingsAfter(round: ContestRound): Boolean =
            contest.system == ContestSystem.SWISS && round.state == ContestRoundState.FINISHED

    /**
     * The first and the last day of [round] in a swiss contest. The api has neither, so they are counted as the site does it
     * when it makes the matches (`Contest::DoubleEliminationStrategy#create_matches`). Null for the other systems, and for a
     * contest that took longer than it was to: its rounds moved, and nothing tells which.
     */
    fun datesOf(round: ContestRound): ClosedRange<LocalDate>? {
        val start = contest.startedOn ?: return null
        if (contest.system != ContestSystem.SWISS || matchDuration == null || matchesInterval == null) return null
        if (matchesPerRound == null || matchesPerRound < 1) return null

        //every round has as many matches. One that would be left alone for the last day joins the day before
        val matches = rounds.first().matches.size
        val days = maxOf(1, (matches - 1 + matchesPerRound - 1) / matchesPerRound)
        val length = (days - 1) * matchesInterval + matchDuration
        val fromRoundToRound = length - 1 + matchesInterval
        if (contest.finishedOn != null && contest.finishedOn != start.plusDays(rounds.size * fromRoundToRound)) return null

        val first = start.plusDays((round.number - 1) * fromRoundToRound)
        return first..first.plusDays(length - 1)
    }

    /**
     * The standings of a swiss contest when [round] was over, as the site counts them (`Contest::Statistics`): by the points,
     * then by the votes, then by who came first in the matches. The other systems are counted by the brackets of the winners and
     * the losers, which the api does not have.
     */
    fun standingsAfter(round: ContestRound): List<ContestPlace> {
        val index = rounds.indexOf(round)
        val placesBefore = scoresOf(rounds.take(index)).withIndex().associate { (place, score) -> score.memberId to place }

        return scoresOf(rounds.take(index + 1)).mapIndexed { place, score ->
            ContestPlace(place + 1, score.memberId, score.points, score.votes, move = (placesBefore[score.memberId] ?: place) - place)
        }
    }

    private class Score(val memberId: Long) {
        var points = 0.0
        var votes = 0
    }

    //the sort keeps the order of the equal ones, and the map that of the matches
    private fun scoresOf(rounds: List<ContestRound>): List<Score> {
        val scores = LinkedHashMap<Long, Score>()
        rounds.flatMap { it.matches }
                .flatMap { listOfNotNull(it.left, it.right) }
                .filter { it.outcome != null }
                .forEach { side ->
                    val score = scores.getOrPut(side.memberId) { Score(side.memberId) }
                    score.votes += side.votes ?: 0
                    score.points += when (side.outcome) {
                        ContestOutcome.WON -> 1.0
                        ContestOutcome.DRAW -> 0.5
                        else -> 0.0
                    }
                }
        return scores.values.sortedWith(compareByDescending<Score> { it.points }.thenByDescending { it.votes })
    }
}
