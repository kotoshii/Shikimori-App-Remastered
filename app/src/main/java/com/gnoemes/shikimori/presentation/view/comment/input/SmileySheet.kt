package com.gnoemes.shikimori.presentation.view.comment.input

import android.content.Context
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.data.local.smiley.SmileySource
import com.gnoemes.shikimori.databinding.DialogSmileysBinding
import com.gnoemes.shikimori.entity.comment.domain.Smiley
import com.gnoemes.shikimori.presentation.view.base.fragment.BaseBottomSheetDialogFragment
import com.gnoemes.shikimori.utils.dimenAttr
import com.gnoemes.shikimori.utils.dp
import com.gnoemes.shikimori.utils.images.ImageLoader
import com.gnoemes.shikimori.utils.inflate
import com.gnoemes.shikimori.utils.onClick
import dagger.android.support.AndroidSupportInjection
import javax.inject.Inject

/** «Смайлики» (S9 §3.8): all the site's smileys. A tap answers the input that opened the sheet, and closes it. */
class SmileySheet : BaseBottomSheetDialogFragment() {

    companion object {
        private const val COLUMNS = 8

        fun newInstance() = SmileySheet()
    }

    @Inject
    lateinit var source: SmileySource

    @Inject
    lateinit var imageLoader: ImageLoader

    private val binding by viewBinding(DialogSmileysBinding::bind)

    //as high as its rows, not the whole screen
    override fun onAttach(context: Context) {
        AndroidSupportInjection.inject(this)
        super.onAttach(context)
        peekHeight = context.dimenAttr(android.R.attr.actionBarSize)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        wrapper.toolbar.setTitle(R.string.comment_format_smileys)
        with(binding.smileyGrid) {
            layoutManager = GridLayoutManager(context, COLUMNS)
            adapter = Smileys(source.smileys)
        }
    }

    override fun getDialogLayout(): Int = R.layout.dialog_smileys

    private fun onSmileyClicked(smiley: Smiley) {
        (parentFragment as? Callback)?.onSmileyClicked(smiley.code)
        dismiss()
    }

    private inner class Smileys(private val items: List<Smiley>) : RecyclerView.Adapter<SmileyHolder>() {
        override fun getItemCount(): Int = items.size
        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = SmileyHolder(parent.inflate(R.layout.item_smiley))
        override fun onBindViewHolder(holder: SmileyHolder, position: Int) = holder.bind(items[position])
    }

    private inner class SmileyHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val image: ImageView = view.findViewById(R.id.smileyView)
        private var smiley: Smiley? = null

        init {
            view.onClick { smiley?.let(::onSmileyClicked) }
        }

        fun bind(smiley: Smiley) {
            this.smiley = smiley
            itemView.contentDescription = smiley.code
            //a round in the smiley's place until its picture comes
            image.setBackgroundResource(R.drawable.bg_skeleton_circle)
            image.background.mutate().alpha = SKELETON_ALPHA
            val size = image.dp(SMILEY_DP)
            imageLoader.setTextImage(image, smiley.url, size, size, onSize = { _, _ -> image.background = null }, onFailed = {})
        }
    }

    interface Callback {
        fun onSmileyClicked(code: String)
    }
}

private const val SMILEY_DP = 28

//what ShimmerFrameLayout leaves of a skeleton's colour, 30%: 140 pictures that load on their own do not shimmer
private const val SKELETON_ALPHA = 77
