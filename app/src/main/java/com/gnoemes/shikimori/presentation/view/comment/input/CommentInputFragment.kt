package com.gnoemes.shikimori.presentation.view.comment.input

import android.animation.ObjectAnimator
import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.text.Editable
import android.text.SpannableString
import android.text.Spanned
import android.text.TextPaint
import android.text.TextWatcher
import android.text.style.CharacterStyle
import android.text.style.ForegroundColorSpan
import android.text.style.SuggestionSpan
import android.text.style.TypefaceSpan
import android.text.style.UpdateAppearance
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.ViewTreeObserver
import android.view.animation.LinearInterpolator
import android.view.inputmethod.BaseInputConnection
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.Toast
import androidx.core.view.doOnNextLayout
import androidx.core.view.updatePadding
import androidx.fragment.app.DialogFragment
import androidx.transition.Fade
import androidx.transition.TransitionManager
import com.afollestad.materialdialogs.MaterialDialog
import com.afollestad.materialdialogs.callbacks.onCancel
import com.arellomobile.mvp.presenter.InjectPresenter
import com.arellomobile.mvp.presenter.ProvidePresenter
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.databinding.FragmentCommentInputBinding
import com.gnoemes.shikimori.databinding.LayoutCommentInputFormBinding
import com.gnoemes.shikimori.entity.comment.presentation.input.BbColor
import com.gnoemes.shikimori.entity.comment.presentation.input.BbEdit
import com.gnoemes.shikimori.entity.comment.presentation.input.ClearQuestion
import com.gnoemes.shikimori.entity.comment.presentation.input.CommentDraft
import com.gnoemes.shikimori.entity.comment.presentation.input.CommentInputState
import com.gnoemes.shikimori.entity.comment.presentation.input.CommentPreview
import com.gnoemes.shikimori.entity.comment.presentation.input.CommentReply
import com.gnoemes.shikimori.entity.comment.presentation.input.FormState
import com.gnoemes.shikimori.entity.comment.presentation.input.FormatButton
import com.gnoemes.shikimori.entity.comment.presentation.input.FormatKind
import com.gnoemes.shikimori.entity.comment.presentation.input.InputAccess
import com.gnoemes.shikimori.entity.comment.presentation.input.InputTarget
import com.gnoemes.shikimori.entity.comment.presentation.input.PendingPost
import com.gnoemes.shikimori.entity.comment.presentation.input.PictureRow
import com.gnoemes.shikimori.entity.comment.presentation.input.PostFailure
import com.gnoemes.shikimori.entity.comment.presentation.input.PostResult
import com.gnoemes.shikimori.entity.comment.presentation.input.QuoteSource
import com.gnoemes.shikimori.entity.common.domain.Type
import com.gnoemes.shikimori.entity.common.presentation.LinkRow
import com.gnoemes.shikimori.entity.user.domain.UserBrief
import com.gnoemes.shikimori.presentation.presenter.comment.input.CommentInputPresenter
import com.gnoemes.shikimori.presentation.view.base.fragment.BackButtonListener
import com.gnoemes.shikimori.presentation.view.base.fragment.BaseFragment
import com.gnoemes.shikimori.presentation.view.base.fragment.MvpFragment
import com.gnoemes.shikimori.presentation.view.base.fragment.ViewBindings
import com.gnoemes.shikimori.presentation.view.common.fragment.ChoiceDialog
import com.gnoemes.shikimori.presentation.view.link.LinkSheet
import com.gnoemes.shikimori.presentation.view.main.KeyboardHost
import com.gnoemes.shikimori.utils.FieldsDialog
import com.gnoemes.shikimori.utils.cancelButton
import com.gnoemes.shikimori.utils.colorAttr
import com.gnoemes.shikimori.utils.destructiveButton
import com.gnoemes.shikimori.utils.dp
import com.gnoemes.shikimori.utils.hideSoftInput
import com.gnoemes.shikimori.utils.images.ImageLoader
import com.gnoemes.shikimori.utils.inputMethodManager
import com.gnoemes.shikimori.utils.isVisible
import com.gnoemes.shikimori.utils.materialDialog
import com.gnoemes.shikimori.utils.onClick
import com.gnoemes.shikimori.utils.setUsable
import com.gnoemes.shikimori.utils.visible
import com.gnoemes.shikimori.utils.visibleIf
import com.gnoemes.shikimori.utils.withArgs
import dagger.android.support.AndroidSupportInjection
import java.io.File
import javax.inject.Inject
import javax.inject.Provider

