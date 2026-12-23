package com.gnoemes.shikimori.presentation.view.comment.input

import android.animation.ObjectAnimator
import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.graphics.Color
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
import android.view.animation.LinearInterpolator
import android.view.inputmethod.BaseInputConnection
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.Toast
import androidx.core.view.updatePadding
import androidx.fragment.app.DialogFragment
import com.arellomobile.mvp.presenter.InjectPresenter
import com.arellomobile.mvp.presenter.ProvidePresenter
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.databinding.FragmentCommentInputBinding
import com.gnoemes.shikimori.databinding.ItemFormatButtonBinding
import com.gnoemes.shikimori.entity.comment.presentation.input.BbColor
import com.gnoemes.shikimori.entity.comment.presentation.input.BbEdit
import com.gnoemes.shikimori.entity.comment.presentation.input.CommentDraft
import com.gnoemes.shikimori.entity.comment.presentation.input.CommentInputState
import com.gnoemes.shikimori.entity.comment.presentation.input.FormatButton
import com.gnoemes.shikimori.entity.comment.presentation.input.FormatKind
import com.gnoemes.shikimori.entity.comment.presentation.input.InputTarget
import com.gnoemes.shikimori.entity.comment.presentation.input.PendingPost
import com.gnoemes.shikimori.entity.comment.presentation.input.PictureRow
import com.gnoemes.shikimori.entity.comment.presentation.input.PostFailure
import com.gnoemes.shikimori.entity.comment.presentation.input.PostResult
import com.gnoemes.shikimori.entity.common.domain.Type
import com.gnoemes.shikimori.entity.user.domain.UserBrief
import com.gnoemes.shikimori.presentation.presenter.comment.input.CommentInputPresenter
import com.gnoemes.shikimori.presentation.view.base.fragment.MvpFragment
import com.gnoemes.shikimori.presentation.view.base.fragment.ViewBindings
import com.gnoemes.shikimori.presentation.view.common.fragment.ChoiceDialog
import com.gnoemes.shikimori.presentation.view.link.LinkSheet
import com.gnoemes.shikimori.presentation.view.main.KeyboardHost
import com.gnoemes.shikimori.utils.FieldsDialog
import com.gnoemes.shikimori.utils.colorAttr
import com.gnoemes.shikimori.utils.dp
import com.gnoemes.shikimori.utils.hideSoftInput
import com.gnoemes.shikimori.utils.images.ImageLoader
import com.gnoemes.shikimori.utils.inputMethodManager
import com.gnoemes.shikimori.utils.isVisible
import com.gnoemes.shikimori.utils.onClick
import com.gnoemes.shikimori.utils.setUsable
import com.gnoemes.shikimori.utils.visibleIf
import com.gnoemes.shikimori.utils.withArgs
import dagger.android.support.AndroidSupportInjection
import java.io.File
import javax.inject.Inject
import javax.inject.Provider

/**
 * The comment input (P15-T1, S9): a child fragment that a screen puts at the bottom of its layout, with a target
 * (`InputTarget`). It writes the comments itself and tells the screen what came of them (`CommentInputHost`, its
 * parent fragment). The draft is the presenter's; this view reports the user's edits to it.
 */
