package com.gnoemes.shikimori.presentation.presenter.comment.input

import com.gnoemes.shikimori.entity.common.domain.Type
import com.gnoemes.shikimori.entity.common.presentation.richtext.LinkTarget
import com.gnoemes.shikimori.presentation.presenter.common.converter.SiteLinks
import com.gnoemes.shikimori.utils.appendHostIfNeed

/** The topic or the comment that an address pasted into «Топик или комментарий» leads to. */
data class PostAddress(val isComment: Boolean, val id: Long) {

    companion object {
        //the site's notifications lead to a comment this way, on the page of its topic
        private val COMMENT_ANCHOR = Regex("comment-(\\d+)")

        /** Null when [input] is no address of a topic or a comment on the site; it may lack `https://`. */
        fun of(input: String): PostAddress? {
            val url = FormatValues.address(input)?.appendHostIfNeed() ?: return null
            val anchor = SiteLinks.sitePage(url)?.fragment()
            anchor?.let { COMMENT_ANCHOR.matchEntire(it) }?.groupValues?.get(1)?.toLongOrNull()
                    ?.let { return PostAddress(isComment = true, id = it) }
            val target = SiteLinks.target(url) as? LinkTarget.Screen ?: return null
            return when (target.type) {
                Type.COMMENT -> PostAddress(isComment = true, id = target.id)
                Type.TOPIC -> PostAddress(isComment = false, id = target.id)
                else -> null
            }
        }
    }
}
