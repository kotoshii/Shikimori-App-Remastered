package com.gnoemes.shikimori.presentation.view.comment.input

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.core.view.updateLayoutParams
import com.facebook.shimmer.ShimmerFrameLayout
import com.gnoemes.shikimori.databinding.FragmentCommentInputBinding
import com.gnoemes.shikimori.databinding.ItemFormatButtonBinding
import com.gnoemes.shikimori.databinding.LayoutCommentInputFormBinding
import com.gnoemes.shikimori.databinding.LayoutCommentInputFullBinding
import com.gnoemes.shikimori.databinding.LayoutFullInputBarBinding
import com.gnoemes.shikimori.databinding.LayoutFullInputTextBinding
import com.gnoemes.shikimori.databinding.LayoutFullInputToolsBinding
import com.gnoemes.shikimori.databinding.LayoutPictureRowBinding
import com.gnoemes.shikimori.entity.comment.presentation.input.FormatButton
import com.gnoemes.shikimori.presentation.view.common.widget.shikimori.ShikimoriContentView
import com.gnoemes.shikimori.utils.dp
import com.gnoemes.shikimori.utils.gone
import com.gnoemes.shikimori.utils.visibleIf
import com.google.android.material.chip.Chip

/**
 * The views that the looks of the comment input have in common: the small one under its screen's list and the full-screen one
 * (S9 §3.2, §3.3, §3.9), which show the same draft, one at a time, and a [form]'s, which is the full-screen one as a part of
 * the screen's own page. `CommentInputFragment` fills the one shown.
 *
 * @param isFull the full-screen look, a form's too
 * @param boxFrame holds the box and, in its place, the preview
 * @param boxHolder what goes for the preview: the box, in the small look with its ring and its scroll
 * @param pageScroll the full-screen page with the text or its preview; the small look has none
 * @param formatRow the row of the format buttons with all that stands in it
 * @param clearButton only over the whole screen: the small look has no room for it
 * @param sizeButton to the other look: «Развернуть на весь экран», «Свернуть»; in a form, the way back
 * @param title the full-screen one's: a new comment, an answer or a change; the small one has a line over its box for that
 * @param skeletonLines the grey lines of the small look's preview; none for the full-screen one, whose page does not change its height
 * @param counter none in a form: a text of any length is taken there
 */
class CommentInputViews private constructor(
        val isFull: Boolean,
        val root: ViewGroup,
        val boxFrame: ViewGroup,
        val box: BbEditText,
        val boxHolder: View,
        val pageScroll: InputScrollView?,
        val previewBox: View,
        val previewSkeleton: ShimmerFrameLayout,
        private val skeletonLines: List<View>,
        val previewView: CommentPreviewView,
        val previewText: ShikimoriContentView,
        val pictureRow: LayoutPictureRowBinding,
        val formatRow: View,
        formatButtonsView: ViewGroup,
        val offtopicChip: Chip,
        val clearButton: ImageButton?,
        val previewButton: ImageButton,
        val sizeButton: ImageButton,
        val title: TextView?,
        val sendButton: ImageButton,
        val counter: TextView?,
        val form: LayoutCommentInputFormBinding?
) {

    constructor(small: FragmentCommentInputBinding) : this(
            isFull = false,
            root = small.root,
            boxFrame = small.boxFrame,
            box = small.box,
            boxHolder = small.boxScroll,
            pageScroll = null,
            previewBox = small.previewBox,
            previewSkeleton = small.previewSkeleton.root,
            skeletonLines = with(small.previewSkeleton) { listOf(previewLine1, previewLine2, previewLine3, previewLine4, previewLine5) },
            previewView = small.previewView,
            previewText = small.previewText,
            pictureRow = small.pictureRow,
            formatRow = small.formatRow,
            formatButtonsView = small.formatTools.formatButtons,
            offtopicChip = small.formatTools.offtopicChip,
            clearButton = null,
            previewButton = small.previewButton,
            sizeButton = small.expandButton,
            title = null,
            sendButton = small.sendButton,
            counter = small.counter,
            form = null
    )

    private constructor(
            root: ViewGroup,
            bar: LayoutFullInputBarBinding,
            pageScroll: InputScrollView,
            text: LayoutFullInputTextBinding,
            pictureRow: LayoutPictureRowBinding,
            tools: LayoutFullInputToolsBinding,
            counter: TextView?,
            form: LayoutCommentInputFormBinding?
    ) : this(
            isFull = true,
            root = root,
            boxFrame = text.root,
            box = text.box,
            boxHolder = text.box,
            pageScroll = pageScroll,
            previewBox = text.previewBox,
            previewSkeleton = text.previewSkeleton.root,
            skeletonLines = emptyList(),
            previewView = text.previewView,
            previewText = text.previewText,
            pictureRow = pictureRow,
            formatRow = tools.root,
            formatButtonsView = tools.formatTools.formatButtons,
            offtopicChip = tools.formatTools.offtopicChip,
            clearButton = bar.clearButton,
            previewButton = bar.previewButton,
            sizeButton = bar.leaveButton,
            title = bar.titleView,
            sendButton = bar.sendButton,
            counter = counter,
            form = form
    )

    constructor(full: LayoutCommentInputFullBinding) :
            this(full.root, full.bar, full.pageScroll, full.boxFrame, full.pictureRow, full.formatRow, full.counter, form = null)

    constructor(form: LayoutCommentInputFormBinding) :
            this(form.root, form.bar, form.pageScroll, form.boxFrame, form.pictureRow, form.formatRow, counter = null, form = form) {
        form.formatRow.formatTools.offtopicDivider.gone()
    }

    /** The preview is in the box's place. Not read from the views: one that fades out counts as visible until it is gone. */
    var isPreview = false

    /** The box is away: for the preview, or for a text on its way. */
    var isBoxHidden = false

    val formatButtons: Map<FormatButton, ImageButton> = FormatButton.values().associateWith { button ->
        ItemFormatButtonBinding.inflate(LayoutInflater.from(root.context), formatButtonsView, true).root.apply {
            setImageResource(button.icon)
            contentDescription = context.getString(button.label)
            //the full-screen row is higher and its buttons wider, with the same 22 dp icon (S9 §3.9)
            if (isFull) {
                layoutParams = layoutParams.apply {
                    width = dp(44)
                    height = dp(48)
                }
                setPadding(dp(11), dp(13), dp(11), dp(13))
            }
        }
    }

    /**
     * While the preview or a text loads, the small input stays as high as it was, with as many grey lines as fit: so it moves once,
     * when what comes is there. Called before anything in it changes.
     */
    fun setLoading(isLoading: Boolean) {
        if (skeletonLines.isEmpty()) return
        //0: a new view, not laid out yet
        val height = boxFrame.height.takeIf { isLoading && it > 0 }
        previewBox.updateLayoutParams { this.height = height ?: ViewGroup.LayoutParams.WRAP_CONTENT }
        if (!isLoading) return
        val shown = height?.let { Math.round((it - box.dp(GAPS)) / box.lineHeight.toFloat()).coerceAtLeast(1) } ?: DEFAULT_LINES
        skeletonLines.forEachIndexed { index, line -> line.visibleIf { index < shown } }
    }

    private companion object {
        //above and below the text of the small input, in dp
        const val GAPS = 22
        const val DEFAULT_LINES = 2
    }

    /**
     * The part of the screen the @ list may cover (MentionCard): the full-screen page, or the page of the small input, from its
     * toolbar down, which is the layout around the input's container (CommentInputHost).
     */
    fun mentionArea(): View = pageScroll ?: (root.parent as? View)?.parent as? View ?: root
}
