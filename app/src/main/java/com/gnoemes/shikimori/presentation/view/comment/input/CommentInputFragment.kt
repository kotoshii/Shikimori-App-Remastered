package com.gnoemes.shikimori.presentation.view.comment.input

import android.content.Context
import android.os.Bundle
import android.text.Editable
import android.text.Spanned
import android.text.TextPaint
import android.text.TextWatcher
import android.text.style.CharacterStyle
import android.text.style.SuggestionSpan
import android.text.style.UpdateAppearance
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.view.updatePadding
import com.arellomobile.mvp.presenter.InjectPresenter
import com.arellomobile.mvp.presenter.ProvidePresenter
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.databinding.FragmentCommentInputBinding
import com.gnoemes.shikimori.entity.comment.presentation.input.CommentDraft
import com.gnoemes.shikimori.entity.comment.presentation.input.CommentInputState
import com.gnoemes.shikimori.entity.comment.presentation.input.InputTarget
import com.gnoemes.shikimori.entity.comment.presentation.input.PendingPost
import com.gnoemes.shikimori.entity.comment.presentation.input.PostFailure
import com.gnoemes.shikimori.entity.comment.presentation.input.PostResult
import com.gnoemes.shikimori.presentation.presenter.comment.input.CommentInputPresenter
import com.gnoemes.shikimori.presentation.view.base.fragment.MvpFragment
import com.gnoemes.shikimori.presentation.view.base.fragment.ViewBindings
import com.gnoemes.shikimori.presentation.view.main.KeyboardHost
import com.gnoemes.shikimori.utils.colorAttr
import com.gnoemes.shikimori.utils.dp
import com.gnoemes.shikimori.utils.hideSoftInput
import com.gnoemes.shikimori.utils.isVisible
import com.gnoemes.shikimori.utils.onClick
import com.gnoemes.shikimori.utils.setUsable
import com.gnoemes.shikimori.utils.visibleIf
import com.gnoemes.shikimori.utils.withArgs
import dagger.android.support.AndroidSupportInjection
import javax.inject.Inject
import javax.inject.Provider

/**
 * The comment input (P15-T1, S9): a child fragment that a screen puts at the bottom of its layout, with a target
 * (`InputTarget`). It writes the comments itself and tells the screen what came of them (`CommentInputHost`, its
 * parent fragment). The draft is the presenter's; this view reports the user's edits to it.
 */
class CommentInputFragment : MvpFragment(), CommentInputView {

    companion object {
        private const val ARGUMENT_TARGET = "ARGUMENT_TARGET"
        private const val KEY_DRAFT = "KEY_DRAFT"

        fun newInstance(target: InputTarget) = CommentInputFragment().withArgs { putParcelable(ARGUMENT_TARGET, target) }
    }

    @Inject
    lateinit var presenterProvider: Provider<CommentInputPresenter>

    @InjectPresenter
    lateinit var presenter: CommentInputPresenter

    //the draft saved before Android closed the app in the background, read before Moxy makes the presenter
    private var savedDraft: CommentDraft? = null

    @ProvidePresenter
    fun providePresenter(): CommentInputPresenter = presenterProvider.get().apply {
        target = requireNotNull(arguments?.getParcelable<InputTarget>(ARGUMENT_TARGET))
        restored = savedDraft
    }

    private val bindings = ViewBindings { view }
    private val binding by bindings.of(FragmentCommentInputBinding::bind)

    //off while the box takes a text from the presenter: only the user's own edits are reported (P15-T1 spec §6.1)
    private var reporting = true
    private var changeStart = 0
    private var changeEnd = 0

    private val host: CommentInputHost?
        get() = parentFragment as? CommentInputHost

