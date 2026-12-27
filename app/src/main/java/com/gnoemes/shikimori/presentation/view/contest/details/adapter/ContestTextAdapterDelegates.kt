package com.gnoemes.shikimori.presentation.view.contest.details.adapter

import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.databinding.ItemContestEmptyBinding
import com.gnoemes.shikimori.entity.contest.presentation.ContestEmptyRow
import com.gnoemes.shikimori.entity.contest.presentation.ContestNoteRow
import com.gnoemes.shikimori.utils.inflate
import com.hannesdorfmann.adapterdelegates4.AbsListItemAdapterDelegate

/** How the standings under it are counted. */
class ContestNoteAdapterDelegate : AbsListItemAdapterDelegate<ContestNoteRow, Any, ContestNoteAdapterDelegate.ViewHolder>() {

    override fun isForViewType(item: Any, items: MutableList<Any>, position: Int): Boolean = item is ContestNoteRow

    override fun onCreateViewHolder(parent: ViewGroup): ViewHolder = ViewHolder(parent.inflate(R.layout.item_contest_note))

    override fun onBindViewHolder(item: ContestNoteRow, holder: ViewHolder, payloads: MutableList<Any>) {
        val context = holder.itemView.context
        (holder.itemView as TextView).text = listOfNotNull(
                item.afterRound?.let { context.getString(R.string.contest_after_round, it) },
                context.getString(R.string.contest_points_note)
        ).joinToString(" ")
    }

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view)
}

/** In the place of the matches that are not there yet: in the middle of what is left of the screen (CenteredEndLayoutManager). */
class ContestEmptyAdapterDelegate : AbsListItemAdapterDelegate<ContestEmptyRow, Any, ContestEmptyAdapterDelegate.ViewHolder>() {

    override fun isForViewType(item: Any, items: MutableList<Any>, position: Int): Boolean = item is ContestEmptyRow

    override fun onCreateViewHolder(parent: ViewGroup): ViewHolder = ViewHolder(parent.inflate(R.layout.item_contest_empty))

    override fun onBindViewHolder(item: ContestEmptyRow, holder: ViewHolder, payloads: MutableList<Any>) {
        val context = holder.itemView.context
        holder.binding.textView.setText(if (item.round == null) context.getString(item.text) else context.getString(item.text, item.round))
    }

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val binding = ItemContestEmptyBinding.bind(view)
    }
}
