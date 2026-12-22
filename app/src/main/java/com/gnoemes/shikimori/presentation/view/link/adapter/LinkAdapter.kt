package com.gnoemes.shikimori.presentation.view.link.adapter

import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.databinding.ItemLinkResultBinding
import com.gnoemes.shikimori.entity.common.domain.Type
import com.gnoemes.shikimori.entity.common.presentation.LinkRow
import com.gnoemes.shikimori.entity.common.presentation.LinkSkeletonRow
import com.gnoemes.shikimori.presentation.view.common.adapter.BaseAdapter
import com.gnoemes.shikimori.presentation.view.common.adapter.BlockErrorAdapterDelegate
import com.gnoemes.shikimori.presentation.view.common.adapter.LayoutRowAdapterDelegate
import com.gnoemes.shikimori.utils.images.ImageLoader
import com.gnoemes.shikimori.utils.inflate
import com.gnoemes.shikimori.utils.visibleIf
import com.hannesdorfmann.adapterdelegates4.AbsListItemAdapterDelegate

/** The link sheet's rows: the results, their skeletons, or the line of a failed search. */
class LinkAdapter(imageLoader: ImageLoader, onClicked: (LinkRow) -> Unit, onRetry: () -> Unit) : BaseAdapter<Any>() {

    init {
        delegatesManager.addDelegate(LinkRowAdapterDelegate(imageLoader, onClicked))
        delegatesManager.addDelegate(LayoutRowAdapterDelegate(LinkSkeletonRow, R.layout.item_link_result_skeleton))
        delegatesManager.addDelegate(BlockErrorAdapterDelegate<Type> { onRetry() })
    }

    override fun areItemsTheSame(oldItem: Any, newItem: Any): Boolean =
            if (oldItem is LinkRow && newItem is LinkRow) oldItem.type == newItem.type && oldItem.id == newItem.id
            else oldItem == newItem

    override fun areContentsTheSame(oldItem: Any, newItem: Any): Boolean = oldItem == newItem
}

private class LinkRowAdapterDelegate(
        private val imageLoader: ImageLoader,
        private val onClicked: (LinkRow) -> Unit
) : AbsListItemAdapterDelegate<LinkRow, Any, LinkRowAdapterDelegate.ViewHolder>() {

    override fun isForViewType(item: Any, items: MutableList<Any>, position: Int): Boolean = item is LinkRow

    override fun onCreateViewHolder(parent: ViewGroup): ViewHolder = ViewHolder(parent.inflate(R.layout.item_link_result))

    override fun onBindViewHolder(item: LinkRow, holder: ViewHolder, payloads: MutableList<Any>) = holder.bind(item)

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val binding = ItemLinkResultBinding.bind(view)
        private var row: LinkRow? = null

        init {
            //not `onClick`, which drops a tap that comes soon after another: ticks are put one after another
            view.setOnClickListener { row?.let(onClicked) }
        }

        fun bind(row: LinkRow) {
            //a tick alone changed: the poster stays, loaded again it would blink
            if (this.row?.copy(isPicked = null) != row.copy(isPicked = null)) {
                imageLoader.setImageListItem(binding.linkPosterView, row.posterUrl)
                binding.linkNameView.text = row.name
                binding.linkLineView.text = row.line
                binding.linkLineView.visibleIf { row.line != null }
            }
            this.row = row
            binding.linkCheckBox.visibleIf { row.isPicked != null }
            binding.linkCheckBox.isChecked = row.isPicked == true
        }
    }
}
