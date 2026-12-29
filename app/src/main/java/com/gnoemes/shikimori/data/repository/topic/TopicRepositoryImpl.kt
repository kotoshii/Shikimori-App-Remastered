package com.gnoemes.shikimori.data.repository.topic

import com.gnoemes.shikimori.data.local.topic.WrittenTopics
import com.gnoemes.shikimori.data.network.TopicApi
import com.gnoemes.shikimori.data.network.TopicWriteApi
import com.gnoemes.shikimori.data.repository.common.WriteAnswerReader
import com.gnoemes.shikimori.data.repository.topic.converter.ForumResponseConverter
import com.gnoemes.shikimori.data.repository.topic.converter.TopicResponseConverter
import com.gnoemes.shikimori.data.repository.user.UserRepository
import com.gnoemes.shikimori.entity.forum.domain.Forum
import com.gnoemes.shikimori.entity.forum.domain.ForumType
import com.gnoemes.shikimori.entity.topic.data.TopicCreateBody
import com.gnoemes.shikimori.entity.topic.data.TopicCreateRequest
import com.gnoemes.shikimori.entity.topic.data.TopicResponse
import com.gnoemes.shikimori.entity.topic.domain.ClubTopics
import com.gnoemes.shikimori.entity.topic.domain.Topic
import com.gnoemes.shikimori.entity.topic.domain.TopicLink
import com.gnoemes.shikimori.entity.topic.domain.TopicLinkEdit
import com.gnoemes.shikimori.entity.topic.domain.TopicType
import com.gnoemes.shikimori.entity.common.domain.ListStart
import com.gnoemes.shikimori.entity.common.domain.Page
import com.gnoemes.shikimori.entity.common.domain.WriteResult
import com.gnoemes.shikimori.entity.common.domain.isDeleted
import com.google.gson.GsonBuilder
import io.reactivex.Completable
import io.reactivex.Maybe
import io.reactivex.Single
import io.reactivex.functions.BiFunction
import okhttp3.MediaType
import okhttp3.RequestBody
import okhttp3.ResponseBody
import retrofit2.Response
import javax.inject.Inject

