package com.gnoemes.shikimori.presentation.view.common.widget

import android.content.Context
import android.util.AttributeSet
import android.view.View
import android.view.ViewGroup
import android.view.ViewTreeObserver
import androidx.core.view.ScrollingView
import androidx.core.view.children
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager.widget.ViewPager
import com.gnoemes.shikimori.utils.dp
import com.google.android.material.appbar.AppBarLayout
import kotlin.math.abs

/**
 * The bar of the shared toolbar (`layout_toolbar`): it has a shadow while the page under it is scrolled. Material's own never shows
 * here (1.1.0-alpha09): its `app:elevation` waits for a state that no view has, and its `liftOnScroll` asks the pull-to-refresh
 * around a list, which says that it cannot scroll. On Amoled a shadow cannot be seen: there it always has a line (`bar_edge`).
 *
 * What stands in the bar can look different while there is a shadow: its background has level 1 then, else 0. The tabs have a line
 * in the shadow's place (`bg_tabs`).
 */
class ScrollShadowAppBar(context: Context, attrs: AttributeSet?) : AppBarLayout(context, attrs) {

    /** False while a bar under this one has the shadow (a contest's rounds). */
    var castsShadow = true

    private val shadow = dp(4).toFloat()

    //before each frame, not only on a scroll: a page can also be filled anew, or give way to an error
    private val beforeDraw = ViewTreeObserver.OnPreDrawListener {
        //a bar that slides away takes its shadow with it
        val height = if (castsShadow && isPageScrolled()) bottom.toFloat().coerceIn(0f, shadow) else 0f
        if (elevation != height) elevation = height
        children.forEach { it.background?.level = if (height > 0) 1 else 0 }
        true
    }

    init {
        stateListAnimator = null
        elevation = 0f
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        viewTreeObserver.addOnPreDrawListener(beforeDraw)
    }

    override fun onDetachedFromWindow() {
        viewTreeObserver.removeOnPreDrawListener(beforeDraw)
        super.onDetachedFromWindow()
    }

    private fun isPageScrolled(): Boolean {
        val screen = parent as? ViewGroup ?: return false
        return screen.children.filter { it !== this }.mapNotNull(::pageIn).firstOrNull()?.canScrollVertically(-1) == true
    }

    //the first list or scroll view on screen: what scrolls inside it, or after it as the comment box, does not move the page
    private fun pageIn(view: View): View? = when {
        view.visibility != View.VISIBLE -> null
        view is ScrollingView -> view.takeUnless { (it as? RecyclerView)?.layoutManager?.canScrollVertically() == false }
        //the tab on screen; during a swipe, the one that takes more of it
        view is ViewPager -> view.children.minByOrNull { abs(it.left - view.scrollX) }?.let(::pageIn)
        view is ViewGroup -> view.children.mapNotNull(::pageIn).firstOrNull()
        else -> null
    }
}
