package com.gnoemes.shikimori.presentation.view.forum

import android.os.Bundle
import android.view.View
import androidx.recyclerview.widget.LinearLayoutManager
import com.arellomobile.mvp.presenter.InjectPresenter
import com.arellomobile.mvp.presenter.ProvidePresenter
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.databinding.FragmentForumBinding
import com.gnoemes.shikimori.presentation.presenter.forum.ForumPresenter
import com.gnoemes.shikimori.presentation.view.base.fragment.BaseFragment
import com.gnoemes.shikimori.presentation.view.base.fragment.RouterProvider
import com.gnoemes.shikimori.presentation.view.forum.adapter.ForumAdapter
import com.gnoemes.shikimori.utils.addBackButton
import com.gnoemes.shikimori.utils.showMenuIcons

class ForumFragment : BaseFragment<ForumPresenter, ForumView>(), ForumView {

    @InjectPresenter
    lateinit var forumPresenter: ForumPresenter

    @ProvidePresenter
    fun providePresenter(): ForumPresenter {
        return presenterProvider.get().apply {
            localRouter = (parentFragment as RouterProvider).localRouter
        }
    }

    companion object {
        fun newInstance() = ForumFragment()
    }

    private val binding by viewBinding(FragmentForumBinding::bind)

    private val forumAdapter by lazy { ForumAdapter(getPresenter()::onForumClicked, getPresenter()::onNewTopicClicked) }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        screenToolbar?.apply {
            setTitle(R.string.topic_forum)
            addBackButton { getPresenter().onBackPressed() }
            inflateMenu(R.menu.menu_browser)
            showMenuIcons()
            setOnMenuItemClickListener {
                if (it.itemId == R.id.item_open_in_browser) getPresenter().onOpenSite()
                true
            }
        }

        with(binding.recyclerView) {
            adapter = forumAdapter
            layoutManager = LinearLayoutManager(context)
            setHasFixedSize(true)
            //the toolbar stays, as on the topic lists: it has the page's colour, so sliding away it looked like a line of the page
            isNestedScrollingEnabled = false
        }
    }

    ///////////////////////////////////////////////////////////////////////////
    // GETTERS
    ///////////////////////////////////////////////////////////////////////////

    override fun getPresenter(): ForumPresenter = forumPresenter

    override fun getFragmentLayout(): Int = R.layout.fragment_forum

    ///////////////////////////////////////////////////////////////////////////
    // MVP
    ///////////////////////////////////////////////////////////////////////////

    override fun showRows(rows: List<Any>) = forumAdapter.bindItems(rows)
}
