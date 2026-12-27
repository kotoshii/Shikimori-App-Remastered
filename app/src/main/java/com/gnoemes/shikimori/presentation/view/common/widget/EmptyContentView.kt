package com.gnoemes.shikimori.presentation.view.common.widget

import android.content.Context
import android.content.res.ColorStateList
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.core.view.updateLayoutParams
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.databinding.ViewEmptyBinding
import com.gnoemes.shikimori.presentation.view.base.widget.BaseView
import com.gnoemes.shikimori.utils.dp

class EmptyContentView @JvmOverloads constructor(context: Context,
                                                 attrs: AttributeSet? = null,
                                                 defStyleInt: Int = 0
) : BaseView<ViewEmptyBinding>(context, attrs, defStyleInt) {

    override fun inflate(inflater: LayoutInflater, parent: ViewGroup) = ViewEmptyBinding.inflate(inflater, parent, true)

    override fun init(context: Context, attrs: AttributeSet?) {
        super.init(context, attrs)

        val ta = context.obtainStyledAttributes(attrs, R.styleable.EmptyContentView)
        binding.descriptionTextView.text = ta.getText(R.styleable.EmptyContentView_text)
        val icon = ta.getResourceId(R.styleable.EmptyContentView_empty_icon, 0)
        ta.recycle()

        if (icon != 0) setIcon(icon)
    }

    /** A grey icon in the picture's place; null brings the picture back. */
    fun setIcon(@DrawableRes icon: Int?) {
        with(binding.imageView) {
            setImageResource(icon ?: R.drawable.ic_dono)
            imageTintList = icon?.let { ColorStateList.valueOf(ICON_COLOR) }
            val size = if (icon != null) dp(ICON_DP) else ViewGroup.LayoutParams.WRAP_CONTENT
            updateLayoutParams {
                width = size
                height = size
            }
        }
        //the text is as wide as the picture (0: by its constraints); an icon is too narrow for it
        with(binding.descriptionTextView) {
            maxWidth = dp(ICON_TEXT_DP)
            updateLayoutParams { width = if (icon != null) ViewGroup.LayoutParams.WRAP_CONTENT else 0 }
        }
    }

    fun setText(@StringRes textRes: Int) {
        binding.descriptionTextView.setText(textRes)
    }

    fun setText(text: CharSequence) {
        binding.descriptionTextView.text = text
    }

    private companion object {
        const val ICON_DP = 72
        const val ICON_TEXT_DP = 296
        //the text's
        const val ICON_COLOR = 0xFF808080.toInt()
    }
}