package com.gnoemes.shikimori.presentation.view.topic.create

import android.os.Bundle
import android.text.InputFilter
import android.text.InputType
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.widget.doAfterTextChanged
import com.afollestad.materialdialogs.MaterialDialog
import com.afollestad.materialdialogs.WhichButton
import com.afollestad.materialdialogs.callbacks.onCancel
import com.arellomobile.mvp.presenter.InjectPresenter
import com.arellomobile.mvp.presenter.ProvidePresenter
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.databinding.LayoutNewTopicFieldsBinding
import com.gnoemes.shikimori.entity.app.domain.AppExtras
import com.gnoemes.shikimori.entity.comment.presentation.input.FormState
import com.gnoemes.shikimori.entity.comment.presentation.input.InputTarget
import com.gnoemes.shikimori.entity.common.presentation.LinkRow
import com.gnoemes.shikimori.entity.forum.domain.ForumType
import com.gnoemes.shikimori.entity.topic.presentation.NewTopicFields
import com.gnoemes.shikimori.presentation.presenter.topic.create.NewTopicPresenter
import com.gnoemes.shikimori.presentation.view.base.fragment.BaseFragment
import com.gnoemes.shikimori.presentation.view.base.fragment.RouterProvider
import com.gnoemes.shikimori.presentation.view.comment.input.CommentInputFragment
import com.gnoemes.shikimori.presentation.view.comment.input.FormInputHost
import com.gnoemes.shikimori.presentation.view.common.fragment.ChoiceDialog
import com.gnoemes.shikimori.presentation.view.link.LinkSheet
import com.gnoemes.shikimori.utils.NEW_TOPIC_SECTIONS
import com.gnoemes.shikimori.utils.destructiveButton
import com.gnoemes.shikimori.utils.gone
import com.gnoemes.shikimori.utils.hideSoftInput
import com.gnoemes.shikimori.utils.images.ImageLoader
import com.gnoemes.shikimori.utils.inputMethodManager
import com.gnoemes.shikimori.utils.materialDialog
import com.gnoemes.shikimori.utils.nameRes
import com.gnoemes.shikimori.utils.onClick
import com.gnoemes.shikimori.utils.visibleIf
import com.gnoemes.shikimori.utils.withArgs
import javax.inject.Inject

/**
 * «Новый топик» (E1). The page is the comment input as a form (P15-T1's input, [FormInputHost]): its bar, its text and its format
 * row; this screen gives it the fields over the text.
 */
