package com.gnoemes.shikimori.domain.topic

import com.gnoemes.shikimori.data.repository.topic.TopicRepository
import com.gnoemes.shikimori.entity.forum.domain.Forum
import com.gnoemes.shikimori.entity.forum.domain.ForumType
import com.gnoemes.shikimori.entity.topic.domain.ClubTopics
import com.gnoemes.shikimori.entity.topic.domain.Topic
import com.gnoemes.shikimori.entity.topic.domain.TopicLink
import com.gnoemes.shikimori.entity.topic.domain.TopicLinkEdit
import com.gnoemes.shikimori.utils.applyCompleteSchedulers
import com.gnoemes.shikimori.utils.applyErrorHandlerAndSchedulers
import com.gnoemes.shikimori.utils.applySingleSchedulers
import com.gnoemes.shikimori.entity.common.domain.Page
import com.gnoemes.shikimori.entity.common.domain.WriteResult
import io.reactivex.Completable
import io.reactivex.Maybe
import io.reactivex.Single
import javax.inject.Inject

class TopicInteractorImpl @Inject constructor(
        private val repository: TopicRepository
) : TopicInteractor {

    override fun getList(type: ForumType, page: Int, limit: Int): Single<Page<Topic>> =
            repository.getList(page, limit, type)
                    .applyErrorHandlerAndSchedulers()

    override fun getFirst(type: ForumType, count: Int, spare: Int): Single<List<Topic>> =
            repository.getFirst(type, count, spare)
                    .applyErrorHandlerAndSchedulers()

    override fun getHotTopics(limit: Int): Single<List<Topic>> =
            repository.getHotTopics(limit)
                    .applyErrorHandlerAndSchedulers()

    override fun getDetails(id: Long): Single<Topic> =
            repository.getDetails(id)
                    .applyErrorHandlerAndSchedulers()

    override fun getOwnTitle(id: Long): Single<String> =
            repository.getOwnTitle(id)
                    .applyErrorHandlerAndSchedulers()

    override fun getCollectionTopic(collectionId: Long): Maybe<Topic> =
            repository.getCollectionTopic(collectionId)
                    .applyErrorHandlerAndSchedulers()

    override fun getReviewTopic(reviewId: Long): Maybe<Topic> =
            repository.getReviewTopic(reviewId)
                    .applyErrorHandlerAndSchedulers()

    override fun getContestTopic(contestId: Long): Maybe<Topic> =
            repository.getContestTopic(contestId, withIgnored = true)
                    .applyErrorHandlerAndSchedulers()

    override fun getFirstClubTopics(clubId: Long, count: Int): Single<ClubTopics> =
            repository.getFirstClubTopics(clubId, count)
                    .applyErrorHandlerAndSchedulers()

    override fun getFirstClubCollections(clubId: Long): Single<List<Topic>> =
            repository.getFirstClubCollections(clubId)
                    .applyErrorHandlerAndSchedulers()

    override fun getClubTopics(clubId: Long, page: Int, limit: Int): Single<Page<Topic>> =
            repository.getClubTopics(clubId, page, limit)
                    .applyErrorHandlerAndSchedulers()

    override fun getClubCollections(clubId: Long, page: Int): Single<Page<Topic>> =
            repository.getClubCollections(clubId, page)
                    .applyErrorHandlerAndSchedulers()

    override fun isIgnored(id: Long): Single<Boolean> =
            repository.isIgnored(id)
                    .applySingleSchedulers()

    override fun loadIgnored(): Completable =
            repository.loadIgnored()
                    .applyCompleteSchedulers()

    override fun takeIgnoredFailure(): Boolean = repository.takeIgnoredFailure()

    //the writes fold their errors into the result, so only the threads are set here
    override fun setIgnored(id: Long, isIgnored: Boolean): Single<WriteResult<Boolean>> =
            repository.setIgnored(id, isIgnored)
                    .applySingleSchedulers()

    override fun create(title: String, body: String, section: ForumType, link: TopicLink?): Single<WriteResult<Long>> =
            repository.create(title, body, section, link)
                    .applySingleSchedulers()

    override fun update(id: Long, title: String, body: String, link: TopicLinkEdit): Single<WriteResult<Long>> =
            repository.update(id, title, body, link)
                    .applySingleSchedulers()

    override fun delete(id: Long): Single<WriteResult<Unit>> =
            repository.delete(id)
                    .applySingleSchedulers()

    override fun deleteReview(id: Long): Single<WriteResult<Unit>> =
            repository.deleteReview(id)
                    .applySingleSchedulers()

    override fun getForums(): Single<List<Forum>> =
            repository.getForums()
                    .applyErrorHandlerAndSchedulers()
}