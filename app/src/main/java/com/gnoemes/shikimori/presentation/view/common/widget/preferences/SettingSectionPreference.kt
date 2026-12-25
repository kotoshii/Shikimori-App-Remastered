package com.gnoemes.shikimori.presentation.view.common.widget.preferences

import android.content.Context
import android.util.AttributeSet
import androidx.preference.PreferenceCategory
import androidx.preference.PreferenceViewHolder
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.utils.visibleIf

/** A section of a settings page. The line over its label parts it from the rows above, so the first thing on a page has none. */
class SettingSectionPreference(context: Context, attrs: AttributeSet?) : PreferenceCategory(context, attrs) {

    override fun onBindViewHolder(holder: PreferenceViewHolder) {
        super.onBindViewHolder(holder)
        holder.findViewById(R.id.sectionLine).visibleIf { holder.adapterPosition > 0 }
    }
}
