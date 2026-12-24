package com.gnoemes.shikimori.presentation.view.topic.details

import androidx.annotation.StringRes
import com.arellomobile.mvp.viewstate.strategy.AddToEndSingleStrategy
import com.arellomobile.mvp.viewstate.strategy.OneExecutionStateStrategy
import com.arellomobile.mvp.viewstate.strategy.SkipStrategy
import com.arellomobile.mvp.viewstate.strategy.StateStrategyType
import com.gnoemes.shikimori.entity.comment.presentation.CommentAction
import com.gnoemes.shikimori.entity.comment.presentation.input.CommentReply
import com.gnoemes.shikimori.entity.comment.presentation.input.InputAccess
import com.gnoemes.shikimori.entity.comment.presentation.input.InputTarget
import com.gnoemes.shikimori.entity.comment.presentation.input.QuoteSource
import com.gnoemes.shikimori.entity.report.domain.ReportTarget
import com.gnoemes.shikimori.entity.report.presentation.ReportAction
import com.gnoemes.shikimori.entity.report.presentation.ReportQuestion
import com.gnoemes.shikimori.entity.topic.presentation.DeleteQuestion
import com.gnoemes.shikimori.presentation.view.base.fragment.BaseFragmentView

interface TopicView : BaseFragmentView {

    /** The whole page in reading order, the post's rows then the comments' (TopicPresenter.showRows); the last is shown again on a rebuilt view. */
    @StateStrategyType(AddToEndSingleStrategy::class)
    fun showRows(rows: List<Any>)

    /**
     * The toolbar's buttons: only while the topic is on screen. [canReport]: «На модерацию» is among them. [isIgnored]:
     * «Не игнорировать» is, or «Игнорировать»; null for neither.
     */
    @StateStrategyType(AddToEndSingleStrategy::class)
    fun showMenu(show: Boolean, canReport: Boolean, isIgnored: Boolean?)

    /** The page stays as it was. */
    @StateStrategyType(SkipStrategy::class)
    fun showRefreshFailed()

    /** In the place of the page: the topic is gone, or this user may not read it. */
    fun showUnavailable()

    /** Back to the post, for a link to this topic in its own text; a tap, so not replayed. */
    @StateStrategyType(SkipStrategy::class)
    fun scrollToTop()

    /**
     * The comment input under the list, once the post is here (P15-T1, Q19 a); it shows itself only while signed in.
     * [access]: whether the user may write a new comment in this topic.
     */
    @StateStrategyType(AddToEndSingleStrategy::class)
    fun showCommentInput(target: InputTarget, access: InputAccess)

    /** The «Комментарий» sheet with these rows. Dropped without a view: it answers a tap. */
    @StateStrategyType(SkipStrategy::class)
    fun showCommentActions(commentId: Long, actions: List<CommentAction>)

    /** «Удалить комментарий?», «Удалить топик?», shown again on a rebuilt view until it is answered; null closes it. */
    @StateStrategyType(AddToEndSingleStrategy::class)
    fun showDeleteDialog(question: DeleteQuestion?)

    /** The «На модерацию» sheet with these rows. Dropped without a view: it answers a tap. */
    @StateStrategyType(SkipStrategy::class)
    fun showReports(target: ReportTarget, actions: List<ReportAction>)

    /** The dialog before a report, shown again on a rebuilt view until it is answered; null closes it. */
    @StateStrategyType(AddToEndSingleStrategy::class)
    fun showReportDialog(question: ReportQuestion?)

    //for the comment input. Once: the comment may have been loaded for it while the screen was away

    @StateStrategyType(OneExecutionStateStrategy::class)
    fun replyTo(reply: CommentReply, isToOfftopic: Boolean)

    @StateStrategyType(OneExecutionStateStrategy::class)
    fun quote(source: QuoteSource, quoted: String, isFromOfftopic: Boolean)

    @StateStrategyType(OneExecutionStateStrategy::class)
    fun editComment(commentId: Long)

    /** The comment was deleted: a change of it that is open in the input ends. */
    @StateStrategyType(OneExecutionStateStrategy::class)
    fun forgetEdit(commentId: Long)

    /** [label]: what the link is to. */
    @StateStrategyType(SkipStrategy::class)
    fun copyLink(@StringRes label: Int, address: String)

    /** The note on a title of a collection, [html]. */
    @StateStrategyType(SkipStrategy::class)
    fun showNote(name: String?, html: String)

    /** Down to the last comment: the one just posted (P15-T1 Q24 a). */
    @StateStrategyType(SkipStrategy::class)
    fun scrollToEnd()

}
