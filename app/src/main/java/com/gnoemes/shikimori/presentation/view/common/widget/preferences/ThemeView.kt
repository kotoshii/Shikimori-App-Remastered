package com.gnoemes.shikimori.presentation.view.common.widget.preferences

import android.content.Context
import android.graphics.Typeface
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.ViewGroup
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.databinding.ViewThemeBinding
import com.gnoemes.shikimori.presentation.view.base.widget.BaseView

/** A picture of a theme with its name under it. The chosen one ([isSelected]) has a ring and its name in the accent. */
class ThemeView @JvmOverloads constructor(context: Context,
                                          attrs: AttributeSet? = null,
                                          defStyleInt: Int = 0
) : BaseView<ViewThemeBinding>(context, attrs, defStyleInt) {

    companion object {
        private const val DEFAULT = 0
        private const val DARK = 1
        private const val AMOLED = 2
    }

    override fun init(context: Context, attrs: AttributeSet?) {
        super.init(context, attrs)

        val ta = context.obtainStyledAttributes(attrs, R.styleable.ThemeView)
        val theme = ta.getInt(R.styleable.ThemeView_appTheme, DEFAULT)
        ta.recycle()

        when (theme) {
            DEFAULT -> setUp(R.drawable.ic_theme_default, R.string.settings_theme_light)
            DARK -> setUp(R.drawable.ic_theme_dark, R.string.settings_theme_dark)
            AMOLED -> setUp(R.drawable.ic_theme_amoled, R.string.settings_theme_amoled)
        }
    }

    private fun setUp(picture: Int, name: Int) {
        binding.themeImageView.setImageResource(picture)
        binding.themeNameView.setText(name)
    }

    override fun inflate(inflater: LayoutInflater, parent: ViewGroup) = ViewThemeBinding.inflate(inflater, parent, true)

    //the ring and the name's colour follow by themselves: a view hands its selected state down
    override fun setSelected(selected: Boolean) {
        super.setSelected(selected)
        binding.themeNameView.typeface =
                Typeface.create(if (selected) "sans-serif-medium" else "sans-serif", Typeface.NORMAL)
    }
}
