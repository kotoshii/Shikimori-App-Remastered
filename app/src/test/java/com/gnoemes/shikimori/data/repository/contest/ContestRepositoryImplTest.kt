package com.gnoemes.shikimori.data.repository.contest

import com.gnoemes.shikimori.data.local.preference.SettingsSource
import com.gnoemes.shikimori.data.network.GraphqlApi
import com.gnoemes.shikimori.data.repository.common.EntrySource
import com.gnoemes.shikimori.data.repository.contest.converter.ContestResponseConverter
import com.gnoemes.shikimori.entity.common.data.graphql.GraphqlRequest
import com.gnoemes.shikimori.entity.contest.data.ContestQueryResponse
import com.google.gson.Gson
import io.reactivex.Single
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.lang.reflect.Proxy
import java.util.concurrent.CopyOnWriteArrayList

/** The pages of the list: each is made of four of the api's, in two requests. */
class ContestRepositoryImplTest {

    private val requests = CopyOnWriteArrayList<String>()

    //as many contests as shikimori had on 2026-12-27: 19 pages of the api, the last with 4
    private val pageSize = { page: Int -> if (page < 19) 10 else if (page == 19) 4 else 0 }

    private var hasData = true

    private val api = fake<GraphqlApi> { arguments ->
        val query = (arguments.single() as GraphqlRequest).query
        requests += query
        val pages = Regex("p(\\d+):contests\\(page:(\\d+),limit:10\\)").findAll(query).map { it.groupValues[1] to it.groupValues[2].toInt() }
        val parts = pages.joinToString(",") { (name, page) ->
            (0 until pageSize(page)).joinToString(",", "\"p$name\":[", "]") { "{\"id\":\"${page * 100 + it}\",\"name\":\"\",\"state\":\"finished\"}" }
        }
        Single.just(Gson().fromJson(if (hasData) "{\"data\":{$parts}}" else "{\"errors\":[{}],\"data\":null}", ContestQueryResponse::class.java))
    }

    private val repository = ContestRepositoryImpl(api, ContestResponseConverter(), EntrySource(api, fake { error("not used") }))

    private inline fun <reified T> fake(crossinline answer: (List<Any?>) -> Any): T =
            Proxy.newProxyInstance(T::class.java.classLoader, arrayOf(T::class.java)) { _, _, arguments -> answer(arguments?.toList().orEmpty()) } as T

    @Test
    fun `a page is four of the api's, in their order`() {
        val page = repository.getContests(2).blockingGet()

        assertEquals((5..8).flatMap { api -> (0..9).map { api * 100L + it } }, page.items.map { it.id })
        assertFalse(page.isLast)
        assertEquals(2, requests.size)
    }

    @Test
    fun `the page with the rest is the last one`() {
        val page = repository.getContests(5).blockingGet()

        assertEquals(24, page.items.size)
        assertTrue(page.isLast)
    }

    @Test
    fun `an answer without its data fails`() {
        hasData = false

        assertThrows(IllegalStateException::class.java) { repository.getContests(1).blockingGet() }
    }
}
