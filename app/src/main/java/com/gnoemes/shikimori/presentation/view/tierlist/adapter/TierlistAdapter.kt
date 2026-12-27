package com.gnoemes.shikimori.presentation.view.tierlist.adapter

import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.entity.common.domain.Type
import com.gnoemes.shikimori.entity.common.presentation.BlockErrorRow
import com.gnoemes.shikimori.entity.common.presentation.BlockHeaderRow
import com.gnoemes.shikimori.entity.common.presentation.richtext.RichTextListener
import com.gnoemes.shikimori.entity.tierlist.presentation.BoardOwner
import com.gnoemes.shikimori.entity.tierlist.presentation.BoardSkeletonRow
import com.gnoemes.shikimori.entity.tierlist.presentation.PoolLineRow
import com.gnoemes.shikimori.entity.tierlist.presentation.TierLineRow
import com.gnoemes.shikimori.entity.tierlist.presentation.TierlistBlock
import com.gnoemes.shikimori.entity.tierlist.presentation.TierlistNotFilledRow
import com.gnoemes.shikimori.entity.tierlist.presentation.TierlistResultRow
import com.gnoemes.shikimori.entity.tierlist.presentation.TierlistSkeletonRow
import com.gnoemes.shikimori.presentation.view.common.adapter.BaseAdapter
import com.gnoemes.shikimori.presentation.view.common.adapter.BlockErrorAdapterDelegate
import com.gnoemes.shikimori.presentation.view.common.adapter.BlockHeaderAdapterDelegate
import com.gnoemes.shikimori.presentation.view.common.adapter.DescriptionAdapterDelegate
import com.gnoemes.shikimori.presentation.view.common.adapter.LayoutRowAdapterDelegate
import com.gnoemes.shikimori.presentation.view.topic.details.adapter.TopicAuthorAdapterDelegate
import com.gnoemes.shikimori.utils.images.ImageLoader

/** The whole page of a tierlist as one list, in reading order: the rows of TierlistPageRows.kt, cut by [TierlistLines]. */
class TierlistAdapter(
        imageLoader: ImageLoader,
        navigationCallback: (Type, Long) -> Unit,
        textListener: RichTextListener,
        discussionCallback: () -> Unit,
        rateCallback: () -> Unit,
        fillCallback: () -> Unit,
        boardCallback: (BoardOwner) -> Unit,
        poolCallback: () -> Unit,
        blockCallback: (TierlistBlock) -> Unit,
        fillerCallback: (Long) -> Unit,
        retryCallback: () -> Unit
) : BaseAdapter<Any>() {

    init {
        delegatesManager.apply {
            addDelegate(BoardSkeletonAdapterDelegate(TierlistSkeletonRow, R.layout.item_tierlist_skeleton))
            addDelegate(TopicAuthorAdapterDelegate(imageLoader, navigationCallback))
            addDelegate(TierlistHeadAdapterDelegate(discussionCallback, rateCallback))
            addDelegate(DescriptionAdapterDelegate(R.layout.item_tierlist_description, imageLoader, textListener))
            addDelegate(BlockErrorAdapterDelegate<TierlistBlock> { retryCallback() })
            addDelegate(BlockHeaderAdapterDelegate(blockCallback) { fillCallback() })
            addDelegate(BoardSwitchAdapterDelegate(boardCallback))
            addDelegate(BoardSkeletonAdapterDelegate(BoardSkeletonRow, R.layout.item_tierlist_board_skeleton))
            addDelegate(TierlistGuestAdapterDelegate())
            addDelegate(LayoutRowAdapterDelegate(TierlistNotFilledRow, R.layout.item_tierlist_not_filled))
            addDelegate(TierLineAdapterDelegate(imageLoader, navigationCallback))
            addDelegate(PoolLineAdapterDelegate(imageLoader, navigationCallback))
            addDelegate(PoolButtonAdapterDelegate(poolCallback))
            addDelegate(TierlistResultAdapterDelegate(imageLoader, navigationCallback))
            addDelegate(TierlistFillersAdapterDelegate(imageLoader, fillerCallback))
        }
    }

    fun isBlockHeader(position: Int) = items.getOrNull(position) is BlockHeaderRow<*>

    override fun areItemsTheSame(oldItem: Any, newItem: Any): Boolean = when {
        oldItem is TierLineRow && newItem is TierLineRow -> oldItem.tier.key == newItem.tier.key && oldItem.index == newItem.index
        oldItem is PoolLineRow && newItem is PoolLineRow -> oldItem.index == newItem.index
        oldItem is TierlistResultRow && newItem is TierlistResultRow -> oldItem.id == newItem.id
        oldItem is BlockHeaderRow<*> && newItem is BlockHeaderRow<*> -> oldItem.title == newItem.title
        oldItem is BlockErrorRow<*> && newItem is BlockErrorRow<*> -> oldItem.block == newItem.block
        //every other row is one of a kind
        else -> oldItem.javaClass == newItem.javaClass
    }

    override fun areContentsTheSame(oldItem: Any, newItem: Any): Boolean = oldItem == newItem
}
