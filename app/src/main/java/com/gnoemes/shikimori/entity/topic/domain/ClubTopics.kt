package com.gnoemes.shikimori.entity.topic.domain

import com.gnoemes.shikimori.entity.common.domain.ListStart

/**
 * The latest topics of a club. [own]: the one where the club itself is discussed, when it is among them; it is not one of
 * the [others].
 */
class ClubTopics(val own: Topic?, val others: ListStart<Topic>)
