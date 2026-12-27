package com.gnoemes.shikimori.presentation.presenter.contest.converter

import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.data.local.preference.SettingsSource
import com.gnoemes.shikimori.entity.common.domain.NamedEntry
import com.gnoemes.shikimori.entity.common.domain.Type
import com.gnoemes.shikimori.entity.common.presentation.DescriptionRow
import com.gnoemes.shikimori.entity.common.presentation.richtext.RichText
import com.gnoemes.shikimori.entity.contest.contestSample
import com.gnoemes.shikimori.entity.contest.domain.ContestDetails
import com.gnoemes.shikimori.entity.contest.domain.ContestOutcome
import com.gnoemes.shikimori.entity.contest.domain.ContestRound
import com.gnoemes.shikimori.entity.contest.domain.ContestRoundState
import com.gnoemes.shikimori.entity.contest.domain.ContestState
import com.gnoemes.shikimori.entity.contest.presentation.ContestContent
import com.gnoemes.shikimori.entity.contest.presentation.ContestDiscussion
import com.gnoemes.shikimori.entity.contest.presentation.ContestEmptyRow
import com.gnoemes.shikimori.entity.contest.presentation.ContestHeadRow
import com.gnoemes.shikimori.entity.contest.presentation.ContestMatchRow
import com.gnoemes.shikimori.entity.contest.presentation.ContestNoteRow
import com.gnoemes.shikimori.entity.contest.presentation.ContestPlaceRow
import com.gnoemes.shikimori.entity.contest.presentation.ContestRoundPart
import com.gnoemes.shikimori.entity.contest.presentation.ContestRoundRow
import com.gnoemes.shikimori.entity.contest.presentation.ContestSitePage
import com.gnoemes.shikimori.entity.contest.presentation.ContestTab
import com.gnoemes.shikimori.entity.contest.presentation.ContestTabsRow
import org.joda.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.lang.reflect.Proxy

/** The page of saved contests, and of 185 as it was, or could have been, before its end. */
class ContestPageConverterTest {

    private val today = LocalDate(2026, 10, 8)

    //only the names' setting is read: the original ones
    private val settings = Proxy.newProxyInstance(javaClass.classLoader, arrayOf(SettingsSource::class.java)) { _, method, _ ->
        when (method.returnType) {
            Boolean::class.javaPrimitiveType -> false
            else -> error("not used: ${method.name}")
        }
    } as SettingsSource

    private val converter = ContestPageConverter(settings)

    private fun content(contest: ContestDetails, tab: ContestTab? = converter.firstTab(contest, null),
                        part: ContestRoundPart = ContestRoundPart.MATCHES, unknown: Long? = null) =
            ContestContent(
                    contest,
                    RichText(emptyList()),
                    contest.memberIds.filterNot { it == unknown }.associateWith { NamedEntry(it, "Title $it", null, null, studio = "Studio") },
                    ContestDiscussion.Loaded(900),
                    tab,
                    part
            )

    private fun rows(content: ContestContent) = converter.convert(content, today)

    private inline fun <reified T> List<Any>.only(): T = filterIsInstance<T>().single()

    /** 185 while its third round goes on: two are over, and the pairs of the others are not drawn. */
    private fun running(): ContestDetails {
        val finished = contestSample(185)
        return finished.copy(
                contest = finished.contest.copy(state = ContestState.STARTED, finishedOn = null),
                rounds = finished.rounds.map { round ->
                    when {
                        round.number < 3 -> round
                        round.number == 3 -> round.copy(state = ContestRoundState.STARTED, matches = round.matches.map { match ->
                            match.copy(left = match.left?.copy(outcome = null, votes = null, percent = null),
                                    right = match.right?.copy(outcome = null, votes = null, percent = null))
                        })
                        else -> round.copy(state = ContestRoundState.CREATED, matches = round.matches.map { it.copy(left = null, right = null) })
                    }
                }
        )
    }

    private fun ContestDetails.round(key: String): ContestRound = rounds.single { it.key == key }

    @Test
    fun `a finished contest opens on its standings, without moves`() {
        val rows = rows(content(contestSample(185)))

        val tabs = rows.only<ContestTabsRow>().tabs
        assertEquals(listOf(ContestTab.Standings) + (1..8).map { ContestTab.Round("$it") }, tabs.map { it.tab })
        assertEquals(ContestTab.Standings, tabs.single { it.isChosen }.tab)
        assertTrue(tabs.all { it.isFinal && !it.isCurrent })

        assertNull(rows.only<ContestNoteRow>().afterRound)
        val places = rows.filterIsInstance<ContestPlaceRow>()
        assertEquals(32, places.size)
        assertTrue(places.all { it.move == 0 })
        assertEquals(ContestPlaceRow(1, 0, 57555, Type.ANIME, "Title 57555", null, 14688, "Studio", 8.0), places.first())
    }

    @Test
    fun `the head counts the members and the rounds`() {
        val head = rows(content(contestSample(185))).only<ContestHeadRow>()
        assertEquals(32, head.membersCount)
        assertEquals(8, head.roundsCount)
        assertNull(head.currentRound)
        assertNull(head.sitePage)

        assertEquals(ContestSitePage.GRID, rows(content(contestSample(39))).only<ContestHeadRow>().sitePage)
    }

