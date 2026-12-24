package com.gnoemes.shikimori.domain.topic

import com.gnoemes.shikimori.entity.app.domain.Constants
import com.gnoemes.shikimori.entity.forum.domain.Forum
import com.gnoemes.shikimori.entity.forum.domain.ForumType
import com.gnoemes.shikimori.entity.topic.domain.Topic
import com.gnoemes.shikimori.entity.common.domain.Page
import com.gnoemes.shikimori.entity.common.domain.WriteResult
import io.reactivex.Maybe
import io.reactivex.Single

interface TopicInteractor {

    fun getList(type: ForumType, page: Int, limit: Int = Constants.DEFAULT_LIMIT): Single<Page<Topic>>

    /** The first [count] topics of a list, for a block of that size. */
    fun getFirst(type: ForumType, count: Int): Single<List<Topic>>

    /** «Темы дня»: the most commented topics of the last 24 hours, in that order. The api gives 10 at most. */
    fun getHotTopics(limit: Int = 10): Single<List<Topic>>

    fun getDetails(id: Long): Single<Topic>

    /** A collection's topic as the lists have it: with the collection's marks, which [getDetails] does not have. */
    fun getCollectionTopic(collectionId: Long): Maybe<Topic>

    /** The lists are without the topics that the user ignores. */
    fun isIgnored(id: Long): Single<Boolean>

    /** Whether it could not be loaded which topics the user ignores, so they are in the lists; true once for each failed load. */
    fun takeIgnoredFailure(): Boolean

    /** The result says whether the topic is ignored now. */
    fun setIgnored(id: Long, isIgnored: Boolean): Single<WriteResult<Boolean>>

    fun delete(id: Long): Single<WriteResult<Unit>>

    /** The review with its topic; [id] is the review's own. */
    fun deleteReview(id: Long): Single<WriteResult<Unit>>

    fun getForums(): Single<List<Forum>>

}