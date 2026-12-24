package com.gnoemes.shikimori.entity.report.domain

/**
 * What the server says of a report it took. Only [ReportKind.OFFTOPIC] has something to say:
 *
 * @param isOfftopic the comment's mark as it is now. Not what was asked for: the moderators will decide
 * @param changedIds the comments whose mark has changed: its replies get the mark with it
 */
data class ReportAnswer(val isOfftopic: Boolean? = null, val changedIds: List<Long> = emptyList())
