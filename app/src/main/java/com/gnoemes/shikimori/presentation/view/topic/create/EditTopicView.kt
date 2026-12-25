package com.gnoemes.shikimori.presentation.view.topic.create

import androidx.annotation.StringRes
import com.arellomobile.mvp.viewstate.strategy.AddToEndSingleStrategy
import com.arellomobile.mvp.viewstate.strategy.StateStrategyType

interface EditTopicView : TopicFormView {

    /** What stands in the form's place until it is open: [text], why it does not open, with «Повторить»; null while the topic loads. */
    @StateStrategyType(AddToEndSingleStrategy::class)
    fun showNotLoaded(@StringRes text: Int?)
}
