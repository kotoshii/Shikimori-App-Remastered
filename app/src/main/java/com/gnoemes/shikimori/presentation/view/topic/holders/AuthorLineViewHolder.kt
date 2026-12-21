package com.gnoemes.shikimori.presentation.view.topic.holders

import com.gnoemes.shikimori.databinding.LayoutAuthorLineSmallBinding
import com.gnoemes.shikimori.entity.common.domain.Type
import com.gnoemes.shikimori.entity.topic.presentation.TopicCardAuthor
import com.gnoemes.shikimori.utils.images.ImageLoader

/**
 * Who wrote a topic and when, in one line; a tap opens the profile: by the id, or through [nicknameCallback] when only the
 * nickname is known. A post's own author line is [TopicUserViewHolder].
 */
class AuthorLineViewHolder(
        private val binding: LayoutAuthorLineSmallBinding,
        private val imageLoader: ImageLoader,
        private val navigationCallback: (Type, Long) -> Unit,
        private val nicknameCallback: (String) -> Unit
) {

    private lateinit var author: TopicCardAuthor

    init {
        binding.authorTapView.setOnClickListener {
            val id = author.id
            if (id != null) navigationCallback(Type.USER, id) else nicknameCallback(author.nickname)
        }
    }

    fun bind(author: TopicCardAuthor, createdDate: String) {
        this.author = author
        imageLoader.setCircleImage(binding.authorAvatarView, author.avatar)
        binding.authorNameView.text = author.nickname
        binding.authorDateView.text = " · $createdDate"
        binding.authorTapView.contentDescription = author.nickname
    }
}
