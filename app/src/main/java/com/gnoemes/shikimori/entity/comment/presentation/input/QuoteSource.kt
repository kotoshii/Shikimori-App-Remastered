package com.gnoemes.shikimori.entity.comment.presentation.input

/** Whose words a quote holds: the comment [id], or the topic [id] for words of its post; and their author. */
data class QuoteSource(val isComment: Boolean, val id: Long, val userId: Long, val nickname: String)
