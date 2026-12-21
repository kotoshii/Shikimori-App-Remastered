package com.gnoemes.shikimori.presentation.view.tierlist.adapter

import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.databinding.ItemTierlistResultBinding
import com.gnoemes.shikimori.entity.common.domain.Type
import com.gnoemes.shikimori.entity.tierlist.presentation.TierCountViewModel
import com.gnoemes.shikimori.entity.tierlist.presentation.TierlistResultRow
import com.gnoemes.shikimori.presentation.view.common.adapter.BaseAdapter
import com.gnoemes.shikimori.utils.colorStateList
import com.gnoemes.shikimori.utils.images.ImageLoader
import com.gnoemes.shikimori.utils.inflate
import com.gnoemes.shikimori.utils.onClick
import com.gnoemes.shikimori.utils.tierColorRes
import com.gnoemes.shikimori.utils.visibleIf
import com.hannesdorfmann.adapterdelegates4.AbsListItemAdapterDelegate

/** All the rows of «Топ участников». */
class TierlistResultsAdapter(imageLoader: ImageLoader, callback: (Type, Long) -> Unit) : BaseAdapter<Any>() {

    init {
        delegatesManager.addDelegate(TierlistResultAdapterDelegate(imageLoader, callback))
    }

    override fun areItemsTheSame(oldItem: Any, newItem: Any): Boolean =
            oldItem is TierlistResultRow && newItem is TierlistResultRow && oldItem.id == newItem.id

    override fun areContentsTheSame(oldItem: Any, newItem: Any): Boolean = oldItem == newItem
}

/** One entry, and how many users have put it in each tier: on a tierlist's page (TierlistAdapter) and on its own screen. */
class TierlistResultAdapterDelegate(
        private val imageLoader: ImageLoader,
        private val callback: (Type, Long) -> Unit
) : AbsListItemAdapterDelegate<TierlistResultRow, Any, TierlistResultAdapterDelegate.ViewHolder>() {

    override fun isForViewType(item: Any, items: MutableList<Any>, position: Int): Boolean = item is TierlistResultRow

    override fun onCreateViewHolder(parent: ViewGroup): ViewHolder = ViewHolder(parent.inflate(R.layout.item_tierlist_result))

    override fun onBindViewHolder(item: TierlistResultRow, holder: ViewHolder, payloads: MutableList<Any>) = holder.bind(item)

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {

        private val binding = ItemTierlistResultBinding.bind(view)
        //as many as the longest row has needed
        private val counts = ArrayList<TextView>()
        private var item: TierlistResultRow? = null

        init {
            view.onClick { item?.let { callback(it.type, it.id) } }
        }

        fun bind(item: TierlistResultRow) {
            this.item = item
            imageLoader.setImageListItem(binding.resultPosterView, item.posterUrl)
            binding.resultNameView.text = item.name

            while (counts.size < item.counts.size) addCount()
            counts.forEachIndexed { index, view -> bindCount(view, item.counts.getOrNull(index)) }
        }

        private fun addCount() {
            val view = binding.resultCountsView.inflate(R.layout.item_tierlist_result_count) as TextView
            binding.resultCountsView.addView(view)
            counts.add(view)
        }

        private fun bindCount(view: TextView, count: TierCountViewModel?) {
            view.visibleIf { count != null }
            if (count == null) return
            view.text = count.count.toString()
            view.backgroundTintList = view.context.colorStateList(tierColorRes(count.key))
            //the colour alone says which tier it is
            view.contentDescription = view.context.getString(R.string.tierlist_tier_count, count.tier, count.count)
        }
    }
}
