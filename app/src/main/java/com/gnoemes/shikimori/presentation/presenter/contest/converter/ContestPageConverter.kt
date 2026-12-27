package com.gnoemes.shikimori.presentation.presenter.contest.converter

import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.data.local.preference.SettingsSource
import com.gnoemes.shikimori.data.local.preference.titleName
import com.gnoemes.shikimori.entity.common.domain.NamedEntry
import com.gnoemes.shikimori.entity.common.domain.Type
import com.gnoemes.shikimori.entity.common.presentation.DescriptionRow
import com.gnoemes.shikimori.entity.common.presentation.ListDividerItem
import com.gnoemes.shikimori.entity.contest.domain.ContestDetails
import com.gnoemes.shikimori.entity.contest.domain.ContestMatch
import com.gnoemes.shikimori.entity.contest.domain.ContestRound
import com.gnoemes.shikimori.entity.contest.domain.ContestSide
import com.gnoemes.shikimori.entity.contest.domain.ContestState
import com.gnoemes.shikimori.entity.contest.domain.ContestSystem
import com.gnoemes.shikimori.entity.contest.presentation.ContestContent
import com.gnoemes.shikimori.entity.contest.presentation.ContestEmptyRow
import com.gnoemes.shikimori.entity.contest.presentation.ContestHeadRow
import com.gnoemes.shikimori.entity.contest.presentation.ContestMatchRow
import com.gnoemes.shikimori.entity.contest.presentation.ContestNoteRow
import com.gnoemes.shikimori.entity.contest.presentation.ContestPlaceRow
import com.gnoemes.shikimori.entity.contest.presentation.ContestRoundPart
import com.gnoemes.shikimori.entity.contest.presentation.ContestRoundRow
import com.gnoemes.shikimori.entity.contest.presentation.ContestSideResult
import com.gnoemes.shikimori.entity.contest.presentation.ContestSideViewModel
import com.gnoemes.shikimori.entity.contest.presentation.ContestSitePage
import com.gnoemes.shikimori.entity.contest.presentation.ContestTab
import com.gnoemes.shikimori.entity.contest.presentation.ContestTabViewModel
import com.gnoemes.shikimori.entity.contest.presentation.ContestTabsRow
import org.joda.time.LocalDate
import javax.inject.Inject

