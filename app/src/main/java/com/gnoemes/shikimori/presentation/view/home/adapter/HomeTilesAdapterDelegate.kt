package com.gnoemes.shikimori.presentation.view.home.adapter

import android.view.View
import android.view.ViewGroup
import android.widget.GridLayout
import androidx.recyclerview.widget.RecyclerView
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.databinding.ItemActionTileBinding
import com.gnoemes.shikimori.databinding.ItemHomeTilesBinding
import com.gnoemes.shikimori.entity.home.domain.HomeTile
import com.gnoemes.shikimori.entity.home.presentation.HomeTilesRow
import com.gnoemes.shikimori.utils.dp
import com.gnoemes.shikimori.utils.iconRes
import com.gnoemes.shikimori.utils.inflate
import com.gnoemes.shikimori.utils.nameRes
import com.gnoemes.shikimori.utils.onClick
import com.gnoemes.shikimori.utils.visibleIf
import com.hannesdorfmann.adapterdelegates4.AbsListItemAdapterDelegate
import java.util.Locale

class HomeTilesAdapterDelegate(
        private val callback: (HomeTile) -> Unit
) : AbsListItemAdapterDelegate<HomeTilesRow, Any, HomeTilesAdapterDelegate.ViewHolder>() {

    override fun isForViewType(item: Any, items: MutableList<Any>, position: Int): Boolean = item is HomeTilesRow

    override fun onCreateViewHolder(parent: ViewGroup): ViewHolder = ViewHolder(parent.inflate(R.layout.item_home_tiles))

    override fun onBindViewHolder(item: HomeTilesRow, holder: ViewHolder, payloads: MutableList<Any>) {
        holder.bind(item)
    }

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {

        private val grid = ItemHomeTilesBinding.bind(view).tilesView

        fun bind(item: HomeTilesRow) {
            grid.removeAllViews()
            item.tiles.forEachIndexed { index, tile -> grid.addView(createTile(tile), cell(index)) }
        }

        private fun createTile(tile: HomeTile): View {
            val view = grid.inflate(R.layout.item_action_tile)
            with(ItemActionTileBinding.bind(view)) {
                tileIconView.setImageResource(tile.iconRes)
                tileLabelView.setText(tile.nameRes)
                //the labels are Russian on a phone in any language: a word too long for its line is broken by these rules
                tileLabelView.textLocale = Locale("ru")
                tileSiteView.visibleIf { tile.sitePath != null }
            }
            view.onClick { callback(tile) }
            return view
        }

        /** Equal columns, 8 dp between the tiles; the grid's own sides make up the rest of the page's 16 dp. */
        private fun cell(index: Int) = GridLayout.LayoutParams(
                GridLayout.spec(GridLayout.UNDEFINED),
                GridLayout.spec(GridLayout.UNDEFINED, 1f)
        ).apply {
            width = 0
            height = grid.dp(64)
            setMargins(grid.dp(4), if (index < grid.columnCount) 0 else grid.dp(8), grid.dp(4), 0)
        }
    }
}
