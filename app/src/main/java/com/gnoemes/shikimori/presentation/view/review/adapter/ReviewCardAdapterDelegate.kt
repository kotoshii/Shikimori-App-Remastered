package com.gnoemes.shikimori.presentation.view.review.adapter

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Typeface
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.text.style.StrikethroughSpan
import android.text.style.StyleSpan
import android.text.style.UnderlineSpan
import android.view.View
import android.view.ViewGroup
import androidx.core.graphics.ColorUtils
import androidx.recyclerview.widget.RecyclerView
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.databinding.ItemReviewCardBinding
import com.gnoemes.shikimori.entity.common.domain.Type
import com.gnoemes.shikimori.entity.common.presentation.richtext.Inline
import com.gnoemes.shikimori.entity.common.presentation.richtext.Style
import com.gnoemes.shikimori.entity.review.presentation.ReviewCardViewModel
import com.gnoemes.shikimori.utils.badgeColorRes
import com.gnoemes.shikimori.utils.color
import com.gnoemes.shikimori.utils.colorAttr
import com.gnoemes.shikimori.utils.colorSpan
import com.gnoemes.shikimori.utils.iconRes
import com.gnoemes.shikimori.utils.images.ImageLoader
import com.gnoemes.shikimori.utils.inflate
import com.gnoemes.shikimori.utils.nameRes
import com.gnoemes.shikimori.utils.onClick
import com.gnoemes.shikimori.utils.setTone
import com.gnoemes.shikimori.utils.setUpScoreStars
import com.gnoemes.shikimori.utils.setUsable
import com.gnoemes.shikimori.utils.textColorAttr
import com.gnoemes.shikimori.utils.visibleIf
import com.hannesdorfmann.adapterdelegates4.AbsListItemAdapterDelegate

/**
 * A review in the list of a title's reviews. A tap opens it, but for a tap on its author, which opens the profile. The user's own has
 * «Изменить» and «Удалить»; nothing opens it while it is being deleted.
 */
class ReviewCardAdapterDelegate(
        private val imageLoader: ImageLoader,
        private val reviewCallback: (ReviewCardViewModel) -> Unit,
        private val editCallback: (ReviewCardViewModel) -> Unit,
        private val deleteCallback: (ReviewCardViewModel) -> Unit,
        private val navigationCallback: (Type, Long) -> Unit
) : AbsListItemAdapterDelegate<ReviewCardViewModel, Any, ReviewCardAdapterDelegate.ViewHolder>() {

    override fun isForViewType(item: Any, items: MutableList<Any>, position: Int): Boolean = item is ReviewCardViewModel

    override fun onCreateViewHolder(parent: ViewGroup): ViewHolder = ViewHolder(parent.inflate(R.layout.item_review_card))

    override fun onBindViewHolder(item: ReviewCardViewModel, holder: ViewHolder, payloads: MutableList<Any>) {
        holder.bind(item)
    }

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {

        private val binding = ItemReviewCardBinding.bind(view)
        private val context: Context = view.context

        private lateinit var item: ReviewCardViewModel

        init {
            binding.container.setOnClickListener { reviewCallback(item) }
            binding.authorView.setOnClickListener { item.author.id?.let { navigationCallback(Type.USER, it) } }
            binding.scoreStarsView.setUpScoreStars()
            binding.editView.onClick { editCallback(item) }
            binding.deleteView.setTone(context.colorAttr(R.attr.colorError))
            binding.deleteView.onClick { deleteCallback(item) }
        }

        fun bind(item: ReviewCardViewModel) {
            this.item = item
            binding.container.setUsable(!item.isBeingDeleted)
            bindOpinion(item)

            imageLoader.setCircleImage(binding.avatarView, item.author.avatar)
            binding.nameView.text = item.author.nickname
            bindListEntry(item)
            binding.ownView.visibleIf { item.isOwn }
            binding.editView.isEnabled = !item.isBeingDeleted
            binding.deleteView.isEnabled = !item.isBeingDeleted

            binding.reviewTextView.text = textOf(item.text)
            binding.reviewTextView.visibleIf { item.text.isNotEmpty() }

            binding.votesView.votesUpView.text = item.review.votesFor.toString()
            binding.votesView.votesDownView.text = item.review.votesAgainst.toString()
            binding.commentsView.text = item.commentsCount.toString()
        }

        private fun bindOpinion(item: ReviewCardViewModel) {
            val opinion = item.review.opinion
            val color = context.colorAttr(opinion.textColorAttr)
            binding.opinionBandView.setBackgroundColor(ColorUtils.setAlphaComponent(color, BAND_ALPHA))
            binding.opinionIconView.setImageResource(opinion.iconRes)
            binding.opinionIconView.imageTintList = ColorStateList.valueOf(color)
            binding.opinionNameView.setText(opinion.nameRes)
            binding.opinionNameView.setTextColor(color)
            binding.dateView.text = item.createdDate
        }

        //«В списке: ★★★★ · Просмотрено»
        private fun bindListEntry(item: ReviewCardViewModel) {
            val score = item.score
            binding.scoreStarsView.visibleIf { score != null }
            if (score != null) {
                //five stars for ten points
                binding.scoreStarsView.rating = score / 2f
                binding.scoreStarsView.contentDescription = context.getString(R.string.review_score, score)
            }
            val grey = context.colorAttr(R.attr.colorOnPrimarySecondary)
            val statusColor = item.status?.let { context.color(it.badgeColorRes) } ?: grey
            binding.statusView.text = (if (score != null) "·  " else "").colorSpan(grey).append(item.statusName.colorSpan(statusColor))
        }

        private fun textOf(words: List<Inline>): CharSequence = SpannableStringBuilder().apply {
            words.forEach { inline ->
                val start = length
                when (inline) {
                    is Inline.Text -> {
                        append(inline.text)
                        spansOf(inline.style).forEach { setSpan(it, start, length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE) }
                    }
                    is Inline.LabelledSpoiler -> {
                        val label = inline.label.filterIsInstance<Inline.Text>().joinToString("") { it.text }
                        append(label.ifEmpty { context.getString(R.string.spoiler_label) })
                        setSpan(ForegroundColorSpan(context.colorAttr(R.attr.colorOnPrimarySecondary)), start, length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                    }
                    is Inline.LineBreak -> append('\n')
                    //an excerpt has no pictures
                    is Inline.Smiley, is Inline.Avatar -> Unit
                }
            }
        }

        private fun spansOf(style: Style): List<Any> = listOfNotNull(
                when {
                    style.isBold && style.isItalic -> StyleSpan(Typeface.BOLD_ITALIC)
                    style.isBold -> StyleSpan(Typeface.BOLD)
                    style.isItalic -> StyleSpan(Typeface.ITALIC)
                    else -> null
                },
                UnderlineSpan().takeIf { style.isUnderline },
                StrikethroughSpan().takeIf { style.isStrike }
        )
    }

    private companion object {
        //12%
        const val BAND_ALPHA = 31
    }
}
