package com.gnoemes.shikimori.presentation.view.clubs.broadcast

import android.view.LayoutInflater
import android.view.ViewGroup
import com.arellomobile.mvp.presenter.InjectPresenter
import com.arellomobile.mvp.presenter.ProvidePresenter
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.entity.app.domain.AppExtras
import com.gnoemes.shikimori.entity.club.domain.ClubBroadcastNavigationData
import com.gnoemes.shikimori.entity.comment.presentation.input.InputTarget
import com.gnoemes.shikimori.presentation.presenter.clubs.ClubBroadcastPresenter
import com.gnoemes.shikimori.presentation.view.base.fragment.RouterProvider
import com.gnoemes.shikimori.presentation.view.comment.input.InputFormFragment
import com.gnoemes.shikimori.presentation.view.comment.input.InputFormView
import com.gnoemes.shikimori.utils.withArgs

/** «Рассылка» of a club, for its admins. */
class ClubBroadcastFragment : InputFormFragment<ClubBroadcastPresenter, InputFormView>() {

    @InjectPresenter
    lateinit var broadcastPresenter: ClubBroadcastPresenter

    @ProvidePresenter
    fun providePresenter(): ClubBroadcastPresenter = presenterProvider.get().apply {
        localRouter = (parentFragment as RouterProvider).localRouter
        target = inputTarget
    }

    companion object {
        fun newInstance(data: ClubBroadcastNavigationData) =
                ClubBroadcastFragment().withArgs { putParcelable(AppExtras.ARGUMENT_CLUB_BROADCAST, data) }
    }

    private val navigationData: ClubBroadcastNavigationData
        get() = requireNotNull(requireArguments().getParcelable(AppExtras.ARGUMENT_CLUB_BROADCAST))

    override fun getPresenter(): ClubBroadcastPresenter = broadcastPresenter

    override val inputTarget: InputTarget.Broadcast
        get() = InputTarget.Broadcast(navigationData.topicId)

    override val formTitle: Int = R.string.club_broadcast

    override val formSubtitle: String
        get() = navigationData.clubName

    override val formHint: Int = R.string.comment_input_hint

    override fun createFields(parent: ViewGroup) {
        LayoutInflater.from(parent.context).inflate(R.layout.layout_club_broadcast_note, parent, true)
    }
}
