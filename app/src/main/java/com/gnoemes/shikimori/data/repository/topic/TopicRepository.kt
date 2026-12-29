package com.gnoemes.shikimori.data.repository.topic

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

interface TopicRepository {

    /** Every list is without the topics that the user ignores. */
    fun getList(page: Int, limit: Int, type: ForumType): Single<Page<Topic>>

    /**
     * The first [count] topics of a list, for a block of that size: the next ones stand in for those that the user ignores.
     * With [spare] ones asked for at once, that mostly takes no second request.
     */
    fun getFirst(type: ForumType, count: Int, spare: Int = 0): Single<List<Topic>>

    fun getHotTopics(limit: Int): Single<List<Topic>>

    fun getDetails(id: Long): Single<Topic>

    /** The author's own title of a topic with a link, which every other call here names after what it is linked to ([OwnTopicTitles]). */
    fun getOwnTitle(id: Long): Single<String>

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

    /**
     * The topic of an entry that has one (`linkedType` as the api names it: `Collection`, `Article`, `Critique`,
     * `Review`); empty when the api gives none, as for an 18+ topic the user hides.
     */
    fun getLinkedTopicId(linkedType: String, linkedId: Long): Maybe<Long>

    /** A collection's topic as the lists have it: with the collection's marks, which [getDetails] does not have. */
    fun getCollectionTopic(collectionId: Long): Maybe<Topic>

    /** A review's topic, with its whole text: the api has no other answer for a review. [reviewId]: the review's own. */
    fun getReviewTopic(reviewId: Long): Maybe<Topic>

    /** The topic where a contest is discussed; empty when the api gives none, and, not [withIgnored], when the user ignores it. */
    fun getContestTopic(contestId: Long, withIgnored: Boolean = false): Maybe<Topic>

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

    fun getForums(): Single<List<Forum>>
}