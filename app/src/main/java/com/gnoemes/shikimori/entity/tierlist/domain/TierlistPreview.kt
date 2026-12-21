package com.gnoemes.shikimori.entity.tierlist.domain

import org.joda.time.DateTime

/** A tierlist in the site's list of them. */
data class TierlistPreview(
        val id: Long,
        val name: String,
        val author: TierlistAuthor,
        val votesFor: Int,
        val votesAgainst: Int,
        val commentsCount: Long,
        val dateCreated: DateTime,
        /** Its first posters and how many more it has: the same HTML as in the api's topic of a tierlist. */
        val postersHtml: String
)

data class TierlistAuthor(
        /** Null for one without a picture: the site's list has the id only in the picture's address. */
        val id: Long?,
        val nickname: String,
        val avatar: String
)