class NewTopicFragment : BaseFragment<NewTopicPresenter, NewTopicView>(), NewTopicView, FormInputHost, ChoiceDialog.ChoiceCallback,
        LinkSheet.Callback {

    @Inject
    lateinit var imageLoader: ImageLoader

    @InjectPresenter
    lateinit var newTopicPresenter: NewTopicPresenter

    @ProvidePresenter
    fun providePresenter(): NewTopicPresenter = presenterProvider.get().apply {
        localRouter = (parentFragment as RouterProvider).localRouter
        listSection = arguments?.getSerializable(AppExtras.ARGUMENT_TOPIC_SECTION) as? ForumType
    }

    companion object {
        private const val SECTIONS_TAG = "SECTIONS"
        private const val LINK_SHEET_TAG = "LINK_SHEET"

        //the server refuses a longer one with no word of why (live 2026-12-24)
        private const val MAX_TITLE = 255

        /** With the [section] picked, when it is opened from a section's own list. */
        fun newInstance(section: ForumType?) = NewTopicFragment().withArgs { putSerializable(AppExtras.ARGUMENT_TOPIC_SECTION, section) }
    }

    private var leaveDialog: MaterialDialog? = null

    //made for each view, by the input as it makes its own
    private var fields: LayoutNewTopicFieldsBinding? = null

    private val input: CommentInputFragment?
        get() = childFragmentManager.findFragmentById(R.id.formContainer) as? CommentInputFragment

    //without fragment_base: the bar is the input's
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? =
            inflater.inflate(getFragmentLayout(), container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        //once: the fragment manager brings the input back by itself
        if (input == null) {
            childFragmentManager.beginTransaction()
                    .add(R.id.formContainer, CommentInputFragment.newInstance(InputTarget.Form))
                    .commitNow()
        }
    }

    override fun onDestroyView() {
        leaveDialog?.dismiss()
        leaveDialog = null
        super.onDestroyView()
        fields = null
    }

    ///////////////////////////////////////////////////////////////////////////
    // THE FORM'S INPUT
    ///////////////////////////////////////////////////////////////////////////

    override val formTitle: Int = R.string.topic_new
    override val formHint: Int = R.string.topic_new_text_hint

    override fun createFields(parent: ViewGroup) {
        fields = LayoutNewTopicFieldsBinding.inflate(LayoutInflater.from(parent.context), parent, true).apply {
            with(titleField) {
                fieldLabel.setText(R.string.topic_new_name)
                fieldNote.gone()
                fieldBox.setHint(R.string.topic_new_name_hint)
                fieldBox.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
                fieldBox.filters = arrayOf(InputFilter.LengthFilter(MAX_TITLE))
                fieldBox.doAfterTextChanged { getPresenter().onTitleChanged(it.toString()) }
            }
            with(sectionField) {
                selectLabel.setText(R.string.topic_new_section)
                selectBox.setHint(R.string.topic_new_section_hint)
                root.onClick { getPresenter().onSectionClicked() }
            }
            with(linkedField) {
                linkedLabel.setText(R.string.topic_new_linked)
                linkedHint.setHint(R.string.topic_new_linked_hint)
                linkedRemove.contentDescription = getString(R.string.topic_new_linked_remove)
                linkedRemove.onClick { getPresenter().onLinkedRemoved() }
                root.onClick { getPresenter().onLinkedClicked() }
            }
        }
    }

    override fun onFormTextChanged(text: String) = getPresenter().onTextChanged(text)

    override fun onFormSend(text: String) = getPresenter().onSendClicked(text)

    override fun onFormCleared() = getPresenter().onCleared()

    override fun onFormLeave() = getPresenter().onBackPressed()

    ///////////////////////////////////////////////////////////////////////////
    // GETTERS
    ///////////////////////////////////////////////////////////////////////////

    override fun getPresenter(): NewTopicPresenter = newTopicPresenter

    override fun getFragmentLayout(): Int = R.layout.fragment_new_topic

    ///////////////////////////////////////////////////////////////////////////
    // MVP
    ///////////////////////////////////////////////////////////////////////////

    //the title comes back here with each letter typed: set only when it is another one, since that moves the caret
    override fun showFields(fields: NewTopicFields) {
        val views = this.fields ?: return
        with(views.titleField.fieldBox) {
            if (text.toString() != fields.title) setText(fields.title)
            isEnabled = !fields.isLocked
        }
        with(views.sectionField) {
            selectBox.text = fields.section?.let { getString(it.nameRes) }
            root.isEnabled = !fields.isLocked
        }
        with(views.linkedField) {
            root.isEnabled = !fields.isLocked
            linkedRemove.isEnabled = !fields.isLocked
        }
    }

    override fun showLinked(linked: LinkRow?) {
        with(fields?.linkedField ?: return) {
            linkedEmpty.visibleIf { linked == null }
            linkedPicked.visibleIf { linked != null }
            if (linked == null) return
            imageLoader.setImageListItem(linkedPoster, linked.posterUrl)
            linkedName.text = linked.name
            linkedLine.text = linked.line
            linkedLine.visibleIf { linked.line != null }
        }
    }

    override fun showForm(state: FormState) {
        input?.showForm(state)
    }

    override fun showText(text: String) {
        input?.showFormText(text)
    }

    //the keyboard goes down, and the caret stays for whoever goes back to the text
    override fun askToKeep(isAsked: Boolean) {
        leaveDialog?.dismiss()
        leaveDialog = null
        if (!isAsked) return
        view?.let { context?.inputMethodManager()?.hideSoftInputFromWindow(it.windowToken, 0) }
        leaveDialog = context?.materialDialog()?.show {
            title(R.string.topic_new_keep_title)
            message(R.string.topic_new_keep_message)
            destructiveButton(R.string.common_delete, WhichButton.NEGATIVE) { getPresenter().onLeaveConfirmed(isKept = false) }
            positiveButton(R.string.topic_new_keep) { getPresenter().onLeaveConfirmed(isKept = true) }
            onCancel { getPresenter().onLeaveCancelled() }
        }
    }

    override fun showSections(sections: List<ForumType>, picked: ForumType?) {
        if (childFragmentManager.findFragmentByTag(SECTIONS_TAG) != null) return
        //the keyboard goes down before the sheet comes, and does not come back: the user has left the box for the section, and the page
        //would go back to that box with it
        hideSoftInput()
        ChoiceDialog.newInstance(SECTIONS_TAG, getString(R.string.topic_new_section),
                sections.map { ChoiceDialog.Choice(it.type, getString(it.nameRes), it == picked) }, canBeEmpty = true)
                .show(childFragmentManager, SECTIONS_TAG)
    }

    override fun onChoiceClicked(requestKey: String, key: String) {
        NEW_TOPIC_SECTIONS.firstOrNull { it.type == key }?.let(getPresenter()::onSectionPicked)
    }

    //the form's keyboard goes as for the sections; the sheet brings its own, for its search
    override fun showLinkSheet() {
        if (childFragmentManager.findFragmentByTag(LINK_SHEET_TAG) != null) return
        hideSoftInput()
        LinkSheet.newInstance(getString(R.string.common_related)).show(childFragmentManager, LINK_SHEET_TAG)
    }

    override fun onEntryPicked(row: LinkRow) = getPresenter().onLinkedPicked(row)
}