/** The rows of a contest's page, in reading order. */
class ContestPageConverter @Inject constructor(
        private val settings: SettingsSource
) {

    /** None before the contest starts: its rounds are made then. */
    fun tabsOf(contest: ContestDetails): List<ContestTab> {
        if (contest.contest.state == ContestState.CREATED || contest.contest.state == ContestState.PROPOSING) return emptyList()

        val standings = ContestTab.Standings.takeIf { contest.rounds.any(contest::hasStandingsAfter) }
        return listOfNotNull(standings) + contest.rounds.map { ContestTab.Round(it.key) }
    }

    /**
     * What the page opens on: the round that its address names ([linkedRound]), the round that is voted on now, the standings of
     * a finished contest, or else its last finished round, which is the final.
     */
    fun firstTab(contest: ContestDetails, linkedRound: String?): ContestTab? {
        val tabs = tabsOf(contest)
        val linked = linkedRound?.let { ContestTab.Round(it) }?.takeIf { it in tabs }
        val round = contest.currentRound ?: contest.lastFinishedRound
        return when {
            linked != null -> linked
            contest.contest.state == ContestState.FINISHED && ContestTab.Standings in tabs -> ContestTab.Standings
            else -> round?.let { ContestTab.Round(it.key) }?.takeIf { it in tabs } ?: tabs.firstOrNull()
        }
    }

    fun convert(content: ContestContent, today: LocalDate): List<Any> =
            listOfNotNull(
                    convertHead(content, today),
                    DescriptionRow(content.description).takeUnless { content.description.isEmpty },
                    ListDividerItem
            ) + convertTab(content)

    private fun convertHead(content: ContestContent, today: LocalDate): ContestHeadRow = with(content.contest) {
        ContestHeadRow(
                contest,
                contest.group(today),
                currentRound?.key,
                rounds.lastOrNull()?.number,
                memberIds.size,
                rounds.size,
                content.discussion,
                when {
                    contest.state == ContestState.PROPOSING -> ContestSitePage.CANDIDATES
                    contest.state == ContestState.CREATED -> null
                    contest.system == ContestSystem.DOUBLE_ELIMINATION || contest.system == ContestSystem.PLAY_OFF -> ContestSitePage.GRID
                    else -> null
                }
        )
    }

    private fun convertTab(content: ContestContent): List<Any> {
        val contest = content.contest
        return when (val tab = content.tab) {
            null -> listOf(ContestEmptyRow(
                    if (contest.contest.state == ContestState.CREATED) R.string.contest_draft_empty else R.string.contest_members_empty))
            is ContestTab.Standings -> listOf(convertTabs(content)) + convertStandings(content)
            is ContestTab.Round -> listOf(convertTabs(content)) + convertRound(contest.rounds.first { it.key == tab.key }, content)
        }
    }

    private fun convertTabs(content: ContestContent): ContestTabsRow {
        val contest = content.contest
        val current = contest.currentRound?.key
        return ContestTabsRow(tabsOf(contest).map {
            ContestTabViewModel(
                    it,
                    isChosen = it == content.tab,
                    isCurrent = current != null && it == ContestTab.Round(current),
                    isFinal = contest.contest.state == ContestState.FINISHED
            )
        })
    }

    private fun convertStandings(content: ContestContent): List<Any> {
        val last = content.contest.lastFinishedRound ?: return emptyList()
        val isFinal = content.contest.contest.state == ContestState.FINISHED
        //the site has the moves only while the contest goes on
        return listOf(ContestNoteRow(last.key.takeUnless { isFinal })) + convertPlaces(last, content, withMoves = !isFinal)
    }

    private fun convertRound(round: ContestRound, content: ContestContent): List<Any> {
        val contest = content.contest
        val part = content.part.takeIf { contest.hasStandingsAfter(round) }
        val header = ContestRoundRow(round.name, contest.datesOf(round), round.state, part)
        if (part == ContestRoundPart.RATING) return listOf(header) + convertPlaces(round, content, withMoves = true)

        //the pairs of a round are drawn when the round before it ends
        val matches = round.matches.filter { it.left != null || it.right != null }
        if (matches.isEmpty()) {
            val before = contest.rounds.getOrNull(contest.rounds.indexOf(round) - 1)
            return listOf(header, before?.let { ContestEmptyRow(R.string.contest_round_empty, it.key) } ?: ContestEmptyRow(R.string.contest_members_empty))
        }
        return listOf(header) + matches.map { convertMatch(it, content) }
    }

    private fun convertPlaces(round: ContestRound, content: ContestContent, withMoves: Boolean): List<ContestPlaceRow> =
            content.contest.standingsAfter(round).map {
                val member = content.members[it.memberId]
                ContestPlaceRow(
                        it.place,
                        if (withMoves) it.move else 0,
                        it.memberId,
                        content.type,
                        member?.shownName,
                        member?.posterUrl,
                        it.votes,
                        member?.studio,
                        it.points
                )
            }

    private fun convertMatch(match: ContestMatch, content: ContestContent) =
            ContestMatchRow(match.id, match.left?.let { convertSide(it, content) }, match.right?.let { convertSide(it, content) })

    private fun convertSide(side: ContestSide, content: ContestContent): ContestSideViewModel {
        val member = content.members[side.memberId]
        return ContestSideViewModel(
                side.memberId,
                content.type,
                member?.shownName,
                member?.posterUrl,
                side.outcome,
                if (side.votes != null && side.percent != null) ContestSideResult(side.votes, side.percent) else null,
                member?.kind,
                member?.year,
                member?.name?.takeIf { content.type == Type.CHARACTER && it != member.shownName }
        )
    }

    private val NamedEntry.shownName: String
        get() = settings.titleName(name, nameRu)

    //the members are loaded by it, so it is known
    private val ContestContent.type: Type
        get() = checkNotNull(contest.contest.memberType).type
}
