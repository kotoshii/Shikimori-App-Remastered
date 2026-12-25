package com.gnoemes.shikimori.data.repository.topic

import com.gnoemes.shikimori.data.network.SiteApi
import com.gnoemes.shikimori.data.repository.common.SiteLogin
import com.gnoemes.shikimori.data.repository.user.UserRepository
import com.gnoemes.shikimori.entity.common.data.SitePageResponse
import com.gnoemes.shikimori.utils.network.ShikimoriSiteCookies
import io.reactivex.Single
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.lang.reflect.InvocationHandler
import java.lang.reflect.Proxy

/** The site's card of a topic with a link: the head of a live one, 2026-12-25 (361376, which the api calls «Fullmetal Alchemist»). */
class OwnTopicTitlesTest {

    private val asked = ArrayList<List<Any?>>()

    private inline fun <reified T> only(name: String, crossinline answer: (Array<Any?>) -> Any?): T {
        val handler = InvocationHandler { _, method, args -> check(method.name == name) { "not used: ${method.name}" }; answer(args ?: emptyArray()) }
        return Proxy.newProxyInstance(T::class.java.classLoader, arrayOf(T::class.java), handler) as T
    }

    private fun titles(content: String?) = OwnTopicTitles(
            only<SiteApi>("getTopic") { args -> asked.add(args.toList()); Single.just(SitePageResponse(content, null)) },
            SiteLogin(only<UserRepository>("isSignedIn") { false }, ShikimoriSiteCookies())
    )

    private fun card(headline: String) = """


<article class="to-process b-topic b-topic-preview"
    data-appear_type="topic" data-faye="[&quot;/topic-361376&quot;]" data-track_topic="361376" id="361376" itemscope itemtype="http://schema.org/Article">
  <span itemprop="author" itemscope itemtype="https://schema.org/Person" hidden><meta itemprop="name" content="Twinqssly"></span>

  <meta content="$headline" itemprop="name">
  <meta content="$headline" itemprop="headline">
  <header><a class="name" href="/forum">Стальной алхимик</a></header>
</article>"""

    @Test
    fun `the title is the author's, not the linked one's`() {
        assertEquals("Первый трейлер игры «Fullmetal Alchemist Mobile»", titles(card("Первый трейлер игры «Fullmetal Alchemist Mobile»")).get(361376).blockingGet())
        assertEquals(listOf<Any?>(361376L, null), asked.single())
    }

    @Test
    fun `signs that HTML writes in another way are as they were typed`() {
        assertEquals("""R&D: "да" <или> нет""", readOwnTitle(card("R&amp;D: &quot;да&quot; &lt;или&gt; нет")))
    }

    //the site's answer for a topic that is not there, or not for a guest
    @Test
    fun `no card is an error, asked once without a login on the site`() {
        titles(null).get(1).test().assertError(IllegalStateException::class.java)
        assertEquals(1, asked.size)
    }

    @Test
    fun `a card with no title is an error, not an empty title`() {
        titles(card("")).get(1).test().assertError(IllegalStateException::class.java)
        assertNull(readOwnTitle("<article><header>Стальной алхимик</header></article>"))
    }
}
