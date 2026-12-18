package com.gnoemes.shikimori.presentation.view.topic.holders

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.children
import androidx.core.view.updateLayoutParams
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.databinding.ItemTopicPreviewPosterBinding
import com.gnoemes.shikimori.databinding.LayoutScoreLineBinding
import com.gnoemes.shikimori.databinding.LayoutTopicPreviewContestBinding
import com.gnoemes.shikimori.databinding.LayoutTopicPreviewPictureBinding
import com.gnoemes.shikimori.databinding.LayoutTopicPreviewPostersBinding
import com.gnoemes.shikimori.databinding.LayoutTopicPreviewScoresBinding
import com.gnoemes.shikimori.entity.topic.domain.CritiqueScore
import com.gnoemes.shikimori.entity.topic.presentation.TopicPreview
import com.gnoemes.shikimori.utils.colorAttr
import com.gnoemes.shikimori.utils.dp
import com.gnoemes.shikimori.utils.drawable
import com.gnoemes.shikimori.utils.gone
import com.gnoemes.shikimori.utils.images.ImageLoader
import com.gnoemes.shikimori.utils.nameRes
import com.gnoemes.shikimori.utils.tint
import com.gnoemes.shikimori.utils.visible
import com.gnoemes.shikimori.utils.visibleIf

/**
 * A topic card's preview, in [container]. A card shows one kind at a time and most cards none, so each kind's views are
 * made the first time this card shows it.
 */
class TopicPreviewViewHolder(
        private val container: ViewGroup,
        private val imageLoader: ImageLoader
) {

    private val context = container.context
    private val inflater = LayoutInflater.from(context)

    private val picture by lazy { LayoutTopicPreviewPictureBinding.inflate(inflater, container, true) }
    private val posters by lazy { Posters() }
    private val contest by lazy { LayoutTopicPreviewContestBinding.inflate(inflater, container, true) }
    private val scores by lazy {
        LayoutTopicPreviewScoresBinding.inflate(inflater, container, true).apply {
            setStars(firstScoreView)
            setStars(secondScoreView)
        }
    }

    /** [isLead]: a picture takes the card's whole width, over the padding at its sides. Null hides the preview. */
    fun bind(preview: TopicPreview?, isLead: Boolean) {
        container.visibleIf { preview != null }
        container.children.forEach { it.gone() }

        val isEdgeToEdge = isLead && preview is TopicPreview.Picture
        container.updateLayoutParams<ViewGroup.MarginLayoutParams> {
            val margin = if (isEdgeToEdge) -context.dp(CARD_PADDING_DP) else 0
            leftMargin = margin
            rightMargin = margin
        }

        when (preview) {
            is TopicPreview.Picture -> bindPicture(preview, isEdgeToEdge)
            is TopicPreview.Posters -> posters.bind(preview)
            is TopicPreview.Contest -> bindContest(preview)
            is TopicPreview.Scores -> bindScores(preview)
            null -> Unit
        }
    }

    private fun bindPicture(preview: TopicPreview.Picture, isEdgeToEdge: Boolean) = with(picture) {
        root.visible()
        root.radius = if (isEdgeToEdge) 0f else context.dp(PICTURE_CORNER_DP).toFloat()
        imageLoader.setImageListItem(pictureView, preview.url)
        videoView.visibleIf { preview.videoHost != null }
        videoHostView.text = preview.videoHost
    }

    private fun bindContest(preview: TopicPreview.Contest) = with(contest) {
        root.visible()
        contestNameView.text = preview.name
        contestFactsView.text = preview.facts.joinToString("\n")
        contestFactsView.visibleIf { preview.facts.isNotEmpty() }

        contestWinnersView.visibleIf { preview.winners.isNotEmpty() }
        val winnerViews = listOf(contestWinner1View, contestWinner2View, contestWinner3View)
        winnerViews.forEachIndexed { index, view ->
            val winner = preview.winners.getOrNull(index)
            view.visibleIf { winner != null }
            view.text = winner?.let { "${index + 1}. $it" }
        }
        val more = preview.winners.size - winnerViews.size
        contestMoreView.visibleIf { more > 0 }
        contestMoreView.text = context.getString(R.string.topic_contest_more, more)
    }

    private fun bindScores(preview: TopicPreview.Scores) = with(scores) {
        root.visible()
        bindScore(firstScoreView, preview.scores.getOrNull(0))
        bindScore(secondScoreView, preview.scores.getOrNull(1))
    }

    private fun bindScore(line: LayoutScoreLineBinding, score: CritiqueScore?) {
        line.root.visibleIf { score != null }
        if (score == null) return
        line.scoreNameView.setText(score.kind.nameRes)
        //five stars for ten points
        line.scoreStarsView.rating = score.value / 2f
        line.scoreValueView.text = score.value.toString()
    }

    private fun setStars(line: LayoutScoreLineBinding) {
        fun star(color: Int) = context.drawable(R.drawable.ic_small_star_filled)?.apply { tint(context.colorAttr(color)) }
        line.scoreStarsView.setEmptyDrawable(star(R.attr.colorTrack))
        line.scoreStarsView.setFilledDrawable(star(R.attr.colorSecondary))
    }

    private inner class Posters {
        private val binding = LayoutTopicPreviewPostersBinding.inflate(inflater, container, true)
        private val places = List(PLACES) { index ->
            ItemTopicPreviewPosterBinding.inflate(inflater, binding.postersView, false)
                    .also { binding.postersView.addView(it.root, index) }
        }

        //«+N» counts every title without a poster here, and stands in the last place
        fun bind(preview: TopicPreview.Posters) {
            binding.root.visible()
            val hasMore = preview.more > 0 || preview.urls.size > PLACES
            val urls = preview.urls.take(if (hasMore) PLACES - 1 else PLACES)

            places.forEachIndexed { index, place ->
                place.root.visibility = when {
                    index < urls.size -> View.VISIBLE
                    hasMore && index == PLACES - 1 -> View.GONE
                    //a short row keeps its posters' size
                    else -> View.INVISIBLE
                }
                if (index < urls.size) imageLoader.setImageListItem(place.posterView, urls[index], preview.isSpoiler)
            }
            binding.postersMoreView.visibleIf { hasMore }
            binding.postersMoreView.text = "+${preview.more + preview.urls.size - urls.size}"
        }
    }

    private companion object {
        /** How many posters fit on a card (layout_topic_preview_posters). */
        const val PLACES = 6
        const val PICTURE_CORNER_DP = 6
        /** item_topic_card's side padding. */
        const val CARD_PADDING_DP = 12
    }
}
