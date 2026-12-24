package com.gnoemes.shikimori.entity.topic.presentation

import com.gnoemes.shikimori.entity.topic.domain.CritiqueScore
import com.gnoemes.shikimori.entity.topic.domain.TopicMarks

/** What a topic's card shows of the topic itself, between its title and its author. Only some kinds have one. */
sealed class TopicPreview {

    /** A news's or an article's picture; [videoHost] («youtube») when it is the first frame of a video. */
    data class Picture(val url: String, val videoHost: String?) : TopicPreview()

    /**
     * A collection's or a tierlist's first titles and how many [more] it has. A poster is null when the site hides it.
     * [isSpoiler]: the author marked it as spoilers; [isCensored]: it is 18+. Either one blurs the posters.
     */
    data class Posters(val urls: List<String?>, val more: Int, val isSpoiler: Boolean, val isCensored: Boolean) : TopicPreview() {
        val marks: TopicMarks
            get() = TopicMarks(isSpoiler, isCensored)
    }

    /** A contest that started or finished: its name, its facts («Число раундов: 8») and every winner in order. */
    data class Contest(val name: String, val facts: List<String>, val winners: List<String>) : TopicPreview()

    /** The first two scores a critique's author gave. */
    data class Scores(val scores: List<CritiqueScore>) : TopicPreview()
}
