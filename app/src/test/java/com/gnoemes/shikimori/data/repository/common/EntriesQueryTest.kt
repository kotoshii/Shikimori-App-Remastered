package com.gnoemes.shikimori.data.repository.common

import com.gnoemes.shikimori.entity.anime.domain.AnimeType
import com.gnoemes.shikimori.entity.common.data.graphql.EntryQueryResponse
import com.gnoemes.shikimori.entity.common.domain.NamedEntry
import com.gnoemes.shikimori.entity.common.domain.Type
import com.google.gson.Gson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class EntriesQueryTest {

    private fun data(json: String) = Gson().fromJson(json, EntryQueryResponse::class.java).data

    @Test
    fun `titles are asked for twice, 50 at a time, the posters by the 18+ setting`() {
        val query = EntriesQuery(Type.RANOBE, (1L..60L).toList(), withCensored = false).text

        assertTrue(query, query.startsWith("{n0:mangas(ids:\"1,2,"))
        assertTrue(query, "p0:mangas(ids:\"1,2," in query)
        assertTrue(query, "n1:mangas(ids:\"51,52,53,54,55,56,57,58,59,60\",limit:50){id name russian}" in query)
        assertTrue(query, "p1:mangas(ids:\"51,52,53,54,55,56,57,58,59,60\",limit:50,censored:true){id poster{" in query)
    }

    @Test
    fun `people are asked for once, with a list`() {
        val query = EntriesQuery(Type.PERSON, listOf(1, 2), withCensored = true).text

        assertTrue(query, query.startsWith("{n0:people(ids:[\"1\",\"2\"],limit:50){id name russian poster{"))
        assertTrue(query, "p0" !in query)
    }

    @Test
    fun `a title whose poster is hidden keeps its name`() {
        val query = EntriesQuery(Type.ANIME, listOf(1, 2), withCensored = false)
        val entries = query.read(data("""{"data":{
            "n0":[{"id":"1","name":"One","russian":"Один"},{"id":"2","name":"Two","russian":null}],
            "p0":[{"id":"1","poster":{"previewUrl":"https://x/1.webp"}}]}}"""))

        assertEquals(listOf(NamedEntry(1, "One", "Один", "https://x/1.webp"), NamedEntry(2, "Two", null, null)), entries)
    }

    @Test
    fun `an anime's facts are asked for only when they are wanted`() {
        val query = EntriesQuery(Type.ANIME, listOf(1), withCensored = false, withFacts = true)

        assertTrue(query.text, "{id name russian kind airedOn{year} studios{name}}" in query.text)
        assertTrue("kind" !in EntriesQuery(Type.ANIME, listOf(1), withCensored = false).text)
        assertTrue("kind" !in EntriesQuery(Type.CHARACTER, listOf(1), withCensored = false, withFacts = true).text)
        assertEquals(
                listOf(NamedEntry(1, "One", "Один", null, AnimeType.ONA, 2025, "Enishiya")),
                query.read(data("""{"data":{"n0":[{"id":"1","name":"One","russian":"Один","kind":"ona","airedOn":{"year":2025},
                    "studios":[{"name":"Enishiya"},{"name":"MAPPA"}]}],"p0":[]}}"""))
        )
    }

    @Test
    fun `an answer without its data fails`() {
        val query = EntriesQuery(Type.CHARACTER, listOf(1), withCensored = true)

        assertThrows(IllegalStateException::class.java) { query.read(data("""{"errors":[{}],"data":null}""")) }
        assertThrows(IllegalStateException::class.java) { query.read(data("""{"data":{}}""")) }
    }
}
