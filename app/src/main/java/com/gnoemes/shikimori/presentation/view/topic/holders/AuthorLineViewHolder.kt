package com.gnoemes.shikimori.presentation.view.topic.holders

import com.gnoemes.shikimori.databinding.LayoutAuthorLineSmallBinding
import com.gnoemes.shikimori.entity.common.domain.Type
import com.gnoemes.shikimori.entity.user.domain.UserBrief
import com.gnoemes.shikimori.utils.images.ImageLoader

/** Who wrote a topic and when, in one line; a tap opens the profile. A post's own author line is [TopicUserViewHolder]. */
class AuthorLineViewHolder(
        private val binding: LayoutAuthorLineSmallBinding,
        private val imageLoader: ImageLoader,
        private val navigationCallback: (Type, Long) -> Unit
) {

    private lateinit var user: UserBrief

    init {
        binding.authorTapView.setOnClickListener { navigationCallback(Type.USER, user.id) }
    }

    fun bind(user: UserBrief, createdDate: String) {
        this.user = user
        imageLoader.setCircleImage(binding.authorAvatarView, user.avatar)
        binding.authorNameView.text = user.nickname
        binding.authorDateView.text = " · $createdDate"
        binding.authorTapView.contentDescription = user.nickname
    }
}
