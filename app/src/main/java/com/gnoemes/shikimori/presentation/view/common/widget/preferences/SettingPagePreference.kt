package com.gnoemes.shikimori.presentation.view.common.widget.preferences

import android.content.Context
import android.util.AttributeSet
import androidx.preference.Preference
import com.gnoemes.shikimori.R

/** A row of the settings' first page, which opens a page: an icon on a square, a larger name. */
class SettingPagePreference(context: Context, attrs: AttributeSet?) : Preference(context, attrs) {

    init {
        layoutResource = R.layout.layout_preference_page
    }

    /** The dot at the row's end: the page has something new. */
    fun showDot(show: Boolean) {
        widgetLayoutResource = if (show) R.layout.layout_preference_dot else 0
        notifyChanged()
    }
}
