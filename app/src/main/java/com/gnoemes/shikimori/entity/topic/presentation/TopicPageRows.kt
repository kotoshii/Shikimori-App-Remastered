package com.gnoemes.shikimori.entity.topic.presentation

import com.gnoemes.shikimori.entity.common.presentation.richtext.Block
import com.gnoemes.shikimori.entity.common.presentation.richtext.RichText
import com.gnoemes.shikimori.entity.topic.domain.CritiqueScore
import com.gnoemes.shikimori.entity.user.domain.UserBrief

/*
 * The topic page is one list (P8-T4, the one-list step): TopicViewModelConverter makes the post's rows, TopicPresenter adds
 * the comments', TopicAdapter shows them. Besides these, the rows are the post's author (TopicUserViewModel), a collection's
 * titles (SearchItem), the comments (CommentViewModel) and the line of a part that did not load (BlockErrorRow).
 */

/** The parts of the page that load apart from the post. */
enum class TopicBlock {
    /** A review's opinion and votes. */
    REVIEW,
    COMMENTS
}

/** The whole page until the topic loads. */
object TopicSkeletonRow

/** The topic's kind, and a news's own tags, which are plain. [isOpinionLoading]: a grey tag stands for a review's opinion, after the kind. */
data class TopicTagsRow(val tags: List<TopicTagViewModel>, val plainTags: List<String>, val isOpinionLoading: Boolean = false)

/** The buttons of the topic's author, and of an admin of its club: one at least. */
data class TopicOwnRow(val canEdit: Boolean, val canEditOnSite: Boolean, val canDelete: Boolean, val isBeingDeleted: Boolean)

/** The post's title. */
data class TopicTitleRow(val title: String)

/** What the topic is about: its name can stand here in the title's place. */
data class TopicLinkedRow(val linked: TopicCardLinkedViewModel)

/** The same while it loads: the api does not say which title a review is about, so that is asked for apart. */
object TopicLinkedSkeletonRow

/** «Открыть на сайте»: a collection. */
object TopicOpenSiteRow

/** «Открыть тирлист»: a tierlist's topic has nothing of the tierlist itself. */
object TopicOpenTierlistRow

/** The scores a critique's author gave. */
data class TopicScoresRow(
        /** Null when there is none among them. */
        val overall: Int?,
        val scores: List<CritiqueScore>
)

/** The readers' votes, with «Оценить на сайте». */
data class TopicVotesRow(val votes: TopicVotesViewModel)

/** The same while they load: a review's come apart from the post, as the api does not have them. */
object TopicVotesSkeletonRow

/**
 * One top-level part of the post: [index] in [text]'s blocks. A long post is built part by part as it
 * scrolls in (P8-T4 Q29: «Архитектура в Аниме» has 201 parts); the whole text comes along for what spans
 * the parts (the zoom gallery, what is opened).
 */
data class TopicPostPartRow(
        val text: RichText,
        val index: Int,
        /** The space over it; null for the text's own between its parts. */
        val gapDp: Int?
) {
    val isHeading: Boolean
        get() = text.blocks[index] is Block.Heading
}

/** The tabs of a collection with two groups or more, with [gapDp] over them; the rows of the [chosen] one follow (TopicPresenter). */
data class TopicGroupsRow(val groups: List<TopicGroup>, val chosen: Int, val gapDp: Int)

/** [rows]: the group's whole name, when it has one, and its posters. */
data class TopicGroup(val name: String, val rows: List<Any>)

/** The line under the post, with [gapDp] over it. */
data class TopicPostEndRow(val gapDp: Int)

/** «Комментарии», with the api's own number: a comment written or deleted here does not change it until the topic loads again. */
data class CommentsHeaderRow(val count: Long)

/** «Загрузить ещё …»: the next page of older comments. [isLoading]: that page is on its way, and the button says so. */
data class CommentsMoreRow(val text: String, val isLoading: Boolean)

/** One of the grey comments in the place of a page that loads. */
object CommentSkeletonRow

/** The user's own comment on its way to the server, after the others. */
data class CommentSendingRow(val user: UserBrief)

/** «Нет комментариев», the page's last row. */
object NoCommentsRow
