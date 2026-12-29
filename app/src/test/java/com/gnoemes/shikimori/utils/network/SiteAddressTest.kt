package com.gnoemes.shikimori.utils.network

import com.gnoemes.shikimori.entity.app.domain.Constants
import com.gnoemes.shikimori.entity.common.domain.Type
import com.gnoemes.shikimori.entity.common.presentation.richtext.LinkTarget
import com.gnoemes.shikimori.presentation.presenter.common.converter.SiteLinks
import com.gnoemes.shikimori.utils.appendHostIfNeed
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SiteAddressTest {

    @After
    fun reset() = SiteAddress.use(null)

    @Test
    fun `the build's own domain is in use until the user sets one`() {
        assertEquals(SiteAddress.default, SiteAddress.domain)
        assertEquals("https://${SiteAddress.default}/", SiteAddress.url)

        SiteAddress.use("example.com")
        assertEquals("https://example.com/", SiteAddress.url)

        SiteAddress.use(null)
        assertEquals(SiteAddress.default, SiteAddress.domain)
    }

    @Test
    fun `the paths that the api sends are on the domain in use`() {
        SiteAddress.use("example.com")
        assertEquals("https://example.com/animes/1-cowboy-bebop", "/animes/1-cowboy-bebop".appendHostIfNeed())
        assertEquals("https://img.shikiimg.com/a.png", "https://img.shikiimg.com/a.png".appendHostIfNeed())
        assertTrue(Constants.AUTH_URL.startsWith("https://example.com/oauth/authorize?client_id="))
    }

    @Test
    fun `a link to any domain of the site opens in the app`() {
        listOf("shiki-mori.com", "shikimori.io", "shikimori.one", "shiki.one", "www.shikimori.io").forEach {
            assertEquals(it, LinkTarget.Screen(Type.ANIME, 1), SiteLinks.target("https://$it/animes/1-cowboy-bebop"))
        }
    }

    @Test
    fun `an unknown domain is the site only while it is in use`() {
        val link = "https://example.com/animes/1-cowboy-bebop"
        assertEquals(LinkTarget.Web(link), SiteLinks.target(link))

        SiteAddress.use("example.com")
        assertEquals(LinkTarget.Screen(Type.ANIME, 1), SiteLinks.target(link))
        assertTrue(SiteAddress.isSite("www.example.com"))
        assertTrue("the old links stay", SiteAddress.isSite("shikimori.io"))

        SiteAddress.use("www.example.com")
        assertTrue(SiteAddress.isSite("example.com"))
    }

    @Test
    fun `a part of a name is not the site`() {
        assertFalse(SiteAddress.isSite("img.shikiimg.com"))
        assertFalse(SiteAddress.isSite("notshikimori.io"))
        assertFalse(SiteAddress.isSite("camo-v3.shikimori.io"))
        //another site with the old code
        assertFalse(SiteAddress.isSite("shikimori.net"))
    }
}
