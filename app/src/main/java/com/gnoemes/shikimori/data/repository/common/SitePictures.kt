package com.gnoemes.shikimori.data.repository.common

private val AVATAR_SIZE = Regex("""/x\d+(?=[/.])""")

/**
 * A user's picture on a page of the site, in the size the app shows: the pages have small ones. The one for a user without a picture
 * is missing_avatar/x48.png.
 */
internal fun largeAvatar(src: String): String = src.replace(AVATAR_SIZE, "/x160")
