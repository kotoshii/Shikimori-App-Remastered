package com.gnoemes.shikimori.presentation.view.topic.list.adapter

import android.view.View
import android.view.ViewGroup
import androidx.core.view.updatePadding
import androidx.recyclerview.widget.RecyclerView
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.databinding.ItemNewTopicBinding
import com.gnoemes.shikimori.entity.topic.presentation.NewTopicRow
import com.gnoemes.shikimori.utils.dp
import com.gnoemes.shikimori.utils.inflate
import com.gnoemes.shikimori.utils.onClick
import com.hannesdorfmann.adapterdelegates4.AbsListItemAdapterDelegate

/** «+ Создать топик»; [isInForum]: over the rows of «Форум», whose list has 4 dp of its own at the top, and not over cards. */
class NewTopicAdapterDelegate(
        private val callback: () -> Unit,
        private val isInForum: Boolean = false
) : AbsListItemAdapterDelegate<NewTopicRow, Any, NewTopicAdapterDelegate.ViewHolder>() {

    override fun isForViewType(item: Any, items: MutableList<Any>, position: Int): Boolean = item is NewTopicRow

    override fun onCreateViewHolder(parent: ViewGroup): ViewHolder = ViewHolder(parent.inflate(R.layout.item_new_topic))

    override fun onBindViewHolder(item: NewTopicRow, holder: ViewHolder, payloads: MutableList<Any>) = Unit

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        init {
            ItemNewTopicBinding.bind(view).newTopicView.onClick { callback() }
            if (isInForum) view.updatePadding(top = 0, bottom = view.dp(4))
        }
    }
}
