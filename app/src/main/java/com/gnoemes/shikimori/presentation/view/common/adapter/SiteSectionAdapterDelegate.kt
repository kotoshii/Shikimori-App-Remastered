package com.gnoemes.shikimori.presentation.view.common.adapter

import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.databinding.ItemSiteSectionBinding
import com.gnoemes.shikimori.entity.common.presentation.SiteSectionRow
import com.gnoemes.shikimori.utils.inflate
import com.gnoemes.shikimori.utils.onSiteClick
import com.hannesdorfmann.adapterdelegates4.AbsListItemAdapterDelegate

class SiteSectionAdapterDelegate(
        private val siteCallback: () -> Unit
) : AbsListItemAdapterDelegate<SiteSectionRow, Any, SiteSectionAdapterDelegate.ViewHolder>() {

    override fun isForViewType(item: Any, items: MutableList<Any>, position: Int): Boolean = item is SiteSectionRow

    override fun onCreateViewHolder(parent: ViewGroup): ViewHolder = ViewHolder(parent.inflate(R.layout.item_site_section))

    override fun onBindViewHolder(item: SiteSectionRow, holder: ViewHolder, payloads: MutableList<Any>) {
        holder.binding.sectionTextView.setText(item.text)
    }

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {

        val binding = ItemSiteSectionBinding.bind(view)

        init {
            binding.sectionSiteView.onSiteClick(siteCallback)
        }
    }
}
