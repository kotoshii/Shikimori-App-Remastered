package com.gnoemes.shikimori.data.repository.topic

import com.gnoemes.shikimori.data.network.TopicApi
import com.gnoemes.shikimori.data.repository.topic.converter.ForumResponseConverter
import com.gnoemes.shikimori.data.repository.topic.converter.TopicResponseConverter
import com.gnoemes.shikimori.entity.forum.domain.Forum
import com.gnoemes.shikimori.entity.forum.domain.ForumType
import com.gnoemes.shikimori.entity.topic.domain.Topic
import com.gnoemes.shikimori.entity.topic.domain.TopicType
import com.gnoemes.shikimori.entity.common.domain.Page
import io.reactivex.Maybe
import io.reactivex.Single
import javax.inject.Inject

class TopicRepositoryImpl @Inject constructor(
        private val api: TopicApi,
        private val converter: TopicResponseConverter,
        private val forumConverter: ForumResponseConverter
) : TopicRepository {

    override fun getList(page: Int, limit: Int, type: ForumType): Single<Page<Topic>> =
            api.getList(page, limit, type.type)
                    .map { Page.endsWhenEmpty(it, limit) }
                    .map { it.map(converter::apply) }

    override fun getHotTopics(limit: Int): Single<List<Topic>> = api.getHot(limit).map(converter)

    override fun getDetails(id: Long): Single<Topic> = api.getDetails(id).map { converter.convertResponse(it) }

    override fun getLinkedTopicId(linkedType: String, linkedId: Long): Maybe<Long> =
            api.getList(1, 1, null, linkedType, linkedId)
                    .flatMapMaybe { topics -> topics.firstOrNull()?.let { Maybe.just(it.id) } ?: Maybe.empty() }

    //the news that the contest started and that it finished are linked to it too
    override fun getContestTopic(contestId: Long): Maybe<Topic> =
            api.getList(1, 10, null, "Contest", contestId)
                    .map(converter)
                    .flatMapMaybe { topics -> topics.firstOrNull { it.type == TopicType.CONTEST }?.let { Maybe.just(it) } ?: Maybe.empty() }

    override fun getForums(): Single<List<Forum>> = api.getForums().map(forumConverter)
}