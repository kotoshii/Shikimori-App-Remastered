package com.gnoemes.shikimori.data.repository.review

import com.gnoemes.shikimori.entity.review.domain.ReviewCard
import io.reactivex.Maybe
import org.joda.time.DateTime

interface ReviewRepository {

    /**
     * The review [id] in the site's list of its author's reviews; [dateCreated]: its topic's, by which it is found there. Empty
     * when the site does not give it, now or later: the author's profile is 18+, and this user does not see it on the site either.
     */
    fun getCard(id: Long, authorNickname: String, dateCreated: DateTime): Maybe<ReviewCard>
}
