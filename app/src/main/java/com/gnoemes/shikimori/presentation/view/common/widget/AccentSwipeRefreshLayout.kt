package com.gnoemes.shikimori.presentation.view.common.widget

import android.content.Context
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.ViewConfiguration
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.utils.colorAttr
import kotlin.math.abs

/**
 * The pull-to-refresh of the app's lists, in the accent colour. A gesture that goes more sideways than down is left to a
 * row that scrolls sideways (the homepage's «Сейчас на экранах»). The library looks only at how far down the finger went, and
 * does not listen to such a row when its list has nested scrolling off.
 */
class AccentSwipeRefreshLayout @JvmOverloads constructor(context: Context,
                                                         attrs: AttributeSet? = null
) : SwipeRefreshLayout(context, attrs) {

    private val touchSlop = ViewConfiguration.get(context).scaledTouchSlop
    private var downX = 0f
    private var downY = 0f
    //until the finger is lifted
    private var isSideways = false

    init {
        setColorSchemeColors(context.colorAttr(R.attr.colorAccent))
        setProgressBackgroundColorSchemeColor(context.colorAttr(R.attr.colorPrimary))
    }

    override fun onInterceptTouchEvent(ev: MotionEvent): Boolean {
        when (ev.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                downX = ev.x
                downY = ev.y
                isSideways = false
            }
            MotionEvent.ACTION_MOVE -> {
                val sideways = abs(ev.x - downX)
                if (sideways > touchSlop && sideways > abs(ev.y - downY)) isSideways = true
            }
        }
        return !isSideways && super.onInterceptTouchEvent(ev)
    }
}
