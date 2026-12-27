package com.gnoemes.shikimori.data.repository.contest.converter

import com.gnoemes.shikimori.entity.contest.contestSample
import com.gnoemes.shikimori.entity.contest.data.ContestQueryResponse
import com.gnoemes.shikimori.entity.contest.domain.ContestMatch
import com.gnoemes.shikimori.entity.contest.domain.ContestMemberType
import com.gnoemes.shikimori.entity.contest.domain.ContestOutcome
import com.gnoemes.shikimori.entity.contest.domain.ContestRoundState
import com.gnoemes.shikimori.entity.contest.domain.ContestSide
import com.gnoemes.shikimori.entity.contest.domain.ContestState
import com.gnoemes.shikimori.entity.contest.domain.ContestSystem
import com.google.gson.Gson
import org.joda.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ContestResponseConverterTest {

    private fun match(json: String): ContestMatch {
        val answer = """{"data":{"contests":[{"id":"1","name":"","rounds":[{"id":"1","number":1,"name":"","isAdditional":false,"matches":[$json]}]}]}}"""
        val contest = Gson().fromJson(answer, ContestQueryResponse::class.java).data!!.getValue("contests").single()
        return ContestResponseConverter().convertDetails(contest).rounds.single().matches.single()
    }

    @Test
    fun `a contest is read whole`() {
        val details = contestSample(183)

        with(details.contest) {
            assertEquals(183, id)
            assertEquals(ContestState.FINISHED, state)
            assertEquals(ContestSystem.SWISS, system)
            assertEquals(ContestMemberType.CHARACTER, memberType)
            assertEquals(LocalDate(2026, 4, 20), startedOn)
            assertEquals(LocalDate(2026, 5, 30), finishedOn)
        }
        assertEquals(10, details.rounds.size)
        assertEquals("Раунд № 10", details.rounds.last().name)
        assertTrue(details.rounds.all { it.state == ContestRoundState.FINISHED && it.matches.size == 33 })
        assertEquals(66, details.memberIds.size)
    }

    @Test
    fun `the winner is the one the site names, and the percents make 100`() {
        val match = match("""{"id":"1","state":"finished","leftId":7,"rightId":8,"leftVotes":2,"rightVotes":1,"winnerId":7}""")

        assertEquals(ContestSide(7, ContestOutcome.WON, 2, 67), match.left)
        assertEquals(ContestSide(8, ContestOutcome.LOST, 1, 33), match.right)
    }

    @Test
    fun `a draw can have more votes on one side, and a winner as many as the loser`() {
        val matches = contestSample(179).rounds.flatMap { it.matches }

        val draw = matches.single { it.left?.votes == 946 && it.right?.votes == 945 }
        assertEquals(listOf(ContestOutcome.DRAW, ContestOutcome.DRAW), listOf(draw.left?.outcome, draw.right?.outcome))
        assertEquals(3, matches.count { it.left?.outcome == ContestOutcome.DRAW })

        val equal = matches.single { it.left?.votes == 893 && it.right?.votes == 893 }
        assertEquals(setOf(ContestOutcome.WON, ContestOutcome.LOST), setOf(equal.left?.outcome, equal.right?.outcome))
        assertEquals(listOf(50, 50), listOf(equal.left?.percent, equal.right?.percent))
    }

    @Test
    fun `a match with no opponent is won and has no percent`() {
        val byes = contestSample(39).rounds.flatMap { it.matches }.filter { it.right == null }

        assertTrue(byes.isNotEmpty())
        assertTrue(byes.all { it.left?.outcome == ContestOutcome.WON && it.left?.percent == null })
    }

    @Test
    fun `a match that goes on has neither an outcome nor votes`() {
        val match = match("""{"id":"1","state":"started","leftId":7,"rightId":8,"leftVotes":null,"rightVotes":null,"winnerId":null}""")

        assertEquals(ContestSide(7, null, null, null), match.left)
        assertEquals(ContestSide(8, null, null, null), match.right)
    }

    @Test
    fun `a match whose pair is not drawn yet has no sides`() {
        val match = match("""{"id":"1","state":"created","leftId":null,"rightId":null,"leftVotes":null,"rightVotes":null,"winnerId":null}""")

        assertNull(match.left)
        assertNull(match.right)
    }

    @Test
    fun `a match without votes has no percent of them`() {
        val match = match("""{"id":"1","state":"finished","leftId":7,"rightId":8,"leftVotes":0,"rightVotes":0,"winnerId":null}""")

        assertEquals(listOf(0, 0), listOf(match.left?.percent, match.right?.percent))
    }
}
