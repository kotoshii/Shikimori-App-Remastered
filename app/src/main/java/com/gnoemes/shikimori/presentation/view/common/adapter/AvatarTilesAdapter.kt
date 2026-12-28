package com.gnoemes.shikimori.presentation.view.common.adapter

import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.databinding.ItemAvatarTileBinding
import com.gnoemes.shikimori.databinding.ItemClubTileBinding
import com.gnoemes.shikimori.entity.club.presentation.UserClubViewModel
import com.gnoemes.shikimori.entity.common.presentation.AvatarTileViewModel
import com.gnoemes.shikimori.utils.images.ImageLoader
import com.gnoemes.shikimori.utils.inflate
import com.gnoemes.shikimori.utils.onClick
import com.gnoemes.shikimori.utils.visibleIf
import com.hannesdorfmann.adapterdelegates4.AbsListItemAdapterDelegate

/**
 * The users or the clubs of a sideways row (SidewaysRowAdapterDelegate): the design system's AvatarTile (SPEC §5.3). A row has
 * only one of the two, so [callback] takes a bare id.
 */
class AvatarTilesAdapter(imageLoader: ImageLoader, callback: (Long) -> Unit) : BaseAdapter<Any>() {

    init {
        delegatesManager.addDelegate(AvatarTileAdapterDelegate(imageLoader, callback))
        delegatesManager.addDelegate(ClubTileAdapterDelegate(imageLoader, callback))
    }

    override fun areItemsTheSame(oldItem: Any, newItem: Any): Boolean = when (oldItem) {
        is AvatarTileViewModel -> newItem is AvatarTileViewModel && oldItem.id == newItem.id
        is UserClubViewModel -> newItem is UserClubViewModel && oldItem.id == newItem.id
        else -> false
    }

    override fun areContentsTheSame(oldItem: Any, newItem: Any): Boolean = oldItem == newItem
}

private class AvatarTileAdapterDelegate(
        private val imageLoader: ImageLoader,
        private val callback: (Long) -> Unit
) : AbsListItemAdapterDelegate<AvatarTileViewModel, Any, AvatarTileAdapterDelegate.ViewHolder>() {

    override fun isForViewType(item: Any, items: MutableList<Any>, position: Int): Boolean = item is AvatarTileViewModel

    override fun onCreateViewHolder(parent: ViewGroup): ViewHolder = ViewHolder(parent.inflate(R.layout.item_avatar_tile))

    override fun onBindViewHolder(item: AvatarTileViewModel, holder: ViewHolder, payloads: MutableList<Any>) = holder.bind(item)

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {

        private val binding = ItemAvatarTileBinding.bind(view)
        private var item: AvatarTileViewModel? = null

        init {
            view.onClick { item?.let { callback(it.id) } }
        }

        fun bind(item: AvatarTileViewModel) {
            this.item = item
            imageLoader.setCircleImage(binding.tileAvatarView, item.avatarUrl)
            binding.tileNameView.text = item.name
            binding.tileOnlineView.visibleIf { item.isOnline }
        }
    }
}

private class ClubTileAdapterDelegate(
        private val imageLoader: ImageLoader,
        private val callback: (Long) -> Unit
) : AbsListItemAdapterDelegate<UserClubViewModel, Any, ClubTileAdapterDelegate.ViewHolder>() {

    override fun isForViewType(item: Any, items: MutableList<Any>, position: Int): Boolean = item is UserClubViewModel

    override fun onCreateViewHolder(parent: ViewGroup): ViewHolder = ViewHolder(parent.inflate(R.layout.item_club_tile))

    override fun onBindViewHolder(item: UserClubViewModel, holder: ViewHolder, payloads: MutableList<Any>) = holder.bind(item)

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {

        private val binding = ItemClubTileBinding.bind(view)
        private var item: UserClubViewModel? = null

        init {
            view.onClick { item?.let { callback(it.id) } }
        }

        fun bind(item: UserClubViewModel) {
            this.item = item
            binding.tileLogoView.bind(imageLoader, item.logoUrl, item.isLogoHidden)
            binding.tileNameView.text = item.name
        }
    }
}
