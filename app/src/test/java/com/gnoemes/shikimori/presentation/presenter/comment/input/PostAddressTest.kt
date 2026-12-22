package com.gnoemes.shikimori.presentation.presenter.comment.input

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PostAddressTest {

    @Test
    fun `a comment, by its own address or on its topic's page`() {
        val comment = PostAddress(isComment = true, id = 14300092)
        assertEquals(comment, PostAddress.of("https://shikimori.io/comments/14300092"))
        assertEquals(comment, PostAddress.of(" shikimori.io/comments/14300092 "))
        assertEquals(comment, PostAddress.of("https://shikimori.one/forum/offtopic/82468-offtop-tred#comment-14300092"))
        assertEquals(comment, PostAddress.of("https://shikimori.io/clubs/72-klub#comment-14300092"))
    }

    @Test
    fun `a topic of the forum or of a club`() {
        assertEquals(PostAddress(false, 82468), PostAddress.of("https://shikimori.io/forum/offtopic/82468-offtop-tred"))
        assertEquals(PostAddress(false, 5), PostAddress.of("shikimori.io/clubs/72-klub/topics/5-tema"))
    }

    @Test
    fun `other pages and other sites are no posts`() {
        assertNull(PostAddress.of(""))
        assertNull(PostAddress.of("привет"))
        assertNull(PostAddress.of("14300092"))
        assertNull(PostAddress.of("https://shikimori.io/animes/30-shinseiki-evangelion"))
        assertNull(PostAddress.of("https://example.com/comments/14300092"))
        assertNull(PostAddress.of("https://example.com/a#comment-5"))
    }
}
