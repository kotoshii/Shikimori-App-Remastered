package com.gnoemes.shikimori.presentation.view.tierlist.adapter

import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.core.view.updateLayoutParams
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.databinding.ItemTierlistTileBinding
import com.gnoemes.shikimori.entity.common.domain.Type
import com.gnoemes.shikimori.entity.tierlist.presentation.TierlistTile
import com.gnoemes.shikimori.utils.badgeColorRes
import com.gnoemes.shikimori.utils.dp
import com.gnoemes.shikimori.utils.iconRes
import com.gnoemes.shikimori.utils.images.ImageLoader
import com.gnoemes.shikimori.utils.inflate
import com.gnoemes.shikimori.utils.onClick
import com.gnoemes.shikimori.utils.visibleIf

/** The posters in one line of a tierlist, [gapDp] apart, in the row's [line]: as many views as its longest use has needed. */
class TierlistTiles(
        private val line: LinearLayout,
        private val gapDp: Int,
        private val imageLoader: ImageLoader,
        private val callback: (Type, Long) -> Unit
) {

    private val tiles = ArrayList<Tile>()

    fun bind(items: List<TierlistTile>) {
        while (tiles.size < items.size) tiles.add(Tile(line.inflate(R.layout.item_tierlist_tile), hasGap = tiles.isNotEmpty()))
        tiles.forEachIndexed { index, tile -> tile.bind(items.getOrNull(index)) }
    }

    private inner class Tile(view: View, hasGap: Boolean) {

        private val binding = ItemTierlistTileBinding.bind(view)
        private var item: TierlistTile? = null

        init {
            if (hasGap) view.updateLayoutParams<ViewGroup.MarginLayoutParams> { marginStart = view.dp(gapDp) }
            view.onClick { item?.let { callback(it.type, it.id) } }
            line.addView(view)
        }

        fun bind(item: TierlistTile?) {
            this.item = item
            binding.root.visibleIf { item != null }
            if (item == null) return

            imageLoader.setImageListItem(binding.tilePosterView, item.posterUrl)
            //an empty name keeps its line
            binding.tileNameView.text = item.name
            item.status?.let {
                binding.tileStatusView.setIconResource(it.iconRes)
                binding.tileStatusView.setIconTintResource(it.badgeColorRes)
            }
            binding.tileStatusView.visibleIf { item.status != null }
        }
    }
}
