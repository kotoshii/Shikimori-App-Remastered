package com.gnoemes.shikimori.presentation.view.common.adapter

import android.view.View
import android.view.ViewGroup
import androidx.annotation.LayoutRes
import androidx.recyclerview.widget.RecyclerView
import com.gnoemes.shikimori.entity.common.presentation.DescriptionRow
import com.gnoemes.shikimori.entity.common.presentation.richtext.RichTextListener
import com.gnoemes.shikimori.entity.common.presentation.richtext.RichTextState
import com.gnoemes.shikimori.presentation.view.common.widget.shikimori.ShikimoriContentView
import com.gnoemes.shikimori.utils.dp
import com.gnoemes.shikimori.utils.images.ImageLoader
import com.gnoemes.shikimori.utils.inflate
import com.hannesdorfmann.adapterdelegates4.AbsListItemAdapterDelegate

/**
 * The description on a page made as one list. [layout] is only its `ShikimoriContentView`. What the user opened in the text stays
 * while the row is off the screen, and while the page's view is made anew. [foldDp]: a taller text is cut there, with a fade and
 * the chevron under it; without it the layout says where.
 */
class DescriptionAdapterDelegate(
        @LayoutRes private val layout: Int,
        private val imageLoader: ImageLoader,
        private val textListener: RichTextListener,
        private val foldDp: Int? = null
) : AbsListItemAdapterDelegate<DescriptionRow, Any, DescriptionAdapterDelegate.ViewHolder>() {

    private var state: RichTextState? = null

    override fun isForViewType(item: Any, items: MutableList<Any>, position: Int): Boolean = item is DescriptionRow

    override fun onCreateViewHolder(parent: ViewGroup): ViewHolder = ViewHolder(parent.inflate(layout))

    override fun onBindViewHolder(item: DescriptionRow, holder: ViewHolder, payloads: MutableList<Any>) {
        //the same text again is a refresh that brought no change
        val state = state?.takeIf { it.text == item.text } ?: RichTextState(item.text).also { state = it }
        holder.textView.setContentState(state)
    }

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {

        val textView = view as ShikimoriContentView

        init {
            textView.setup(imageLoader, textListener)
            foldDp?.let { textView.setFold(over = view.dp(it), cut = view.dp(it), fadeDp = FADE_DP) }
        }
    }

    private companion object {
        const val FADE_DP = 48
    }
}
