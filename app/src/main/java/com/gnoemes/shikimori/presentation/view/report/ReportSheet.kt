package com.gnoemes.shikimori.presentation.view.report

import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.entity.report.domain.ReportTarget
import com.gnoemes.shikimori.entity.report.presentation.ReportAction
import com.gnoemes.shikimori.presentation.view.common.fragment.ActionSheet
import com.gnoemes.shikimori.utils.withArgs

/**
 * The «На модерацию» sheet: what can be reported about a comment or a topic (F3 §4.3, §6.6; S7 §3.6). The answer names what is
 * reported, so a sheet that Android brought back with the screen still knows it.
 */
class ReportSheet : ActionSheet() {

    companion object {
        const val TAG = "ReportSheet"

        private const val ARGUMENT_IS_COMMENT = "ARGUMENT_IS_COMMENT"
        private const val ARGUMENT_ID = "ARGUMENT_ID"
        private const val ARGUMENT_ACTIONS = "ARGUMENT_ACTIONS"

        fun newInstance(target: ReportTarget, actions: List<ReportAction>) = ReportSheet().withArgs {
            putBoolean(ARGUMENT_IS_COMMENT, target.isComment)
            putLong(ARGUMENT_ID, target.id)
            putStringArray(ARGUMENT_ACTIONS, actions.map { it.name }.toTypedArray())
        }
    }

    override val title: String
        get() = getString(R.string.report_title)

    override fun rows(): List<Row> = with(requireNotNull(arguments)) {
        val target = ReportTarget(getBoolean(ARGUMENT_IS_COMMENT), getLong(ARGUMENT_ID))
        getStringArray(ARGUMENT_ACTIONS).orEmpty().map { ReportAction.valueOf(it) }.map { action ->
            Row(label = getString(action.label), icon = action.icon,
                    onClick = { (parentFragment as? Callback)?.onReportChosen(action, target) })
        }
    }

    interface Callback {
        fun onReportChosen(action: ReportAction, target: ReportTarget)
    }
}
