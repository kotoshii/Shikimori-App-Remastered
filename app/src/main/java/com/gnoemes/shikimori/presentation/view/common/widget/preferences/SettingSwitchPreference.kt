package com.gnoemes.shikimori.presentation.view.common.widget.preferences

import android.content.Context
import android.util.AttributeSet
import android.widget.TextView
import androidx.appcompat.widget.SwitchCompat
import androidx.preference.PreferenceViewHolder
import androidx.preference.SwitchPreferenceCompat
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.utils.setUsable
import com.gnoemes.shikimori.utils.visible

/**
 * A settings page's row with a switch. A row that cannot be used now is locked: greyed out, with the reason in place of
 * its line ([lock]). A lock changes only what the row shows, never the saved value.
 */
class SettingSwitchPreference(context: Context, attrs: AttributeSet?) : SwitchPreferenceCompat(context, attrs) {

    private var lockReason: CharSequence? = null
    private var isDrawnOff = false

    /**
     * [reason]: why the row cannot be used, null when it can. [drawOff]: the switch shows "off" while the row is locked,
     * whatever is saved, for a setting that does nothing until the lock is gone (a guest's 18+ switch).
     */
    fun lock(reason: CharSequence?, drawOff: Boolean = false) {
        lockReason = reason
        isDrawnOff = reason != null && drawOff
        isEnabled = reason == null
        notifyChanged()
    }

    override fun onBindViewHolder(holder: PreferenceViewHolder) {
        super.onBindViewHolder(holder)
        //the frame, not the switch in it: Android fades a switch with no background part by part, and the track shows
        //through the knob
        holder.findViewById(android.R.id.widget_frame).setUsable(isEnabled)

        //after the library, which prefers a switch's own on and off lines to any other
        lockReason?.let { reason ->
            with(holder.findViewById(android.R.id.summary) as TextView) {
                text = reason
                visible()
            }
        }

        if (isDrawnOff) {
            with(holder.findViewById(R.id.switchWidget) as SwitchCompat) {
                //the library's listener saves what the switch shows
                setOnCheckedChangeListener(null)
                isChecked = false
            }
        }
    }
}
