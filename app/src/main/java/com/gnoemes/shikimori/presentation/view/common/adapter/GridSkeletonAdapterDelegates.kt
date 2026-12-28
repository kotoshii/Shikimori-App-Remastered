package com.gnoemes.shikimori.presentation.view.common.adapter

import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.recyclerview.widget.RecyclerView
import com.gnoemes.shikimori.entity.common.presentation.GridCellSkeleton
import com.gnoemes.shikimori.entity.common.presentation.PageSkeletonItem
import com.gnoemes.shikimori.utils.dp
import com.hannesdorfmann.adapterdelegates4.AbsListItemAdapterDelegate

/** How the cells of a grid stand: [columns] of one width, [gapDp] apart, [sidesDp] from the sides of the screen. */
class GridCells(val columns: Int, val gapDp: Int, val sidesDp: Int)

/** A cell of a grid's first page while it loads. */
class GridCellSkeletonAdapterDelegate(
        private val createCell: (ViewGroup) -> View
) : AbsListItemAdapterDelegate<GridCellSkeleton, Any, GridCellSkeletonAdapterDelegate.ViewHolder>() {

    override fun isForViewType(item: Any, items: MutableList<Any>, position: Int): Boolean = item is GridCellSkeleton

    override fun onCreateViewHolder(parent: ViewGroup): ViewHolder = ViewHolder(createCell(parent))

    override fun onBindViewHolder(item: GridCellSkeleton, holder: ViewHolder, payloads: MutableList<Any>) = Unit

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view)
}

/** The end of a grid while its next page loads: one line of grey cells, in a row that takes the list's whole width. */
class GridPageSkeletonAdapterDelegate(
        private val cells: GridCells,
        private val createCell: (ViewGroup) -> View
) : AbsListItemAdapterDelegate<PageSkeletonItem, Any, GridPageSkeletonAdapterDelegate.ViewHolder>() {

    override fun isForViewType(item: Any, items: MutableList<Any>, position: Int): Boolean = item is PageSkeletonItem

    override fun onCreateViewHolder(parent: ViewGroup): ViewHolder {
        val halfGap = parent.dp(cells.gapDp) / 2
        val sides = parent.dp(cells.sidesDp) - halfGap
        val line = LinearLayout(parent.context).apply {
            layoutParams = RecyclerView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            setPadding(sides, 0, sides, 0)
        }
        repeat(cells.columns) {
            line.addView(createCell(line), LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                setMargins(halfGap, 0, halfGap, 0)
            })
        }
        return ViewHolder(line)
    }

    override fun onBindViewHolder(item: PageSkeletonItem, holder: ViewHolder, payloads: MutableList<Any>) = Unit

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view)
}
