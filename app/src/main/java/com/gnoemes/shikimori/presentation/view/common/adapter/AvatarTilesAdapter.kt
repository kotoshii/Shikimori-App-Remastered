package com.gnoemes.shikimori.presentation.view.common.adapter

import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.databinding.ItemAvatarTileBinding
import com.gnoemes.shikimori.entity.common.presentation.AvatarTileViewModel
import com.gnoemes.shikimori.utils.images.ImageLoader
import com.gnoemes.shikimori.utils.inflate
import com.gnoemes.shikimori.utils.onClick
import com.hannesdorfmann.adapterdelegates4.AbsListItemAdapterDelegate

/** The users of a sideways row (SidewaysRowAdapterDelegate): the design system's AvatarTile (SPEC §5.3). */
class AvatarTilesAdapter(imageLoader: ImageLoader, callback: (Long) -> Unit) : BaseAdapter<Any>() {

    init {
        delegatesManager.addDelegate(AvatarTileAdapterDelegate(imageLoader, callback))
    }

    override fun areItemsTheSame(oldItem: Any, newItem: Any): Boolean =
            oldItem is AvatarTileViewModel && newItem is AvatarTileViewModel && oldItem.id == newItem.id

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
        }
    }
}
