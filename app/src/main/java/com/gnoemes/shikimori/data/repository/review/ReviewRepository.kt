package com.gnoemes.shikimori.data.repository.review

import com.gnoemes.shikimori.entity.review.domain.ReviewCard
import io.reactivex.Maybe
import org.joda.time.DateTime

interface ReviewRepository {

    /**
     * The review [id] in the site's list of its author's reviews; [dateCreated]: its topic's, by which it is found there. Empty
     * when it is not in the list. An 18+ profile that the site does not show to this user is a `CensoredPageException`.
     */
    fun getCard(id: Long, authorNickname: String, dateCreated: DateTime): Maybe<ReviewCard>
}
