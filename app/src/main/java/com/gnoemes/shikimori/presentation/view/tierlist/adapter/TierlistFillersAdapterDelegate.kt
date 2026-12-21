package com.gnoemes.shikimori.presentation.view.tierlist.adapter

import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.entity.tierlist.presentation.TierlistFillersRow
import com.gnoemes.shikimori.presentation.view.common.adapter.AvatarTilesAdapter
import com.gnoemes.shikimori.presentation.view.common.adapter.BaseAdapter
import com.gnoemes.shikimori.presentation.view.common.adapter.SidewaysRowAdapterDelegate
import com.gnoemes.shikimori.utils.images.ImageLoader

/** Some of those who have filled a tierlist. A tile is wider than its picture: with 12 dp the first picture is 16 dp from the side. */
class TierlistFillersAdapterDelegate(
        private val imageLoader: ImageLoader,
        private val callback: (Long) -> Unit
) : SidewaysRowAdapterDelegate<TierlistFillersRow>(TierlistFillersRow::class.java, R.layout.item_tierlist_fillers, sidesDp = 12) {

    override fun createAdapter(): BaseAdapter<Any> = AvatarTilesAdapter(imageLoader, callback)

    override fun cardsOf(row: TierlistFillersRow): List<Any> = row.users

    override fun idsOf(row: TierlistFillersRow): List<Long> = row.users.map { it.id }
}
