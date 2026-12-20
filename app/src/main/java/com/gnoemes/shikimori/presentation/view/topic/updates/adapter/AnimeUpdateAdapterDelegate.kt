package com.gnoemes.shikimori.presentation.view.topic.updates.adapter

import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.databinding.ItemAnimeUpdateBinding
import com.gnoemes.shikimori.entity.common.domain.Type
import com.gnoemes.shikimori.entity.topic.presentation.AnimeUpdateViewModel
import com.gnoemes.shikimori.utils.bindTag
import com.gnoemes.shikimori.utils.images.ImageLoader
import com.gnoemes.shikimori.utils.inflate
import com.gnoemes.shikimori.utils.visibleIf
import com.hannesdorfmann.adapterdelegates4.AbsListItemAdapterDelegate

class AnimeUpdateAdapterDelegate(
        private val imageLoader: ImageLoader,
        private val navigationCallback: (Type, Long) -> Unit
) : AbsListItemAdapterDelegate<AnimeUpdateViewModel, Any, AnimeUpdateAdapterDelegate.ViewHolder>() {

    override fun isForViewType(item: Any, items: MutableList<Any>, position: Int): Boolean = item is AnimeUpdateViewModel

    override fun onCreateViewHolder(parent: ViewGroup): ViewHolder = ViewHolder(parent.inflate(R.layout.item_anime_update))

    override fun onBindViewHolder(item: AnimeUpdateViewModel, holder: ViewHolder, payloads: MutableList<Any>) {
        holder.bind(item)
    }

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {

        private val binding = ItemAnimeUpdateBinding.bind(view)

        private lateinit var item: AnimeUpdateViewModel

        init {
            //the title itself: the update has no text, and the site opens the title too
            itemView.setOnClickListener { navigationCallback(Type.ANIME, item.animeId) }
        }

        fun bind(item: AnimeUpdateViewModel) {
            this.item = item

            imageLoader.setImageListItem(binding.updatePosterView, item.imageUrl)
            binding.updateNameView.text = item.name
            binding.updateTagView.bindTag(item.tag)
            binding.updateDateView.text = item.createdDate
            binding.updateDetailsView.text = item.details
            binding.updateDetailsView.visibleIf { item.details != null }
        }
    }
}
