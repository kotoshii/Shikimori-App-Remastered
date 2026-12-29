package com.gnoemes.shikimori.data.local.topic

import com.gnoemes.shikimori.entity.forum.domain.ForumType
import com.gnoemes.shikimori.entity.review.domain.OwnReview
import com.gnoemes.shikimori.entity.review.domain.ReviewDeletes
import com.gnoemes.shikimori.entity.review.domain.ReviewOpinion
import com.gnoemes.shikimori.entity.review.domain.ReviewedTitle
import io.reactivex.Observable
import io.reactivex.subjects.BehaviorSubject
import javax.inject.Inject
import javax.inject.Singleton

/**
 * How many topics the user has started in each section since the app was opened, and how often each topic was changed, or got a club's
 * «Рассылка» for a comment. What waits under the form compares it as it comes back on screen: a list loads anew for a topic that it does
 * not have yet (P15-T6 Q5 a), and the page of a topic, or of the club that it is about, for its change.
 *
 * How many reviews of a title the user has written, and how often one was changed: its lists load anew for both.
 *
 * And which of their reviews the user has deleted. The lists that have one follow it ([reviewDeletes]): several can be open at once.
 */
@Singleton
class WrittenTopics @Inject constructor() {

    private val counts = HashMap<ForumType, Int>()
    private val changes = HashMap<Long, Int>()
    private val reviews = HashMap<ReviewedTitle, Int>()
    private val reviewChanges = HashMap<ReviewedTitle, List<ReviewOpinion?>>()
    private val reviewDeletes = BehaviorSubject.createDefault(ReviewDeletes())

    @Synchronized
    fun add(section: ForumType) {
        counts[section] = (counts[section] ?: 0) + 1
    }

    /** In the list of [forum], which can be the list of all of them. */
    @Synchronized
    fun count(forum: ForumType): Int = if (forum == ForumType.ALL) counts.values.sum() else counts[forum] ?: 0

    @Synchronized
    fun addChange(topicId: Long) {
        changes[topicId] = changes(topicId) + 1
    }

    @Synchronized
    fun changes(topicId: Long): Int = changes[topicId] ?: 0

    @Synchronized
    fun addReview(title: ReviewedTitle) {
        reviews[title] = reviews(title) + 1
    }

    @Synchronized
    fun reviews(title: ReviewedTitle): Int = reviews[title] ?: 0

    /** [opinion]: the one that the review has now, null when the change left it as it was. Its own page is a topic's, and sees it as one's change. */
    @Synchronized
    fun addReviewChange(review: OwnReview, opinion: ReviewOpinion?) {
        addChange(review.topicId)
        review.title?.let { reviewChanges[it] = reviewChanges(it) + opinion }
    }

    /** What each change of the user's review of the title made of its opinion, the oldest first; null for one that left it. */
    @Synchronized
    fun reviewChanges(title: ReviewedTitle): List<ReviewOpinion?> = reviewChanges[title].orEmpty()

    /** The new reviews of the title and the changes together. */
    @Synchronized
    fun reviewWrites(title: ReviewedTitle): Int = reviews(title) + reviewChanges(title).size

    /** As they are now, and at every change, on the thread that made it. */
    fun reviewDeletes(): Observable<ReviewDeletes> = reviewDeletes.hide()

    @Synchronized
    fun startReviewDelete(id: Long) = changeReviewDeletes { it.copy(running = it.running + id) }

    @Synchronized
    fun endReviewDelete(id: Long, isGone: Boolean) =
            changeReviewDeletes { ReviewDeletes(it.running - id, if (isGone) it.gone + id else it.gone) }

    private fun changeReviewDeletes(change: (ReviewDeletes) -> ReviewDeletes) = reviewDeletes.onNext(change(reviewDeletes.value ?: ReviewDeletes()))
}
