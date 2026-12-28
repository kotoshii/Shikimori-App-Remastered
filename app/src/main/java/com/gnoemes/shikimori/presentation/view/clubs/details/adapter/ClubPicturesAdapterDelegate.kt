package com.gnoemes.shikimori.presentation.view.clubs.details.adapter

import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.recyclerview.widget.RecyclerView
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.databinding.ItemPictureTileBinding
import com.gnoemes.shikimori.entity.anime.domain.Screenshot
import com.gnoemes.shikimori.entity.club.presentation.ClubPicturesRow
import com.gnoemes.shikimori.utils.dp
import com.gnoemes.shikimori.utils.images.ImageLoader
import com.gnoemes.shikimori.utils.inflate
import com.gnoemes.shikimori.utils.onClick
import com.hannesdorfmann.adapterdelegates4.AbsListItemAdapterDelegate

/** The first pictures of a club; [callback] gets the place of the one tapped. */
class ClubPicturesAdapterDelegate(
        private val imageLoader: ImageLoader,
        private val callback: (Int) -> Unit
) : AbsListItemAdapterDelegate<ClubPicturesRow, Any, ClubPicturesAdapterDelegate.ViewHolder>() {

    override fun isForViewType(item: Any, items: MutableList<Any>, position: Int): Boolean = item is ClubPicturesRow

    override fun onCreateViewHolder(parent: ViewGroup): ViewHolder = ViewHolder(parent.inflate(R.layout.item_club_pictures))

    override fun onBindViewHolder(item: ClubPicturesRow, holder: ViewHolder, payloads: MutableList<Any>) = holder.bind(item)

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {

        private val lines = view as LinearLayout

        fun bind(item: ClubPicturesRow) {
            lines.removeAllViews()
            item.pictures.withIndex().chunked(COLUMNS).forEach { pictures ->
                //the sum of the weights keeps a line that is not full in the same columns
                val line = LinearLayout(lines.context).apply { weightSum = COLUMNS.toFloat() }
                pictures.forEach { (index, picture) -> line.addView(createTile(line, index, picture), cell()) }
                lines.addView(line, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
            }
        }

        private fun createTile(line: ViewGroup, index: Int, picture: Screenshot): View {
            val view = line.inflate(R.layout.item_picture_tile)
            with(ItemPictureTileBinding.bind(view)) {
                imageLoader.setImageListItem(pictureView, picture.preview ?: picture.original)
                pictureCardView.onClick { callback(index) }
            }
            return view
        }

        private fun cell() = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
            setMargins(lines.dp(2), 0, lines.dp(2), lines.dp(4))
        }
    }

    private companion object {
        const val COLUMNS = 4
    }
}
