package com.gnoemes.shikimori.presentation.view.topic.list

import android.os.Bundle
import android.view.View
import androidx.core.view.ViewCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.arellomobile.mvp.presenter.InjectPresenter
import com.arellomobile.mvp.presenter.ProvidePresenter
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.entity.app.domain.AppExtras
import com.gnoemes.shikimori.entity.topic.domain.TopicListType
import com.gnoemes.shikimori.entity.topic.presentation.TopicCardViewModel
import com.gnoemes.shikimori.presentation.presenter.topic.list.TopicListPresenter
import com.gnoemes.shikimori.presentation.view.base.adapter.BasePaginationAdapter
import com.gnoemes.shikimori.presentation.view.base.fragment.BasePaginationFragment
import com.gnoemes.shikimori.presentation.view.base.fragment.RouterProvider
import com.gnoemes.shikimori.presentation.view.common.widget.SiteLoginView
import com.gnoemes.shikimori.presentation.view.topic.list.adapter.TopicListAdapter
import com.gnoemes.shikimori.utils.addBackButton
import com.gnoemes.shikimori.utils.colorAttr
import com.gnoemes.shikimori.utils.dp
import com.gnoemes.shikimori.utils.ifNotNull
import com.gnoemes.shikimori.utils.images.ImageLoader
import com.gnoemes.shikimori.utils.showMenuIcons
import com.gnoemes.shikimori.utils.visibleIf
import com.gnoemes.shikimori.utils.widgets.VerticalSpaceItemDecorator
import com.gnoemes.shikimori.utils.withArgs
import javax.inject.Inject

class TopicListFragment : BasePaginationFragment<TopicCardViewModel, TopicListPresenter, TopicListView>(), TopicListView {

    @Inject
    lateinit var imageLoader: ImageLoader

    @InjectPresenter
    lateinit var topicPresenter: TopicListPresenter

    @ProvidePresenter
    fun providePresenter(): TopicListPresenter {
        topicPresenter = presenterProvider.get()

        parentFragment.ifNotNull {
            topicPresenter.localRouter = (it as RouterProvider).localRouter
        }

        arguments?.let {
            topicPresenter.type = it.getSerializable(AppExtras.ARGUMENT_TOPIC_LIST_TYPE) as TopicListType
        }

        return topicPresenter
    }

    companion object {
        fun newInstance(type: TopicListType) = TopicListFragment().withArgs { putSerializable(AppExtras.ARGUMENT_TOPIC_LIST_TYPE, type) }
    }

    private val topicAdapter by lazy { TopicListAdapter(imageLoader, getPresenter()::onContentClicked, getPresenter()::onSiteFormClicked, getPresenter().hasPictures,
            newTopicCallback = getPresenter()::onNewTopicClicked) }

    override val adapter: BasePaginationAdapter
        get() = topicAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        screenToolbar?.apply {
            addBackButton { topicPresenter.onBackPressed() }
            subtitle = topicPresenter.clubName
            if (topicPresenter.hasSitePage) inflateMenu(R.menu.menu_browser)
            showMenuIcons()
            setOnMenuItemClickListener {
                when (it.itemId) {
                    R.id.item_open_in_browser -> topicPresenter.onOpenSite()
                }
                true
            }
        }

        siteLoginView?.bind(R.string.tierlist_topics_site_login, topicPresenter::onOpenSite, topicPresenter::onSiteSignIn, topicPresenter::onSiteLoginClosed)

        //the cards lie on their own colour, told apart by their rings
        defaultList.refreshLayout.setBackgroundColor(view.context.colorAttr(R.attr.colorSurface))
        with(defaultList.recyclerView) {
            adapter = this@TopicListFragment.adapter
            layoutManager = LinearLayoutManager(context)
            addItemDecoration(VerticalSpaceItemDecorator(dp(8), true, firstCustomSpacing = dp(16), lastCustomSpacing = dp(24),
                    ownSpacing = topicAdapter::hasOwnSpacing))
            addOnScrollListener(nextPageListener)
        }
        ViewCompat.setNestedScrollingEnabled(defaultList.recyclerView, false)

        screenErrorView?.setText(R.string.common_error_message)
        screenEmptyView?.setText(R.string.topic_list_empty)
    }

    ///////////////////////////////////////////////////////////////////////////
    // GETTERS
    ///////////////////////////////////////////////////////////////////////////

    override fun getPresenter(): TopicListPresenter = topicPresenter

    override fun getFragmentLayout(): Int = R.layout.fragment_topic_list

    private val siteLoginView: SiteLoginView?
        get() = screenView(R.id.siteLoginView)

    ///////////////////////////////////////////////////////////////////////////
    // MVP
    ///////////////////////////////////////////////////////////////////////////

    override fun setEmptyText(text: Int) {
        screenEmptyView?.setText(text)
    }

    override fun showSiteLogin(show: Boolean) {
        siteLoginView?.visibleIf { show }
    }
}