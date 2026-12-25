package com.gnoemes.shikimori.presentation.view.common.widget.preferences

import android.content.Context
import android.util.AttributeSet
import androidx.preference.Preference
import androidx.preference.PreferenceViewHolder
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.databinding.LayoutPreferenceAnime365Binding
import com.gnoemes.shikimori.utils.onClick
import com.gnoemes.shikimori.utils.visibleIf

/** The Anime 365 login of «Онлайн-просмотр»: a card, not a switch, since it opens a page to sign in on. It saves nothing. */
class SettingAnime365Preference(context: Context, attrs: AttributeSet?) : Preference(context, attrs) {

    var isSignedIn = false
        set(value) {
            field = value
            notifyChanged()
        }

    var onSignInClick: () -> Unit = {}
    var onSignOutClick: () -> Unit = {}

    init {
        layoutResource = R.layout.layout_preference_anime_365
        //the taps are the card's: a selectable row would be one button from edge to edge
        isSelectable = false
    }

    override fun onBindViewHolder(holder: PreferenceViewHolder) {
        super.onBindViewHolder(holder)

        with(LayoutPreferenceAnime365Binding.bind(holder.itemView)) {
            anime365SignedInIcon.visibleIf { isSignedIn }
            anime365SummaryView.setText(if (isSignedIn) R.string.settings_anime_365_signed_in else R.string.settings_anime_365_summary)
            anime365SignInLabel.visibleIf { !isSignedIn }
            anime365SignOutButton.visibleIf { isSignedIn }

            anime365SignOutButton.onClick { onSignOutClick() }
            anime365Card.onClick { onSignInClick() }
            //after the listener, which makes the card clickable: signed in, it neither answers a tap nor has a ripple
            anime365Card.isClickable = !isSignedIn
            anime365Card.isFocusable = !isSignedIn
        }
    }
}
