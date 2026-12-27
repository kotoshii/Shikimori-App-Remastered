package com.gnoemes.shikimori.presentation.view.contest.details.adapter

import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.databinding.ItemContestPlaceBinding
import com.gnoemes.shikimori.entity.common.domain.Type
import com.gnoemes.shikimori.entity.contest.presentation.ContestPlaceRow
import com.gnoemes.shikimori.utils.color
import com.gnoemes.shikimori.utils.colorAttr
import com.gnoemes.shikimori.utils.grouped
import com.gnoemes.shikimori.utils.images.ImageLoader
import com.gnoemes.shikimori.utils.inflate
import com.gnoemes.shikimori.utils.onClick
import com.gnoemes.shikimori.utils.visibleIf
import com.hannesdorfmann.adapterdelegates4.AbsListItemAdapterDelegate
import kotlin.math.abs

/** A member in the standings of a contest. */
class ContestPlaceAdapterDelegate(
        private val imageLoader: ImageLoader,
        private val callback: (Type, Long) -> Unit
) : AbsListItemAdapterDelegate<ContestPlaceRow, Any, ContestPlaceAdapterDelegate.ViewHolder>() {

    override fun isForViewType(item: Any, items: MutableList<Any>, position: Int): Boolean = item is ContestPlaceRow

    override fun onCreateViewHolder(parent: ViewGroup): ViewHolder = ViewHolder(parent.inflate(R.layout.item_contest_place))

    override fun onBindViewHolder(item: ContestPlaceRow, holder: ViewHolder, payloads: MutableList<Any>) = holder.bind(item)

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {

        private val binding = ItemContestPlaceBinding.bind(view)
        private val context = view.context
        private lateinit var item: ContestPlaceRow

        init {
            itemView.onClick { callback(item.type, item.id) }
        }

        fun bind(item: ContestPlaceRow) {
            this.item = item
            //the site has no page of a member that it has deleted
            itemView.isClickable = item.name != null

            binding.placeView.text = item.place.toString()
            binding.placeView.setTextColor(context.colorAttr(if (item.place <= TOP_PLACES) R.attr.colorSecondary else R.attr.colorOnPrimarySecondary))
            binding.moveView.visibleIf { item.move != 0 }
            binding.moveView.text = (if (item.move > 0) "+" else "−") + abs(item.move)
            binding.moveView.setTextColor(if (item.move > 0) context.color(R.color.vote_up) else context.colorAttr(R.attr.colorVoteDown))

            imageLoader.setImageListItem(binding.pictureView, item.posterUrl)
            binding.nameView.text = item.name ?: context.getString(R.string.contest_unknown_member)
            binding.votesView.text = listOfNotNull(
                    context.resources.getQuantityString(R.plurals.contest_votes, item.votes, item.votes.grouped()),
                    item.studio
            ).joinToString(" · ")

            val whole = item.points.toInt()
            val isWhole = item.points == whole.toDouble()
            binding.pointsView.text = if (isWhole) whole.toString() else "$whole,5"
            binding.pointsLabelView.text = if (isWhole) context.resources.getQuantityString(R.plurals.contest_points, whole)
            else context.getString(R.string.contest_points_half)
        }
    }

    private companion object {
        const val TOP_PLACES = 3
    }
}
