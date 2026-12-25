package com.gnoemes.shikimori.presentation.view.link

import android.graphics.Rect
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.view.inputmethod.EditorInfo
import androidx.core.widget.doAfterTextChanged
import androidx.recyclerview.widget.LinearLayoutManager
import com.arellomobile.mvp.presenter.InjectPresenter
import com.arellomobile.mvp.presenter.ProvidePresenter
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.databinding.DialogLinkSheetBinding
import com.gnoemes.shikimori.databinding.ItemLinkTypeChipBinding
import com.gnoemes.shikimori.databinding.LayoutLinkInsertBinding
import com.gnoemes.shikimori.entity.common.domain.Type
import com.gnoemes.shikimori.entity.common.presentation.LinkRow
import com.gnoemes.shikimori.entity.common.presentation.LinkSheetState
import com.gnoemes.shikimori.presentation.presenter.link.LinkSheetPresenter
import com.gnoemes.shikimori.presentation.view.base.fragment.BaseBottomSheetInjectionDialogFragment
import com.gnoemes.shikimori.presentation.view.link.adapter.LinkAdapter
import com.gnoemes.shikimori.utils.dp
import com.gnoemes.shikimori.utils.images.ImageLoader
import com.gnoemes.shikimori.utils.inputMethodManager
import com.gnoemes.shikimori.utils.onClick
import com.gnoemes.shikimori.utils.visibleIf
import com.gnoemes.shikimori.utils.withArgs
import javax.inject.Inject

/**
 * The link sheet (S9 §3.8, LinkSheetPresenter): a kind, a search field, and what was found. It answers the fragment that
 * opened it ([Callback]).
 */
class LinkSheet : BaseBottomSheetInjectionDialogFragment<LinkSheetPresenter, LinkSheetView>(), LinkSheetView {

    companion object {
        private const val ARGUMENT_TITLE = "ARGUMENT_TITLE"
        private const val ARGUMENT_IS_GRID = "ARGUMENT_IS_GRID"
        private const val KEY_STATE = "KEY_STATE"

        //the screen above the sheet, in dp: some of what is written stays in sight
        private const val TOP_GAP = 96

        private val TYPES = mapOf(
                Type.ANIME to R.string.common_anime,
                Type.MANGA to R.string.common_manga,
                Type.RANOBE to R.string.common_ranobe,
                Type.CHARACTER to R.string.common_character,
                Type.PERSON to R.string.common_person
        )

        /** [isGrid]: «Сетка тайтлов», where several are picked. */
        fun newInstance(title: String, isGrid: Boolean = false) = LinkSheet().withArgs {
            putString(ARGUMENT_TITLE, title)
            putBoolean(ARGUMENT_IS_GRID, isGrid)
        }
    }

    @Inject
    lateinit var imageLoader: ImageLoader

    @InjectPresenter
    lateinit var linkPresenter: LinkSheetPresenter

    //read before Moxy makes the presenter
    private var savedState: LinkSheetState? = null

    @ProvidePresenter
    fun providePresenter(): LinkSheetPresenter = presenterProvider.get().apply {
        isGrid = this@LinkSheet.isGrid
        restored = savedState
    }

    override val presenter: LinkSheetPresenter
        get() = linkPresenter

    private val isGrid: Boolean
        get() = arguments?.getBoolean(ARGUMENT_IS_GRID) == true

    private val binding by viewBinding(DialogLinkSheetBinding::bind)

    private val linkAdapter by lazy { LinkAdapter(imageLoader, { presenter.onRowClicked(it) }, { presenter.onRetry() }) }

    private var insertButton: View? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        savedState = savedInstanceState?.getParcelable(KEY_STATE)
        super.onCreate(savedInstanceState)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        wrapper.toolbar.title = arguments?.getString(ARGUMENT_TITLE)
        if (isGrid) insertButton = LayoutLinkInsertBinding.inflate(layoutInflater, wrapper.toolbar, true).root.apply {
            onClick { presenter.onInsertClicked() }
        }

        TYPES.forEach { (type, label) ->
            ItemLinkTypeChipBinding.inflate(layoutInflater, binding.linkTypes, true).root.apply {
                tag = type
                setText(label)
                onClick { presenter.onTypeClicked(type) }
            }
        }
        binding.linkGridHint.visibleIf { isGrid }
        val search = binding.linkSearch
        with(search.searchBox) {
            doAfterTextChanged {
                search.searchClear.visibleIf { !it.isNullOrEmpty() }
                presenter.onQueryChanged(it.toString())
            }
            setOnEditorActionListener { box, action, _ ->
                if (action != EditorInfo.IME_ACTION_SEARCH) return@setOnEditorActionListener false
                presenter.onQuerySubmitted()
                context?.inputMethodManager()?.hideSoftInputFromWindow(box.windowToken, 0)
                true
            }
            requestFocus()
        }
        //the keyboard comes back too, as from the ✕ of the app's other search fields
        search.searchClear.onClick {
            with(search.searchBox) {
                setText("")
                requestFocus()
                context.inputMethodManager()?.showSoftInput(this, 0)
            }
        }
        with(binding.linkResults) {
            adapter = linkAdapter
            layoutManager = LinearLayoutManager(context)
            itemAnimator = null
        }
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        //under the sheet, not over it: the sheet's behaviour itself puts a sheet lower than its screen at the bottom
        bottomSheet.layoutParams = (bottomSheet.layoutParams as ViewGroup.MarginLayoutParams).apply { bottomMargin = bottomSheet.dp(TOP_GAP) }
        dialog?.window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE or
                WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putParcelable(KEY_STATE, presenter.state())
        super.onSaveInstanceState(outState)
    }

    override fun onDestroyView() {
        insertButton = null
        super.onDestroyView()
    }

    override fun getDialogLayout(): Int = R.layout.dialog_link_sheet

    ///////////////////////////////////////////////////////////////////////////
    // MVP
    ///////////////////////////////////////////////////////////////////////////

    override fun showType(type: Type) {
        binding.linkGridHint.text = getString(R.string.link_sheet_grid_hint, getString(TYPES.getValue(type)).lowercase())
        with(binding.linkTypes) {
            for (i in 0 until childCount) getChildAt(i).let { it.isSelected = it.tag == type }
            //«Человек» stands past the screen's edge
            findViewWithTag<View>(type)?.let { chip -> post { chip.requestRectangleOnScreen(Rect(0, 0, chip.width, chip.height)) } }
        }
    }

    override fun showQuery(text: String) {
        with(binding.linkSearch.searchBox) {
            if (this.text.toString() == text) return
            setText(text)
            setSelection(length())
        }
    }

    override fun showRows(rows: List<Any>, isEmpty: Boolean) {
        linkAdapter.bindItems(rows)
        binding.linkEmptyView.visibleIf { isEmpty }
    }

    override fun setCanInsert(canInsert: Boolean) {
        insertButton?.isEnabled = canInsert
    }

    override fun answerEntry(row: LinkRow) {
        (parentFragment as? Callback)?.onEntryPicked(row)
        dismiss()
    }

    override fun answerEntries(type: Type, ids: List<Long>) {
        (parentFragment as? Callback)?.onEntriesPicked(type, ids)
        dismiss()
    }

    interface Callback {
        fun onEntryPicked(row: LinkRow)

        /** Several of one [type], in the order they were ticked; only a grid's sheet has them. */
        fun onEntriesPicked(type: Type, ids: List<Long>) = Unit
    }
}
