package com.gnoemes.shikimori.presentation.presenter.topic.converter

import com.gnoemes.shikimori.entity.topic.domain.Topic
import com.gnoemes.shikimori.entity.topic.domain.TopicType
import com.gnoemes.shikimori.utils.appendHostIfNeed
import org.joda.time.DateTime

/*
 * What the site lets a user do with a topic itself (F3 §6.5; the archived `abilities/user.rb`). It only decides which buttons
 * there are: the server has the last word.
 */

/** So long an author may delete a topic. */
private const val DELETE_DAYS = 1

/** In a club also later, until the topic has so many comments. */
private const val CLUB_DELETE_COMMENTS = 2_000

/** Whether the app's own form changes the topic, or the review that it is of: the author may at any time. [isClubAdmin]: the user is an admin of the club the topic is in. */
internal fun canEditTopic(topic: Topic, userId: Long, isClubAdmin: Boolean): Boolean = when (topic.type) {
    TopicType.DEFAULT -> topic.user.id == userId
    TopicType.CLUB_USER -> topic.user.id == userId || isClubAdmin
    TopicType.REVIEW -> topic.user.id == userId && topic.linkedId != null
    else -> false
}

/**
 * The site's page where the author changes the topic (each opened 2026-12-24); null for the kinds that are changed in the app
 * or not at all.
 */
internal fun topicEditPage(topic: Topic): String? = when (topic.type) {
    TopicType.NEWS, TopicType.NEWS_LINK_ONLY -> "/forum/topics/${topic.id}/edit"
    TopicType.CRITIQUE -> "${topic.url.trimEnd('/')}/edit"
    TopicType.COLLECTION -> topic.linkedId?.let { "/collections/$it/edit" }
    TopicType.ARTICLE -> topic.linkedId?.let { "/articles/$it/edit" }
    TopicType.TIERLIST -> topic.linkedId?.let { "/tierlists/$it/edit" }
    else -> null
}?.appendHostIfNeed()

/** [isClubAdmin]: the user is an admin of the club the topic is in. The topic of a critique, a collection, an article or a tierlist goes with them, on the site. */
internal fun canDeleteTopic(topic: Topic, userId: Long, isClubAdmin: Boolean, now: DateTime = DateTime.now()): Boolean {
    val isOwn = topic.user.id == userId
    val isNew = topic.dateCreated.plusDays(DELETE_DAYS).isAfter(now)
    return when (topic.type) {
        TopicType.DEFAULT, TopicType.NEWS, TopicType.NEWS_LINK_ONLY -> isOwn && isNew
        TopicType.CLUB_USER -> (isOwn || isClubAdmin) && (isNew || topic.commentsCount < CLUB_DELETE_COMMENTS)
        TopicType.REVIEW -> isOwn && topic.linkedId != null
        else -> false
    }
}
