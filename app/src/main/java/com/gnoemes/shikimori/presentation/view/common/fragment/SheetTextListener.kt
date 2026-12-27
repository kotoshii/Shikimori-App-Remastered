package com.gnoemes.shikimori.presentation.view.common.fragment

import com.gnoemes.shikimori.entity.common.domain.Type
import com.gnoemes.shikimori.entity.common.presentation.richtext.Image
import com.gnoemes.shikimori.entity.common.presentation.richtext.LinkTarget
import com.gnoemes.shikimori.entity.common.presentation.richtext.RichTextListener
import com.gnoemes.shikimori.presentation.view.base.fragment.BaseBottomSheetDialogFragment
import com.gnoemes.shikimori.presentation.view.base.fragment.BaseFragment

/**
 * The taps in user text on a sheet: they go to the screen under it ([BaseFragment.textListener]), which opens pages in its
 * own tab, and the sheet closes when a page opens there.
 */
class SheetTextListener(private val sheet: BaseBottomSheetDialogFragment) : RichTextListener {

    private val host: RichTextListener?
        get() = (sheet.parentFragment as? BaseFragment<*, *>)?.textListener

    override fun onLinkClicked(target: LinkTarget) {
        host?.onLinkClicked(target)
        //a page opens in the tab under the sheet, which would stay over it; a comment opens one more
        //sheet, and a web page leaves the app
        val opensPage = (target is LinkTarget.Screen && target.type != Type.COMMENT) || target is LinkTarget.UserByNickname ||
                target is LinkTarget.Tierlist || target is LinkTarget.Contest
        if (opensPage) sheet.dismiss()
    }

    override fun onImageClicked(images: List<Image>, index: Int) {
        host?.onImageClicked(images, index)
    }
}
