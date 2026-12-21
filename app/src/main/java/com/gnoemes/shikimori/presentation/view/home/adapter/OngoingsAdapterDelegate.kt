package com.gnoemes.shikimori.presentation.view.home.adapter

import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.entity.common.domain.Type
import com.gnoemes.shikimori.entity.home.presentation.OngoingsRow
import com.gnoemes.shikimori.presentation.view.common.adapter.BaseAdapter
import com.gnoemes.shikimori.presentation.view.common.adapter.SidewaysRowAdapterDelegate
import com.gnoemes.shikimori.presentation.view.search.adapter.SearchAdapter
import com.gnoemes.shikimori.utils.images.ImageLoader

class OngoingsAdapterDelegate(
        private val imageLoader: ImageLoader,
        private val callback: (Type, Long) -> Unit
) : SidewaysRowAdapterDelegate<OngoingsRow>(OngoingsRow::class.java, R.layout.item_home_ongoings, sidesDp = 16) {

    override fun createAdapter(): BaseAdapter<Any> = SearchAdapter(imageLoader, callback, CARD_WIDTH_DP)

    override fun cardsOf(row: OngoingsRow): List<Any> = row.cards

    override fun idsOf(row: OngoingsRow): List<Long> = row.cards.map { it.id }

    private companion object {
        const val CARD_WIDTH_DP = 112
    }
}
