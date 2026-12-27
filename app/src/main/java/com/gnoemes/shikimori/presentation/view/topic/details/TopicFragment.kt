package com.gnoemes.shikimori.presentation.view.topic.details

import android.content.ClipData
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.annotation.StringRes
import androidx.recyclerview.widget.LinearLayoutManager
import com.afollestad.materialdialogs.MaterialDialog
import com.afollestad.materialdialogs.callbacks.onCancel
import com.arellomobile.mvp.presenter.InjectPresenter
import com.arellomobile.mvp.presenter.ProvidePresenter
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.databinding.FragmentTopicBinding
import com.gnoemes.shikimori.entity.app.domain.AppExtras
import com.gnoemes.shikimori.entity.comment.presentation.CommentAction
import com.gnoemes.shikimori.entity.comment.presentation.input.CommentReply
import com.gnoemes.shikimori.entity.comment.presentation.input.InputAccess
import com.gnoemes.shikimori.entity.comment.presentation.input.InputTarget
import com.gnoemes.shikimori.entity.comment.presentation.input.PendingPost
import com.gnoemes.shikimori.entity.comment.presentation.input.PostFailure
import com.gnoemes.shikimori.entity.comment.presentation.input.PostResult
import com.gnoemes.shikimori.entity.comment.presentation.input.QuoteSource
import com.gnoemes.shikimori.entity.report.domain.ReportTarget
import com.gnoemes.shikimori.entity.report.presentation.ReportAction
import com.gnoemes.shikimori.entity.report.presentation.ReportQuestion
import com.gnoemes.shikimori.entity.topic.domain.TopicNavigationData
import com.gnoemes.shikimori.entity.topic.presentation.DeleteQuestion
import com.gnoemes.shikimori.presentation.presenter.topic.details.TopicPresenter
import com.gnoemes.shikimori.presentation.view.base.fragment.BaseFragment
import com.gnoemes.shikimori.presentation.view.base.fragment.RouterProvider
import com.gnoemes.shikimori.presentation.view.comment.CommentActionsSheet
import com.gnoemes.shikimori.presentation.view.comment.input.CommentInputFragment
import com.gnoemes.shikimori.presentation.view.comment.input.CommentInputHost
import com.gnoemes.shikimori.presentation.view.report.ReportSheet
import com.gnoemes.shikimori.presentation.view.report.reportDialog
import com.gnoemes.shikimori.presentation.view.topic.details.adapter.CommentFold
import com.gnoemes.shikimori.presentation.view.topic.details.adapter.TopicAdapter
import com.gnoemes.shikimori.presentation.view.topic.details.adapter.TopicPosterGrid
import com.gnoemes.shikimori.utils.*
import com.gnoemes.shikimori.utils.cancelButton
import com.gnoemes.shikimori.utils.destructiveButton
import com.gnoemes.shikimori.utils.images.ImageLoader
import com.gnoemes.shikimori.utils.materialDialog
import com.gnoemes.shikimori.utils.widgets.CenteredEndLayoutManager
import com.google.android.material.appbar.AppBarLayout
import javax.inject.Inject

/**
 * A topic: its post and its comments, as one list (TopicAdapter, rows from TopicPresenter), and under it the comment
 * input for a signed-in user (P15-T1; P15-T5 reworks the page around it).
 */
class TopicFragment : BaseFragment<TopicPresenter, TopicView>(), TopicView, CommentInputHost, CommentActionsSheet.Callback, ReportSheet.Callback {

    @Inject
    lateinit var imageLoader: ImageLoader

    @InjectPresenter
    lateinit var topicPresenter: TopicPresenter

    @ProvidePresenter
    fun providePresenter(): TopicPresenter {
        return presenterProvider.get().apply {
            localRouter = (parentFragment as RouterProvider).localRouter
            data = requireNotNull(arguments?.getParcelable<TopicNavigationData>(AppExtras.ARGUMENT_TOPIC))
        }
    }

    companion object {
        fun newInstance(data: TopicNavigationData) = TopicFragment().withArgs { putParcelable(AppExtras.ARGUMENT_TOPIC, data) }

        //rows from the post's top: further down, scrollToTop jumps here first
        private const val NEAR_TOP = 6
    }

