package com.gnoemes.shikimori.presentation.view.contest.details.adapter

import android.content.Context
import android.util.AttributeSet
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import androidx.core.view.updateLayoutParams
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.entity.contest.presentation.ContestTab
import com.gnoemes.shikimori.entity.contest.presentation.ContestTabViewModel
import com.gnoemes.shikimori.utils.dp
import com.gnoemes.shikimori.utils.inflate
import com.google.android.material.chip.Chip

/**
 * The chips that choose what a contest's page shows, in one line that scrolls sideways. The page has two of them, scrolled together:
 * a row of its list, and a copy under the toolbar for when that row is above it (ContestPinnedTabs).
 */
class ContestTabsView @JvmOverloads constructor(
        context: Context,
        attrs: AttributeSet? = null,
        defStyleAttr: Int = 0
) : HorizontalScrollView(context, attrs, defStyleAttr) {

    var callback: (ContestTab) -> Unit = {}

    private var twin: ContestTabsView? = null

    private val line = LinearLayout(context)
    private var tabs: List<ContestTabViewModel> = emptyList()

    //whether the line was scrolled to its first place, once there was something to measure
    private var isPlaced = false

    init {
        addView(line, LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT))
    }

    fun bind(tabs: List<ContestTabViewModel>) {
        this.tabs = tabs
        while (line.childCount > tabs.size) line.removeViewAt(line.childCount - 1)
        while (line.childCount < tabs.size) addChip()
        tabs.forEachIndexed { index, tab -> bindChip(line.getChildAt(index) as Chip, tab) }
    }

    /** From now on the two are scrolled together, and this one starts where [other] is. */
    fun joinWith(other: ContestTabsView) {
        if (twin === other && other.twin === this) return
        twin = other
        other.twin = this
        isPlaced = false
        requestLayout()
    }

    private fun addChip() {
        val index = line.childCount
        val chip = line.inflate(R.layout.item_contest_tab) as Chip
        line.addView(chip)
        if (index > 0) chip.updateLayoutParams<LinearLayout.LayoutParams> { marginStart = dp(8) }
        chip.setOnClickListener {
            val x = centerOf(index)
            callback(tabs[index].tab)
            smoothScrollTo(x, 0)
        }
    }

    private fun bindChip(chip: Chip, item: ContestTabViewModel) = with(chip) {
        text = when (val tab = item.tab) {
            is ContestTab.Standings -> context.getString(if (item.isFinal) R.string.contest_results else R.string.contest_rating)
            is ContestTab.Round -> context.getString(R.string.contest_round, tab.key)
        }
        isSelected = item.isChosen
        isChipIconVisible = item.isCurrent
        //what the dot says
        contentDescription = if (item.isCurrent) "$text, ${context.getString(R.string.contest_round_started)}" else null
    }

    override fun onLayout(changed: Boolean, l: Int, t: Int, r: Int, b: Int) {
        super.onLayout(changed, l, t, r, b)
        if (isPlaced || tabs.isEmpty()) return
        isPlaced = true
        val twin = twin
        scrollTo(if (twin?.isPlaced == true) twin.scrollX else centerOf(tabs.indexOfFirst { it.isChosen }.coerceAtLeast(0)), 0)
    }

    override fun onScrollChanged(l: Int, t: Int, oldl: Int, oldt: Int) {
        super.onScrollChanged(l, t, oldl, oldt)
        twin?.takeIf { it.isPlaced && it.scrollX != l }?.scrollTo(l, 0)
    }

    /** How far to scroll for the chip to stand in the middle; the line itself stops at its ends. */
    private fun centerOf(index: Int): Int {
        val chip = line.getChildAt(index)
        return line.left + chip.left + chip.width / 2 - width / 2
    }
}