class TopicRepositoryImpl @Inject constructor(
        private val api: TopicApi,
        private val writeApi: TopicWriteApi,
        private val reader: WriteAnswerReader,
        private val ignored: IgnoredTopics,
        private val ownTitles: OwnTopicTitles,
        private val userRepository: UserRepository,
        private val written: WrittenTopics,
        private val converter: TopicResponseConverter,
        private val forumConverter: ForumResponseConverter
) : TopicRepository {

    override fun getList(page: Int, limit: Int, type: ForumType): Single<Page<Topic>> =
            pageWithoutIgnored(page, api.getList(page, limit, type.type).map { Page.endsWhenEmpty(it, limit) })

    override fun getFirst(type: ForumType, count: Int, spare: Int): Single<List<Topic>> =
            firstTopics(count) { page -> getList(page, count + spare, type) }

    //which topics the user ignores is asked anew with a list's first page
    private fun pageWithoutIgnored(page: Int, topics: Single<Page<TopicResponse>>): Single<Page<Topic>> =
            withoutIgnored(if (page == 1) ignored.load() else ignored.get(), topics.map { it.map(converter::apply) }) { loaded, ids ->
                loaded.map { rows -> rows.filterNot { it.id in ids } }
            }

    //the ids first: they are asked for on a thread of their own, so both requests run at once
    private fun <T : Any> withoutIgnored(ids: Single<Set<Long>>, topics: Single<T>, drop: (T, Set<Long>) -> T): Single<T> =
            Single.zip(ids, topics, BiFunction { ignoredIds, loaded -> drop(loaded, ignoredIds) })

    override fun getHotTopics(limit: Int): Single<List<Topic>> =
            //always all of them: the others stand in for those that the user ignores
            withoutIgnored(ignored.load(), api.getHot(HOT_TOPICS).map(converter)) { topics, ids -> topics.filterNot { it.id in ids }.take(limit) }

    override fun getDetails(id: Long): Single<Topic> = api.getDetails(id).map { converter.convertResponse(it) }

    override fun getOwnTitle(id: Long): Single<String> = ownTitles.get(id)

    override fun isIgnored(id: Long): Single<Boolean> = ignored.get().map { id in it }

    override fun loadIgnored(): Completable = ignored.load().ignoreElement()

    override fun takeIgnoredFailure(): Boolean = ignored.takeFailure()

    override fun setIgnored(id: Long, isIgnored: Boolean): Single<WriteResult<Boolean>> =
            (if (isIgnored) writeApi.ignore(id) else writeApi.unignore(id))
                    .map { response -> reader.read(response, reader::ignored) }
                    .doOnSuccess { if (it is WriteResult.Done) ignored.set(id, it.value) }
                    .onErrorReturn(reader::failed)

    override fun create(title: String, body: String, section: ForumType, link: TopicLink?): Single<WriteResult<Long>> =
            Single.zip(userRepository.getMyUserId(), getForumId(section), BiFunction { userId: Long, forumId: Long ->
                TopicCreateRequest(TopicCreateBody(title, body, forumId, userId, PLAIN_TOPIC, link?.id, link?.type))
            })
                    .flatMap(writeApi::create)
                    .map { reader.read(it, reader::savedId) }
                    .doOnSuccess { if (it is WriteResult.Done) written.add(section) }
                    .onErrorReturn(reader::failed)

    //a section that the site no longer has fails here, before anything is written
    private fun getForumId(section: ForumType): Single<Long> =
            api.getForums().map { forums -> forums.first { it.type == section }.id }

    override fun update(id: Long, title: String, body: String, link: TopicLinkEdit): Single<WriteResult<Long>> =
            writeApi.update(id, updateRequest(title, body, link))
                    .map { reader.read(it, reader::savedId) }
                    .doOnSuccess { if (it is WriteResult.Done) written.addChange(id) }
                    .onErrorReturn(reader::failed)

    //a link that is left out stays, and one that is null goes (live 2026-12-24)
    private fun updateRequest(title: String, body: String, link: TopicLinkEdit): RequestBody {
        val topic = linkedMapOf<String, Any?>("title" to title, "body" to body)
        if (link is TopicLinkEdit.Set) {
            topic["linked_id"] = link.link?.id
            topic["linked_type"] = link.link?.type
        }
        return RequestBody.create(JSON, WITH_NULLS.toJson(mapOf("topic" to topic)))
    }

    override fun delete(id: Long): Single<WriteResult<Unit>> = readDelete(writeApi.delete(id))

    override fun deleteReview(id: Long): Single<WriteResult<Unit>> =
            readDelete(writeApi.deleteReview(id))
                    .doOnSubscribe { written.startReviewDelete(id) }
                    .doOnSuccess { written.endReviewDelete(id, isGone = it.isDeleted) }

    //an empty answer is a refusal, not a delete (WriteAnswerReader)
    private fun readDelete(answer: Single<Response<ResponseBody>>): Single<WriteResult<Unit>> =
            answer.map { response -> reader.read(response) { json -> reader.notice(json)?.let { Unit } } }
                    .onErrorReturn(reader::failed)

    override fun getLinkedTopicId(linkedType: String, linkedId: Long): Maybe<Long> =
            api.getList(1, 1, null, linkedType, linkedId)
                    .flatMapMaybe { topics -> topics.firstOrNull()?.let { Maybe.just(it.id) } ?: Maybe.empty() }

    override fun getCollectionTopic(collectionId: Long): Maybe<Topic> = getEntryTopic("Collection", collectionId)

    override fun getReviewTopic(reviewId: Long): Maybe<Topic> = getEntryTopic("Review", reviewId)

    private fun getEntryTopic(linkedType: String, linkedId: Long): Maybe<Topic> =
            api.getList(1, 1, null, linkedType, linkedId).map(converter)
                    .flatMapMaybe { topics -> topics.firstOrNull()?.let { Maybe.just(it) } ?: Maybe.empty() }

    //the news that the contest started and that it finished are linked to it too
    override fun getContestTopic(contestId: Long, withIgnored: Boolean): Maybe<Topic> {
        val linked = api.getList(1, 10, null, "Contest", contestId).map(converter)
        val shown = if (withIgnored) linked else withoutIgnored(ignored.get(), linked) { topics, ids -> topics.filterNot { it.id in ids } }
        return shown.flatMapMaybe { topics -> topics.firstOrNull { it.type == TopicType.CONTEST }?.let { Maybe.just(it) } ?: Maybe.empty() }
    }

    override fun getFirstClubTopics(clubId: Long, count: Int): Single<ClubTopics> =
            Single.zip(ignored.get(), api.getList(1, CLUB_TOPICS, null, "Club", clubId).map(converter), BiFunction { ignoredIds, topics ->
                clubTopics(topics, ignoredIds, CLUB_TOPICS, count)
            })

    override fun getFirstClubCollections(clubId: Long): Single<List<Topic>> =
            withoutIgnored(ignored.get(), api.getClubCollections(clubId, page = 1).map(converter)) { topics, ids -> topics.filterNot { it.id in ids } }

    override fun getClubTopics(clubId: Long, page: Int, limit: Int): Single<Page<Topic>> =
            pageWithoutIgnored(page, api.getList(page, limit, null, "Club", clubId).map { Page.endsWhenEmpty(it, limit) })
                    .map { it.map { topics -> topics.filterNot { topic -> topic.type == TopicType.CLUB } } }

    override fun getClubCollections(clubId: Long, page: Int): Single<Page<Topic>> =
            pageWithoutIgnored(page, api.getClubCollections(clubId, page).map { Page.exact(it, CLUB_COLLECTIONS_PAGE) })

    override fun getForums(): Single<List<Forum>> = api.getForums().map(forumConverter)

    private companion object {
        /** As many as the api has. */
        const val HOT_TOPICS = 10

        /** Few clubs have more, so mostly it is known how many there are. */
        const val CLUB_TOPICS = 30

        /** The api's own page, whatever the limit. */
        const val CLUB_COLLECTIONS_PAGE = 4

        /** The kind of a topic that a user writes in a section of the forum. */
        const val PLAIN_TOPIC = "Topic"

        val JSON = MediaType.parse("application/json; charset=UTF-8")
        val WITH_NULLS = GsonBuilder().serializeNulls().create()
    }
}

/** [load]'s pages until there are [count] topics: a page can be short, and only an empty one is the last (`Page.endsWhenEmpty`). */
internal fun firstTopics(count: Int, page: Int = 1, found: List<Topic> = emptyList(), load: (page: Int) -> Single<Page<Topic>>): Single<List<Topic>> =
        load(page).flatMap { next ->
            val topics = (found + next.items).distinctBy { it.id }
            if (topics.size >= count || next.isLast) Single.just(topics.take(count))
            else firstTopics(count, page + 1, topics, load)
        }

/** [loaded]: a club's latest topics, [asked] at once; when fewer came, they are all that it has. */
internal fun clubTopics(loaded: List<Topic>, ignored: Set<Long>, asked: Int, count: Int): ClubTopics {
    val (own, others) = loaded.partition { it.type == TopicType.CLUB }
    val shown = others.filterNot { it.id in ignored }
    return ClubTopics(own.firstOrNull(), ListStart(shown.take(count), shown.size.takeIf { loaded.size < asked }))
}
