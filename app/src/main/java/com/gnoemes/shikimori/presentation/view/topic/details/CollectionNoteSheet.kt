package com.gnoemes.shikimori.presentation.view.topic.details

import android.content.Context
import android.os.Bundle
import android.view.View
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.databinding.DialogCollectionNoteBinding
import com.gnoemes.shikimori.presentation.presenter.common.converter.HtmlContentParser
import com.gnoemes.shikimori.presentation.view.base.fragment.BaseBottomSheetDialogFragment
import com.gnoemes.shikimori.presentation.view.common.fragment.SheetTextListener
import com.gnoemes.shikimori.utils.addBackButton
import com.gnoemes.shikimori.utils.dimenAttr
import com.gnoemes.shikimori.utils.images.ImageLoader
import com.gnoemes.shikimori.utils.withArgs
import dagger.android.support.AndroidSupportInjection
import javax.inject.Inject

/** What a collection's author wrote about one of its titles: «Заметка» on the title's poster opens it. */
class CollectionNoteSheet : BaseBottomSheetDialogFragment() {

    companion object {
        const val TAG = "CollectionNoteSheet"

        private const val ARGUMENT_NAME = "ARGUMENT_NAME"
        private const val ARGUMENT_HTML = "ARGUMENT_HTML"

        /** @param html the note itself, not its address: Android can bring the sheet back before the topic is loaded again */
        fun newInstance(name: String?, html: String) = CollectionNoteSheet().withArgs {
            putString(ARGUMENT_NAME, name)
            putString(ARGUMENT_HTML, html)
        }
    }

    @Inject
    lateinit var parser: HtmlContentParser

    @Inject
    lateinit var imageLoader: ImageLoader

    private val binding by viewBinding(DialogCollectionNoteBinding::bind)

    //as high as the note, not the whole screen
    override fun onAttach(context: Context) {
        AndroidSupportInjection.inject(this)
        super.onAttach(context)
        peekHeight = context.dimenAttr(android.R.attr.actionBarSize)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        with(wrapper.toolbar) {
            title = arguments?.getString(ARGUMENT_NAME)
            addBackButton(R.drawable.ic_close) { dismiss() }
        }
        binding.contentView.setup(imageLoader, SheetTextListener(this))
        //read here, not on another thread: a note is a few lines, and the sheet opens with them
        binding.contentView.setContent(parser.parse(arguments?.getString(ARGUMENT_HTML)))
    }

    override fun getDialogLayout(): Int = R.layout.dialog_collection_note
}
