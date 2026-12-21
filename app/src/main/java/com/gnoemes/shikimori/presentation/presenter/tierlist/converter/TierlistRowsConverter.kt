package com.gnoemes.shikimori.presentation.presenter.tierlist.converter

import androidx.annotation.StringRes
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.data.local.preference.SettingsSource
import com.gnoemes.shikimori.data.local.preference.titleName
import com.gnoemes.shikimori.entity.common.domain.Type
import com.gnoemes.shikimori.entity.common.presentation.AvatarTileViewModel
import com.gnoemes.shikimori.entity.common.presentation.BlockErrorRow
import com.gnoemes.shikimori.entity.common.presentation.BlockHeaderRow
import com.gnoemes.shikimori.entity.common.presentation.BlockSiteButton
import com.gnoemes.shikimori.entity.tierlist.domain.Tierlist
import com.gnoemes.shikimori.entity.tierlist.domain.TierlistEntry
import com.gnoemes.shikimori.entity.tierlist.presentation.BoardOwner
import com.gnoemes.shikimori.entity.tierlist.presentation.BoardSkeletonRow
import com.gnoemes.shikimori.entity.tierlist.presentation.BoardSwitchRow
import com.gnoemes.shikimori.entity.tierlist.presentation.PoolRow
import com.gnoemes.shikimori.entity.tierlist.presentation.TierCountViewModel
import com.gnoemes.shikimori.entity.tierlist.presentation.TierRow
import com.gnoemes.shikimori.entity.tierlist.presentation.TierViewModel
import com.gnoemes.shikimori.entity.tierlist.presentation.TierlistBlock
import com.gnoemes.shikimori.entity.tierlist.presentation.TierlistContent
import com.gnoemes.shikimori.entity.tierlist.presentation.TierlistDescriptionRow
import com.gnoemes.shikimori.entity.tierlist.presentation.TierlistFillersRow
import com.gnoemes.shikimori.entity.tierlist.presentation.TierlistGuestRow
import com.gnoemes.shikimori.entity.tierlist.presentation.TierlistHeadRow
import com.gnoemes.shikimori.entity.tierlist.presentation.TierlistNotFilledRow
import com.gnoemes.shikimori.entity.tierlist.presentation.TierlistResultRow
import com.gnoemes.shikimori.entity.tierlist.presentation.TierlistTile
import com.gnoemes.shikimori.entity.tierlist.presentation.TierlistTopicViewModel
import com.gnoemes.shikimori.entity.topic.domain.Topic
import com.gnoemes.shikimori.entity.topic.presentation.TopicUserViewModel
import com.gnoemes.shikimori.entity.topic.presentation.TopicVotesViewModel
import com.gnoemes.shikimori.presentation.presenter.common.converter.HtmlContentParser
import com.gnoemes.shikimori.utils.date.DateTimeConverter
import com.gnoemes.shikimori.utils.tierColorRes
import javax.inject.Inject

