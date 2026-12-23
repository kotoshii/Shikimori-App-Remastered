package com.gnoemes.shikimori.presentation.view.link

import com.arellomobile.mvp.viewstate.strategy.AddToEndSingleStrategy
import com.arellomobile.mvp.viewstate.strategy.OneExecutionStateStrategy
import com.arellomobile.mvp.viewstate.strategy.StateStrategyType
import com.gnoemes.shikimori.entity.common.domain.Type
import com.gnoemes.shikimori.entity.common.presentation.LinkRow
import com.gnoemes.shikimori.presentation.view.base.fragment.BaseFragmentView

interface LinkSheetView : BaseFragmentView {

    @StateStrategyType(AddToEndSingleStrategy::class)
    fun showType(type: Type)

    @StateStrategyType(AddToEndSingleStrategy::class)
    fun showQuery(text: String)

    /** The results, their skeletons or the failed line; [isEmpty]: the search found nothing. */
    @StateStrategyType(AddToEndSingleStrategy::class)
    fun showRows(rows: List<Any>, isEmpty: Boolean)

    /** «Вставить», which only a grid has. */
    @StateStrategyType(AddToEndSingleStrategy::class)
    fun setCanInsert(canInsert: Boolean)

    //the answer to the screen that opened the sheet, which closes with it

    @StateStrategyType(OneExecutionStateStrategy::class)
    fun answerEntry(row: LinkRow)

    @StateStrategyType(OneExecutionStateStrategy::class)
    fun answerEntries(type: Type, ids: List<Long>)
}
