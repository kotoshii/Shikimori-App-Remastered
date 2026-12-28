package com.gnoemes.shikimori.entity.club.domain

/** The parts of a club's page under its description, in their order there, which is the site's. */
enum class ClubPart {
    TOPICS,
    PICTURES,

    /** The latest ones in the club's own topic, which has them all. */
    COMMENTS,

    /** Only on the site. */
    PAGES,
    ANIME,
    MANGA,
    RANOBE,
    CHARACTERS,
    MEMBERS,

    /** Those that the club links to. */
    CLUBS,
    COLLECTIONS
}
