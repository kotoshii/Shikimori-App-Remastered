package com.gnoemes.shikimori.entity.report.presentation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.entity.report.domain.ReportKind

/**
 * A row of the «На модерацию» sheet, in the rows' order, and the dialog it opens; the screen's presenter picks the rows.
 *
 * @param title the dialog's
 * @param reasonPrompt asks for a reason; without one the dialog only asks to confirm
 * @param atOnceText for one that the server does at once, with no moderator, when it is the user's own and new
 */
enum class ReportAction(
        val kind: ReportKind,
        @StringRes val label: Int,
        @DrawableRes val icon: Int,
        @StringRes val title: Int = label,
        @StringRes val reasonPrompt: Int? = null,
        @StringRes val atOnceText: Int? = null
) {
    RULES(ReportKind.ABUSE, R.string.report_rules, R.drawable.ic_warning, reasonPrompt = R.string.report_rules_prompt),

    /** The one report on a comment in a club or on a profile, where the site's own rules do not count. */
    LAWS(ReportKind.ABUSE, R.string.report_laws, R.drawable.ic_warning, reasonPrompt = R.string.report_rules_prompt),
    SPOILER(ReportKind.SPOILER, R.string.report_spoiler, R.drawable.ic_spoiler_inline, reasonPrompt = R.string.report_spoiler_prompt),
    OFFTOPIC(ReportKind.OFFTOPIC, R.string.report_offtopic, R.drawable.ic_message_outline,
            title = R.string.report_offtopic_title, atOnceText = R.string.report_offtopic_at_once),
    NOT_OFFTOPIC(ReportKind.OFFTOPIC, R.string.report_not_offtopic, R.drawable.ic_message_outline,
            title = R.string.report_not_offtopic_title, atOnceText = R.string.report_offtopic_at_once),

    /** Of a comment in a title's discussion. */
    REVIEW(ReportKind.CONVERT_REVIEW, R.string.report_review, R.drawable.ic_message,
            title = R.string.report_review_title, atOnceText = R.string.report_review_at_once),

    /** Of a review's topic. */
    NOT_REVIEW(ReportKind.CONVERT_REVIEW, R.string.report_not_review, R.drawable.ic_message,
            title = R.string.report_not_review_title, atOnceText = R.string.report_not_review_at_once)
}
