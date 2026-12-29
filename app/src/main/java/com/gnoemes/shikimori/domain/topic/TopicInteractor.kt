package com.gnoemes.shikimori.domain.topic

import com.gnoemes.shikimori.entity.app.domain.Constants
import com.gnoemes.shikimori.entity.forum.domain.Forum
import com.gnoemes.shikimori.entity.forum.domain.ForumType
import com.gnoemes.shikimori.entity.topic.domain.ClubTopics
import com.gnoemes.shikimori.entity.topic.domain.Topic
import com.gnoemes.shikimori.entity.topic.domain.TopicLink
import com.gnoemes.shikimori.entity.topic.domain.TopicLinkEdit
import com.gnoemes.shikimori.entity.common.domain.Page
import com.gnoemes.shikimori.entity.common.domain.WriteResult
import io.reactivex.Completable
import io.reactivex.Maybe
import io.reactivex.Single

interface TopicInteractor {

    fun getList(type: ForumType, page: Int, limit: Int = Constants.DEFAULT_LIMIT): Single<Page<Topic>>

    /** The first [count] topics of a list, for a block of that size; [spare] more are asked for, in case the user ignores some. */
    fun getFirst(type: ForumType, count: Int, spare: Int = 0): Single<List<Topic>>

    /** «Темы дня»: the most commented topics of the last 24 hours, in that order. The api gives 10 at most. */
    fun getHotTopics(limit: Int = 10): Single<List<Topic>>

    fun getDetails(id: Long): Single<Topic>

    /** The author's own title of a topic with a link: [getDetails] has the name of what it is linked to in its place. */
    fun getOwnTitle(id: Long): Single<String>

    /** A collection's topic as the lists have it: with the collection's marks, which [getDetails] does not have. */
    fun getCollectionTopic(collectionId: Long): Maybe<Topic>

    /** A review's topic, with its whole text: the api has no other answer for a review. [reviewId]: the review's own. */
    fun getReviewTopic(reviewId: Long): Maybe<Topic>

    /** The topic where a contest is discussed, also when the user ignores it; empty when the api gives none. */
    fun getContestTopic(contestId: Long): Maybe<Topic>

    /**
     * The latest [count] topics of a club and of its pages, but for the club's own one, which comes apart. Without those the user
     * ignores: the next ones stand in for them.
     */
    fun getFirstClubTopics(clubId: Long, count: Int): Single<ClubTopics>

    /** The topics of the collections that a club links to, 4 at most, without those the user ignores. */
    fun getFirstClubCollections(clubId: Long): Single<List<Topic>>

    /** All of them, a page at a time, without the club's own one. */
    fun getClubTopics(clubId: Long, page: Int, limit: Int): Single<Page<Topic>>

    /** All of them, a page at a time: the api's page is 4. */
    fun getClubCollections(clubId: Long, page: Int): Single<Page<Topic>>

    /** The lists are without the topics that the user ignores. */
    fun isIgnored(id: Long): Single<Boolean>

    /** Which topics the user ignores, for the lists that load right after it. Never fails: [takeIgnoredFailure] says so. */
    fun loadIgnored(): Completable

    /** Whether it could not be loaded which topics the user ignores, so they are in the lists; true once for each failed load. */
    fun takeIgnoredFailure(): Boolean

    /** The result says whether the topic is ignored now. */
    fun setIgnored(id: Long, isIgnored: Boolean): Single<WriteResult<Boolean>>

    /** A new topic of the user's in [section]; the result is its id. */
    fun create(title: String, body: String, section: ForumType, link: TopicLink?): Single<WriteResult<Long>>

    /** The section of a topic cannot be changed (API_COVERAGE.md §5.2). */
    fun update(id: Long, title: String, body: String, link: TopicLinkEdit): Single<WriteResult<Long>>

    fun delete(id: Long): Single<WriteResult<Unit>>

    /** The review with its topic; [id] is the review's own. */
    fun deleteReview(id: Long): Single<WriteResult<Unit>>

    fun getForums(): Single<List<Forum>>

}