/**
 * The comment input (P15-T1, S9): a child fragment that a screen puts at the bottom of its layout, with a target
 * (`InputTarget`). It writes the comments itself and tells the screen what came of them (`CommentInputHost`, its
 * parent fragment). The draft is the presenter's; this view reports the user's edits to it. The screen passes on what its
 * comments' sheet asks for: [reply], [quote], [edit].
 *
 * It has two looks with the same draft ([CommentInputViews]): the small one, this fragment's own view, and the full-screen
 * one laid over the whole activity ([FullInputOverlay]). One is shown at a time, and only that one is filled ([shown]). So there
 * is one view for the presenter, and each of its commands and events goes out once (P15-T1 spec §2).
 *
 * In a form ([InputTarget.Form], [InputTarget.Broadcast]) it is the screen's whole page, in a third look: the full-screen one as this
 * fragment's own view, with the screen's fields over the text (`FormInputHost`).
 */
class CommentInputFragment : MvpFragment(), CommentInputView, BackButtonListener, FormatSheet.Callback, ChoiceDialog.ChoiceCallback,
        SmileySheet.Callback, LinkSheet.Callback, RepliesSheet.Callback {

    companion object {
        private const val ARGUMENT_TARGET = "ARGUMENT_TARGET"
        private const val KEY_DRAFT = "KEY_DRAFT"
        private const val KEY_KEYBOARD_DUE = "KEY_KEYBOARD_DUE"

        private const val FORMAT_SHEET_TAG = "FORMAT_SHEET"
        private const val COLOR_SHEET_TAG = "COLOR_SHEET"
        private const val COLOR_REQUEST = "COLOR_REQUEST"
        private const val SMILEY_SHEET_TAG = "SMILEY_SHEET"
        private const val LINK_SHEET_TAG = "LINK_SHEET"
        private const val REPLIES_SHEET_TAG = "REPLIES_SHEET"
        private const val PICTURES_REQUEST = 1
        private const val PROGRESS_MILLIS = 150L
        private const val PREVIEW_FADE_MILLIS = 150L

        //a form on its way (E1 «e-sending»)
        private const val SENDING_ALPHA = 0.6f

        //the space beside the @ list in the full screen, in dp: as the text has. Over the small box it is as wide as the box
        private const val MENTIONS_SIDE_FULL = 16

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
        target = this@CommentInputFragment.target
        restored = savedDraft
    }

    private val target: InputTarget
        get() = requireNotNull(arguments?.getParcelable<InputTarget>(ARGUMENT_TARGET))

    private val isForm: Boolean
        get() = target !is InputTarget.Comments

    private val bindings = ViewBindings { view }
    private val binding by bindings.of(FragmentCommentInputBinding::bind)

    //in this fragment's own view: the small look, or a form's
    private var own: CommentInputViews? = null
    private var full: FullInputOverlay? = null
    private val shown: CommentInputViews
        get() = full?.views ?: requireNotNull(own) { "the comment input read without a view" }

    //off while the box takes a text from the presenter: only the user's own edits are reported (P15-T1 spec §6.1)
    private var reporting = true
    private var changeStart = 0
    private var changeEnd = 0

    //a sheet or a dialog of the format row is over the screen, or has just closed, or one look of the input gives way to the
    //other: the box waits for its window, or for the keyboard, to go on. The keyboard that went down meanwhile
    //is not "done with the box" (S9 §6.1 #3): that would take the focus off the box, and the format row away
    private var isPicking = false

    //the keyboard was open as the first of them came, so it comes back after the last (P15-T6 Q10 a)
    private var isKeyboardDue = true
    private val pickingEnds = Runnable { if (shown.box.hasWindowFocus()) isPicking = false }

    //the phone's picker of pictures was asked for: the keyboard does not come back between the sheet and the picker,
    //which can take a while to open
    private var isPickerOpen = false

    //where the full-screen page was scrolled to as the preview opened; the text comes back there
    private var scrollBeforePreview: Int? = null

    private var askDialog: FieldsDialog? = null
    private var clearDialog: MaterialDialog? = null

    private var progressAnimator: ObjectAnimator? = null

    private var mentionCard: MentionCard? = null

    private val host: CommentInputHost?
        get() = parentFragment as? CommentInputHost

    private val formHost: FormInputHost?
        get() = parentFragment as? FormInputHost

    override fun onAttach(context: Context) {
        AndroidSupportInjection.inject(this)
        super.onAttach(context)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        savedDraft = savedInstanceState?.getParcelable(KEY_DRAFT)
        isKeyboardDue = savedInstanceState?.getBoolean(KEY_KEYBOARD_DUE, true) ?: true
        super.onCreate(savedInstanceState)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? =
            inflater.inflate(if (isForm) R.layout.layout_comment_input_form else R.layout.fragment_comment_input, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        if (isForm) setUpForm(LayoutCommentInputFormBinding.bind(view)) else {
            own = CommentInputViews(binding).also { setUp(it) }
            binding.contextText.onClick { presenter.onContextClicked() }
            binding.contextRemove.onClick { presenter.onContextRemoved() }
        }
        //a sheet that Android brought back with the screen
        isPicking = childFragmentManager.fragments.any { it is DialogFragment }
    }

    private fun setUpForm(form: LayoutCommentInputFormBinding) {
        own = CommentInputViews(form).also { setUp(it) }
        (activity as? KeyboardHost)?.hasBottomBar = false
        form.root.viewTreeObserver.addOnGlobalFocusChangeListener(formFocus)
        form.bar.leaveButton.contentDescription = getString(R.string.common_back)
        formHost?.let {
            form.bar.titleView.setText(it.formTitle)
            form.bar.subtitleView.text = it.formSubtitle
            form.bar.subtitleView.visibleIf { it.formSubtitle != null }
            form.boxFrame.box.setHint(it.formHint)
            it.createFields(form.fieldsFrame)
            it.createWaiting(form.waitingFrame)
        }
    }

    //the focus went between the screen's fields and the text
    private val formFocus = ViewTreeObserver.OnGlobalFocusChangeListener { _, _ -> own?.let { updateFormatRow(it) } }

    private fun setUp(views: CommentInputViews) {
        with(views.box) {
            addTextChangedListener(watcher)
            onSelectionChange = { start, end -> if (reporting) presenter.onSelectionChanged(start, end) }
            setOnFocusChangeListener { _, hasFocus ->
                updateFormatRow(views)
                if (!hasFocus) presenter.onBoxLeft()
            }
            onBackOverKeyboard = { released -> closeMentions(released) }
            onWindowFocus = { if (views === shown && isPicking && !isPickerOpen) backToBox() }
            //over the whole screen the format buttons are under the text, so its menu stands where the phone puts it
            menuAnchor = views.root.takeIf { !views.isFull }
        }
        views.formatButtons.forEach { (button, view) ->
            view.onClick {
                //the full-screen row is there also while nothing has the focus: in a new form, and after a preview that was opened
                //with the keyboard closed
                if (views.isFull && !views.box.hasFocus()) takeFocus(views.box)
                presenter.onFormatClicked(button)
            }
        }
        views.offtopicChip.onClick { presenter.onOfftopicClicked() }
        views.clearButton?.onClick { presenter.onClearClicked() }
        views.previewButton.onClick { presenter.onPreviewClicked(isTyping(views)) }
        views.sizeButton.onClick {
            when {
                isForm -> formHost?.onFormLeave()
                views.isFull -> presenter.onCollapseClicked(isTyping(views))
                else -> presenter.onExpandClicked(isTyping(views))
            }
        }
        views.sendButton.onClick { presenter.onSendClicked() }
        views.pictureRow.pictureRetry.onClick { presenter.onPicturesRetried() }
        views.pictureRow.pictureRemove.onClick { presenter.onPicturesRemoved() }
        views.previewView.onTap = { presenter.onPreviewClicked(isTyping(views)) }
        //the taps on links and pictures go to the screen, which opens them in its tab, as from its own texts
        views.previewText.setup(imageLoader, (parentFragment as? BaseFragment<*, *>)?.textListener)
        setUpMentions(views)
    }

    //the small box has the focus only together with the keyboard (onResume)
    private fun isTyping(views: CommentInputViews): Boolean =
            views.box.hasFocus() && (!views.isFull || (activity as? KeyboardHost)?.isKeyboardOpen == true)

    private fun setUpMentions(views: CommentInputViews) {
        mentionCard?.close()
        mentionCard = MentionCard(views.box, if (views.isFull) MENTIONS_SIDE_FULL else 0, views::mentionArea, imageLoader, ::onMentionClicked)
    }

    //the box outlives this fragment's hold on it: the parent screen's onDestroyView runs after this one and takes the focus
    //off the small one (BaseFragment: hideSoftInput), so no listener that reads the views may stay on it
    private fun release(views: CommentInputViews) = with(views.box) {
        removeTextChangedListener(watcher)
        onFocusChangeListener = null
        onSelectionChange = null
        onWindowFocus = null
        onBackOverKeyboard = null
        removeCallbacks(pickingEnds)
    }

    //the window shrinks above the keyboard only while a screen with the input is on screen (S9 §6.6). The keyboard
    //put down by back is "done with the box": the focus goes too, and the format row with it (S9 §6.1 #3)
    override fun onResume() {
        super.onResume()
        (activity as? KeyboardHost)?.followKeyboard {
            if (!isPicking && !shown.isFull && shown.box.hasFocus()) hideSoftInput()
        }
    }

    override fun onPause() {
        presenter.onBoxLeft()
        (activity as? KeyboardHost)?.stopFollowingKeyboard()
        super.onPause()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        //a topic's form keeps the text itself: one of any length can be more than Android takes here
        if (target.draftKey != null) outState.putParcelable(KEY_DRAFT, presenter.draft())
        outState.putBoolean(KEY_KEYBOARD_DUE, isKeyboardDue)
        super.onSaveInstanceState(outState)
    }

    override fun onDestroyView() {
        closeFull(animated = false)
        own?.let {
            it.root.viewTreeObserver.removeOnGlobalFocusChangeListener(formFocus)
            release(it)
        }
        own = null
        if (isForm) (activity as? KeyboardHost)?.hasBottomBar = true
        askDialog?.dismiss()
        askDialog = null
        clearDialog?.dismiss()
        clearDialog = null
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

    //the small one's comes with the focus and stays over the preview, the full-screen one's goes only for the preview
    //(S9 §3.3, §3.9). A form's fields take no formatting, so the row is not there for them (P15-T6 Q9 a), nor before the form is open
    private fun updateFormatRow(views: CommentInputViews) {
        val isAwayFromText = views.form?.run { fieldsFrame.hasFocus() || !pageScroll.isVisible() } == true
        views.formatRow.visibleIf { if (views.isFull) !views.isPreview && !isAwayFromText else views.isPreview || views.box.hasFocus() }
        updateBoxGap()
    }

    //the small box: closer to a row above it than to the input's own edge (S9 §3.2)
    private fun updateBoxGap() {
        if (isForm) return
        with(binding) {
            val hasRow = formatRow.isVisible() || pictureRow.root.isVisible() || contextRow.isVisible()
            boxRow.updatePadding(top = boxRow.dp(if (hasRow) 2 else 8))
        }
    }

    ///////////////////////////////////////////////////////////////////////////
    // WHAT THE SCREEN ASKS FOR, from its comments (P15-T1 spec §2)
    ///////////////////////////////////////////////////////////////////////////

    /** «Ответить»; [isToOfftopic]: the comment answered has the «оффтоп» mark. */
    fun reply(reply: CommentReply, isToOfftopic: Boolean) = presenter.onReplyAsked(reply, isToOfftopic)

    /** «Цитировать»: [quoted] is a comment's own text with its tags, or the words selected in it. */
    fun quote(source: QuoteSource, quoted: String, isFromOfftopic: Boolean) = presenter.onQuoteAsked(source, quoted, isFromOfftopic)

    /** «Изменить», for an own comment. */
    fun edit(commentId: Long) = presenter.onEditAsked(commentId)

    /** The comment was deleted, maybe while the user was changing it. */
    fun forgetEdit(commentId: Long) = presenter.onCommentDeleted(commentId)

    /** Whether the user may write a new comment here: until the screen knows, and when they may not, something else stands in the input's place. */
    fun showAccess(access: InputAccess) = presenter.onAccessChanged(access)

    /** What the screen of a form has to say of it. */
    fun showForm(state: FormState) = presenter.onFormStateChanged(state)

    /** The text that the screen of a form has kept, as the form opens. */
    fun showFormText(text: String) = presenter.onFormTextGiven(text)

    /**
     * The screen is about to open a sheet of its own. While the user types, the keyboard goes down before the sheet comes, and
     * the box keeps its focus and its format row under it, as under the row's own sheets; it comes back as the sheet closes.
     * Left to Android, the keyboard went, came back and went again, and the input jumped with it (P15-T1 Q65).
     */
    fun makeWayForSheet() {
        if (!shown.box.hasFocus()) return
        //the @ list would stay open under the sheet
        presenter.onBoxLeft()
        startPicking()
    }

    override fun showReplies(replies: List<CommentReply>) {
        if (childFragmentManager.findFragmentByTag(REPLIES_SHEET_TAG) != null) return
        makeWayForSheet()
        RepliesSheet.newInstance(replies).show(childFragmentManager, REPLIES_SHEET_TAG)
    }

    override fun onReplyRemoved(commentId: Long) = presenter.onReplyRemoved(commentId)

    //the nickname in the text's own colour (S9 §3.4)
    private fun showContext(state: CommentInputState) = with(binding) {
        contextRow.visibleIf { state.hasContext }
        updateBoxGap()
        contextIcon.setImageResource(if (state.isEditing) R.drawable.ic_edit_small else R.drawable.ic_reply)
        //the pencil is drawn small in its 24 dp, the arrow nearly fills them
        contextIcon.dp(if (state.isEditing) 0 else 3).let { contextIcon.setPadding(it, it, it, it) }
        contextText.text = if (state.isEditing) getString(R.string.comment_edit) else SpannableString(replyText(state)).apply {
            val start = lastIndexOf(state.nicknames).coerceAtLeast(0)
            val end = (start + state.nicknames.length).coerceAtMost(length)
            setSpan(ForegroundColorSpan(root.context.colorAttr(R.attr.colorOnSurface)), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
            setSpan(TypefaceSpan("sans-serif-medium"), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        }
        //only several replies have a sheet
        contextText.isClickable = !state.isEditing && state.replies.size > 1
    }

    private val CommentInputState.nicknames: String
        get() = replies.joinToString()

    private fun replyText(state: CommentInputState): String = getString(R.string.comment_reply_to, state.nicknames)

    ///////////////////////////////////////////////////////////////////////////
    // THE PREVIEW AND THE FULL SCREEN
    ///////////////////////////////////////////////////////////////////////////

    //with a fade when the user opens or closes it; a page that comes back with it is not resumed yet
    override fun showFullScreen(isFull: Boolean) {
        if (isFull == (full != null)) return
        if (!isFull) {
            closeFull(animated = isResumed)
            own?.let { setUpMentions(it) }
            return
        }
        val parent = (activity as? KeyboardHost)?.overlayParent ?: return
        full = FullInputOverlay(parent).also {
            setUp(it.views)
            it.open(animated = isResumed)
            //the focus goes over at once, and the keyboard with it, when it is open
            takeFocus(it.views.box)
        }
    }

    private fun closeFull(animated: Boolean) {
        val overlay = full ?: return
        val wasTyping = isTyping(overlay.views)
        full = null
        isPicking = false
        release(overlay.views)
        overlay.close(animated) {
            if (animated && wasTyping) own?.let {
                takeFocus(it.box)
                //old Android (seen on 8.1) only notes the box that the keyboard is for now, and the full one, as it leaves the window,
                //clears that note: the keyboard closed, and opened for no box any more. Asked about the box, Android takes it at once
                it.box.context.inputMethodManager()?.isActive(it.box)
            }
        }
    }

    /** The phone's back, asked by the screen: it closes the full-screen look first. */
    override fun onBackPressed(): Boolean {
        if (full == null) return false
        presenter.onCollapseClicked(isTyping(shown))
        return true
    }

    override fun showPreview(preview: CommentPreview?) {
        with(shown) {
            val wasBoxHidden = isBoxHidden
            //before the box goes: it loses its focus then, and the format row asks for this
            isPreview = preview is CommentPreview.Loading || preview is CommentPreview.Shown
            isBoxHidden = preview != null
            if (isBoxHidden && !wasBoxHidden) {
                scrollBeforePreview = pageScroll?.scrollY
                box.context.inputMethodManager()?.hideSoftInputFromWindow(box.windowToken, 0)
            }
            //the text goes in before the fade looks at the views: it would lay the old text's views over the screen and fade them
            //out, though they were hidden (Q48)
            if (preview is CommentPreview.Shown) previewText.setContent(preview.text)
            if (isBoxHidden || wasBoxHidden) TransitionManager.beginDelayedTransition(boxFrame, Fade().setDuration(PREVIEW_FADE_MILLIS))
            val isLoading = preview is CommentPreview.Loading || preview is CommentPreview.TextLoading
            setLoading(isLoading)
            previewBox.visibleIf { isBoxHidden }
            boxHolder.visibleIf { !isBoxHidden }
            if (!isBoxHidden && wasBoxHidden) pageScroll?.let { page ->
                scrollBeforePreview?.let { y -> page.doOnNextLayout { page.scrollTo(0, y) } }
                scrollBeforePreview = null
            }
            previewSkeleton.visibleIf { isLoading }
            if (isLoading) {
                previewSkeleton.startShimmer()
                previewView.scrollTo(0, 0)
            } else previewSkeleton.stopShimmer()
            previewView.visibleIf { preview is CommentPreview.Shown }
            previewButton.isSelected = isPreview
            formatButtons.values.forEach { it.setUsable(!isPreview) }
            updateFormatRow(this)
        }
    }

    //under a sheet the box gets it later, as the sheet closes (onWindowFocus)
    override fun focusBox() {
        isPicking = true
        isKeyboardDue = true
        if (shown.box.hasWindowFocus()) backToBox()
    }

    //a box that was never laid out, as one made under the preview, puts its caret at the end as it takes the focus
    private fun takeFocus(box: BbEditText) {
        val start = box.selectionStart.coerceAtLeast(0)
        val end = box.selectionEnd.coerceAtLeast(0)
        reporting = false
        box.requestFocus()
        box.setSelection(start, end)
        reporting = true
    }

    ///////////////////////////////////////////////////////////////////////////
    // THE FORMAT ROW'S SHEETS AND DIALOGS: the box keeps its focus and its selection under them, only the keyboard goes
    // down, and comes back when the last of them closes, if it was open
    ///////////////////////////////////////////////////////////////////////////

    private fun startPicking() {
        //a dialog that a sheet opens comes when the keyboard is down already
        if (!isPicking) isKeyboardDue = isTyping(shown)
        isPicking = true
        val box = shown.box
        box.removeCallbacks(pickingEnds)
        box.context.inputMethodManager()?.hideSoftInputFromWindow(box.windowToken, 0)
    }

    //posted: the keyboard is given to a window only after its views heard of the focus. One that is not due can still be open, for
    //the text box of a dialog that has just closed
    private fun backToBox() {
        val box = shown.box
        takeFocus(box)
        val isDue = isKeyboardDue
        box.post {
            if (isDue) box.context.inputMethodManager()?.showSoftInput(box, 0)
            else box.context.inputMethodManager()?.hideSoftInputFromWindow(box.windowToken, 0)
        }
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
        LinkSheet.newInstance(getString(if (isGrid) R.string.comment_entry_grid else R.string.link_sheet_title), isGrid)
                .show(childFragmentManager, LINK_SHEET_TAG)
    }

    override fun onKindClicked(kind: FormatKind) = presenter.onFormatKindPicked(kind)

    override fun onChoiceClicked(requestKey: String, key: String) = presenter.onColorPicked(key)

    override fun onSmileyClicked(code: String) = presenter.onSmileyPicked(code)

    override fun onEntryPicked(row: LinkRow) = presenter.onEntryPicked(row.type, row.id, row.name)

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
        with(shown.pictureRow) {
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
        context?.inputMethodManager()?.restartInput(shown.box)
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
        val box = shown.box
        reporting = false
        if (box.text?.toString() != text) box.put(text)
        box.setSelection(selectionStart.coerceIn(0, text.length), selectionEnd.coerceIn(0, text.length))
        reporting = true
    }

    //the keyboard's word being typed ends first, and the keyboard starts anew: some keyboards write it again over the
    //change (P15-T1 spec §6.1). A picture's tag comes in the middle of typing
    override fun replaceText(edit: BbEdit) {
        val box = shown.box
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
        own?.root?.visibleIf { show }
    }

    override fun showState(state: CommentInputState) {
        with(shown) {
            box.isEnabled = !state.isLocked || state.isPosting
            box.isLocked = state.isPosting
            box.isActivated = state.error != null
            previewBox.isActivated = state.error != null
            sendButton.setUsable(state.canSend)
            sendButton.setImageResource(if (state.isEditing) R.drawable.ic_check else R.drawable.ic_send)
            sendButton.contentDescription = getString(if (state.isEditing) R.string.comment_edit_save else R.string.comment_input_send)
            if (!isForm) title?.text = when {
                state.isEditing -> getString(R.string.comment_edit_title)
                state.replies.isNotEmpty() -> replyText(state)
                else -> getString(R.string.comment_input_title)
            }
            clearButton?.setUsable(state.canClear)
            previewButton.setUsable(state.canPreview)
            counter.text = state.counter
            counter.setTextColor(root.context.colorAttr(if (state.isOverLimit) R.attr.colorError else R.attr.colorOnPrimarySecondary))
            //a refusal is told in the small one only (S9 §3.9)
            counter.visibleIf { state.counter != null && (isFull || state.error == null) }
            offtopicChip.visibleIf { state.hasOfftopic }
            offtopicChip.isSelected = state.isOfftopic
            form?.let { showFormState(it, state) }
            if (isFull) return
        }
        showContext(state)
        with(binding) {
            state.access.reason?.let { closedLine.setText(it) }
            closedLine.visibleIf { state.access.reason != null }
            accessSkeleton.visibleIf { state.access == InputAccess.LOADING }
            inputRows.visibleIf { state.access == InputAccess.OPEN }
            errorLine.text = state.error
            errorLine.visibleIf { state.error != null }
            boxRow.updatePadding(bottom = boxRow.dp(if (errorLine.isVisible() || counter.isVisible()) 6 else 8))
        }
    }

    //the text stays while the form is on its way, with the screen's fields over it, which the screen turns off itself
    private fun showFormState(form: LayoutCommentInputFormBinding, state: CommentInputState) {
        form.waitingFrame.visibleIf { !state.isFormOpen }
        form.pageScroll.visibleIf { state.isFormOpen }
        updateFormatRow(shown)
        val isSending = state.isFormOpen && state.isLocked
        form.sendProgress.visibleIf { isSending }
        form.pageScroll.alpha = if (isSending) SENDING_ALPHA else 1f
        shown.formatButtons.values.forEach { it.setUsable(!state.isLocked && !shown.isPreview) }
        //a form with a shortest length has no longest one, so the counter's place is free
        if (state.lengthHint != null) with(form.counter.root) {
            text = state.lengthHint
            gravity = Gravity.START
            visible()
        }
        val isNew = state.error != null && !form.alert.root.isVisible()
        form.alert.alertText.text = state.error
        form.alert.root.visibleIf { state.error != null }
        //over the fields, and the user may be at the end of a long text
        if (isNew) form.pageScroll.scrollTo(0, 0)
    }

    //the full-screen box is outside this fragment's view, where hideSoftInput looks for the focus
    override fun hideKeyboard() {
        full?.views?.box?.clearFocus()
        hideSoftInput()
    }

    //the keyboard goes down for the dialog. It comes back only to the text, as after the format row's dialogs, not to a form's field
    override fun askToClear(question: ClearQuestion?) {
        clearDialog?.dismiss()
        clearDialog = null
        if (question == null) return
        makeWayForSheet()
        with(shown.box) { context.inputMethodManager()?.hideSoftInputFromWindow(windowToken, 0) }
        clearDialog = context?.materialDialog()?.show {
            title(question.title)
            message(question.message)
            cancelButton { presenter.onClearCancelled() }
            destructiveButton(R.string.common_clear) { presenter.onClearConfirmed() }
            onCancel { presenter.onClearCancelled() }
        }
    }

    override fun clearForm() {
        formHost?.onFormCleared()
    }

    override fun reportFormText(text: String) {
        formHost?.onFormTextChanged(text)
    }

    override fun submitForm(text: String) {
        formHost?.onFormSend(text)
    }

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
