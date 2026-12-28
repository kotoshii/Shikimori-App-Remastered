package com.gnoemes.shikimori.presentation.view.common.widget.shikimori

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.MotionEvent
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.constraintlayout.widget.ConstraintSet
import androidx.core.view.ViewCompat
import androidx.core.view.updateLayoutParams
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.databinding.ViewShikimoriCollapsedBinding
import com.gnoemes.shikimori.entity.common.presentation.richtext.RichText
import com.gnoemes.shikimori.entity.common.presentation.richtext.RichTextListener
import com.gnoemes.shikimori.entity.common.presentation.richtext.RichTextState
import com.gnoemes.shikimori.utils.dp
import com.gnoemes.shikimori.utils.images.ImageLoader
import com.gnoemes.shikimori.utils.onClick
import com.gnoemes.shikimori.utils.visibleIf
import com.gnoemes.shikimori.utils.widgets.UniqueStateLinearLayout

/**
 * User-written text (a description, a post, a comment), built by [RichTextRenderer]. When [expandable],
 * text taller than 80dp (`app:cut_height`, or [setFold]) is cut there, with the chevron to open it in full. Whether it is cut is decided
 * once, at its first layout: what grows later — a spoiler the user opens, an image that loads — never cuts
 * a text that was shown whole (the user, 2026-11-09, P8-T4 Q22: a short comment was cut, its opened
 * spoiler hidden, the moment the spoiler opened). While cut and closed, a tap anywhere on it opens it; the
 * links and spoilers inside take taps once it is open.
 *
 * While cut and closed, only the top-level parts that fill the cut are built; the rest when it is opened. A
 * long post in a forum row or a long comment then costs a few views, not hundreds (P8-T4: the «Статьи» forum
 * stuttered while every row built its whole article; its rows have shown no text since P15-T3).
 *
 * Whether it is cut and open, and the spoilers opened, live in a [RichTextState]: this view's own for
 * [setContent], or one its owner keeps for [setContentState], so a list that reuses this view for another
 * row shows each text again as the user left it (the topic page's comments).
 */