    //kept with the fragment, not its view: what the user opened in each text stays while the view is rebuilt
    //(a page opened over this one, then back)
    private val topicAdapter by lazy {
        val presenter = getPresenter()
        TopicAdapter(imageLoader, presenter::onContentClicked, presenter, presenter::onEditClicked, presenter::onEditOnSiteClicked, presenter::onDeleteTopicClicked,
                presenter::onOpenSite, presenter::onTierlistClicked, presenter::onGroupClicked, presenter::onNoteClicked, presenter::onMoreClicked, presenter::onRetryBlock, presenter::onCommentClicked, presenter::hasActions,
                presenter::onMarkClicked, presenter::canReply, presenter::onCommentQuoted, presenter::onPostQuoted)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        screenToolbar?.addBackButton { getPresenter().onBackPressed() }
        //until the topic is here
        screenToolbar?.title = getPresenter().data.forumName ?: getString(R.string.topic)
        screenToolbar?.inflateMenu(R.menu.menu_topic)
        screenToolbar?.showMenuIcons()
        screenToolbar?.setOnMenuItemClickListener {
            when (it.itemId) {
                R.id.item_refresh -> getPresenter().onRefresh()
                R.id.item_open_in_browser -> getPresenter().onOpenSite()
                R.id.item_share -> getPresenter().onShareClicked()
                R.id.item_copy_link -> getPresenter().onCopyLinkClicked()
                R.id.item_ignore -> getPresenter().onIgnoreClicked()
                R.id.item_report -> getPresenter().onReportTopicClicked()
            }
            true
        }
        //never slides away: Material hid it to make room for the focused comment box, as on a rotation with the keyboard open,
        //and nothing brought it back (P15-T1 Q40)
        (screenToolbar?.layoutParams as? AppBarLayout.LayoutParams)?.scrollFlags = 0

        binding.refreshLayout.setOnRefreshListener { getPresenter().onRefresh() }

        val posters = TopicPosterGrid(resources.configuration.screenWidthDp)
        topicAdapter.posterLook = posters.look
        topicAdapter.commentFold = CommentFold(resources.configuration.screenHeightDp)
        with(binding.recyclerView) {
            adapter = topicAdapter
            layoutManager = CenteredEndLayoutManager(context, R.id.noCommentsView, posters.columns).apply { spanSizeLookup = posters.spans(topicAdapter) }
            addItemDecoration(posters.decoration(context, topicAdapter))
            //its nested scrolling stays on, unlike on the other pages with a toolbar that stays: without it the pull takes the
            //finger that selects words in a text
            itemAnimator = null
        }
    }

    private var deleteDialog: MaterialDialog? = null
    private var closeReportDialog: (() -> Unit)? = null

    //the adapter outlives this view: let go of the list, or the adapter keeps the old view tree
    override fun onDestroyView() {
        deleteDialog?.dismiss()
        deleteDialog = null
        closeReportDialog?.invoke()
        closeReportDialog = null
        binding.recyclerView.adapter = null
        super.onDestroyView()
    }

    ///////////////////////////////////////////////////////////////////////////
    // GETTERS
    ///////////////////////////////////////////////////////////////////////////

    override fun getPresenter(): TopicPresenter = topicPresenter

    private val binding by viewBinding(FragmentTopicBinding::bind)

    override fun getFragmentLayout(): Int = R.layout.fragment_topic

    ///////////////////////////////////////////////////////////////////////////
    // MVP
    ///////////////////////////////////////////////////////////////////////////

    override fun showRows(rows: List<Any>) {
        topicAdapter.bindItems(rows)
    }

    //from far down a smooth scroll over every row would take seconds: a jump to near the top first, laid out
    //before the smooth part starts (a posted action runs after the layout the jump asked for)
    override fun scrollToTop() {
        val list = binding.recyclerView
        val first = (list.layoutManager as LinearLayoutManager).findFirstVisibleItemPosition()
        if (first > NEAR_TOP) {
            list.scrollToPosition(NEAR_TOP)
            list.post { list.smoothScrollToPosition(0) }
        } else list.smoothScrollToPosition(0)
    }

    //the input comes back with showCommentInput, once the topic is here
    override fun showContent(show: Boolean) {
        binding.refreshLayout.visibleIf { show }
        if (!show) binding.commentInputContainer.gone()
    }

    override fun showMenu(show: Boolean, canReport: Boolean, isIgnored: Boolean?) {
        screenToolbar?.menuVisibleIf { show }
        screenToolbar?.menu?.findItem(R.id.item_report)?.isVisible = show && canReport
        screenToolbar?.menu?.findItem(R.id.item_ignore)?.run {
            isVisible = show && isIgnored != null
            setTitle(if (isIgnored == true) R.string.topic_unignore else R.string.topic_ignore)
            setIcon(if (isIgnored == true) R.drawable.ic_play_rate else R.drawable.ic_ignore)
        }
    }

    override fun onShowLoading() = binding.refreshLayout.showRefresh()

    override fun onHideLoading() = binding.refreshLayout.hideRefresh()

    override fun showRefreshFailed() = showErrorMessage(getString(R.string.topic_refresh_failed))

    override fun showNetworkView() {
        screenErrorView?.showFailed()
        super<BaseFragment>.showNetworkView()
    }

    override fun showUnavailable() {
        screenErrorView?.showUnavailable(R.string.topic_unavailable, R.string.topic_unavailable_description) { getPresenter().onOpenSite() }
        super<BaseFragment>.showNetworkView()
    }

    private val commentInput: CommentInputFragment?
        get() = childFragmentManager.findFragmentById(R.id.commentInputContainer) as? CommentInputFragment

