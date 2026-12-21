package com.gnoemes.shikimori.presentation.view.common.widget

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.annotation.StringRes
import com.gnoemes.shikimori.databinding.ViewSiteLoginBinding
import com.gnoemes.shikimori.presentation.view.base.widget.BaseView
import com.gnoemes.shikimori.utils.onClick

/**
 * A strip under a screen's toolbar: the site no longer knows the user, who is signed in to the app
 * (`UserInteractor.isSignedInOnSite`), so a part of the screen is missing.
 */
class SiteLoginView @JvmOverloads constructor(context: Context,
                                              attrs: AttributeSet? = null,
                                              defStyleInt: Int = 0
) : BaseView<ViewSiteLoginBinding>(context, attrs, defStyleInt) {

    override fun inflate(inflater: LayoutInflater, parent: ViewGroup) = ViewSiteLoginBinding.inflate(inflater, parent, true)

    /** [text]: what is missing, and what to do. */
    fun bind(@StringRes text: Int, onSite: () -> Unit, onSignIn: () -> Unit, onClose: () -> Unit) {
        binding.messageView.setText(text)
        binding.siteView.onClick { onSite() }
        binding.signInView.onClick { onSignIn() }
        binding.closeView.onClick { onClose() }
    }
}
