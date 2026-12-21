package com.gnoemes.shikimori.presentation.view.common.adapter

import android.view.View
import android.view.ViewGroup
import androidx.annotation.LayoutRes
import androidx.recyclerview.widget.RecyclerView
import com.gnoemes.shikimori.utils.inflate
import com.hannesdorfmann.adapterdelegates4.AbsListItemAdapterDelegate

/** [row] is only its layout, with nothing to bind: a skeleton, a text that is always the same. */
open class LayoutRowAdapterDelegate(
        private val row: Any,
        @LayoutRes private val layout: Int
) : AbsListItemAdapterDelegate<Any, Any, LayoutRowAdapterDelegate.ViewHolder>() {

    override fun isForViewType(item: Any, items: MutableList<Any>, position: Int): Boolean = item == row

    override fun onCreateViewHolder(parent: ViewGroup): ViewHolder = ViewHolder(parent.inflate(layout))

    override fun onBindViewHolder(item: Any, holder: ViewHolder, payloads: MutableList<Any>) = Unit

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view)
}
