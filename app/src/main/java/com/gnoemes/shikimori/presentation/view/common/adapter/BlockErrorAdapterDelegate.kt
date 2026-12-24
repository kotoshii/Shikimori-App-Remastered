package com.gnoemes.shikimori.presentation.view.common.adapter

import android.view.View
import android.view.ViewGroup
import androidx.annotation.StringRes
import androidx.recyclerview.widget.RecyclerView
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.databinding.LayoutFailedLineBinding
import com.gnoemes.shikimori.entity.common.presentation.BlockErrorAction
import com.gnoemes.shikimori.entity.common.presentation.BlockErrorRow
import com.gnoemes.shikimori.utils.inflate
import com.gnoemes.shikimori.utils.visibleIf
import com.hannesdorfmann.adapterdelegates4.AbsListItemAdapterDelegate

/**
 * A block that did not load: the design system's FailedLine, as at the end of a paged list ([PageErrorAdapterDelegate]).
 * [retry]: a tap on the row's button, whichever it has.
 */
class BlockErrorAdapterDelegate<Block : Any>(
        private val retry: (Block) -> Unit
) : AbsListItemAdapterDelegate<BlockErrorRow<Block>, Any, BlockErrorAdapterDelegate<Block>.ViewHolder>() {

    override fun isForViewType(item: Any, items: MutableList<Any>, position: Int): Boolean = item is BlockErrorRow<*>

    override fun onCreateViewHolder(parent: ViewGroup): ViewHolder = ViewHolder(parent.inflate(R.layout.layout_failed_line))

    override fun onBindViewHolder(item: BlockErrorRow<Block>, holder: ViewHolder, payloads: MutableList<Any>) {
        holder.bind(item)
    }

    @get:StringRes
    private val BlockErrorAction.nameRes: Int
        get() = when (this) {
            BlockErrorAction.RETRY -> R.string.common_repeat
            BlockErrorAction.SIGN_IN -> R.string.common_sign_in
            BlockErrorAction.OPEN_SITE_SETTINGS -> R.string.common_open_settings
        }

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {

        private val binding = LayoutFailedLineBinding.bind(view)

        fun bind(item: BlockErrorRow<Block>) {
            binding.failedLineText.setText(item.text)
            binding.failedLineRetry.visibleIf { item.action != null }
            item.action?.let { binding.failedLineRetry.setText(it.nameRes) }
            binding.failedLineRetry.setOnClickListener { retry(item.block) }
        }
    }
}
