package com.gnoemes.shikimori.data.local.home

import com.gnoemes.shikimori.entity.anime.domain.Anime
import com.gnoemes.shikimori.entity.anime.domain.AnimeType
import com.gnoemes.shikimori.entity.club.domain.Club
import com.gnoemes.shikimori.entity.club.domain.ClubCommentPolicy
import com.gnoemes.shikimori.entity.club.domain.ClubPolicy
import com.gnoemes.shikimori.entity.common.domain.AgeRating
import com.gnoemes.shikimori.entity.common.domain.GenreV2
import com.gnoemes.shikimori.entity.common.domain.Image
import com.gnoemes.shikimori.entity.common.domain.LinkedContent
import com.gnoemes.shikimori.entity.common.domain.Status
import com.gnoemes.shikimori.entity.common.domain.Type
import com.gnoemes.shikimori.entity.home.domain.HomeBlock
import com.gnoemes.shikimori.entity.home.domain.HomeContent
import com.gnoemes.shikimori.entity.home.domain.HomeCopy
import com.gnoemes.shikimori.entity.home.domain.HomeViewer
import com.gnoemes.shikimori.entity.home.domain.LastActivity
import com.gnoemes.shikimori.entity.home.domain.LoadedBlock
import com.gnoemes.shikimori.entity.manga.domain.Manga
import com.gnoemes.shikimori.entity.manga.domain.MangaType
import com.gnoemes.shikimori.entity.rates.domain.RateStatus
import com.gnoemes.shikimori.entity.rates.domain.UserRate
import com.gnoemes.shikimori.entity.roles.domain.Character
import com.gnoemes.shikimori.entity.roles.domain.Person
import com.gnoemes.shikimori.entity.topic.domain.AnimeUpdate
import com.gnoemes.shikimori.entity.topic.domain.Critique
import com.gnoemes.shikimori.entity.topic.domain.CritiqueScore
import com.gnoemes.shikimori.entity.topic.domain.Topic
import com.gnoemes.shikimori.entity.topic.domain.TopicEvent
import com.gnoemes.shikimori.entity.topic.domain.TopicType
import com.gnoemes.shikimori.entity.user.domain.UserBrief
import com.gnoemes.shikimori.entity.user.domain.UserHistory
import com.gnoemes.shikimori.entity.user.domain.UserImage
import com.gnoemes.shikimori.utils.network.DateTimeResponseConverterImpl
import com.google.gson.GsonBuilder
import org.joda.time.DateTime
import org.joda.time.DateTimeZone
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.BeforeClass
import org.junit.Test

/** The homepage's saved copy reads back as it was written. */
class HomeCopyJsonTest {

    companion object {
        //the PC has no time zones for Android's Joda-Time: the phone's own cannot be read there
        @BeforeClass
        @JvmStatic
        fun setTimeZone() = DateTimeZone.setDefault(DateTimeZone.UTC)
    }

    //as RetrofitModule makes the app's; only Dagger can call the converter's constructor
    private val gson = GsonBuilder()
            .registerTypeAdapter(DateTime::class.java,
                    DateTimeResponseConverterImpl::class.java.getDeclaredConstructor().apply { isAccessible = true }.newInstance())
            .create()
            .forHomeCopy()

    private val now = DateTime(2026, 12, 20, 20, 40, 5, 123)
    private val image = Image("o.jpg", "p.jpg", null, "x48.jpg")

    private val anime = Anime(1, "Name", "Имя", image, "https://shikimori.io/animes/1", AnimeType.TV, 8.6, Status.ONGOING, 12, 7, now, null)
    private val novel = Manga(2, "Novel", null, image, "", MangaType.LIGHT_NOVEL, null, Status.PAUSED, 3, 0, null, null)
    private val character = Character(3, "Frieren", "Фрирен", image, "")
    private val person = Person(4, "Author", null, image, "")
    private val club = Club(5, "Клуб", image, true, ClubPolicy.FREE, ClubCommentPolicy.MEMBERS)
    private val user = UserBrief(6, "nick", "a.jpg", UserImage("160", null, null, null, "48", null, null), now, null, null, null, null, null)

