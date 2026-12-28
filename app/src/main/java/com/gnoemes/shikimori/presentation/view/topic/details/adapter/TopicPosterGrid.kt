package com.gnoemes.shikimori.presentation.view.topic.details.adapter

import android.content.Context
import android.graphics.Rect
import android.view.View
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.gnoemes.shikimori.presentation.view.search.adapter.CatalogCardLook
import com.gnoemes.shikimori.utils.dp

/**
 * How a collection's posters stand on the topic page, and a club's in its full lists: in equal columns, 16 dp from the sides of the screen and 8 dp apart, as
 * many as fit at [MIN_COLUMN_DP] each, two at least: three on a phone, as the poster cards in a text (PosterGridLayout).
 */
class TopicPosterGrid(screenWidthDp: Int) {

    val columns: Int = ((screenWidthDp - 2 * SIDE_DP + GAP_DP) / (MIN_COLUMN_DP + GAP_DP)).coerceAtLeast(2)

    val look: CatalogCardLook = CatalogCardLook.of((screenWidthDp - 2 * SIDE_DP - (columns - 1) * GAP_DP) / columns.toFloat())

    fun spans(adapter: TopicAdapter) = object : GridLayoutManager.SpanSizeLookup() {
        init {
            //a collection can have 500 titles, and a poster's column is counted from the first row
            isSpanIndexCacheEnabled = true
        }

        override fun getSpanSize(position: Int): Int = if (adapter.isPoster(position)) 1 else columns
    }

    fun decoration(context: Context, adapter: TopicAdapter): RecyclerView.ItemDecoration = object : RecyclerView.ItemDecoration() {

        private val side = context.dp(SIDE_DP)
        private val gap = context.dp(GAP_DP)

        override fun getItemOffsets(outRect: Rect, view: View, parent: RecyclerView, state: RecyclerView.State) {
            outRect.setEmpty()
            val position = parent.getChildAdapterPosition(view)
            if (!adapter.isPoster(position)) return

            //the cells are as wide as each other, and so must the cards in them be: each takes its part of the sides and the gaps
            val column = (view.layoutParams as GridLayoutManager.LayoutParams).spanIndex
            val taken = 2 * side + (columns - 1) * gap
            outRect.left = side + column * gap - column * taken / columns
            outRect.right = taken / columns - outRect.left
            //with the 4 dp under each card, 12 between two lines; the first line under a text or the tabs is further from it
            outRect.top = if (adapter.isApartFromPosters(position - column - 1)) 2 * gap else gap
        }
    }

    private companion object {
        const val SIDE_DP = 16
        const val GAP_DP = 8
        const val MIN_COLUMN_DP = 96
    }
}
