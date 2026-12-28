package com.gnoemes.shikimori.presentation.view.common.widget

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.StringRes
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.databinding.ViewNetworkErrorBinding
import com.gnoemes.shikimori.presentation.view.base.widget.BaseView
import com.gnoemes.shikimori.utils.gone
import com.gnoemes.shikimori.utils.onClick
import com.gnoemes.shikimori.utils.onSiteClick
import com.gnoemes.shikimori.utils.visible
import com.gnoemes.shikimori.utils.visibleIf

class NetworkErrorView @JvmOverloads constructor(context: Context,
                                                 attrs: AttributeSet? = null,
                                                 defStyleInt: Int = 0
) : BaseView<ViewNetworkErrorBinding>(context, attrs, defStyleInt) {

    lateinit var callback: (View) -> Unit

    override fun inflate(inflater: LayoutInflater, parent: ViewGroup) = ViewNetworkErrorBinding.inflate(inflater, parent, true)

    override fun init(context: Context, attrs: AttributeSet?) {
        super.init(context, attrs)

        val ta = context.obtainStyledAttributes(attrs, R.styleable.NetworkErrorView)
        binding.descriptionTextView.text = ta.getText(R.styleable.NetworkErrorView_text)
        ta.recycle()

        binding.btnView.setOnClickListener {
            if (::callback.isInitialized) {
                callback.invoke(it)
            }
        }

    }

    fun setText(@StringRes stringRes: Int) {
        binding.descriptionTextView.setText(stringRes)
    }

    /**
     * The page is not there for this user: a lock with [title] and [text], and the page on the site in place of «Повторить»;
     * «Войти» too when a sign-in can help, or another [action]. [showFailed] brings the view back to what it is otherwise.
     */
    fun showUnavailable(
            @StringRes title: Int,
            @StringRes text: Int,
            @StringRes action: Int = R.string.common_sign_in,
            onAction: (() -> Unit)? = null,
            onSite: () -> Unit
    ) {
        showsUnavailable(true)
        binding.titleTextView.setText(title)
        binding.unavailableTextView.setText(text)
        binding.siteView.onSiteClick(onSite)
        binding.actionView.visibleIf { onAction != null }
        binding.actionView.setText(action)
        binding.actionView.onClick { onAction?.invoke() }
    }

    /**
     * What the site sent cannot be read, so another try would give the same: [text], and the page there ([site] is its button's
     * name) in place of «Повторить». [showFailed] brings the button back, not the text.
     */
    fun showUnread(@StringRes text: Int, @StringRes site: Int, onSite: () -> Unit) {
        showsUnavailable(false)
        setText(text)
        binding.btnView.gone()
        binding.unreadSiteView.visible()
        binding.unreadSiteView.setText(site)
        binding.unreadSiteView.onSiteClick(onSite)
    }

    fun showFailed() = showsUnavailable(false)

    private fun showsUnavailable(unavailable: Boolean) {
        binding.unavailableView.visibleIf { unavailable }
        binding.imageView.visibleIf { !unavailable }
        binding.descriptionTextView.visibleIf { !unavailable }
        binding.btnView.visibleIf { !unavailable }
        binding.unreadSiteView.gone()
    }

    fun showButton() {
        binding.btnView.visible()
    }

    //for a row inside a list, where the big picture would take half the screen
    fun hideImage() {
        binding.imageView.gone()
    }
}