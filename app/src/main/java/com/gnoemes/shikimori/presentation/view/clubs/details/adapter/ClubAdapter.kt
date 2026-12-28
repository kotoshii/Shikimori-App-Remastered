package com.gnoemes.shikimori.presentation.view.clubs.details.adapter

import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.entity.club.domain.ClubPart
import com.gnoemes.shikimori.entity.club.presentation.ClubAvatarsSkeletonRow
import com.gnoemes.shikimori.entity.club.presentation.ClubCardsRow
import com.gnoemes.shikimori.entity.club.presentation.ClubNoDescriptionRow
import com.gnoemes.shikimori.entity.club.presentation.ClubPicturesSkeletonRow
import com.gnoemes.shikimori.entity.club.presentation.ClubPostersSkeletonRow
import com.gnoemes.shikimori.entity.club.presentation.ClubTile
import com.gnoemes.shikimori.entity.club.presentation.ClubTitleSkeletonRow
import com.gnoemes.shikimori.entity.comment.presentation.CommentViewModel
import com.gnoemes.shikimori.entity.common.domain.Type
import com.gnoemes.shikimori.entity.common.presentation.BlockErrorRow
import com.gnoemes.shikimori.entity.common.presentation.BlockHeaderRow
import com.gnoemes.shikimori.entity.common.presentation.richtext.RichTextListener
import com.gnoemes.shikimori.entity.common.presentation.richtext.RichTextStates
import com.gnoemes.shikimori.entity.topic.presentation.CommentSkeletonRow
import com.gnoemes.shikimori.entity.topic.presentation.TopicCardViewModel
import com.gnoemes.shikimori.entity.topic.presentation.TopicCompactCardSkeleton
import com.gnoemes.shikimori.presentation.view.common.adapter.AvatarTilesAdapter
import com.gnoemes.shikimori.presentation.view.common.adapter.BaseAdapter
import com.gnoemes.shikimori.presentation.view.common.adapter.BlockErrorAdapterDelegate
import com.gnoemes.shikimori.presentation.view.common.adapter.BlockHeaderAdapterDelegate
import com.gnoemes.shikimori.presentation.view.common.adapter.DescriptionAdapterDelegate
import com.gnoemes.shikimori.presentation.view.common.adapter.LayoutRowAdapterDelegate
import com.gnoemes.shikimori.presentation.view.common.adapter.ListDividerAdapterDelegate
import com.gnoemes.shikimori.presentation.view.common.adapter.SiteSectionAdapterDelegate
import com.gnoemes.shikimori.presentation.view.search.adapter.SearchAdapter
import com.gnoemes.shikimori.presentation.view.topic.details.adapter.CommentAdapterDelegate
import com.gnoemes.shikimori.presentation.view.topic.details.adapter.CommentFold
import com.gnoemes.shikimori.presentation.view.topic.list.adapter.TopicCardAdapterDelegate
import com.gnoemes.shikimori.presentation.view.topic.list.adapter.TopicCompactCardSkeletonAdapterDelegate
import com.gnoemes.shikimori.utils.images.ImageLoader