class ShikimoriContentView @JvmOverloads constructor(
        context: Context,
        attrs: AttributeSet? = null,
        defStyleAttr: Int = 0
) : FrameLayout(context, attrs, defStyleAttr) {

    private var collapsedHeight = (resources.displayMetrics.density * 80).toInt()
    //only a text taller than this is cut
    private var foldOver = collapsedHeight
    private val chevronHeight = (resources.displayMetrics.density * 32).toInt()
    //under the text, else over its last lines while it is closed
    private var isChevronUnder = false
    private var bottomSpace = 0

    private val binding = ViewShikimoriCollapsedBinding.inflate(LayoutInflater.from(context), this, true)
    private val content = UniqueStateLinearLayout(context).apply { orientation = LinearLayout.VERTICAL }
    private val clamp = Clamp(context)

    private var imageLoader: ImageLoader? = null
    private var listener: RichTextListener? = null
    private var quoter: TextQuoter? = null

    private var state: RichTextState? = null
    private var renderer: RichTextRenderer? = null
    //how many of the text's top-level parts are built
    private var built = 0

    var expandable: Boolean = true
        set(value) {
            field = value
            //decided again at the next layout
            state?.isCut = null
            if (!value) buildAll()
            clamp.requestLayout()
            updateChevron()
        }

    init {
        var margins = IntArray(4)
        if (attrs != null) {
            val ta = context.obtainStyledAttributes(attrs, R.styleable.ShikimoriContentView)
            collapsedHeight = ta.getDimension(R.styleable.ShikimoriContentView_cut_height, collapsedHeight.toFloat()).toInt()
            foldOver = collapsedHeight
            bottomSpace = ta.getDimension(R.styleable.ShikimoriContentView_content_margin_bottom, 0f).toInt()
            expandable = ta.getBoolean(R.styleable.ShikimoriContentView_expandable, true)
            val all = ta.getDimension(R.styleable.ShikimoriContentView_content_margin, 0f).toInt()
            margins = if (all != 0) intArrayOf(all, all, all, all) else intArrayOf(
                    ta.getDimension(R.styleable.ShikimoriContentView_content_margin_left, 0f).toInt(),
                    ta.getDimension(R.styleable.ShikimoriContentView_content_margin_top, 0f).toInt(),
                    ta.getDimension(R.styleable.ShikimoriContentView_content_margin_right, 0f).toInt(),
                    0)
            //the layout editor's sample text
            if (isInEditMode) content.addView(TextView(context).apply { text = ta.getText(R.styleable.ShikimoriContentView_shikimori_content) })
            ta.recycle()
        }

        clamp.addView(content, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT))
        clamp.id = ViewCompat.generateViewId()
        binding.container.addView(clamp, 0, ConstraintLayout.LayoutParams(0, ConstraintLayout.LayoutParams.WRAP_CONTENT).apply {
            setMargins(margins[0], margins[1], margins[2], margins[3])
        })
        ConstraintSet().apply {
            clone(binding.container)
            connect(clamp.id, ConstraintSet.START, ConstraintSet.PARENT_ID, ConstraintSet.START)
            connect(clamp.id, ConstraintSet.END, ConstraintSet.PARENT_ID, ConstraintSet.END)
            connect(clamp.id, ConstraintSet.TOP, ConstraintSet.PARENT_ID, ConstraintSet.TOP)
            applyTo(binding.container)
        }
        binding.expandView.onClick { setExpanded(state?.isExpanded != true) }
        clamp.setOnClickListener { setExpanded(true) }
        updateChevron()
    }

    /**
     * Once, by the holder: what loads the images, who answers the taps (the screen's presenter), and, where the text can be
     * quoted, who takes the quote.
     */
    fun setup(imageLoader: ImageLoader?, listener: RichTextListener?, quoter: TextQuoter? = null) {
        this.imageLoader = imageLoader
        this.listener = listener
        this.quoter = quoter
    }

    /**
     * Once, by the holder, for a text whose cut fades, with the chevron under it: a comment (the design system's CommentRow), a
     * club's description (FoldedText). Only one taller than [over] is cut, at [cut], both in px, so that a text a little longer
     * than the cut can be shown whole. [fadeDp]: how much of it fades.
     */
    fun setFold(over: Int, cut: Int, fadeDp: Int = FADE_DP) {
        foldOver = over
        collapsedHeight = cut
        isChevronUnder = true
        binding.expandView.updateLayoutParams<ConstraintLayout.LayoutParams> {
            topToBottom = clamp.id
            bottomToBottom = ConstraintLayout.LayoutParams.UNSET
        }
        binding.gradient.setImageResource(R.drawable.text_fade)
        binding.gradient.updateLayoutParams<ConstraintLayout.LayoutParams> {
            height = dp(fadeDp)
            topToTop = ConstraintLayout.LayoutParams.UNSET
            bottomToBottom = clamp.id
        }
    }

    /**
     * Builds the views for [text], with what the user opens in it kept by this view. The same text again does
     * nothing, so a reload that brings no change keeps what the user opened (an expanded description stays
     * expanded).
     */
    fun setContent(text: RichText?) {
        if (text == state?.text) return
        setContentState(text?.let { RichTextState(it) })
    }

    /**
     * Builds the views for [state]'s text, opened and cut as [state] says, for an owner that keeps one state
     * per item and reuses this view for others (a list's rows). The same state again does nothing.
     */
    fun setContentState(state: RichTextState?) {
        if (state === this.state) return
        this.state = state
        content.removeAllViews()
        built = 0
        renderer = state?.takeIf { !it.text.isEmpty }?.let { RichTextRenderer(context, imageLoader, listener, it, quoter) }
        //cut and closed, or not decided yet: the parts that fill the cut are built when it is measured (Clamp)
        if (!expandable || state?.isCut == false || state?.isExpanded == true) buildAll()
        clamp.requestLayout()
        updateChevron()
    }

    private fun buildAll() {
        val renderer = renderer ?: return
        while (built < renderer.blockCount) renderer.renderBlock(built++, content)
    }

    private fun setExpanded(expanded: Boolean) {
        state?.isExpanded = expanded
        if (expanded) buildAll()
        clamp.requestLayout()
        updateChevron()
    }

    private fun updateChevron() {
        val shown = expandable && state?.isCut == true
        val isExpanded = state?.isExpanded == true
        binding.expandView.visibleIf { shown }
        binding.gradient.visibleIf { shown && !isExpanded }
        binding.expandView.setImageResource(if (isExpanded) R.drawable.ic_chevron_up else R.drawable.ic_chevron_down)
        //cut and closed, the whole text is one button that opens it
        clamp.isClickable = shown && !isExpanded
    }

    /**
     * Shows its content whole, or only its top while cut and closed; open, it leaves room for a chevron that is not under it.
     * Cut and closed, or not decided yet, it builds the text's parts one by one until they pass the cut: views
     * added while measuring, then measured in the same pass, so the layout runs once.
     */
    private inner class Clamp(context: Context) : FrameLayout(context) {

        //cut and closed, a tap opens the text instead of reaching a link or a spoiler in its top lines
        override fun onInterceptTouchEvent(ev: MotionEvent): Boolean = isClickable || super.onInterceptTouchEvent(ev)

        override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
            val child = getChildAt(0)
            val childHeightSpec = MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED)
            val renderer = renderer
            val hasWidth = MeasureSpec.getMode(widthMeasureSpec) != MeasureSpec.UNSPECIFIED && MeasureSpec.getSize(widthMeasureSpec) > 0
            val closed = state?.let { expandable && it.isCut != false && !it.isExpanded } == true
            if (renderer != null && hasWidth && closed) {
                val enough = if (state?.isCut == true) collapsedHeight else foldOver
                while (built < renderer.blockCount) {
                    child.measure(widthMeasureSpec, childHeightSpec)
                    if (child.measuredHeight > enough) break
                    renderer.renderBlock(built++, content)
                }
            }
            child.measure(widthMeasureSpec, childHeightSpec)
            val full = child.measuredHeight
            val width = if (MeasureSpec.getMode(widthMeasureSpec) == MeasureSpec.UNSPECIFIED) child.measuredWidth
            else MeasureSpec.getSize(widthMeasureSpec)
            val current = state
            if (current != null && current.isCut == null && width > 0) {
                val cut = expandable && full > foldOver
                current.isCut = cut
                //not while measuring: the chevron is a view of the same layout pass
                if (cut) post { updateChevron() }
            }
            val height = when {
                current == null || current.isCut != true -> full + bottomSpace
                current.isExpanded -> if (isChevronUnder) full else full + chevronHeight
                else -> collapsedHeight
            }
            setMeasuredDimension(width, height)
        }
    }

    private companion object {
        /** How much of a cut text fades over the chevron under it. */
        const val FADE_DP = 28
    }
}
