package com.gnoemes.shikimori.entity.report.presentation

import com.gnoemes.shikimori.entity.report.domain.ReportTarget

/**
 * What the dialog before a report asks about.
 *
 * @param isAtOnce the server does it at once, with no moderator
 */
class ReportQuestion(val action: ReportAction, val target: ReportTarget, val isAtOnce: Boolean) {

    /** As typed so far: the dialog is shown anew after a rotation. */
    var reason: String = ""
}