/** The rows of a tierlist's page, in reading order. */
class TierlistRowsConverter @Inject constructor(
        private val parser: HtmlContentParser,
        private val settings: SettingsSource,
        private val dateTimeConverter: DateTimeConverter
) {

    /** Reads the description's HTML: off the main thread. */
    fun convertTopic(topic: Topic): TierlistTopicViewModel = TierlistTopicViewModel(
            TopicUserViewModel(topic.user, dateTimeConverter.convertDayMonthTime(topic.dateCreated), tag = null, tagColor = null),
            parser.parse(topic.descriptionHtml, topic.url),
            topic.commentsCount
    )

    fun convert(content: TierlistContent): List<Any> = listOfNotNull(
            content.topic?.author,
            convertHead(content),
            convertDescription(content),
            convertBoardHeader(content),
            BoardSwitchRow(content.owner).takeIf { content.hasSwitch },
            convertGuestLine(content)
    ) + convertBoard(content) + convertResultsBlock(content) + convertFillersBlock(content.tierlist)

    private fun convertHead(content: TierlistContent): TierlistHeadRow = with(content.tierlist) {
        TierlistHeadRow(
                name,
                TopicVotesViewModel(votesFor, votesAgainst),
                entriesCount,
                editedAt?.let(dateTimeConverter::convertDayMonthTime),
                content.topic?.commentsCount,
                canRate = !content.isGuest
        )
    }

    private fun convertDescription(content: TierlistContent): Any? = when {
        content.topic == null -> BlockErrorRow(TierlistBlock.DESCRIPTION, R.string.tierlist_description_failed)
        content.topic.description.isEmpty -> null
        else -> TierlistDescriptionRow(content.topic.description)
    }

    private fun convertBoardHeader(content: TierlistContent): BlockHeaderRow<TierlistBlock> = when (content.owner) {
        BoardOwner.ME -> BlockHeaderRow(R.string.tierlist_board_mine, site = content.board?.let {
            BlockSiteButton(TierlistBlock.BOARD, if (it.isFilled) R.string.tierlist_change else R.string.tierlist_fill)
        })
        BoardOwner.AUTHOR -> BlockHeaderRow(R.string.tierlist_board_author)
        BoardOwner.OTHER -> BlockHeaderRow(R.string.tierlist_board_user, name = content.tierlist.nickname)
    }

    private fun convertGuestLine(content: TierlistContent): TierlistGuestRow? = when {
        !content.isGuest -> null
        content.owner == BoardOwner.AUTHOR -> TierlistGuestRow(R.string.tierlist_guest_author)
        else -> TierlistGuestRow(R.string.tierlist_guest_user)
    }

    //the user's own is shown empty too: it is the one to fill
    private fun convertBoard(content: TierlistContent): List<Any> {
        val board = content.board
        return when {
            board == null && content.hasBoardFailed -> listOf(BlockErrorRow(TierlistBlock.BOARD, R.string.tierlist_board_failed))
            board == null -> listOf(BoardSkeletonRow)
            !board.isFilled && content.owner != BoardOwner.ME -> listOf(TierlistNotFilledRow)
            content.entries == null -> listOf(BlockErrorRow(TierlistBlock.BOARD, board.type.failedRes))
            else -> convertTiers(board, content, content.entries) + convertPool(board, content, content.entries)
        }
    }

    private fun convertTiers(board: Tierlist, content: TierlistContent, entries: Map<Long, TierlistEntry>): List<Any> =
            board.tiers.map { TierRow(TierViewModel(it.key, it.name, tierColorRes(it.key)), convertTiles(it.entries, content, entries)) }

    private fun convertPool(board: Tierlist, content: TierlistContent, entries: Map<Long, TierlistEntry>): List<Any> =
            if (board.pool.isEmpty()) emptyList()
            else listOf(
                    BlockHeaderRow<TierlistBlock>(R.string.tierlist_pool, count = board.pool.size),
                    PoolRow(convertTiles(board.pool, content, entries), content.isPoolOpen)
            )

    private fun convertTiles(ids: List<Long>, content: TierlistContent, entries: Map<Long, TierlistEntry>): List<TierlistTile> =
            ids.map { id ->
                val entry = entries[id]
                TierlistTile(
                        id,
                        content.tierlist.type,
                        entry?.let { settings.titleName(it.name, it.nameRu) },
                        entry?.posterUrl,
                        content.statuses[id]
                )
            }

    //none before anyone fills the tierlist
    private fun convertResultsBlock(content: TierlistContent): List<Any> {
        if (content.tierlist.results.isEmpty()) return emptyList()
        if (content.entries == null) return listOf(
                BlockHeaderRow<TierlistBlock>(R.string.tierlist_results),
                BlockErrorRow(TierlistBlock.RESULTS, R.string.tierlist_results_failed)
        )
        val results = convertResults(content.tierlist, content.entries)
        val header = BlockHeaderRow(R.string.tierlist_results, opens = TierlistBlock.RESULTS.takeIf { results.size > SHOWN_RESULTS }, count = results.size)
        return listOf(header) + results.take(SHOWN_RESULTS)
    }

    /** All the rows of «Топ участников»: the page shows only the first of them. */
    fun convertResults(tierlist: Tierlist, entries: Map<Long, TierlistEntry>): List<TierlistResultRow> {
        val tiers = tierlist.tiers.associate { it.key to it.name }
        return tierlist.results.map { result ->
            val entry = entries[result.id]
            TierlistResultRow(
                    result.id,
                    tierlist.type,
                    entry?.let { settings.titleName(it.name, it.nameRu) },
                    entry?.posterUrl,
                    result.counts.map { (key, count) -> TierCountViewModel(key, tiers[key] ?: key, count) }
            )
        }
    }

    private fun convertFillersBlock(tierlist: Tierlist): List<Any> {
        if (tierlist.fillers.isEmpty()) return emptyList()
        val hasMore = tierlist.fillersCount > tierlist.fillers.size
        return listOf(
                BlockHeaderRow(R.string.tierlist_fillers, opens = TierlistBlock.FILLERS.takeIf { hasMore }, count = tierlist.fillersCount),
                TierlistFillersRow(tierlist.fillers.map { AvatarTileViewModel(it.id, it.nickname, it.avatarUrl) })
        )
    }

    @get:StringRes
    private val Type.failedRes: Int
        get() = when (this) {
            Type.CHARACTER -> R.string.tierlist_characters_failed
            Type.PERSON -> R.string.tierlist_people_failed
            else -> R.string.tierlist_titles_failed
        }

    private companion object {
        const val SHOWN_RESULTS = 7
    }
}
