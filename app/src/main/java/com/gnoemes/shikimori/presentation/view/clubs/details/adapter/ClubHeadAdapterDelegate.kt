package com.gnoemes.shikimori.presentation.view.clubs.details.adapter

import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.recyclerview.widget.RecyclerView
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.databinding.ItemActionTileBinding
import com.gnoemes.shikimori.databinding.ItemClubHeadBinding
import com.gnoemes.shikimori.databinding.ItemClubHeadSkeletonBinding
import com.gnoemes.shikimori.entity.club.presentation.ClubHeadRow
import com.gnoemes.shikimori.entity.club.presentation.ClubHeadSkeletonRow
import com.gnoemes.shikimori.entity.club.presentation.ClubTile
import com.gnoemes.shikimori.utils.dp
import com.gnoemes.shikimori.utils.grouped
import com.gnoemes.shikimori.utils.iconRes
import com.gnoemes.shikimori.utils.images.ImageLoader
import com.gnoemes.shikimori.utils.inflate
import com.gnoemes.shikimori.utils.nameRes
import com.gnoemes.shikimori.utils.onClick
import com.gnoemes.shikimori.utils.setUp
import com.gnoemes.shikimori.utils.visibleIf
import com.hannesdorfmann.adapterdelegates4.AbsListItemAdapterDelegate

/** The top of a club's page: its logo, its name, its rules and its numbers, and what the user can do. */
class ClubHeadAdapterDelegate(
        private val imageLoader: ImageLoader,
        private val tileCallback: (ClubTile) -> Unit
) : AbsListItemAdapterDelegate<ClubHeadRow, Any, ClubHeadAdapterDelegate.ViewHolder>() {

    override fun isForViewType(item: Any, items: MutableList<Any>, position: Int): Boolean = item is ClubHeadRow

    override fun onCreateViewHolder(parent: ViewGroup): ViewHolder = ViewHolder(parent.inflate(R.layout.item_club_head))

    override fun onBindViewHolder(item: ClubHeadRow, holder: ViewHolder, payloads: MutableList<Any>) = holder.bind(item)

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {

        private val binding = ItemClubHeadBinding.bind(view)

        fun bind(item: ClubHeadRow) {
            binding.clubLogoView.bind(imageLoader, item.club.logoUrl, item.club.isLogoHidden)
            binding.clubNameView.text = item.club.name
            binding.clubRuleView.text = item.club.description
            binding.clubNumbersView.text = numbers(item)
            showTiles(item.tiles)
        }

        private fun showTiles(tiles: List<ClubTile>) = with(binding.clubTilesView) {
            visibleIf { tiles.isNotEmpty() }
            removeAllViews()
            tiles.forEach { addView(createTile(it), cell()) }
        }

        private fun createTile(tile: ClubTile): View {
            val view = binding.clubTilesView.inflate(R.layout.item_action_tile)
            ItemActionTileBinding.bind(view).setUp(tile.iconRes, tile.nameRes, opensSite = true)
            view.onClick { tileCallback(tile) }
            return view
        }

        /** As wide as the tiles of the homepage: the row has the weight of four. */
        private fun cell() = LinearLayout.LayoutParams(0, itemView.dp(64), 1f).apply {
            setMargins(itemView.dp(4), 0, itemView.dp(4), 0)
        }

        private fun numbers(item: ClubHeadRow): String {
            val resources = itemView.resources
            val members = resources.getQuantityString(R.plurals.club_members_count, item.membersCount, item.membersCount.grouped())
            val count = item.commentsCount ?: return members
            val comments = resources.getQuantityString(R.plurals.club_comments_count, count.toInt(), count.grouped())
            return resources.getString(R.string.club_numbers, members, comments)
        }
    }
}

class ClubHeadSkeletonAdapterDelegate : AbsListItemAdapterDelegate<ClubHeadSkeletonRow, Any, ClubHeadSkeletonAdapterDelegate.ViewHolder>() {

    override fun isForViewType(item: Any, items: MutableList<Any>, position: Int): Boolean = item is ClubHeadSkeletonRow

    override fun onCreateViewHolder(parent: ViewGroup): ViewHolder = ViewHolder(parent.inflate(R.layout.item_club_head_skeleton))

    override fun onBindViewHolder(item: ClubHeadSkeletonRow, holder: ViewHolder, payloads: MutableList<Any>) {
        holder.binding.skeletonTilesView.visibleIf { item.hasTiles }
    }

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val binding = ItemClubHeadSkeletonBinding.bind(view)
    }
}
