package com.gnoemes.shikimori.entity.contest.domain

/** The groups of the list of contests, as the site has them. */
enum class ContestGroup {
    RUNNING,
    /** Started, but its first day is still to come. */
    SCHEDULED,
    /** The users suggest who takes part. */
    PROPOSING,
    /** The site has no page of it for the users. */
    DRAFT,
    FINISHED
}
