package com.gnoemes.shikimori.presentation.presenter.comment.input

/**
 * The word the @ list looks for, wherever in it the caret is: from its `@` at [start] to its [end], [query] without the `@`
 * (P15-T1 spec §3.7). No Android code: tested on the PC.
 */
data class MentionWord(val start: Int, val end: Int, val query: String) {

    companion object {
        /** The longest nickname the site takes. */
        const val MAX_QUERY = 22

        //what the site takes out of a new nickname, spaces aside (Rails, FixName)
        private const val NOT_IN_NICKNAME = "%&#/\\?+><][:,@\"'`"

        /** The word the [caret] stands in, or at the end of; null when there is none, or no letter after its `@` yet. */
        fun at(text: String, caret: Int): MentionWord? {
            for (i in caret - 1 downTo maxOf(caret - 1 - MAX_QUERY, 0)) {
                if (text[i].isWhitespace()) return null
                if (text[i] != '@') continue
                val end = endOfWord(text, caret)
                val query = text.substring(i + 1, end)
                return if (query.isEmpty() || query.length > MAX_QUERY || !canStart(text, i)) null else MentionWord(i, end, query)
            }
            return null
        }

        /**
         * Where the nickname that goes on at [position] ends: before a space, a tag, or the punctuation after it. [position]
         * itself when none goes on there.
         */
        fun endOfWord(text: String, position: Int): Int {
            var end = position
            while (end < text.length && !text[end].isWhitespace() && text[end] !in NOT_IN_NICKNAME) end++
            while (end > position && !text[end - 1].isLetterOrDigit() && text[end - 1] !in "_-") end--
            return end
        }

        //not after a letter (an e-mail address), nor, as in the site's editor, in an address, in code or at a spoiler's start
        private fun canStart(text: String, position: Int): Boolean =
                position == 0 || text[position - 1].let { !it.isLetterOrDigit() && it !in "/`|" }
    }
}