/** A club's page: its rows in reading order, from ClubPresenter (ClubPageRows.kt). */
class ClubAdapter(
        imageLoader: ImageLoader,
        navigationCallback: (Type, Long) -> Unit,
        textListener: RichTextListener,
        discussionCallback: () -> Unit,
        tileCallback: (ClubTile) -> Unit,
        pictureCallback: (Int) -> Unit,
        siteCallback: () -> Unit,
        partCallback: (ClubPart) -> Unit,
        retryCallback: (ClubPart) -> Unit
) : BaseAdapter<Any>() {

    //what the user opened in each comment, for as long as this adapter lives
    private val commentStates = RichTextStates()

    //only to read: its topic is where one writes
    private val comments = CommentAdapterDelegate(imageLoader, navigationCallback, textListener, { commentStates.of(it.id, it.content) })

    /** Which comments are folded on this screen; set before the list is shown. */
    var commentFold: CommentFold by comments::fold

    init {
        delegatesManager.apply {
            addDelegate(ClubHeadSkeletonAdapterDelegate())
            addDelegate(ClubHeadAdapterDelegate(imageLoader, discussionCallback, tileCallback))
            addDelegate(ListDividerAdapterDelegate())
            addDelegate(DescriptionAdapterDelegate(R.layout.item_club_description, imageLoader, textListener, foldDp = DESCRIPTION_DP))
            addDelegate(LayoutRowAdapterDelegate(ClubNoDescriptionRow, R.layout.item_club_no_description))
            addDelegate(BlockHeaderAdapterDelegate(partCallback))
            addDelegate(BlockErrorAdapterDelegate(retryCallback))
            addDelegate(TopicCardAdapterDelegate(imageLoader, navigationCallback, isCompact = true))
            addDelegate(ClubPicturesAdapterDelegate(imageLoader, pictureCallback))
            addDelegate(comments)
            addDelegate(SiteSectionAdapterDelegate(siteCallback))
            listOf(ClubPart.ANIME, ClubPart.MANGA, ClubPart.RANOBE, ClubPart.CHARACTERS).forEach { part ->
                addDelegate(ClubCardsAdapterDelegate(part, sidesDp = 16) { SearchAdapter(imageLoader, navigationCallback, POSTER_DP) })
            }
            //a tile is wider than its picture: with 12 dp the first picture is 16 dp from the side
            addDelegate(ClubCardsAdapterDelegate(ClubPart.MEMBERS, sidesDp = 12) {
                AvatarTilesAdapter(imageLoader) { navigationCallback(Type.USER, it) }
            })
            addDelegate(ClubCardsAdapterDelegate(ClubPart.CLUBS, sidesDp = 12) {
                AvatarTilesAdapter(imageLoader) { navigationCallback(Type.CLUB, it) }
            })
            addDelegate(LayoutRowAdapterDelegate(ClubTitleSkeletonRow, R.layout.item_block_header_skeleton))
            addDelegate(TopicCompactCardSkeletonAdapterDelegate())
            addDelegate(LayoutRowAdapterDelegate(ClubPicturesSkeletonRow, R.layout.item_club_pictures_skeleton))
            addDelegate(LayoutRowAdapterDelegate(CommentSkeletonRow, R.layout.item_comment_skeleton))
            addDelegate(LayoutRowAdapterDelegate(ClubPostersSkeletonRow, R.layout.item_home_ongoings_skeleton))
            addDelegate(LayoutRowAdapterDelegate(ClubAvatarsSkeletonRow, R.layout.item_avatar_tiles_skeleton))
        }
    }

    fun isBlockHeader(position: Int) = items.getOrNull(position).let { it is BlockHeaderRow<*> || it == ClubTitleSkeletonRow }

    fun isCardUnderCard(position: Int) = isCard(position) && isCard(position - 1)

    private fun isCard(position: Int) = items.getOrNull(position).let { it is TopicCardViewModel || it is TopicCompactCardSkeleton }

    override fun areItemsTheSame(oldItem: Any, newItem: Any): Boolean = when {
        oldItem is BlockHeaderRow<*> && newItem is BlockHeaderRow<*> -> oldItem.title == newItem.title
        oldItem is BlockErrorRow<*> && newItem is BlockErrorRow<*> -> oldItem.block == newItem.block
        oldItem is TopicCardViewModel && newItem is TopicCardViewModel -> oldItem.id == newItem.id
        oldItem is CommentViewModel && newItem is CommentViewModel -> oldItem.id == newItem.id
        oldItem is ClubCardsRow && newItem is ClubCardsRow -> oldItem.part == newItem.part
        oldItem is TopicCompactCardSkeleton && newItem is TopicCompactCardSkeleton -> oldItem.index == newItem.index
        //every other row is one of a kind, or a skeleton like the others of its kind
        else -> oldItem.javaClass == newItem.javaClass
    }

    override fun areContentsTheSame(oldItem: Any, newItem: Any): Boolean = oldItem == newItem

    private companion object {
        const val DESCRIPTION_DP = 280

        /** As in «Сейчас на экранах» on the homepage. */
        const val POSTER_DP = 112
    }
}
