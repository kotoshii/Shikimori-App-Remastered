package com.gnoemes.shikimori.entity.contest.domain

import com.gnoemes.shikimori.entity.contest.contestSample
import org.joda.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** The standings and the dates against what the site itself shows. */
class ContestDetailsTest {

    private fun ContestDetails.top(count: Int) = standingsAfter(rounds.last()).take(count).map { it.memberId }

    //the winners in the site's topic about the end of 185, and the places on the pages of the other two
    @Test
    fun `the standings of a finished contest are the site's places`() {
        assertEquals(listOf<Long>(57555, 59192, 58125, 48896, 59897, 58919, 59848, 59408, 60020, 60610, 54740, 56196, 52742, 57647, 52107,
                        59419), contestSample(185).top(16))
        assertEquals(listOf<Long>(60543, 59986, 53065, 59062, 58390, 59130, 58811, 59619, 60489, 59845, 59177, 61322, 57433, 59459, 59205,
                        60732, 59207, 59095, 60523, 60326, 60951, 56907, 59402, 60562, 60315, 56693, 60285, 49818, 57907, 59791,
                        52293, 57969), contestSample(179).top(32))
        assertEquals(listOf<Long>(13020, 73935, 117221, 10138, 128909, 116281, 127764, 125056, 118735, 148984, 146735, 144581, 118733, 109931,
                        73979, 109929, 141573, 143185, 112891, 90291, 75216, 12055, 79995, 138553, 136685, 144582, 131549, 153843,
                        148622, 81853, 118489, 122209), contestSample(183).top(32))
    }

    @Test
    fun `everyone has a place, with the points of all the matches`() {
        val contest = contestSample(179)
        val places = contest.standingsAfter(contest.rounds.last())

        assertEquals((1..68).toList(), places.map { it.place })
        //one point for a match, and a draw shares it
        assertEquals(10 * 34.0, places.sumOf { it.points }, 0.0)
        assertTrue(places.any { it.points % 1 == 0.5 })
    }

    @Test
    fun `the rating after a round moves as the site's`() {
        val contest = contestSample(183)
        SITE_RATING.forEach { (number, site) ->
            val round = contest.rounds.single { it.number == number }
            val before = contest.standingsAfter(contest.rounds.single { it.number == number - 1 }).associateBy { it.memberId }
            val places = contest.standingsAfter(round).take(site.size)

            assertEquals(site.map { it.first }, places.map { it.memberId })
            //the site lists the upper half, and one who was below it has no mark there
            places.zip(site).forEach { (place, siteMove) ->
                val expected = if (before.getValue(place.memberId).place > site.size) 0 else place.move
                assertEquals("round $number, ${place.memberId}", siteMove.second, expected)
            }
        }
    }

    @Test
    fun `nobody has moved after the first round`() {
        val contest = contestSample(183)

        assertTrue(contest.standingsAfter(contest.rounds.first()).all { it.move == 0 })
    }

    @Test
    fun `the rounds of a swiss contest have the site's dates`() {
        with(contestSample(183)) {
            assertEquals(LocalDate(2026, 4, 20)..LocalDate(2026, 4, 23), datesOf(rounds[0]))
            assertEquals(LocalDate(2026, 4, 24)..LocalDate(2026, 4, 27), datesOf(rounds[1]))
            assertEquals(LocalDate(2026, 5, 26)..LocalDate(2026, 5, 29), datesOf(rounds[9]))
        }
        with(contestSample(185)) {
            assertEquals(LocalDate(2026, 10, 4)..LocalDate(2026, 10, 5), datesOf(rounds[0]))
            assertEquals(LocalDate(2026, 10, 18)..LocalDate(2026, 10, 19), datesOf(rounds[7]))
        }
    }

    @Test
    fun `a match that would be alone on the last day of a round joins the day before`() {
        val contest = contestSample(185)
        val round = contest.rounds[7]

        assertEquals(contest.datesOf(round), contest.copy(matchesPerRound = 15).datesOf(round))
    }

    @Test
    fun `a running contest has the dates too, and one that took longer than planned has none`() {
        val contest = contestSample(185)
        val round = contest.rounds[1]

        assertEquals(contest.datesOf(round), contest.copy(contest = contest.contest.copy(finishedOn = null)).datesOf(round))
        assertNull(contest.copy(contest = contest.contest.copy(finishedOn = LocalDate(2026, 10, 23))).datesOf(round))
    }

    @Test
    fun `only a swiss contest has the dates of its rounds`() {
        with(contestSample(39)) { assertNull(datesOf(rounds.first())) }
    }

    private companion object {
        /** The site's «Рейтинг» of contest 183 after three of its rounds: who, and how far they moved. */
        val SITE_RATING: Map<Int, List<Pair<Long, Int>>> = mapOf(
                2 to listOf<Pair<Long, Int>>(
                        148984L to 0, 73935L to 2, 13020L to 4, 136685L to 7, 118733L to 3, 10138L to 4, 109929L to 14, 122209L to 5,
                        116281L to 11, 81853L to 5, 144582L to 7, 148622L to 17, 131549L to 11, 117909L to 12, 75216L to 12, 138553L to 15,
                        117221L to -14, 118735L to 0, 146735L to -17, 109931L to -15, 141573L to -15, 128909L to 0, 144581L to -14,
                        118777L to -10, 73979L to 0, 80491L to 0, 98737L to -15, 118489L to -11, 13045L to 0, 127764L to -7, 116323L to -15,
                        134463L to -7, 153843L to -14
                ),
                9 to listOf<Pair<Long, Int>>(
                        13020L to 0, 73935L to 0, 117221L to 1, 118735L to 4, 148984L to -2, 10138L to 3, 144581L to 3, 109929L to 5,
                        128909L to -4, 73979L to 4, 116281L to -5, 143185L to 4, 127764L to -6, 125056L to 4, 12055L to 8, 79995L to 5,
                        146735L to 8, 118733L to -7, 109931L to -7, 141573L to 8, 144582L to 8, 131549L to -7, 148622L to -6, 118489L to 8,
                        112891L to 8, 96643L to -7, 90291L to -7, 71933L to 0, 75216L to -7, 12659L to 0, 173685L to 0, 138553L to -8,
                        136685L to -7
                ),
                10 to listOf<Pair<Long, Int>>(
                        13020L to 0, 73935L to 0, 117221L to 0, 10138L to 2, 128909L to 4, 116281L to 5, 127764L to 6, 125056L to 6,
                        118735L to -5, 148984L to -5, 146735L to 6, 144581L to -5, 118733L to 5, 109931L to 5, 73979L to -5, 109929L to -8,
                        141573L to 3, 143185L to -6, 112891L to 6, 90291L to 7, 75216L to 8, 12055L to -7, 79995L to -7, 138553L to 8,
                        136685L to 8, 144582L to -5, 131549L to -5, 153843L to 0, 148622L to -6, 81853L to 0, 118489L to -7, 122209L to 0,
                        117909L to 0
                )
        )
    }
}
