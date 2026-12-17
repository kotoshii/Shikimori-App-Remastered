package com.gnoemes.shikimori.presentation.presenter.forum.converter

import android.content.Context
import com.gnoemes.shikimori.entity.forum.domain.Forum
import com.gnoemes.shikimori.entity.forum.domain.ForumType
import com.gnoemes.shikimori.utils.nameRes
import javax.inject.Inject

class ForumConverterImpl @Inject constructor(
        private val context: Context
) : ForumConverter {

    override fun apply(t: List<Forum>): List<Forum> {
        val list = t.filterNot { it.type in UNLISTABLE }.toMutableList()
        list.add(0, Forum(0, "", ForumType.ALL, ""))
        return list.map { convertForum(it) }
    }

    private fun convertForum(it: Forum): Forum = it.copy(name = context.getString(it.type.nameRes))

    companion object {
        /**
         * Forums `/api/forums` returns but the forum screen must not offer: hidden and premoderation,
         * the moderation forums, absent from shikimori.io's own menu. Their topics can still turn up
         * in "all", which is why the types themselves stay in [ForumType]. (tierlists and reviews were
         * here while `/api/topics` answered 422 for them, 2026-10-01 to at least 2026-12-09; they open
         * since, checked 2026-12-17. tools/check_forums.py checks both lists every week.)
         */
        private val UNLISTABLE = setOf(
                ForumType.HIDDEN,
                ForumType.PREMODERATION
        )
    }
}