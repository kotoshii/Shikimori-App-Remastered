package com.gnoemes.shikimori.data.repository.topic

import com.gnoemes.shikimori.entity.forum.domain.Forum
import com.gnoemes.shikimori.entity.forum.domain.ForumType
import com.gnoemes.shikimori.entity.topic.domain.Topic
import com.gnoemes.shikimori.entity.common.domain.Page
import com.gnoemes.shikimori.entity.common.domain.WriteResult
import io.reactivex.Maybe
import io.reactivex.Single

interface TopicRepository {

    fun getList(page: Int, limit: Int, type: ForumType): Single<Page<Topic>>

    fun getHotTopics(limit: Int): Single<List<Topic>>

    fun getDetails(id: Long): Single<Topic>

    fun delete(id: Long): Single<WriteResult<Unit>>

    /** The review with its topic; [id] is the review's own. */
    fun deleteReview(id: Long): Single<WriteResult<Unit>>

    /**
     * The topic of an entry that has one (`linkedType` as the api names it: `Collection`, `Article`, `Critique`,
     * `Review`); empty when the api gives none, as for an 18+ topic the user hides.
     */
    fun getLinkedTopicId(linkedType: String, linkedId: Long): Maybe<Long>

    /** The topic where a contest is discussed; empty when the api gives none. */
    fun getContestTopic(contestId: Long): Maybe<Topic>

    fun getForums(): Single<List<Forum>>
}