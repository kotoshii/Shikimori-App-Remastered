package com.gnoemes.shikimori.presentation.view.home.adapter

import android.content.res.ColorStateList
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.annotation.ColorInt
import androidx.core.graphics.ColorUtils
import androidx.recyclerview.widget.RecyclerView
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.databinding.ItemHomeCatalogBinding
import com.gnoemes.shikimori.databinding.ItemHomeCatalogLineBinding
import com.gnoemes.shikimori.entity.common.domain.FilterItem
import com.gnoemes.shikimori.entity.common.domain.Type
import com.gnoemes.shikimori.entity.home.presentation.CatalogShortcutsRow
import com.gnoemes.shikimori.utils.color
import com.gnoemes.shikimori.utils.dp
import com.gnoemes.shikimori.utils.inflate
import com.gnoemes.shikimori.utils.onClick
import com.google.android.material.chip.Chip
import com.hannesdorfmann.adapterdelegates4.AbsListItemAdapterDelegate

class CatalogShortcutsAdapterDelegate(
        private val callback: (Type, FilterItem) -> Unit
) : AbsListItemAdapterDelegate<CatalogShortcutsRow, Any, CatalogShortcutsAdapterDelegate.ViewHolder>() {

    override fun isForViewType(item: Any, items: MutableList<Any>, position: Int): Boolean = item is CatalogShortcutsRow

    override fun onCreateViewHolder(parent: ViewGroup): ViewHolder = ViewHolder(parent.inflate(R.layout.item_home_catalog))

    override fun onBindViewHolder(item: CatalogShortcutsRow, holder: ViewHolder, payloads: MutableList<Any>) {
        holder.bind(item)
    }

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {

        private val linesView = ItemHomeCatalogBinding.bind(view).catalogLinesView

        fun bind(item: CatalogShortcutsRow) {
            linesView.removeAllViews()
            item.lines.forEachIndexed { index, line -> addLine(line, isFirst = index == 0) }
        }

        private fun addLine(line: CatalogShortcutsRow.Line, isFirst: Boolean) {
            val view = linesView.inflate(R.layout.item_home_catalog_line)
            (view.layoutParams as LinearLayout.LayoutParams).topMargin = if (isFirst) 0 else view.dp(12)

            val tone = view.context.color(line.color)
            with(ItemHomeCatalogLineBinding.bind(view)) {
                catalogTypeView.setText(line.title)
                line.shortcuts.forEach { shortcut ->
                    val chip = shortcutsView.inflate(R.layout.item_home_catalog_chip) as Chip
                    chip.text = shortcut.text
                    chip.setTone(tone)
                    chip.onClick { callback(line.type, shortcut.filter) }
                    shortcutsView.addView(chip)
                }
            }
            linesView.addView(view)
        }

        /** The design system's `tone`: the text in the colour, the ring and the fill in its shades. */
        private fun Chip.setTone(@ColorInt tone: Int) {
            setTextColor(tone)
            chipStrokeColor = tone.withOpacity(0.45f)
            chipBackgroundColor = tone.withOpacity(0.1f)
            rippleColor = tone.withOpacity(0.25f)
        }

        private fun Int.withOpacity(opacity: Float) =
                ColorStateList.valueOf(ColorUtils.setAlphaComponent(this, (opacity * 255).toInt()))
    }
}
