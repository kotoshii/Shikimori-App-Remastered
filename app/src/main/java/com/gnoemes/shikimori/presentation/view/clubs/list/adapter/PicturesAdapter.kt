package com.gnoemes.shikimori.presentation.view.clubs.list.adapter

import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.databinding.ItemPictureTileBinding
import com.gnoemes.shikimori.entity.anime.domain.Screenshot
import com.gnoemes.shikimori.entity.common.presentation.PageSkeletonItem
import com.gnoemes.shikimori.presentation.view.base.adapter.BasePaginationAdapter
import com.gnoemes.shikimori.presentation.view.common.adapter.GridCellSkeletonAdapterDelegate
import com.gnoemes.shikimori.presentation.view.common.adapter.GridCells
import com.gnoemes.shikimori.presentation.view.common.adapter.GridPageSkeletonAdapterDelegate
import com.gnoemes.shikimori.utils.images.ImageLoader
import com.gnoemes.shikimori.utils.inflate
import com.gnoemes.shikimori.utils.onClick
import com.hannesdorfmann.adapterdelegates4.AbsListItemAdapterDelegate

/** A grid of square pictures, in [cells]. */
class PicturesAdapter(imageLoader: ImageLoader, cells: GridCells, callback: (Screenshot) -> Unit) : BasePaginationAdapter() {

    override val pageLoadingRow: Any = PageSkeletonItem

    init {
        delegatesManager.apply {
            addDelegate(PictureAdapterDelegate(imageLoader, callback))
            addDelegate(GridCellSkeletonAdapterDelegate(::createSkeleton))
            addDelegate(GridPageSkeletonAdapterDelegate(cells, ::createSkeleton))
        }
    }

    private fun createSkeleton(parent: ViewGroup): View = parent.inflate(R.layout.item_picture_cell_skeleton)

    override fun areItemsTheSame(oldItem: Any, newItem: Any): Boolean = oldItem == newItem

    override fun areContentsTheSame(oldItem: Any, newItem: Any): Boolean = oldItem == newItem
}

private class PictureAdapterDelegate(
        private val imageLoader: ImageLoader,
        private val callback: (Screenshot) -> Unit
) : AbsListItemAdapterDelegate<Screenshot, Any, PictureAdapterDelegate.ViewHolder>() {

    override fun isForViewType(item: Any, items: MutableList<Any>, position: Int): Boolean = item is Screenshot

    override fun onCreateViewHolder(parent: ViewGroup): ViewHolder = ViewHolder(parent.inflate(R.layout.item_picture_tile))

    override fun onBindViewHolder(item: Screenshot, holder: ViewHolder, payloads: MutableList<Any>) = holder.bind(item)

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {

        private val binding = ItemPictureTileBinding.bind(view)

        fun bind(item: Screenshot) {
            imageLoader.setImageListItem(binding.pictureView, item.preview ?: item.original)
            binding.pictureCardView.onClick { callback(item) }
        }
    }
}
