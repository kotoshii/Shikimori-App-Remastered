package com.gnoemes.shikimori.presentation.view.tierlist.adapter

import com.gnoemes.shikimori.entity.common.domain.Type
import com.gnoemes.shikimori.entity.tierlist.presentation.PoolButtonRow
import com.gnoemes.shikimori.entity.tierlist.presentation.PoolLineRow
import com.gnoemes.shikimori.entity.tierlist.presentation.PoolRow
import com.gnoemes.shikimori.entity.tierlist.presentation.TierLineRow
import com.gnoemes.shikimori.entity.tierlist.presentation.TierRow
import com.gnoemes.shikimori.entity.tierlist.presentation.TierViewModel
import com.gnoemes.shikimori.entity.tierlist.presentation.TierlistTile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TierlistLinesTest {

    private fun tiles(count: Int) = (1L..count).map { TierlistTile(it, Type.ANIME, "$it", null, null) }

    private fun tier(key: String, count: Int) = TierRow(TierViewModel(key, key, 0), tiles(count))

    @Test
    fun `a phone 360 dp wide has 5 posters in a tier's line and 6 in the pool's`() {
        val rows = TierlistLines.of(360).cut(listOf(tier("s", 9), PoolRow(tiles(49), isOpen = false)))

        assertEquals(listOf(5, 4), rows.filterIsInstance<TierLineRow>().map { it.tiles.size })
        assertEquals(listOf(6, 6), rows.filterIsInstance<PoolLineRow>().map { it.tiles.size })
    }

    @Test
    fun `the lines know their place in the tier and in the board`() {
        val lines = TierlistLines(5, 6).cut(listOf("header", tier("s", 9), tier("a", 0), tier("b", 3))).drop(1).map { it as TierLineRow }

        assertEquals(listOf("s", "s", "a", "b"), lines.map { it.tier.key })
        assertEquals(listOf(true, false, true, true), lines.map { it.isFirst })
        assertEquals(listOf(false, true, true, true), lines.map { it.isLast })
        assertEquals(listOf(true, true, false, false), lines.map { it.isInFirstTier })
        assertEquals(listOf(false, false, false, true), lines.map { it.isInLastTier })
        assertTrue(lines[2].tiles.isEmpty())
    }

    @Test
    fun `the pool shows two lines and a button until it is opened`() {
        val closed = TierlistLines(5, 6).cut(listOf(PoolRow(tiles(13), isOpen = false)))
        assertEquals(listOf(0, 1), closed.filterIsInstance<PoolLineRow>().map { it.index })
        assertEquals(PoolButtonRow(13, isOpen = false), closed.last())

        val open = TierlistLines(5, 6).cut(listOf(PoolRow(tiles(13), isOpen = true)))
        assertEquals(listOf(6, 6, 1), open.filterIsInstance<PoolLineRow>().map { it.tiles.size })
        assertEquals(PoolButtonRow(13, isOpen = true), open.last())
    }

    @Test
    fun `a pool of two lines has no button`() {
        assertEquals(2, TierlistLines(5, 6).cut(listOf(PoolRow(tiles(12), isOpen = false))).size)
    }
}
