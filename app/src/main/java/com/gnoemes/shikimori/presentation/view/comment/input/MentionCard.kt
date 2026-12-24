package com.gnoemes.shikimori.presentation.view.comment.input

import android.graphics.Rect
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.ViewTreeObserver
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
 * The @ list (S9 §3.8): the found users on a card over the screen. It stands right above the line being typed in the [box],
 * or right under it when there is more room there, and stays inside [area], off its edges. A window of its own, since the
 * input's screen cuts whatever stands out of the input. It never takes the focus: the keyboard and the box go on as they were.
 *
 * @param side the space between the box's sides and the list's, in dp
 * @param area the part of the screen the list may cover: the page under its toolbar, or the full-screen page
 */
class MentionCard(
        private val box: BbEditText,
        private val side: Int,
        private val area: () -> View,
        imageLoader: ImageLoader,
        onPicked: (UserBrief) -> Unit
) {

    /** Whether the list is on screen, or as good as. */
    var isOpen = false
        private set

    private val adapter = MentionAdapter(imageLoader, onPicked)
    private val list = PopupMentionsBinding.inflate(LayoutInflater.from(box.context)).root.also {
        it.layoutManager = LinearLayoutManager(box.context)
        it.itemAnimator = null
        it.adapter = adapter
        it.foreground = box.context.drawable(R.drawable.fg_mention_card)
    }

    //no `inputMethodMode`: with INPUT_METHOD_NEEDED Android places the keyboard over this popup rather than over the window
    //with the box, and on HyperOS it then went behind the full-screen window (P15-T1 Q50). The list keeps off the
    //keyboard by itself (place)
    private val popup = PopupWindow(list).apply {
        setBackgroundDrawable(box.context.drawable(R.drawable.bg_mention_card))
        elevation = box.dp(ELEVATION).toFloat()
    }

    //what it stands in, while it is open
    private var page: View? = null

    //the box grows as it is typed into, and the keyboard changes the page's height
    private val follow = View.OnLayoutChangeListener { _, _, _, _, _, _, _, _, _ -> box.post { place() } }
    //the text is scrolled: the list goes with its line
    private val followScroll = ViewTreeObserver.OnScrollChangedListener { place() }

    /** Rows in the users' places: for the first search only, a later one leaves the users it had. */
    fun showLoading() {
        if (!isOpen) open(List(SKELETON_ROWS) { MentionSkeletonRow })
    }

    fun show(users: List<UserBrief>) = open(users)

    fun close() {
        if (!isOpen) return
        isOpen = false
        box.removeOnLayoutChangeListener(follow)
        box.viewTreeObserver.removeOnScrollChangedListener(followScroll)
        page?.removeOnLayoutChangeListener(follow)
        page = null
        popup.dismiss()
    }

    private fun open(rows: List<Any>) {
        adapter.bindItems(rows)
        list.scrollToPosition(0)
        if (!isOpen) {
            isOpen = true
            box.addOnLayoutChangeListener(follow)
            box.viewTreeObserver.addOnScrollChangedListener(followScroll)
            page = area().also { it.addOnLayoutChangeListener(follow) }
        }
        place()
    }

    private fun place() {
        val page = page
        if (page == null || !box.isAttachedToWindow) return
        if (!box.isCaretLineSeen()) {
            //the line was scrolled away: the list comes back with it
            popup.dismiss()
            return
        }
        val clear = box.caretLine().apply { inset(0, -box.dp(LINE_GAP)) }
        val row = box.dp(ROW)
        val pageTop = page.topOnScreen() - box.topOnScreen()
        val above = clear.top - pageTop
        val below = pageTop + page.height - clear.bottom
        val inside = maxOf(above, below) - box.dp(EDGE_GAP)
        //no room there for even one row (a phone on its side): over the toolbar then
        val fitsInside = inside >= row
        val room = if (fitsInside) inside else roomAbove(clear.top)
        val isBelow = fitsInside && below > above
        val height = minOf(box.dp(ROW * adapter.itemCount + PADDING * 2), box.dp(MAX_HEIGHT), room)
        val width = box.width - box.dp(side) * 2
        if (height < row || width <= 0) {
            //no room for even one row (a phone on its side): it comes back with the room
            popup.dismiss()
            return
        }
        //from the box's bottom, where a popup under a view starts
        val y = (if (isBelow) clear.bottom else clear.top - height) - box.height
        if (popup.isShowing) {
            popup.update(box, box.dp(side), y, width, height)
        } else {
            popup.width = width
            popup.height = height
            popup.showAsDropDown(box, box.dp(side), y)
        }
    }

    //from the top of the screen to [line] of the box
    private fun roomAbove(line: Int): Int {
        val screen = Rect()
        box.getWindowVisibleDisplayFrame(screen)
        return box.topOnScreen() + line - screen.top - box.dp(PADDING)
    }

    private fun View.topOnScreen(): Int = IntArray(2).also { getLocationOnScreen(it) }[1]

    private companion object {
        const val SKELETON_ROWS = 3

        //in dp
        const val ROW = 48
        const val PADDING = 8
        const val LINE_GAP = 4
        const val EDGE_GAP = 4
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