    override fun onAttach(context: Context) {
        AndroidSupportInjection.inject(this)
        super.onAttach(context)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        savedDraft = savedInstanceState?.getParcelable(KEY_DRAFT)
        super.onCreate(savedInstanceState)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? =
            inflater.inflate(R.layout.fragment_comment_input, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        with(binding.box) {
            addTextChangedListener(watcher)
            onSelectionChange = { start, end -> if (reporting) presenter.onSelectionChanged(start, end) }
            setOnFocusChangeListener { _, hasFocus -> showFormatRow(hasFocus) }
        }
        binding.sendButton.onClick { presenter.onSendClicked() }
        binding.offtopicChip.onClick { presenter.onOfftopicClicked() }
    }

    //the window shrinks above the keyboard only while a screen with the input is on screen (S9 §6.6). The keyboard
    //put down by back is "done with the box": the focus goes too, and the format row with it (S9 §6.1 #3)
    override fun onResume() {
        super.onResume()
        (activity as? KeyboardHost)?.followKeyboard { if (binding.box.hasFocus()) hideSoftInput() }
    }

    override fun onPause() {
        (activity as? KeyboardHost)?.stopFollowingKeyboard()
        super.onPause()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putParcelable(KEY_DRAFT, presenter.draft())
        super.onSaveInstanceState(outState)
    }

    //the box outlives this binding: the parent screen's onDestroyView runs after this one and takes the focus off it
    //(BaseFragment: hideSoftInput), so no listener that reads the binding may stay on it
    override fun onDestroyView() {
        with(binding.box) {
            removeTextChangedListener(watcher)
            onFocusChangeListener = null
            onSelectionChange = null
        }
        super.onDestroyView()
        bindings.clear()
    }

    private val watcher = object : TextWatcher {
        override fun beforeTextChanged(s: CharSequence, start: Int, count: Int, after: Int) = Unit

        override fun onTextChanged(s: CharSequence, start: Int, before: Int, count: Int) {
            changeStart = start
            changeEnd = start + count
            if (reporting) presenter.onTextChanged(start, before, s.subSequence(start, start + count).toString())
        }

        override fun afterTextChanged(s: Editable) {
            dropForeignStyles(s, changeStart, changeEnd)
            tintTags(s, changeStart, changeEnd)
        }
    }

    //the tags in the accent (S9 §3.5), the changed lines scanned again. Only spans change, never the text, so the
    //keyboard's word being typed is untouched
    private fun tintTags(text: Editable, start: Int, end: Int) {
        val from = BbTagScanner.lineStart(text, start.coerceIn(0, text.length))
        val to = BbTagScanner.lineEnd(text, end.coerceIn(from, text.length))
        text.getSpans(from, to, TagSpan::class.java).forEach { text.removeSpan(it) }
        val color = requireContext().colorAttr(R.attr.colorSecondary)
        BbTagScanner.ranges(text, from, to).forEach {
            text.setSpan(TagSpan(color), it.first, it.last + 1, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        }
    }

    //a keyboard can commit styled text (some clipboard bars): the box is plain BB, so a style that is neither the
    //tags' tint nor the keyboard's mark of the word being typed goes (P15-T1 spec §6.4)
    private fun dropForeignStyles(text: Editable, start: Int, end: Int) {
        if (end <= start) return
        text.getSpans(start, end, CharacterStyle::class.java)
                .filter { it !is TagSpan && it !is SuggestionSpan && text.getSpanFlags(it) and Spanned.SPAN_COMPOSING == 0 }
                .forEach { text.removeSpan(it) }
    }

    private fun showFormatRow(show: Boolean) {
        binding.formatRow.visibleIf { show }
        binding.boxRow.updatePadding(top = binding.boxRow.dp(if (show) 2 else 8))
    }

    ///////////////////////////////////////////////////////////////////////////
    // MVP
    ///////////////////////////////////////////////////////////////////////////

    override fun showText(text: String, selectionStart: Int, selectionEnd: Int) {
        val box = binding.box
        reporting = false
        if (box.text?.toString() != text) box.setText(text)
        box.setSelection(selectionStart.coerceIn(0, text.length), selectionEnd.coerceIn(0, text.length))
        reporting = true
    }

    override fun showInput(show: Boolean) {
        binding.root.visibleIf { show }
    }

    override fun showState(state: CommentInputState) {
        with(binding) {
            box.isEnabled = !state.isSending
            box.isActivated = state.error != null
            sendButton.setUsable(state.canSend)
            errorLine.text = state.error
            errorLine.visibleIf { state.error != null }
            counter.text = state.counter
            counter.setTextColor(root.context.colorAttr(if (state.isOverLimit) R.attr.colorError else R.attr.colorOnPrimarySecondary))
            counter.visibleIf { state.counter != null && state.error == null }
            offtopicChip.visibleIf { state.hasOfftopic }
            offtopicChip.isSelected = state.isOfftopic
            boxRow.updatePadding(bottom = boxRow.dp(if (errorLine.isVisible() || counter.isVisible()) 6 else 8))
        }
    }

    override fun hideKeyboard() = hideSoftInput()

    override fun postPending(post: PendingPost) {
        host?.onPostPending(post)
    }

    override fun postDone(result: PostResult) {
        host?.onPostDone(result)
    }

    override fun postFailed(failure: PostFailure) {
        host?.onPostFailed(failure)
    }

    override fun showErrorMessage(message: String) {
        Toast.makeText(context, message, Toast.LENGTH_LONG).show()
    }

    override fun setTitle(title: String) = Unit
    override fun setTitle(stringRes: Int) = Unit

    /**
     * The tint of one tag: a colour of the input's own, so the scan removes only its own marks. Not a
     * `ForegroundColorSpan`, which is parcelable: a copy out of the box would carry the colour into other apps.
     */
    private class TagSpan(private val color: Int) : CharacterStyle(), UpdateAppearance {
        override fun updateDrawState(paint: TextPaint) {
            paint.color = color
        }
    }
}
