package com.gnoemes.shikimori.entity.report.domain

/** What the api can be asked for; [path] is its name there. */
enum class ReportKind(val path: String) {
    ABUSE("abuse"),
    SPOILER("spoiler"),

    /** Turns the «оффтоп» mark of a comment over: sets it, or takes it off. */
    OFFTOPIC("offtopic"),

    /** A comment into a review, a review's topic into a comment. */
    CONVERT_REVIEW("convert_review")
}
