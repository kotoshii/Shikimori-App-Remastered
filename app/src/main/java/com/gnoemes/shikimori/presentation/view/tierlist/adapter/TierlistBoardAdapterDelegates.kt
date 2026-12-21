package com.gnoemes.shikimori.presentation.view.tierlist.adapter

import android.view.View
import android.view.ViewGroup
import android.widget.Button
import androidx.annotation.LayoutRes
import androidx.core.view.children
import androidx.core.view.updatePadding
import androidx.recyclerview.widget.RecyclerView
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.databinding.ItemTierLineBinding
import com.gnoemes.shikimori.databinding.ItemTierlistPoolLineBinding
import com.gnoemes.shikimori.entity.common.domain.Type
import com.gnoemes.shikimori.entity.tierlist.presentation.PoolButtonRow
import com.gnoemes.shikimori.entity.tierlist.presentation.PoolLineRow
import com.gnoemes.shikimori.entity.tierlist.presentation.TierLineRow
import com.gnoemes.shikimori.presentation.view.common.adapter.LayoutRowAdapterDelegate
import com.gnoemes.shikimori.utils.dp
import com.gnoemes.shikimori.utils.images.ImageLoader
import com.gnoemes.shikimori.utils.inflate
import com.gnoemes.shikimori.utils.onClick
import com.hannesdorfmann.adapterdelegates4.AbsListItemAdapterDelegate

/*
 * The rows of a tierlist's page (TierlistAdapter) with its posters: the lines of the tiers, the lines of «Не распределено»
 * and its button; the board's skeleton.
 */

/** Only the posters: what a tier has around all of its lines is drawn by [TierlistBoardDecoration]. */
class TierLineAdapterDelegate(
        private val imageLoader: ImageLoader,
        private val callback: (Type, Long) -> Unit
) : AbsListItemAdapterDelegate<TierLineRow, Any, TierLineAdapterDelegate.ViewHolder>() {

    override fun isForViewType(item: Any, items: MutableList<Any>, position: Int): Boolean = item is TierLineRow

    override fun onCreateViewHolder(parent: ViewGroup): ViewHolder = ViewHolder(parent.inflate(R.layout.item_tier_line))

    override fun onBindViewHolder(item: TierLineRow, holder: ViewHolder, payloads: MutableList<Any>) = holder.bind(item)

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {

        private val binding = ItemTierLineBinding.bind(view)
        private val tiles = TierlistTiles(binding.tierTilesView, TierlistLines.TIER_GAP_DP, imageLoader, callback)

        /** The place of the tier's name, as high as this line. */
        val nameColumn: View = binding.tierNameColumn

        /** Of a line between two others: without [topExtra], which only the tier's first line has, and [bottomExtra], the last one's. */
        val lineHeight: Int get() = binding.tierTilesView.height - binding.tierTilesView.paddingBottom

        //the line over the tier, or the board's ring
        val topExtra: Int = view.dp(1)
        //the gap under the posters, and the ring under the last tier
        val bottomExtra: Int get() = tilesEnd + if (item?.isInLastTier == true) ring else 0

        private val ring = view.dp(1)
        private val tilesEnd = view.dp(6)

        var item: TierLineRow? = null
            private set

        fun bind(item: TierLineRow) {
            this.item = item
            tiles.bind(item.tiles)

            itemView.updatePadding(
                    top = if (item.isFirst) topExtra else 0,
                    bottom = if (item.isLast && item.isInLastTier) ring else 0
            )
            binding.tierTilesView.updatePadding(bottom = if (item.isLast) tilesEnd else 0)

            //one line has to be as high as the name, a long name included; a tier of more lines always is
            itemView.minimumHeight = if (item.count > 1) 0
            else maxOf(itemView.dp(MIN_TIER_DP), TierName.of(itemView.context, item.tier.name).height + 2 * itemView.dp(TierName.PADDING_DP)) +
                    itemView.paddingTop + itemView.paddingBottom

            //drawn, so said here: once for a tier
            nameColumn.contentDescription = item.tier.name
            nameColumn.importantForAccessibility =
                    if (item.isFirst) View.IMPORTANT_FOR_ACCESSIBILITY_YES else View.IMPORTANT_FOR_ACCESSIBILITY_NO
        }
    }

    private companion object {
        const val MIN_TIER_DP = 56
    }
}

/** A skeleton with a board in it: each of its tiers gets as many posters as a line of the real one has. */
class BoardSkeletonAdapterDelegate(row: Any, @LayoutRes layout: Int) : LayoutRowAdapterDelegate(row, layout) {

    override fun onCreateViewHolder(parent: ViewGroup): ViewHolder = super.onCreateViewHolder(parent).also { holder ->
        val columns = TierlistLines.of(parent.resources.configuration.screenWidthDp).tierColumns
        holder.itemView.findViewById<ViewGroup>(R.id.boardSkeletonView).children
                //the lines between the tiers have none
                .mapNotNull { it.findViewById<ViewGroup>(R.id.skeletonTilesView) }
                .forEach { tiles -> repeat(columns) { tiles.addView(tiles.inflate(R.layout.item_tierlist_skeleton_tile)) } }
    }
}

class PoolLineAdapterDelegate(
        private val imageLoader: ImageLoader,
        private val callback: (Type, Long) -> Unit
) : AbsListItemAdapterDelegate<PoolLineRow, Any, PoolLineAdapterDelegate.ViewHolder>() {

    override fun isForViewType(item: Any, items: MutableList<Any>, position: Int): Boolean = item is PoolLineRow

    override fun onCreateViewHolder(parent: ViewGroup): ViewHolder = ViewHolder(parent.inflate(R.layout.item_tierlist_pool_line))

    override fun onBindViewHolder(item: PoolLineRow, holder: ViewHolder, payloads: MutableList<Any>) = holder.bind(item)

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {

        private val tiles = TierlistTiles(ItemTierlistPoolLineBinding.bind(view).root, TierlistLines.POOL_GAP_DP, imageLoader, callback)

        fun bind(item: PoolLineRow) {
            tiles.bind(item.tiles)
            itemView.updatePadding(top = if (item.index > 0) itemView.dp(6) else 0)
        }
    }
}

class PoolButtonAdapterDelegate(
        private val callback: () -> Unit
) : AbsListItemAdapterDelegate<PoolButtonRow, Any, PoolButtonAdapterDelegate.ViewHolder>() {

    override fun isForViewType(item: Any, items: MutableList<Any>, position: Int): Boolean = item is PoolButtonRow

    override fun onCreateViewHolder(parent: ViewGroup): ViewHolder = ViewHolder(parent.inflate(R.layout.item_tierlist_pool_button))

    override fun onBindViewHolder(item: PoolButtonRow, holder: ViewHolder, payloads: MutableList<Any>) {
        holder.button.text = with(holder.itemView.context) {
            if (item.isOpen) getString(R.string.common_collapse) else getString(R.string.common_show_all, item.count)
        }
    }

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {

        val button: Button = view.findViewById(R.id.poolButton)

        init {
            button.onClick { callback() }
        }
    }
}
