package com.gnoemes.shikimori.presentation.view.common.fragment

import android.content.Context
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.annotation.DrawableRes
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.databinding.DialogActionSheetBinding
import com.gnoemes.shikimori.databinding.ItemActionRowBinding
import com.gnoemes.shikimori.presentation.view.base.fragment.BaseBottomSheetDialogFragment
import com.gnoemes.shikimori.utils.dimenAttr
import com.gnoemes.shikimori.utils.onClick
import com.gnoemes.shikimori.utils.visibleIf

/**
 * The design system's action sheet (SPEC §5.5): a title and one row per action, each with its icon and a line on what
 * it does. A tap does the row's action and closes the sheet. Not [ChoiceDialog]'s menu: a menu's row has one line and
 * no place for the second. A sheet of its own says what its rows are, from its arguments, so one that Android brings
 * back draws the same rows.
 */
abstract class ActionSheet : BaseBottomSheetDialogFragment() {

    protected abstract val title: String

    protected abstract fun rows(): List<Row>

    /** @param dressLabel changes the label's look: the heading rows show their level's size */
    protected class Row(
            val label: String,
            val hint: String,
            @DrawableRes val icon: Int?,
            val dressLabel: (TextView) -> Unit = {},
            val onClick: () -> Unit
    )

    private val binding by viewBinding(DialogActionSheetBinding::bind)

    //as high as its rows, not the whole screen
    override fun onAttach(context: Context) {
        super.onAttach(context)
        peekHeight = context.dimenAttr(android.R.attr.actionBarSize)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        wrapper.toolbar.title = title
        rows().forEach { row ->
            with(ItemActionRowBinding.inflate(layoutInflater, binding.actionRows, true)) {
                actionIconView.visibleIf { row.icon != null }
                row.icon?.let { actionIconView.setImageResource(it) }
                actionLabelView.text = row.label
                row.dressLabel(actionLabelView)
                actionHintView.text = row.hint
                root.onClick {
                    row.onClick()
                    dismiss()
                }
            }
        }
    }

    override fun getDialogLayout(): Int = R.layout.dialog_action_sheet
}