    //once: the fragment manager brings the input back by itself after a rotation or with the page from the back stack
    override fun showCommentInput(target: InputTarget, access: InputAccess) {
        if (commentInput == null) {
            childFragmentManager.beginTransaction()
                    .add(R.id.commentInputContainer, CommentInputFragment.newInstance(target))
                    .commitNow()
        }
        commentInput?.showAccess(access)
        binding.commentInputContainer.visible()
    }

    //after the rows are laid out; from far up a jump to near the end first, as scrollToTop does
    override fun scrollToEnd() {
        val list = binding.recyclerView
        list.post {
            val last = (list.adapter?.itemCount ?: 0) - 1
            if (last < 0) return@post
            val shown = (list.layoutManager as LinearLayoutManager).findLastVisibleItemPosition()
            if (last - shown > NEAR_TOP) list.scrollToPosition(last - NEAR_TOP)
            list.post { list.smoothScrollToPosition(last) }
        }
    }

    ///////////////////////////////////////////////////////////////////////////
    // THE COMMENT INPUT
    ///////////////////////////////////////////////////////////////////////////

    //a comment being changed stays as it is until the answer
    override fun onPostPending(post: PendingPost) {
        if (post.editOf == null) getPresenter().onCommentSent()
    }

    override fun onPostDone(result: PostResult) {
        if (result !is PostResult.Comment) return
        if (result.editOf == null) getPresenter().onCommentPosted(result.comment) else getPresenter().onCommentEdited(result.comment)
    }

    //the input shows why, but for a comment to be changed that is gone: that is the list's
    override fun onPostFailed(failure: PostFailure) {
        val edited = failure.editOf
        if (edited == null) getPresenter().onCommentNotSent() else if (failure.targetGone) getPresenter().onCommentGone(edited)
    }

    override fun showCommentActions(commentId: Long, actions: List<CommentAction>) {
        if (childFragmentManager.findFragmentByTag(CommentActionsSheet.TAG) != null) return
        commentInput?.makeWayForSheet()
        CommentActionsSheet.newInstance(commentId, actions).show(childFragmentManager, CommentActionsSheet.TAG)
    }

    //a comment that a text mentions, by a link in it
    override fun showComment(id: Long, shownTopicId: Long?) {
        commentInput?.makeWayForSheet()
        super<BaseFragment>.showComment(id, shownTopicId)
    }

    override fun showNote(name: String?, html: String) {
        if (childFragmentManager.findFragmentByTag(CollectionNoteSheet.TAG) != null) return
        commentInput?.makeWayForSheet()
        CollectionNoteSheet.newInstance(name, html).show(childFragmentManager, CollectionNoteSheet.TAG)
    }

    override fun onCommentAction(action: CommentAction, commentId: Long) = getPresenter().onCommentAction(action, commentId)

    override fun replyTo(reply: CommentReply, isToOfftopic: Boolean) {
        commentInput?.reply(reply, isToOfftopic)
    }

    override fun quote(source: QuoteSource, quoted: String, isFromOfftopic: Boolean) {
        commentInput?.quote(source, quoted, isFromOfftopic)
    }

    override fun editComment(commentId: Long) {
        commentInput?.edit(commentId)
    }

    override fun forgetEdit(commentId: Long) {
        commentInput?.forgetEdit(commentId)
    }

    //Android does not bring a plain dialog back with the screen: the kept command shows it again, and closing it with the view
    //is not an answer
    override fun showDeleteDialog(question: DeleteQuestion?) {
        deleteDialog?.dismiss()
        deleteDialog = null
        if (question == null) return
        deleteDialog = context?.materialDialog()?.show {
            title(question.target.title)
            message(R.string.common_delete_message)
            cancelButton { getPresenter().onDeleteCancelled() }
            destructiveButton(R.string.common_delete) { getPresenter().onDeleteConfirmed(question) }
            onCancel { getPresenter().onDeleteCancelled() }
        }
    }

    override fun showReports(target: ReportTarget, actions: List<ReportAction>) {
        if (childFragmentManager.findFragmentByTag(ReportSheet.TAG) != null) return
        commentInput?.makeWayForSheet()
        ReportSheet.newInstance(target, actions).show(childFragmentManager, ReportSheet.TAG)
    }

    override fun onReportChosen(action: ReportAction, target: ReportTarget) = getPresenter().onReportChosen(action, target)

    override fun showReportDialog(question: ReportQuestion?) {
        closeReportDialog?.invoke()
        closeReportDialog = question?.let { context?.reportDialog(it, getPresenter()::onReportConfirmed, getPresenter()::onReportCancelled) }
    }

    //the toast always: Android's own does not show for this app (SeriesFragment.copyHostingUrl)
    override fun copyLink(@StringRes label: Int, address: String) {
        val context = context ?: return
        context.clipboardManager().setPrimaryClip(ClipData.newPlainText(getString(label), address))
        Toast.makeText(context, R.string.series_link_copied, Toast.LENGTH_SHORT).show()
    }

}
