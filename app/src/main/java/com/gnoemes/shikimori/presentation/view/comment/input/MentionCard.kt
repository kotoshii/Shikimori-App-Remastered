package com.gnoemes.shikimori.presentation.view.comment.input

import android.graphics.Rect
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.PopupWindow
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.databinding.ItemMentionBinding
import com.gnoemes.shikimori.databinding.PopupMentionsBinding
import com.gnoemes.shikimori.entity.user.domain.UserBrief
import com.gnoemes.shikimori.presentation.view.common.adapter.BaseAdapter
import com.gnoemes.shikimori.presentation.view.common.adapter.LayoutRowAdapterDelegate
import com.gnoemes.shikimori.utils.dp
import com.gnoemes.shikimori.utils.drawable
import com.gnoemes.shikimori.utils.images.ImageLoader
import com.gnoemes.shikimori.utils.inflate
import com.gnoemes.shikimori.utils.onClick
import com.hannesdorfmann.adapterdelegates4.AbsListItemAdapterDelegate

/**
 * The @ list (S9 §3.8): the found users on a card over the screen, its lower edge on the top of the comment [input]. A
 * window of its own, since the input's screen cuts whatever stands out of the input. It never takes the focus: the
 * keyboard and the box go on as they were.
 */
class MentionCard(
        private val input: View,
        imageLoader: ImageLoader,
        onPicked: (UserBrief) -> Unit
) {

    /** Whether the list is on screen, or as good as. */
    var isOpen = false
        private set

    private val adapter = MentionAdapter(imageLoader, onPicked)
    private val list = PopupMentionsBinding.inflate(LayoutInflater.from(input.context)).root.also {
        it.layoutManager = LinearLayoutManager(input.context)
        it.itemAnimator = null
        it.adapter = adapter
    }

    private val popup = PopupWindow(list).apply {
        //beside the keyboard, not under it
        inputMethodMode = PopupWindow.INPUT_METHOD_NEEDED
        setBackgroundDrawable(input.context.drawable(R.drawable.bg_mention_card))
        elevation = input.dp(ELEVATION).toFloat()
    }

    //the box grows as it is typed into, and the keyboard changes its height
    private val follow = View.OnLayoutChangeListener { _, _, _, _, _, _, _, _, _ -> input.post { place() } }

    /** Rows in the users' places: for the first search only, a later one leaves the users it had. */
    fun showLoading() {
        if (!isOpen) open(List(SKELETON_ROWS) { MentionSkeletonRow })
    }

    fun show(users: List<UserBrief>) = open(users)

    fun close() {
        if (!isOpen) return
        isOpen = false
        input.removeOnLayoutChangeListener(follow)
        popup.dismiss()
    }

    private fun open(rows: List<Any>) {
        adapter.bindItems(rows)
        list.scrollToPosition(0)
        if (!isOpen) {
            isOpen = true
            input.addOnLayoutChangeListener(follow)
        }
        place()
    }

    private fun place() {
        if (!isOpen || !input.isAttachedToWindow) return
        val height = minOf(input.dp(ROW * adapter.itemCount + PADDING * 2), input.dp(MAX_HEIGHT), roomAbove())
        val width = input.width - input.dp(START + END)
        if (height < input.dp(ROW) || width <= 0) {
            //no room for even one row (a phone on its side): it comes back with the room
            popup.dismiss()
            return
        }
        val y = -(input.height + height)
        if (popup.isShowing) {
            popup.update(input, input.dp(START), y, width, height)
        } else {
            popup.width = width
            popup.height = height
            popup.showAsDropDown(input, input.dp(START), y)
        }
    }

    private fun roomAbove(): Int {
        val place = IntArray(2)
        input.getLocationOnScreen(place)
        val screen = Rect()
        input.getWindowVisibleDisplayFrame(screen)
        return place[1] - screen.top - input.dp(PADDING)
    }

    private companion object {
        const val SKELETON_ROWS = 3

        //in dp
        const val START = 16
        const val END = 60
        const val ROW = 48
        const val PADDING = 8
        const val MAX_HEIGHT = 272
        const val ELEVATION = 8
    }
}

private object MentionSkeletonRow

private class MentionAdapter(imageLoader: ImageLoader, onPicked: (UserBrief) -> Unit) : BaseAdapter<Any>() {

    init {
        delegatesManager.addDelegate(MentionAdapterDelegate(imageLoader, onPicked))
        delegatesManager.addDelegate(LayoutRowAdapterDelegate(MentionSkeletonRow, R.layout.item_mention_skeleton))
    }

    override fun areItemsTheSame(oldItem: Any, newItem: Any): Boolean =
            if (oldItem is UserBrief && newItem is UserBrief) oldItem.id == newItem.id else oldItem == newItem

    override fun areContentsTheSame(oldItem: Any, newItem: Any): Boolean = oldItem == newItem
}

private class MentionAdapterDelegate(
        private val imageLoader: ImageLoader,
        private val onPicked: (UserBrief) -> Unit
) : AbsListItemAdapterDelegate<UserBrief, Any, MentionAdapterDelegate.ViewHolder>() {

    override fun isForViewType(item: Any, items: MutableList<Any>, position: Int): Boolean = item is UserBrief

    override fun onCreateViewHolder(parent: ViewGroup): ViewHolder = ViewHolder(parent.inflate(R.layout.item_mention))

    override fun onBindViewHolder(item: UserBrief, holder: ViewHolder, payloads: MutableList<Any>) = holder.bind(item)

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val binding = ItemMentionBinding.bind(view)
        private var user: UserBrief? = null

        init {
            view.onClick { user?.let(onPicked) }
        }

        fun bind(user: UserBrief) {
            this.user = user
            //32 dp is more than 48 pixels on most phones
            imageLoader.setCircleImage(binding.mentionAvatarView, user.image.x80 ?: user.image.x48)
            binding.mentionNameView.text = user.nickname
        }
    }
}
