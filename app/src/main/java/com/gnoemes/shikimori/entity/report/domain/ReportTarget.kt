package com.gnoemes.shikimori.entity.report.domain

/** What is reported: a comment, or a topic. */
data class ReportTarget(val isComment: Boolean, val id: Long)