    private fun topic(type: TopicType, linked: LinkedContent?, critique: Critique? = null) = Topic(
            7, "Тема «R&D»", "text", "<b>text</b>", "<div></div>", now, 15, "Новости", "https://shikimori.io/forum/news/7", user, type,
            linked?.linkedType ?: Type.UNKNOWN, linked?.linkedId, linked, critique, true, TopicEvent.NONE, null)

    private fun reread(copy: HomeCopy): HomeCopy = gson.fromJson(gson.toJson(copy), HomeCopy::class.java)

    private fun copyOf(block: HomeBlock, content: HomeContent) =
            HomeCopy(HomeViewer(userId = 10, allowsR18 = true, site = "shikimori.io"), mapOf(block to LoadedBlock(content, now)))

    @Test
    fun `the titles and their updates`() {
        val update = AnimeUpdate(8, anime, TopicEvent.EPISODE, "12", now, AgeRating.PG_13, listOf(GenreV2(9, "Drama", "Драма", GenreV2.Kind.GENRE)))
        val copy = HomeCopy(HomeViewer(null, false, "shikimori.io"), mapOf(
                HomeBlock.ONGOINGS to LoadedBlock(HomeContent.Titles(listOf(anime)), now),
                HomeBlock.UPDATES to LoadedBlock(HomeContent.Updates(listOf(update), withEpisodes = true), now.minusDays(1))))

        assertEquals(copy, reread(copy))
    }

    @Test
    fun `the topics keep the class of what they are about`() {
        val linked = listOf(anime, novel, character, person, club)
        val copy = copyOf(HomeBlock.HOT_TOPICS, HomeContent.Topics(linked.map { topic(TopicType.DEFAULT, it) } + topic(TopicType.COLLECTION, null)))

        val read = reread(copy)
        assertEquals(copy, read)

        //these are no part of the data classes' equality
        val topics = (read.blocks.getValue(HomeBlock.HOT_TOPICS).content as HomeContent.Topics).items
        assertEquals(linked.map { listOf(it.linkedId, it.linkedType, it.linkedName, it.imageUrl) },
                topics.mapNotNull { it.linked }.map { listOf(it.linkedId, it.linkedType, it.linkedName, it.imageUrl) })
        assertEquals(Type.RANOBE, topics[1].linked?.linkedType)
    }

    @Test
    fun `a critique keeps its scores and votes`() {
        val critique = Critique(anime, listOf(CritiqueScore(CritiqueScore.Kind.STORYLINE, 10)), 4, 1)
        val copy = copyOf(HomeBlock.CONTENT, HomeContent.Topics(listOf(topic(TopicType.CRITIQUE, anime, critique))))

        assertEquals(copy, reread(copy))
    }

    @Test
    fun `the last activity, with a list entry, without one and none at all`() {
        val rate = UserRate(11, 10, 1, Type.ANIME, 8.0, RateStatus.REWATCHING, 1, 7, null, null, "note", "<b>note</b>", now, now)
        val withRate = LastActivity(UserHistory(12, now, "Просмотрен <b>7-й</b> эпизод", anime), anime, rate)
        val withoutRate = LastActivity(UserHistory(13, now, "Удалено из списка", novel), novel, null)

        listOf(withRate, withoutRate, null).forEach { last ->
            val copy = copyOf(HomeBlock.ACTIVITY, HomeContent.Activity(last))
            assertEquals(copy, reread(copy))
        }
    }

    @Test
    fun `only a collection keeps its text`() {
        val critique = topic(TopicType.CRITIQUE, anime).withoutText()
        assertNull(critique.description)
        assertNull(critique.descriptionHtml)
        assertNull(critique.footer)

        assertEquals("<b>text</b>", topic(TopicType.COLLECTION, null).withoutText().descriptionHtml)
    }
}
