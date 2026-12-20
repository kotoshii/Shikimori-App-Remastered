package com.gnoemes.shikimori.presentation.view.home.adapter

import android.os.Parcelable
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.databinding.ItemHomeOngoingsBinding
import com.gnoemes.shikimori.entity.common.domain.Type
import com.gnoemes.shikimori.entity.home.presentation.OngoingsRow
import com.gnoemes.shikimori.presentation.view.common.adapter.StartSnapHelper
import com.gnoemes.shikimori.presentation.view.search.adapter.SearchAdapter
import com.gnoemes.shikimori.utils.dp
import com.gnoemes.shikimori.utils.images.ImageLoader
import com.gnoemes.shikimori.utils.inflate
import com.gnoemes.shikimori.utils.widgets.HorizontalSpaceItemDecorator
import com.hannesdorfmann.adapterdelegates4.AbsListItemAdapterDelegate

class OngoingsAdapterDelegate(
        private val imageLoader: ImageLoader,
        private val callback: (Type, Long) -> Unit
) : AbsListItemAdapterDelegate<OngoingsRow, Any, OngoingsAdapterDelegate.ViewHolder>() {

    //how far the row was scrolled, and with which titles: the page's view is made anew each time the user comes back
    private var scroll: Parcelable? = null
    private var shownIds: List<Long> = emptyList()

    override fun isForViewType(item: Any, items: MutableList<Any>, position: Int): Boolean = item is OngoingsRow

    override fun onCreateViewHolder(parent: ViewGroup): ViewHolder = ViewHolder(parent.inflate(R.layout.item_home_ongoings))

    override fun onBindViewHolder(item: OngoingsRow, holder: ViewHolder, payloads: MutableList<Any>) {
        holder.bind(item)
    }

    override fun onViewDetachedFromWindow(holder: RecyclerView.ViewHolder) {
        scroll = (holder as ViewHolder).manager.onSaveInstanceState()
    }

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {

        val manager = LinearLayoutManager(view.context, LinearLayoutManager.HORIZONTAL, false).apply { initialPrefetchItemCount = 3 }

        private val cardsAdapter = SearchAdapter(imageLoader, callback, CARD_WIDTH_DP)

        init {
            with(ItemHomeOngoingsBinding.bind(view).ongoingsView) {
                adapter = cardsAdapter
                layoutManager = manager
                itemAnimator = null
                setHasFixedSize(true)
                addItemDecoration(HorizontalSpaceItemDecorator(dp(8), dp(16)))
                StartSnapHelper(dp(8)).attachToRecyclerView(this)
            }
        }

        fun bind(item: OngoingsRow) {
            val isNew = cardsAdapter.itemCount == 0
            cardsAdapter.bindItems(item.cards)

            val ids = item.cards.map { it.id }
            if (ids != shownIds) manager.scrollToPosition(0)
            else if (isNew) scroll?.let(manager::onRestoreInstanceState)
            shownIds = ids
        }
    }

    private companion object {
        const val CARD_WIDTH_DP = 112
    }
}
