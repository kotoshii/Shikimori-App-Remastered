package com.gnoemes.shikimori.presentation.view.comment.input

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import com.facebook.shimmer.ShimmerFrameLayout
import com.gnoemes.shikimori.databinding.FragmentCommentInputBinding
import com.gnoemes.shikimori.databinding.ItemFormatButtonBinding
import com.gnoemes.shikimori.databinding.LayoutCommentInputFullBinding
import com.gnoemes.shikimori.databinding.LayoutPictureRowBinding
import com.gnoemes.shikimori.entity.comment.presentation.input.FormatButton
import com.gnoemes.shikimori.presentation.view.common.widget.shikimori.ShikimoriContentView
import com.gnoemes.shikimori.utils.dp
import com.google.android.material.chip.Chip

/**
 * The views that both looks of the comment input have: the small one under its screen's list and the full-screen one
 * (S9 §3.2, §3.3, §3.9). The two show the same draft, one at a time, and `CommentInputFragment` fills the one shown.
 *
 * @param boxFrame holds the box and, in its place, the preview
 * @param formatRow the row of the format buttons with all that stands in it
 * @param sizeButton to the other look: «Развернуть на весь экран», «Свернуть»
 * @param title the full-screen one's: a new comment, an answer or a change; the small one has a line over its box for that
 */
class CommentInputViews private constructor(
        val isFull: Boolean,
        val root: ViewGroup,
        val boxFrame: ViewGroup,
        val box: BbEditText,
        val previewBox: View,
        val previewSkeleton: ShimmerFrameLayout,
        val previewView: CommentPreviewView,
        val previewText: ShikimoriContentView,
        val pictureRow: LayoutPictureRowBinding,
        val formatRow: View,
        formatButtonsView: ViewGroup,
        val offtopicChip: Chip,
        val previewButton: ImageButton,
        val sizeButton: ImageButton,
        val title: TextView?,
        val sendButton: ImageButton,
        val counter: TextView
) {

    constructor(small: FragmentCommentInputBinding) : this(
            isFull = false,
            root = small.root,
            boxFrame = small.boxFrame,
            box = small.box,
            previewBox = small.previewBox,
            previewSkeleton = small.previewSkeleton.root,
            previewView = small.previewView,
            previewText = small.previewText,
            pictureRow = small.pictureRow,
            formatRow = small.formatRow,
            formatButtonsView = small.formatTools.formatButtons,
            offtopicChip = small.formatTools.offtopicChip,
            previewButton = small.previewButton,
            sizeButton = small.expandButton,
            title = null,
            sendButton = small.sendButton,
            counter = small.counter
    )

    constructor(full: LayoutCommentInputFullBinding) : this(
            isFull = true,
            root = full.root,
            boxFrame = full.boxFrame,
            box = full.box,
            previewBox = full.previewBox,
            previewSkeleton = full.previewSkeleton.root,
            previewView = full.previewView,
            previewText = full.previewText,
            pictureRow = full.pictureRow,
            formatRow = full.formatRow,
            formatButtonsView = full.formatTools.formatButtons,
            offtopicChip = full.formatTools.offtopicChip,
            previewButton = full.previewButton,
            sizeButton = full.collapseButton,
            title = full.titleView,
            sendButton = full.sendButton,
            counter = full.counter
    )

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
     * The part of the screen the @ list may cover (MentionCard): the full-screen box, or the page of the small input, from its
     * toolbar down. The page is the layout around the input's container (CommentInputHost).
     */
    fun mentionArea(): View = if (isFull) box else (root.parent as? View)?.parent as? View ?: root
}