    @Test
    fun `a contest that goes on opens on its current round, without numbers`() {
        val contest = running()
        val rows = rows(content(contest))

        assertEquals("3", rows.only<ContestHeadRow>().currentRound)
        val tabs = rows.only<ContestTabsRow>().tabs
        assertEquals(ContestTab.Round("3"), tabs.single { it.isChosen }.tab)
        assertEquals(ContestTab.Round("3"), tabs.single { it.isCurrent }.tab)
        assertFalse(tabs.first().isFinal)

        val round = rows.only<ContestRoundRow>()
        assertEquals(ContestRoundState.STARTED, round.state)
        assertNull(round.part)
        val matches = rows.filterIsInstance<ContestMatchRow>()
        assertEquals(16, matches.size)
        assertTrue(matches.all { it.left?.result == null && it.left?.outcome == null && !it.isDraw })
    }

    @Test
    fun `the rating of a contest that goes on is the one after its last finished round, with the moves`() {
        val contest = running()
        val rows = rows(content(contest, ContestTab.Standings))

        assertEquals("2", rows.only<ContestNoteRow>().afterRound)
        val places = contest.standingsAfter(contest.round("2"))
        assertEquals(places.map { it.memberId to it.move }, rows.filterIsInstance<ContestPlaceRow>().map { it.id to it.move })
        assertTrue(places.any { it.move != 0 })
    }

    @Test
    fun `a round without pairs waits for the one before it`() {
        val rows = rows(content(running(), ContestTab.Round("4")))

        assertEquals(ContestEmptyRow(R.string.contest_round_empty, "3"), rows.last())
        assertTrue(rows.none { it is ContestMatchRow })
    }

    @Test
    fun `a finished round has its matches or its rating`() {
        val contest = contestSample(185)

        val matches = rows(content(contest, ContestTab.Round("2")))
        assertEquals(ContestRoundPart.MATCHES, matches.only<ContestRoundRow>().part)
        assertEquals(16, matches.filterIsInstance<ContestMatchRow>().size)

        val rating = rows(content(contest, ContestTab.Round("2"), ContestRoundPart.RATING))
        assertEquals(ContestRoundPart.RATING, rating.only<ContestRoundRow>().part)
        assertTrue(rating.none { it is ContestMatchRow })
        assertEquals(contest.standingsAfter(contest.round("2")).map { it.move }, rating.filterIsInstance<ContestPlaceRow>().map { it.move })
    }

    @Test
    fun `an elimination contest opens on its final and has no rating`() {
        val contest = contestSample(39)
        val rows = rows(content(contest, part = ContestRoundPart.RATING))

        assertEquals(ContestTab.Round("6"), rows.only<ContestTabsRow>().tabs.single { it.isChosen }.tab)
        assertTrue(rows.only<ContestTabsRow>().tabs.none { it.tab == ContestTab.Standings })
        assertNull(rows.only<ContestRoundRow>().part)
        assertNull(rows.only<ContestRoundRow>().dates)
        assertEquals(1, rows.filterIsInstance<ContestMatchRow>().size)
    }

    @Test
    fun `a member without an opponent has won, with no numbers`() {
        val contest = contestSample(39)
        val alone = contest.rounds.flatMap { rows(content(contest, ContestTab.Round(it.key))).filterIsInstance<ContestMatchRow>() }
                .filter { it.left == null || it.right == null }

        assertTrue(alone.isNotEmpty())
        alone.map { it.left ?: it.right }.forEach {
            assertEquals(ContestOutcome.WON, it?.outcome)
            assertNull(it?.result)
        }
    }

    @Test
    fun `a draw is what the site calls one`() {
        val contest = contestSample(179)
        val matches = contest.rounds.flatMap { rows(content(contest, ContestTab.Round(it.key))).filterIsInstance<ContestMatchRow>() }

        val draws = matches.filter { it.isDraw }
        assertTrue(draws.isNotEmpty())
        assertTrue(draws.all { it.right?.outcome == ContestOutcome.DRAW })
        assertTrue(draws.any { it.left?.result?.votes != it.right?.result?.votes })
    }

    @Test
    fun `a member that the api does not know keeps its place without a name`() {
        val places = rows(content(contestSample(185), unknown = 57555)).filterIsInstance<ContestPlaceRow>()

        assertEquals(32, places.size)
        assertNull(places.first().name)
        assertEquals("Title 59192", places[1].name)
    }

    @Test
    fun `a link opens the round that it names`() {
        val contest = contestSample(185)

        assertEquals(ContestTab.Round("5"), converter.firstTab(contest, "5"))
        assertEquals(ContestTab.Standings, converter.firstTab(contest, "5a"))
        assertEquals(ContestTab.Standings, converter.firstTab(contest, null))
        assertEquals("2a", contest.round("2").copy(isAdditional = true).key)
    }

    @Test
    fun `before the start there are no rounds`() {
        val sample = contestSample(185)
        fun rowsIn(state: ContestState) = rows(content(sample.copy(
                contest = sample.contest.copy(state = state, startedOn = today.plusDays(20), finishedOn = null),
                rounds = emptyList()
        )))

        val proposing = rowsIn(ContestState.PROPOSING)
        assertEquals(ContestEmptyRow(R.string.contest_members_empty), proposing.last())
        assertEquals(ContestSitePage.CANDIDATES, proposing.only<ContestHeadRow>().sitePage)
        assertEquals(0, proposing.only<ContestHeadRow>().membersCount)
        assertTrue(proposing.none { it is ContestTabsRow || it is DescriptionRow })

        val draft = rowsIn(ContestState.CREATED)
        assertEquals(ContestEmptyRow(R.string.contest_draft_empty), draft.last())
        assertNull(draft.only<ContestHeadRow>().sitePage)
    }
}
