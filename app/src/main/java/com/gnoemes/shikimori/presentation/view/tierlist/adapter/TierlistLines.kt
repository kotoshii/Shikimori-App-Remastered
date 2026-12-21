package com.gnoemes.shikimori.presentation.view.tierlist.adapter

import com.gnoemes.shikimori.entity.tierlist.presentation.PoolButtonRow
import com.gnoemes.shikimori.entity.tierlist.presentation.PoolLineRow
import com.gnoemes.shikimori.entity.tierlist.presentation.PoolRow
import com.gnoemes.shikimori.entity.tierlist.presentation.TierLineRow
import com.gnoemes.shikimori.entity.tierlist.presentation.TierRow

/**
 * Cuts the page's tiers and its pool into lines as long as the screen lets them be, one row of the list each: a tierlist can
 * have hundreds of posters, and only the lines on screen are built.
 */
class TierlistLines(private val tierColumns: Int, private val poolColumns: Int) {

    fun cut(rows: List<Any>): List<Any> {
        val tiers = rows.filterIsInstance<TierRow>()
        return rows.flatMap { row ->
            when (row) {
                is TierRow -> cutTier(row, row === tiers.first(), row === tiers.last())
                is PoolRow -> cutPool(row)
                else -> listOf(row)
            }
        }
    }

    //a tier without posters is a line too
    private fun cutTier(row: TierRow, isFirst: Boolean, isLast: Boolean): List<TierLineRow> {
        val lines = row.tiles.chunked(tierColumns).ifEmpty { listOf(emptyList()) }
        return lines.mapIndexed { index, tiles -> TierLineRow(row.tier, index, tiles, lines.size, isFirst, isLast) }
    }

    private fun cutPool(row: PoolRow): List<Any> {
        val lines = row.tiles.chunked(poolColumns).mapIndexed { index, tiles -> PoolLineRow(index, tiles) }
        if (lines.size <= CLOSED_POOL_LINES) return lines
        return (if (row.isOpen) lines else lines.take(CLOSED_POOL_LINES)) + PoolButtonRow(row.tiles.size, row.isOpen)
    }

    companion object {
        private const val CLOSED_POOL_LINES = 2

        const val TILE_DP = 48

        /** The gaps between a tier's tiles and between the pool's. */
        const val TIER_GAP_DP = 4
        const val POOL_GAP_DP = 8

        //beside a tier's tiles: 8 dp to the edges of the screen, the board's ring, the tier's name, the paddings
        private const val BESIDE_TIER_DP = 2 * 8 + 2 * 1 + 76 + 2 * 4
        private const val BESIDE_POOL_DP = 2 * 16

        fun of(screenWidthDp: Int) = TierlistLines(
                columns(screenWidthDp - BESIDE_TIER_DP, TIER_GAP_DP),
                columns(screenWidthDp - BESIDE_POOL_DP, POOL_GAP_DP)
        )

        private fun columns(widthDp: Int, gapDp: Int): Int = ((widthDp + gapDp) / (TILE_DP + gapDp)).coerceAtLeast(1)
    }
}
