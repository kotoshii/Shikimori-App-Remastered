package com.gnoemes.shikimori.presentation.presenter.clubs

import com.arellomobile.mvp.InjectViewState
import com.gnoemes.shikimori.data.local.draft.CommentDraftStore
import com.gnoemes.shikimori.domain.comment.CommentInteractor
import com.gnoemes.shikimori.entity.comment.domain.Comment
import com.gnoemes.shikimori.entity.comment.presentation.input.InputTarget
import com.gnoemes.shikimori.entity.common.domain.WriteResult
import com.gnoemes.shikimori.presentation.presenter.comment.input.CommentInputTexts
import com.gnoemes.shikimori.presentation.presenter.comment.input.InputFormPresenter
import com.gnoemes.shikimori.presentation.view.comment.input.InputFormView
import io.reactivex.Single
import javax.inject.Inject

/**
 * «Рассылка»: a comment in a club's own topic that every member of the club gets as a private message too. The input keeps the draft, as
 * a comment's, so nothing is asked on the way out.
 */
@InjectViewState
class ClubBroadcastPresenter @Inject constructor(
        private val interactor: CommentInteractor,
        private val drafts: CommentDraftStore,
        private val texts: CommentInputTexts
) : InputFormPresenter<InputFormView, Comment>() {

    lateinit var target: InputTarget.Broadcast

    override val refusedText: String
        get() = texts.postRefused(isTopic = true)

    override val notTakenText: String
        get() = texts.postNotTaken

    override val stillSendingText: String
        get() = texts.stillSending

    override fun initData() = show()

    override fun onCleared() = onChanged()

    override fun send(body: String): Single<WriteResult<Comment>> = interactor.broadcast(target.topicId, body)

    override fun onSent(sent: Comment) {
        drafts.remove(target.draftKey)
        leave()
        router.showSystemMessage(if (sent.isBroadcast) texts.broadcastSent else texts.broadcastOnlyComment)
    }

    override fun onLeave() = leave()
}
