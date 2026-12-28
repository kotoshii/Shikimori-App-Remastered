package com.gnoemes.shikimori.presentation.view.clubs.details.adapter

import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.entity.club.domain.ClubPart
import com.gnoemes.shikimori.entity.club.presentation.ClubCardsRow
import com.gnoemes.shikimori.presentation.view.common.adapter.BaseAdapter
import com.gnoemes.shikimori.presentation.view.common.adapter.SidewaysRowAdapterDelegate

/** The cards of one [part] side by side. Each part needs a delegate of its own, as it keeps how far its row was scrolled. */
class ClubCardsAdapterDelegate(
        private val part: ClubPart,
        sidesDp: Int,
        private val createCards: () -> BaseAdapter<Any>
) : SidewaysRowAdapterDelegate<ClubCardsRow>(ClubCardsRow::class.java, R.layout.item_club_cards, sidesDp) {

    override fun isForViewType(item: Any, items: MutableList<Any>, position: Int): Boolean = item is ClubCardsRow && item.part == part

    override fun createAdapter(): BaseAdapter<Any> = createCards()

    override fun cardsOf(row: ClubCardsRow): List<Any> = row.cards

    override fun idsOf(row: ClubCardsRow): List<Long> = row.ids
}