class CommentInputFragment : MvpFragment(), CommentInputView, FormatSheet.Callback, ChoiceDialog.ChoiceCallback,
        SmileySheet.Callback, LinkSheet.Callback {

    companion object {
        private const val ARGUMENT_TARGET = "ARGUMENT_TARGET"
        private const val KEY_DRAFT = "KEY_DRAFT"

        private const val FORMAT_SHEET_TAG = "FORMAT_SHEET"
        private const val COLOR_SHEET_TAG = "COLOR_SHEET"
        private const val COLOR_REQUEST = "COLOR_REQUEST"
        private const val SMILEY_SHEET_TAG = "SMILEY_SHEET"
        private const val LINK_SHEET_TAG = "LINK_SHEET"
        private const val PICTURES_REQUEST = 1
        private const val PROGRESS_MILLIS = 150L

        //how long the keyboard may still be going down and up again after a dialog closed
        private const val KEYBOARD_SETTLES_MILLIS = 600L

        fun newInstance(target: InputTarget) = CommentInputFragment().withArgs { putParcelable(ARGUMENT_TARGET, target) }
    }

    @Inject
    lateinit var presenterProvider: Provider<CommentInputPresenter>

    @Inject
    lateinit var imageLoader: ImageLoader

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

    //a sheet or a dialog of the format row is over the screen, or has just closed. The keyboard that went down for it
    //is not "done with the box" (S9 §6.1 #3): that would take the focus off the box, and the format row away
    private var isPicking = false
    private val pickingEnds = Runnable { if (binding.box.hasWindowFocus()) isPicking = false }

    //the phone's picker of pictures was asked for: the keyboard does not come back between the sheet and the picker,
    //which can take a while to open
    private var isPickerOpen = false

    private var askDialog: FieldsDialog? = null

    private var progressAnimator: ObjectAnimator? = null

    private var mentionCard: MentionCard? = null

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
        mentionCard = MentionCard(binding.root, imageLoader, ::onMentionClicked)
        with(binding.box) {
            addTextChangedListener(watcher)
            onSelectionChange = { start, end -> if (reporting) presenter.onSelectionChanged(start, end) }
            setOnFocusChangeListener { _, hasFocus ->
                showFormatRow(hasFocus)
                if (!hasFocus) presenter.onBoxLeft()
            }
            onBackOverKeyboard = { released -> closeMentions(released) }
            onWindowFocus = { if (isPicking && !isPickerOpen) backToBox() }
            menuAnchor = binding.root
        }
        //a sheet that Android brought back with the screen
        isPicking = childFragmentManager.fragments.any { it is DialogFragment }
        FormatButton.values().forEach { button ->
            ItemFormatButtonBinding.inflate(layoutInflater, binding.formatButtons, true).root.apply {
                setImageResource(button.icon)
                contentDescription = getString(button.label)
                onClick { presenter.onFormatClicked(button) }
            }
        }
        binding.sendButton.onClick { presenter.onSendClicked() }
        binding.offtopicChip.onClick { presenter.onOfftopicClicked() }
        binding.pictureRow.pictureRetry.onClick { presenter.onPicturesRetried() }
        binding.pictureRow.pictureRemove.onClick { presenter.onPicturesRemoved() }
    }

    //the window shrinks above the keyboard only while a screen with the input is on screen (S9 §6.6). The keyboard
    //put down by back is "done with the box": the focus goes too, and the format row with it (S9 §6.1 #3)
    override fun onResume() {
        super.onResume()
        (activity as? KeyboardHost)?.followKeyboard { if (!isPicking && binding.box.hasFocus()) hideSoftInput() }
    }

    override fun onPause() {
        presenter.onBoxLeft()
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
            onWindowFocus = null
            onBackOverKeyboard = null
            removeCallbacks(pickingEnds)
        }
        askDialog?.dismiss()
        askDialog = null
        progressAnimator?.cancel()
        progressAnimator = null
        mentionCard?.close()
        mentionCard = null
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
        updateBoxGap()
    }

    //closer to a row above it than to the input's own edge (S9 §3.2)
    private fun updateBoxGap() = with(binding) {
        boxRow.updatePadding(top = boxRow.dp(if (formatRow.isVisible() || pictureRow.root.isVisible()) 2 else 8))
    }

    ///////////////////////////////////////////////////////////////////////////
    // THE FORMAT ROW'S SHEETS AND DIALOGS: the box keeps its focus and its selection under them, only the keyboard goes
    // down, and comes back when the last of them closes
    ///////////////////////////////////////////////////////////////////////////

    private fun startPicking() {
        isPicking = true
        binding.box.removeCallbacks(pickingEnds)
        context?.inputMethodManager()?.hideSoftInputFromWindow(binding.box.windowToken, 0)
    }

    //posted: the keyboard is given to a window only after its views heard of the focus
    private fun backToBox() {
        val box = binding.box
        box.requestFocus()
        box.post { box.context.inputMethodManager()?.showSoftInput(box, 0) }
        box.removeCallbacks(pickingEnds)
        box.postDelayed(pickingEnds, KEYBOARD_SETTLES_MILLIS)
    }

    override fun showFormatSheet(button: FormatButton) {
        if (childFragmentManager.findFragmentByTag(FORMAT_SHEET_TAG) != null) return
        startPicking()
        FormatSheet.newInstance(button).show(childFragmentManager, FORMAT_SHEET_TAG)
    }

    override fun showColors(current: String?) {
        if (childFragmentManager.findFragmentByTag(COLOR_SHEET_TAG) != null) return
        startPicking()
        val choices = BbColor.values().map {
            ChoiceDialog.Choice(it.hex, getString(it.label), it.hex.equals(current, ignoreCase = true), Color.parseColor(it.hex))
        }
        ChoiceDialog.newInstance(COLOR_REQUEST, getString(FormatButton.COLOR.label), choices, canBeEmpty = true)
                .show(childFragmentManager, COLOR_SHEET_TAG)
    }

    override fun askFor(kind: FormatKind, values: List<String>) {
        startPicking()
        askDialog = requireContext().formatDialog(kind, values, presenter::onPostAddressChanged) { presenter.onFormatAsked(kind, it) }
    }

    override fun showAskNote(note: String, isError: Boolean) {
        askDialog?.showNote(0, note, isError)
    }

    override fun showSmileys() {
        if (childFragmentManager.findFragmentByTag(SMILEY_SHEET_TAG) != null) return
        startPicking()
        SmileySheet.newInstance().show(childFragmentManager, SMILEY_SHEET_TAG)
    }

    override fun showLinkSheet(isGrid: Boolean) {
        if (childFragmentManager.findFragmentByTag(LINK_SHEET_TAG) != null) return
        startPicking()
        LinkSheet.newInstance(isGrid).show(childFragmentManager, LINK_SHEET_TAG)
    }

    override fun onKindClicked(kind: FormatKind) = presenter.onFormatKindPicked(kind)

    override fun onChoiceClicked(requestKey: String, key: String) = presenter.onColorPicked(key)

    override fun onSmileyClicked(code: String) = presenter.onSmileyPicked(code)

    override fun onEntryPicked(type: Type, id: Long, name: String) = presenter.onEntryPicked(type, id, name)

    override fun onEntriesPicked(type: Type, ids: List<Long>) = presenter.onEntriesPicked(type, ids)

    ///////////////////////////////////////////////////////////////////////////
    // THE PICTURES
    ///////////////////////////////////////////////////////////////////////////

    //it opens over the app, from the «Картинка» sheet; Android gives the app the right to read what the user picks there
    override fun pickPictures() {
        val picker = Intent(Intent.ACTION_GET_CONTENT)
                .addCategory(Intent.CATEGORY_OPENABLE)
                .setType("image/*")
                .putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true)
        try {
            startActivityForResult(picker, PICTURES_REQUEST)
            isPickerOpen = true
        } catch (e: ActivityNotFoundException) {
            showErrorMessage(getString(R.string.common_no_app_to_open))
        }
    }

    //also with nothing picked, and also in a new fragment, when Android closed the app under the picker: back to the
    //box, as after the format row's other sheets
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != PICTURES_REQUEST) return
        isPickerOpen = false
        isPicking = true
        val picked = if (resultCode == Activity.RESULT_OK) data?.pictures().orEmpty() else emptyList()
        if (picked.isNotEmpty()) presenter.onPicturesPicked(picked)
    }

    //several come as a "clip", one may come alone
    private fun Intent.pictures(): List<String> {
        val several = clipData?.let { clip -> (0 until clip.itemCount).mapNotNull { clip.getItemAt(it).uri } }.orEmpty()
        return several.ifEmpty { listOfNotNull(data) }.map { it.toString() }
    }

    override fun showPictures(row: PictureRow?) {
        with(binding.pictureRow) {
            val wasSending = root.isVisible() && pictureProgress.isVisible()
            root.visibleIf { row != null }
            updateBoxGap()
            if (row == null) return

            val sending = row as? PictureRow.Sending
            pictureThumb.visibleIf { sending != null }
            pictureProgress.visibleIf { sending != null }
            pictureErrorIcon.visibleIf { sending == null }
            pictureRetry.visibleIf { sending == null }
            pictureText.text = row.text
            pictureText.setTextColor(root.context.colorAttr(if (sending != null) R.attr.colorOnPrimarySecondary else R.attr.colorError))
            pictureRemove.contentDescription = row.remove
            if (sending != null) {
                showThumb(pictureThumb, sending.picture)
                showProgress(pictureProgress, sending.percent, animated = wasSending)
            }
        }
    }

    //the row comes again for every percent, its picture is loaded once
    private fun showThumb(view: ImageView, picture: File?) {
        if (view.tag == picture) return
        view.tag = picture
        if (picture == null) imageLoader.clearImage(view) else imageLoader.setPreparedPicture(view, picture)
    }

    private fun showProgress(bar: ProgressBar, percent: Int, animated: Boolean) {
        progressAnimator?.cancel()
        if (!animated) {
            bar.progress = percent
            return
        }
        progressAnimator = ObjectAnimator.ofInt(bar, "progress", percent).apply {
            duration = PROGRESS_MILLIS
            interpolator = LinearInterpolator()
            start()
        }
    }

    override fun showHint(message: String) {
        Toast.makeText(context, message, Toast.LENGTH_LONG).show()
    }

    ///////////////////////////////////////////////////////////////////////////
    // THE @ LIST
    ///////////////////////////////////////////////////////////////////////////

    //the keyboard starts anew on the changed text: it still holds the word that was typed, and would write it back
    private fun onMentionClicked(user: UserBrief) {
        presenter.onMentionPicked(user)
        context?.inputMethodManager()?.restartInput(binding.box)
    }

    //the first back closes the list alone, the next one the keyboard
    private fun closeMentions(released: Boolean): Boolean {
        if (mentionCard?.isOpen != true) return false
        if (released) presenter.onMentionsClosed()
        return true
    }

    override fun showMentionsLoading() {
        mentionCard?.showLoading()
    }

    override fun showMentions(users: List<UserBrief>) {
        mentionCard?.show(users)
    }

    override fun hideMentions() {
        mentionCard?.close()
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

    //the keyboard's word being typed ends first, and the keyboard starts anew: some keyboards write it again over the
    //change (P15-T1 spec §6.1). A picture's tag comes in the middle of typing
    override fun replaceText(edit: BbEdit) {
        val box = binding.box
        val text = box.text ?: return
        val isTyping = BaseInputConnection.getComposingSpanStart(text) != -1
        reporting = false
        BaseInputConnection.removeComposingSpans(text)
        text.replace(edit.start, edit.end, edit.replacement)
        box.setSelection(edit.selectionStart, edit.selectionEnd)
        reporting = true
        if (isTyping) box.context.inputMethodManager()?.restartInput(box)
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
