package com.gnoemes.shikimori.data.repository.topic

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

/** The user in a page of the site: the guest's is live, 2026-12-24, the signed-in one's is the same with the values filled in. */
class IgnoredTopicsTest {

    @Test
    fun `a guest ignores nothing`() {
        assertEquals(SiteViewer(null, emptySet()), readViewer(page(
                "{&quot;id&quot;:null,&quot;url&quot;:null,&quot;is_moderator&quot;:false,&quot;ignored_topics&quot;:[],&quot;ignored_users&quot;:[]," +
                        "&quot;is_day_registered&quot;:false,&quot;is_week_registered&quot;:false}"
        )))
    }

    @Test
    fun `a user's ignored topics are read`() {
        assertEquals(SiteViewer(1415938, setOf(654370, 82468)), readViewer(page(
                "{&quot;id&quot;:1415938,&quot;url&quot;:&quot;https://shikimori.io/SAUChan&quot;,&quot;ignored_topics&quot;:[654370,82468],&quot;ignored_users&quot;:[1]}"
        )))
    }

    @Test
    fun `a page that says nothing is an error, not an empty list`() {
        assertThrows(RuntimeException::class.java) { readViewer("<html><body>403</body></html>") }
        assertThrows(RuntimeException::class.java) { readViewer(page("{&quot;id&quot;:1415938}")) }
    }

    private fun page(user: String) =
            "<!DOCTYPE html><html><head><title>x</title></head><body id=\"pages_for_right_holders\" class=\"p-pages\" data-user=\"$user\"><div></div></body></html>"
}
