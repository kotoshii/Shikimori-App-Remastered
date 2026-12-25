package com.gnoemes.shikimori.data.local.draft

import com.gnoemes.shikimori.entity.common.domain.Type
import com.gnoemes.shikimori.entity.common.presentation.LinkRow
import com.gnoemes.shikimori.entity.forum.domain.ForumType
import com.gnoemes.shikimori.entity.topic.presentation.TopicDraft
import com.google.gson.Gson
import org.junit.Assert.assertEquals
import org.junit.Test

/** A draft stays on the phone over an update of the app, so what this version wrote must read the same in the next ones. */
class TopicDraftJsonTest {

    private val gson = Gson()

    private val draft = TopicDraft(
            title = "Кто смотрел?",
            section = ForumType.OFF_TOPIC,
            linked = LinkRow(Type.CHARACTER, 5, "Аянами Рей", "Rei Ayanami", "https://shikimori.io/poster.jpg"),
            text = "Первая строка\n[b]вторая[/b]"
    )

    private val saved = """{"title":"Кто смотрел?","section":"offtopic","linked":{"type":"Character","id":5,"name":"Аянами Рей",""" +
            """"line":"Rei Ayanami","poster_url":"https://shikimori.io/poster.jpg"},"text":"Первая строка\n[b]вторая[/b]"}"""

    @Test
    fun `a draft is written with fixed names`() = assertEquals(saved, gson.toJson(draft))

    @Test
    fun `a saved draft reads the same`() = assertEquals(draft, gson.fromJson(saved, TopicDraft::class.java))

    @Test
    fun `a draft with only a text has no section and no link`() {
        val short = TopicDraft(title = "", section = null, linked = null, text = "текст")
        assertEquals("""{"title":"","text":"текст"}""", gson.toJson(short))
        assertEquals(short, gson.fromJson(gson.toJson(short), TopicDraft::class.java))
    }
}
