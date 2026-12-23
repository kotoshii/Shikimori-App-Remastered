package com.gnoemes.shikimori.entity.editor.domain

/** Who wrote a topic or a comment, for the input's «Топик или комментарий» dialog. */
data class PostAuthor(
        val postId: Long,
        val userId: Long,
        val nickname: String
)
