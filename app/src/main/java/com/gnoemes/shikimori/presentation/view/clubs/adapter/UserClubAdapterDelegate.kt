package com.gnoemes.shikimori.presentation.view.clubs.adapter

import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.databinding.ItemUserMoreBinding
import com.gnoemes.shikimori.entity.club.presentation.ClubNumbersState
import com.gnoemes.shikimori.entity.club.presentation.UserClubViewModel
import com.gnoemes.shikimori.entity.common.domain.Type
import com.gnoemes.shikimori.utils.images.ImageLoader
import com.gnoemes.shikimori.utils.inflate
import com.gnoemes.shikimori.utils.onClick
import com.gnoemes.shikimori.utils.visible
import com.gnoemes.shikimori.utils.visibleIf
import com.hannesdorfmann.adapterdelegates4.AbsListItemAdapterDelegate

class UserClubAdapterDelegate(
        private val imageLoader: ImageLoader,
        private val callback: (Type, Long) -> Unit
) : AbsListItemAdapterDelegate<UserClubViewModel, Any, UserClubAdapterDelegate.ViewHolder>() {

    override fun isForViewType(item: Any, items: MutableList<Any>, position: Int): Boolean =
            item is UserClubViewModel

    override fun onCreateViewHolder(parent: ViewGroup): ViewHolder =
            ViewHolder(parent.inflate(R.layout.item_user_more))

    override fun onBindViewHolder(item: UserClubViewModel, holder: ViewHolder, payloads: MutableList<Any>) {
        holder.bind(item)
    }

    override fun onViewAttachedToWindow(holder: RecyclerView.ViewHolder) {
        super.onViewAttachedToWindow(holder)
        (holder as? ViewHolder)?.playSkeleton()
    }

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {

        val binding = ItemUserMoreBinding.bind(view)

        private lateinit var item: UserClubViewModel

        init {
            binding.container.onClick { callback.invoke(Type.CLUB, item.id) }
            //it holds the row's place for the logo
            binding.avatarView.visibility = View.INVISIBLE
            binding.clubLogoView.visible()
        }

        fun bind(item: UserClubViewModel) {
            this.item = item

            binding.clubLogoView.bind(imageLoader, item.logoUrl, item.isLogoHidden)
            binding.nameView.text = item.name
            binding.lastOnlineView.text = item.description
            bindNumbers(item.numbers)
        }

        private fun bindNumbers(numbers: ClubNumbersState?) = with(binding.clubNumbersView) {
            root.visibleIf { numbers != null }
            numbersGroup.visibleIf { numbers is ClubNumbersState.Loaded }
            numbersSkeleton.visibleIf { numbers is ClubNumbersState.Loading }
            playSkeleton()
            if (numbers !is ClubNumbersState.Loaded) return@with

            membersView.text = numbers.members
            commentsView.text = numbers.comments
            commentsView.visibleIf { numbers.comments != null }
            commentsIconView.visibleIf { numbers.comments != null }
            imageLoader.setCircleImage(ownerAvatarView, numbers.ownerAvatar)
            ownerView.text = numbers.owner
        }

        /** Also for a row that comes back to the screen without a bind: the shimmer stops when the row leaves it. */
        fun playSkeleton() = with(binding.clubNumbersView.numbersSkeleton) {
            if (item.numbers is ClubNumbersState.Loading) startShimmer() else stopShimmer()
        }

    }
}