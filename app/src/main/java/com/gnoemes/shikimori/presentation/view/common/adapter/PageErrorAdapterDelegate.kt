package com.gnoemes.shikimori.presentation.view.common.adapter

import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.databinding.LayoutFailedLineBinding
import com.gnoemes.shikimori.entity.common.presentation.PageErrorItem
import com.gnoemes.shikimori.utils.inflate
import com.hannesdorfmann.adapterdelegates4.AdapterDelegate

/** The end of a paged list whose next page failed: the design system's FailedLine; the toast says why (BUGS #55). */
class PageErrorAdapterDelegate(
        private val retry: () -> Unit
) : AdapterDelegate<MutableList<Any>>() {
    override fun isForViewType(items: MutableList<Any>, position: Int) =
            items[position] is PageErrorItem

    override fun onCreateViewHolder(parent: ViewGroup): RecyclerView.ViewHolder =
            ViewHolder(parent.inflate(R.layout.layout_failed_line)).apply {
                binding.failedLineText.setText(R.string.common_next_page_failed)
                binding.failedLineRetry.setOnClickListener { retry() }
            }

    override fun onBindViewHolder(
            items: MutableList<Any>,
            position: Int,
            viewHolder: RecyclerView.ViewHolder,
            payloads: MutableList<Any>
    ) = Unit

    private inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val binding = LayoutFailedLineBinding.bind(view)
    }
}
