package com.gnoemes.shikimori.presentation.view.topic.list

import androidx.annotation.StringRes
import com.gnoemes.shikimori.presentation.view.base.fragment.BasePaginationView

interface TopicListView : BasePaginationView {

    /** What a list says in place of «Здесь пока нет топиков». */
    fun setEmptyText(@StringRes text: Int)
}
