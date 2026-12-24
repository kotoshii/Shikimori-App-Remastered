package com.gnoemes.shikimori.presentation.view.common.fragment

import android.content.Context
import android.content.res.ColorStateList
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.annotation.DrawableRes
import androidx.core.view.updatePadding
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.databinding.DialogActionSheetBinding
import com.gnoemes.shikimori.databinding.ItemActionRowBinding
import com.gnoemes.shikimori.presentation.view.base.fragment.BaseBottomSheetDialogFragment
import com.gnoemes.shikimori.utils.colorAttr
import com.gnoemes.shikimori.utils.dimenAttr
import com.gnoemes.shikimori.utils.dp
import com.gnoemes.shikimori.utils.onClick
import com.gnoemes.shikimori.utils.visibleIf

/**
 * The design system's action sheet (SPEC §5.5): a title and one row per action, each with its icon and, where the label
 * does not say it all, a line on what it does. A tap does the row's action and closes the sheet. Not [ChoiceDialog]'s menu:
 * a menu's row has one line and no place for the second. A sheet of its own says what its rows are, from its arguments, so one that Android brings
 * back draws the same rows.
 */
abstract class ActionSheet : BaseBottomSheetDialogFragment() {

    protected abstract val title: String

    protected abstract fun rows(): List<Row>

    /**
     * @param dressLabel changes the label's look: the heading rows show their level's size
     * @param isDestructive the action deletes something: the row is in the error colour
     * @param button at the row's end, for a row that is a thing with one action on it
     * @param onClick null for a row that a tap does nothing with
     */
    protected class Row(
            val label: String,
            val hint: String? = null,
            @DrawableRes val icon: Int? = null,
            val isDestructive: Boolean = false,
            val button: Button? = null,
            val dressLabel: (TextView) -> Unit = {},
            val onClick: (() -> Unit)? = null
    )

    /** @param label what it does, for TalkBack */
    protected class Button(@DrawableRes val icon: Int, val label: String, val onClick: () -> Unit)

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
                if (row.isDestructive) {
                    val color = requireContext().colorAttr(R.attr.colorError)
                    actionIconView.imageTintList = ColorStateList.valueOf(color)
                    actionLabelView.setTextColor(color)
                }
                row.dressLabel(actionLabelView)
                actionHintView.text = row.hint
                actionHintView.visibleIf { row.hint != null }
                if (row.hint == null) root.minimumHeight = root.dp(56)
                row.onClick?.let { click -> root.onClick { answer(click) } }
                actionButton.visibleIf { row.button != null }
                row.button?.let { button ->
                    actionButton.setImageResource(button.icon)
                    actionButton.contentDescription = button.label
                    actionButton.onClick { answer(button.onClick) }
                    //its 48 dp to tap reach nearer to the row's edges than the text, its icon stands 16 dp from the side
                    root.updatePadding(top = root.dp(4), right = root.dp(4), bottom = root.dp(4))
                }
            }
        }
    }

    private fun answer(click: () -> Unit) {
        click()
        dismiss()
    }

    override fun getDialogLayout(): Int = R.layout.dialog_action_sheet
}
