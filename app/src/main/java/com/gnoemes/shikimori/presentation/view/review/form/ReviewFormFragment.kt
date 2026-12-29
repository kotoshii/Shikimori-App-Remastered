package com.gnoemes.shikimori.presentation.view.review.form

import android.content.res.ColorStateList
import android.graphics.Typeface
import android.view.LayoutInflater
import android.view.ViewGroup
import com.afollestad.materialdialogs.MaterialDialog
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.databinding.ItemChoiceTileBinding
import com.gnoemes.shikimori.databinding.LayoutReviewFieldsBinding
import com.gnoemes.shikimori.entity.common.presentation.richtext.RichTextState
import com.gnoemes.shikimori.entity.review.domain.ReviewOpinion
import com.gnoemes.shikimori.presentation.presenter.review.form.ReviewFormPresenter
import com.gnoemes.shikimori.presentation.view.comment.input.InputFormFragment
import com.gnoemes.shikimori.utils.colorAttr
import com.gnoemes.shikimori.utils.iconRes
import com.gnoemes.shikimori.utils.images.ImageLoader
import com.gnoemes.shikimori.utils.nameRes
import com.gnoemes.shikimori.utils.onClick
import com.gnoemes.shikimori.utils.textColorAttr
import com.gnoemes.shikimori.utils.visibleIf
import javax.inject.Inject

/** The form of a review (E3): the review's text is the input's, and this screen gives it the rules and the opinion over the text. */
abstract class ReviewFormFragment<P : ReviewFormPresenter<V>, V : ReviewFormView> : InputFormFragment<P, V>(), ReviewFormView {

    @Inject
    lateinit var imageLoader: ImageLoader

    //made for each view, by the input as it makes its own
    private var fields: LayoutReviewFieldsBinding? = null
    private var tiles: Map<ReviewOpinion, ItemChoiceTileBinding> = emptyMap()

    override fun onDestroyView() {
        super.onDestroyView()
        fields = null
        tiles = emptyMap()
    }

    ///////////////////////////////////////////////////////////////////////////
    // THE FORM'S INPUT
    ///////////////////////////////////////////////////////////////////////////

    override val formHint: Int = R.string.review_text_hint

    override fun createFields(parent: ViewGroup) {
        val inflater = LayoutInflater.from(parent.context)
        fields = LayoutReviewFieldsBinding.inflate(inflater, parent, true).apply {
            with(rulesField) {
                foldWarning.setText(R.string.review_rules_warning)
                foldName.setText(R.string.review_rules)
                //the press of the header stays inside the round corners
                foldBlock.clipToOutline = true
                foldHeader.onClick { getPresenter().onRulesClicked() }
                foldText.setup(imageLoader, textListener)
            }
            opinionField.choiceLabel.setText(R.string.review_opinion)
            tiles = ReviewOpinion.values().associateWith { opinion ->
                ItemChoiceTileBinding.inflate(inflater, opinionField.choiceTiles, true).apply {
                    tileIcon.setImageResource(opinion.iconRes)
                    tileIcon.imageTintList = ColorStateList.valueOf(parent.context.colorAttr(opinion.textColorAttr))
                    tileName.setText(opinion.nameRes)
                    root.onClick { getPresenter().onOpinionPicked(opinion) }
                }
            }
        }
    }

    ///////////////////////////////////////////////////////////////////////////
    // MVP
    ///////////////////////////////////////////////////////////////////////////

    /** What the question on the way out says, with its buttons. */
    protected abstract fun MaterialDialog.askOnLeave()

    override fun askToLeave(isAsked: Boolean) = showLeaveQuestion(isAsked, { getPresenter().onLeaveCancelled() }) { askOnLeave() }

    override fun showOpinion(opinion: ReviewOpinion?, isLocked: Boolean) = tiles.forEach { (tileOpinion, tile) ->
        val isPicked = tileOpinion == opinion
        val context = tile.root.context
        val color = context.colorAttr(tileOpinion.textColorAttr)
        with(tile.root) {
            isSelected = isPicked
            isEnabled = !isLocked
            setBackgroundResource(if (isPicked) R.drawable.bg_choice_tile_picked else R.drawable.bg_field_select)
            backgroundTintList = if (isPicked) ColorStateList.valueOf(color) else null
        }
        tile.tileName.setTextColor(if (isPicked) color else context.colorAttr(R.attr.colorOnPrimarySecondary))
        tile.tileName.typeface = Typeface.create(if (isPicked) "sans-serif-medium" else "sans-serif", Typeface.NORMAL)
    }

    override fun showRules(text: RichTextState) {
        fields?.rulesField?.foldText?.setContentState(text)
    }

    override fun openRules(isOpen: Boolean) {
        with(fields?.rulesField ?: return) {
            foldText.visibleIf { isOpen }
            foldIcon.setImageResource(if (isOpen) R.drawable.ic_chevron_up else R.drawable.ic_chevron_down)
        }
    }
}
