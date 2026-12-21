package com.gnoemes.shikimori.presentation.view.search.filter

import android.content.Context
import android.graphics.Point
import com.gnoemes.shikimori.entity.common.domain.FilterItem
import com.gnoemes.shikimori.entity.common.domain.Type
import com.gnoemes.shikimori.entity.search.presentation.FilterCategory
import com.gnoemes.shikimori.presentation.presenter.base.BaseFilterPresenter
import com.gnoemes.shikimori.presentation.view.base.fragment.BaseBottomSheetInjectionDialogFragment
import com.gnoemes.shikimori.presentation.view.base.fragment.BaseFilterView
import com.gnoemes.shikimori.utils.dimenAttr
import com.gnoemes.shikimori.utils.withArgs

/**
 * The filter sheet of the catalog and of the tierlists, and the catalog's genre and season panels: what they are opened with, how their
 * presenter starts, and handing the chosen filters back. Each keeps its own layout and adapters.
 */
abstract class BaseFilterDialogFragment<P : BaseFilterPresenter<V>, V : BaseFilterView>
    : BaseBottomSheetInjectionDialogFragment<P, V>(), BaseFilterView {

    companion object {
        private const val FILTERS_KEY = "FILTERS_KEY"
        private const val TYPE_KEY = "TYPE_KEY"
        private const val CATEGORIES_KEY = "CATEGORIES_KEY"

        /** [fragment] opened for [type] with the filters applied so far, and the [categories] when loaded already. */
        fun <F : BaseFilterDialogFragment<*, *>> withFilters(fragment: F, type: Type, filters: HashMap<String, MutableList<FilterItem>>?,
                                                            categories: List<FilterCategory>? = null): F =
                fragment.withArgs {
                    putSerializable(TYPE_KEY, type)
                    putSerializable(FILTERS_KEY, filters)
                    putParcelableArrayList(CATEGORIES_KEY, categories?.let { ArrayList(it) })
                }
    }

    /** What it was opened for: anime, manga or ranobe of the catalog, or tierlists. */
    protected val catalogType: Type
        get() = arguments?.getSerializable(TYPE_KEY) as? Type ?: Type.ANIME

    /** The genre and season panels open almost full height; the sheet itself does not. */
    protected open val isTall: Boolean = false

    //each panel brings its own toolbar
    override val useWrapperLayout = false

    /**
     * For the `@ProvidePresenter` of each: the presenter starts with the arguments, on a full copy of
     * the filters - the lists too. The arguments hold the caller's own map until Android rebuilds the
     * screen, so a shallow copy let a change reach the caller even when the panel was closed with ✕
     * (BUGS #54, #72); only accepting hands the filters back.
     */
    @Suppress("UNCHECKED_CAST")
    protected fun P.withArguments(): P = apply {
        type = catalogType
        val filters = arguments?.getSerializable(FILTERS_KEY) as? HashMap<String, MutableList<FilterItem>>
        appliedFilters = HashMap(filters.orEmpty().mapValues { it.value.toMutableList() })
        categories = arguments?.getParcelableArrayList(CATEGORIES_KEY)
    }

    override fun onAttach(context: Context) {
        super.onAttach(context)
        if (isTall) peekHeight = Point().let { activity?.windowManager?.defaultDisplay?.getSize(it);it }.x - context.dimenAttr(android.R.attr.actionBarSize)
    }

    override fun onFiltersAccepted(appliedFilters: HashMap<String, MutableList<FilterItem>>) {
        (targetFragment as? FilterCallback)?.onFiltersSelected(tag, appliedFilters)
        onBackPressed()
    }
}
