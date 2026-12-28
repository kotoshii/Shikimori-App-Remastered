package com.gnoemes.shikimori.presentation.view.clubs.details.adapter

import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.databinding.ItemClubHeadBinding
import com.gnoemes.shikimori.entity.club.presentation.ClubHeadRow
import com.gnoemes.shikimori.utils.grouped
import com.gnoemes.shikimori.utils.images.ImageLoader
import com.gnoemes.shikimori.utils.inflate
import com.hannesdorfmann.adapterdelegates4.AbsListItemAdapterDelegate

/** The top of a club's page: its logo, its name, its rules and its numbers. */
class ClubHeadAdapterDelegate(
        private val imageLoader: ImageLoader
) : AbsListItemAdapterDelegate<ClubHeadRow, Any, ClubHeadAdapterDelegate.ViewHolder>() {

    override fun isForViewType(item: Any, items: MutableList<Any>, position: Int): Boolean = item is ClubHeadRow

    override fun onCreateViewHolder(parent: ViewGroup): ViewHolder = ViewHolder(parent.inflate(R.layout.item_club_head))

    override fun onBindViewHolder(item: ClubHeadRow, holder: ViewHolder, payloads: MutableList<Any>) = holder.bind(item)

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {

        private val binding = ItemClubHeadBinding.bind(view)

        fun bind(item: ClubHeadRow) {
            binding.clubLogoView.bind(imageLoader, item.club.logoUrl, item.club.isLogoHidden)
            binding.clubNameView.text = item.club.name
            binding.clubRuleView.text = item.club.description
            binding.clubNumbersView.text = numbers(item)
        }

        private fun numbers(item: ClubHeadRow): String {
            val resources = itemView.resources
            val members = resources.getQuantityString(R.plurals.club_members_count, item.membersCount, item.membersCount.grouped())
            val count = item.commentsCount ?: return members
            val comments = resources.getQuantityString(R.plurals.club_comments_count, count.toInt(), count.grouped())
            return resources.getString(R.string.club_numbers, members, comments)
        }
    }
}
