package com.gnoemes.shikimori.presentation.view.common.adapter

import android.os.Parcelable
import android.view.ViewGroup
import androidx.annotation.LayoutRes
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.gnoemes.shikimori.utils.dp
import com.gnoemes.shikimori.utils.inflate
import com.gnoemes.shikimori.utils.widgets.HorizontalSpaceItemDecorator
import com.hannesdorfmann.adapterdelegates4.AbsListItemAdapterDelegate

/**
 * A row of cards that scrolls sideways, on a page made as one list. [layout] is only its `RecyclerView`; [sidesDp]: the gap
 * before the first card and after the last.
 */
abstract class SidewaysRowAdapterDelegate<Row : Any>(
        private val rowClass: Class<Row>,
        @LayoutRes private val layout: Int,
        private val sidesDp: Int
) : AbsListItemAdapterDelegate<Row, Any, SidewaysRowAdapterDelegate<Row>.ViewHolder>() {

    //how far the row was scrolled, and with which cards: the page's view is made anew each time the user comes back
    private var scroll: Parcelable? = null
    private var shownIds: List<Long> = emptyList()

    protected abstract fun createAdapter(): BaseAdapter<Any>

    protected abstract fun cardsOf(row: Row): List<Any>

    protected abstract fun idsOf(row: Row): List<Long>

    override fun isForViewType(item: Any, items: MutableList<Any>, position: Int): Boolean = rowClass.isInstance(item)

    override fun onCreateViewHolder(parent: ViewGroup): ViewHolder = ViewHolder(parent.inflate(layout) as RecyclerView)

    override fun onBindViewHolder(item: Row, holder: ViewHolder, payloads: MutableList<Any>) {
        holder.bind(item)
    }

    override fun onViewDetachedFromWindow(holder: RecyclerView.ViewHolder) {
        scroll = (holder.itemView as RecyclerView).layoutManager?.onSaveInstanceState()
    }

    inner class ViewHolder(view: RecyclerView) : RecyclerView.ViewHolder(view) {

        private val manager = LinearLayoutManager(view.context, LinearLayoutManager.HORIZONTAL, false).apply { initialPrefetchItemCount = 3 }

        private val cardsAdapter = createAdapter()

        init {
            with(view) {
                adapter = cardsAdapter
                layoutManager = manager
                itemAnimator = null
                setHasFixedSize(true)
                addItemDecoration(HorizontalSpaceItemDecorator(dp(8), dp(sidesDp)))
                StartSnapHelper(dp(8)).attachToRecyclerView(this)
            }
        }

        fun bind(item: Row) {
            val isNew = cardsAdapter.itemCount == 0
            cardsAdapter.bindItems(cardsOf(item))

            val ids = idsOf(item)
            if (ids != shownIds) manager.scrollToPosition(0)
            else if (isNew) scroll?.let(manager::onRestoreInstanceState)
            shownIds = ids
        }
    }
}
