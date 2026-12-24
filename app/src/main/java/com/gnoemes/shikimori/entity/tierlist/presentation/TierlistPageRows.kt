package com.gnoemes.shikimori.entity.tierlist.presentation

import android.os.Parcelable
import androidx.annotation.ColorRes
import androidx.annotation.StringRes
import com.gnoemes.shikimori.entity.common.domain.Type
import com.gnoemes.shikimori.entity.common.presentation.AvatarTileViewModel
import com.gnoemes.shikimori.entity.common.presentation.richtext.RichText
import com.gnoemes.shikimori.entity.rates.domain.RateStatus
import com.gnoemes.shikimori.entity.topic.domain.TopicMarks
import com.gnoemes.shikimori.entity.topic.presentation.TopicVotesViewModel
import kotlinx.parcelize.Parcelize

/*
 * The rows of a tierlist's page (TierlistAdapter), next to its author's (TopicUserViewModel) and the shared ones of a page
 * made as one list.
 */

/** The parts of the page that load again by themselves, or have a button in their title. */
enum class TierlistBlock {
    DESCRIPTION,
    BOARD,
    RESULTS,
    FILLERS
}

/** The whole page until it loads. */
object TierlistSkeletonRow

/** The tags, the name, the facts and the buttons. */
data class TierlistHeadRow(
        val marks: TopicMarks,
        val name: String,
        val votes: TopicVotesViewModel,
        val entriesCount: Int,
        /** «изменён 3 дек., 00:22»; null when it was never edited. */
        val edited: String?,
        /** Null when the topic did not load. */
        val commentsCount: Long?,
        /** Only a signed-in user can vote on the site. */
        val canRate: Boolean
)

data class TierlistDescriptionRow(val text: RichText)

/** «Ваш» and «Автора», under the title of the board; [shown]: whose it is now. */
data class BoardSwitchRow(val shown: BoardOwner)

/** In the place of the board while another one loads. */
object BoardSkeletonRow

/** What a guest reads over the board. */
data class TierlistGuestRow(@StringRes val text: Int)

/** The board's user has not filled it. */
object TierlistNotFilledRow

/** A poster of a tierlist. */
data class TierlistTile(
        val id: Long,
        val type: Type,
        /** Null when the api does not know it. */
        val name: String?,
        val posterUrl: String?,
        /** The signed-in user's own; none on characters and people. */
        val status: RateStatus?
)

/** One tier of the board, whole: the screen cuts it into [TierLineRow]s. */
data class TierRow(val tier: TierViewModel, val tiles: List<TierlistTile>)

data class TierViewModel(val key: String, val name: String, @ColorRes val color: Int)

/** «Не распределено», whole: the screen cuts it into [PoolLineRow]s. Not [isOpen]: only its start. */
data class PoolRow(val tiles: List<TierlistTile>, val isOpen: Boolean)

/** A line of a tier's tiles. */
data class TierLineRow(
        val tier: TierViewModel,
        val index: Int,
        val tiles: List<TierlistTile>,
        /** How many lines the tier has. */
        val count: Int,
        val isInFirstTier: Boolean,
        val isInLastTier: Boolean
) {
    val isFirst: Boolean get() = index == 0
    val isLast: Boolean get() = index == count - 1
}

data class PoolLineRow(val index: Int, val tiles: List<TierlistTile>)

/** A row of «Топ участников»: an entry, and how many users have put it in each tier. */
@Parcelize
data class TierlistResultRow(
        val id: Long,
        val type: Type,
        /** Null when the api does not know it. */
        val name: String?,
        val posterUrl: String?,
        val counts: List<TierCountViewModel>
) : Parcelable

/** [key] gives the colour, [tier] is the tier's name. */
@Parcelize
data class TierCountViewModel(val key: String, val tier: String, val count: Int) : Parcelable

/** Some of those who have filled the tierlist, in one line. */
data class TierlistFillersRow(val users: List<AvatarTileViewModel>)

/** «Показать все (49)», or «Свернуть» when all of them are shown. */
data class PoolButtonRow(val count: Int, val isOpen: Boolean)
