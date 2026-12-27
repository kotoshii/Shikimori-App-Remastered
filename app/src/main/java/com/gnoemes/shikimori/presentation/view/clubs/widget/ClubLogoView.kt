package com.gnoemes.shikimori.presentation.view.clubs.widget

import android.content.Context
import android.util.AttributeSet
import android.util.TypedValue
import android.view.LayoutInflater
import android.view.ViewGroup
import com.gnoemes.shikimori.databinding.ViewClubLogoBinding
import com.gnoemes.shikimori.presentation.view.base.widget.BaseView
import com.gnoemes.shikimori.utils.dp
import com.gnoemes.shikimori.utils.images.ImageLoader
import com.gnoemes.shikimori.utils.visibleIf

/** A club's round logo, of a fixed size in its layout (the design system's ClubLogo, SPEC §5.2). */
class ClubLogoView @JvmOverloads constructor(context: Context,
                                             attrs: AttributeSet? = null,
                                             defStyleInt: Int = 0
) : BaseView<ViewClubLogoBinding>(context, attrs, defStyleInt) {

    private companion object {
        //13 dp on a logo of 48
        const val LABEL_SHARE = 3.7f
        const val LABEL_MIN_DP = 10
    }

    override fun inflate(inflater: LayoutInflater, parent: ViewGroup) = ViewClubLogoBinding.inflate(inflater, parent)

    /** [isHidden]: blurred, with «18+» over it. */
    fun bind(imageLoader: ImageLoader, url: String?, isHidden: Boolean) {
        if (isHidden) imageLoader.setBlurredCircleImage(binding.clubPictureView, url)
        else imageLoader.setCircleImage(binding.clubPictureView, url)
        binding.clubCensoredView.visibleIf { isHidden }
        //by the logo's size and not by the phone's text size: the circle does not grow
        binding.clubCensoredView.setTextSize(TypedValue.COMPLEX_UNIT_PX, maxOf(layoutParams.width / LABEL_SHARE, dp(LABEL_MIN_DP).toFloat()))
    }
}
