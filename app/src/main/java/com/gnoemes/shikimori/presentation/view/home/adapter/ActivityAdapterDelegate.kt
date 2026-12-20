package com.gnoemes.shikimori.presentation.view.home.adapter

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.view.View
import android.view.ViewGroup
import androidx.annotation.ColorInt
import androidx.core.graphics.ColorUtils
import androidx.palette.graphics.Palette
import androidx.recyclerview.widget.RecyclerView
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.databinding.ItemHomeActivityBinding
import com.gnoemes.shikimori.entity.app.domain.Theme
import com.gnoemes.shikimori.entity.common.domain.Type
import com.gnoemes.shikimori.entity.home.presentation.ActivityRow
import com.gnoemes.shikimori.utils.activeTheme
import com.gnoemes.shikimori.utils.colorAttr
import com.gnoemes.shikimori.utils.colorStateList
import com.gnoemes.shikimori.utils.images.ImageLoader
import com.gnoemes.shikimori.utils.inflate
import com.gnoemes.shikimori.utils.isDarkTheme
import com.gnoemes.shikimori.utils.visibleIf
import com.hannesdorfmann.adapterdelegates4.AbsListItemAdapterDelegate

class ActivityAdapterDelegate(
        private val imageLoader: ImageLoader,
        private val callback: (Type, Long) -> Unit
) : AbsListItemAdapterDelegate<ActivityRow, Any, ActivityAdapterDelegate.ViewHolder>() {

    //the colour of the last poster, by its address: the page's view is made anew each time the user comes back, and the
    //card would show without its colour until the poster is read again
    private var posterColor: Pair<String?, Int>? = null

    override fun isForViewType(item: Any, items: MutableList<Any>, position: Int): Boolean = item is ActivityRow

    override fun onCreateViewHolder(parent: ViewGroup): ViewHolder = ViewHolder(parent.inflate(R.layout.item_home_activity))

    override fun onBindViewHolder(item: ActivityRow, holder: ViewHolder, payloads: MutableList<Any>) {
        holder.bind(item)
    }

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {

        private val binding = ItemHomeActivityBinding.bind(view)

        private lateinit var item: ActivityRow

        init {
            binding.activityCard.setOnClickListener { callback(item.type, item.id) }
        }

        fun bind(item: ActivityRow) {
            this.item = item

            binding.activityNameView.text = item.name
            binding.activityEntryView.text = item.entry

            binding.activityProgressLine.visibleIf { item.progress != null }
            item.progress?.let { progress ->
                with(binding.activityProgressView) {
                    visibleIf { progress.total > 0 }
                    max = progress.total
                    this.progress = progress.done
                    progressTintList = context.colorStateList(progress.color)
                }
                binding.activityCountView.text = progress.text
            }

            paint(posterColor?.takeIf { it.first == item.imageUrl }?.second)
            imageLoader.setImageListItem(binding.activityPosterView, item.imageUrl) { readColor(it, item.imageUrl) }
        }

        private fun readColor(poster: Bitmap, url: String?) {
            if (posterColor?.first == url) return
            Palette.from(poster).generate { palette ->
                if (palette == null) return@generate
                val color = palette.getVibrantColor(palette.getDominantColor(Color.TRANSPARENT))
                if (color == Color.TRANSPARENT) return@generate
                posterColor = url to color
                //the row may show another title by now
                if (item.imageUrl == url) paint(color)
            }
        }

        /** [color]: the poster's, a light shade of which the card takes; without one, and on Amoled, the card has a ring. */
        private fun paint(@ColorInt color: Int?) {
            val context = itemView.context
            val surface = context.colorAttr(R.attr.colorSurface)
            if (color == null || context.activeTheme == Theme.AMOLED) {
                binding.activityCard.setCardBackgroundColor(surface)
                binding.activityCard.strokeColor = context.colorAttr(R.attr.colorTileBorder)
            } else {
                binding.activityCard.setCardBackgroundColor(ColorUtils.compositeColors(shade(context, color), surface))
                binding.activityCard.strokeColor = Color.TRANSPARENT
            }
        }

        private fun shade(context: Context, @ColorInt color: Int): Int =
                ColorUtils.setAlphaComponent(color, (255 * (if (context.isDarkTheme) 0.2f else 0.12f)).toInt())
    }
}
