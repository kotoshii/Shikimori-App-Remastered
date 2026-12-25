package com.gnoemes.shikimori.presentation.view.topic.create

import android.view.ViewGroup
import com.afollestad.materialdialogs.MaterialDialog
import com.afollestad.materialdialogs.WhichButton
import com.afollestad.materialdialogs.callbacks.onCancel
import com.arellomobile.mvp.presenter.InjectPresenter
import com.arellomobile.mvp.presenter.ProvidePresenter
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.entity.app.domain.AppExtras
import com.gnoemes.shikimori.entity.forum.domain.ForumType
import com.gnoemes.shikimori.presentation.presenter.topic.create.NewTopicPresenter
import com.gnoemes.shikimori.presentation.view.base.fragment.RouterProvider
import com.gnoemes.shikimori.presentation.view.common.fragment.ChoiceDialog
import com.gnoemes.shikimori.utils.NEW_TOPIC_SECTIONS
import com.gnoemes.shikimori.utils.destructiveButton
import com.gnoemes.shikimori.utils.hideSoftInput
import com.gnoemes.shikimori.utils.inputMethodManager
import com.gnoemes.shikimori.utils.materialDialog
import com.gnoemes.shikimori.utils.nameRes
import com.gnoemes.shikimori.utils.onClick
import com.gnoemes.shikimori.utils.withArgs

/** «Новый топик». */
class NewTopicFragment : TopicFormFragment<NewTopicPresenter, NewTopicView>(), NewTopicView, ChoiceDialog.ChoiceCallback {

    @InjectPresenter
    lateinit var newTopicPresenter: NewTopicPresenter

    @ProvidePresenter
    fun providePresenter(): NewTopicPresenter = presenterProvider.get().apply {
        localRouter = (parentFragment as RouterProvider).localRouter
        listSection = arguments?.getSerializable(AppExtras.ARGUMENT_TOPIC_SECTION) as? ForumType
    }

    companion object {
        private const val SECTIONS_TAG = "SECTIONS"

        /** With the [section] picked, when it is opened from a section's own list. */
        fun newInstance(section: ForumType?) = NewTopicFragment().withArgs { putSerializable(AppExtras.ARGUMENT_TOPIC_SECTION, section) }
    }

    private var leaveDialog: MaterialDialog? = null

    override fun onDestroyView() {
        leaveDialog?.dismiss()
        leaveDialog = null
        super.onDestroyView()
    }

    override fun getPresenter(): NewTopicPresenter = newTopicPresenter

    override val formTitle: Int = R.string.topic_new

    override fun createFields(parent: ViewGroup) {
        super.createFields(parent)
        with(fields?.sectionField ?: return) {
            selectBox.setHint(R.string.topic_new_section_hint)
            root.onClick { getPresenter().onSectionClicked() }
        }
    }

    ///////////////////////////////////////////////////////////////////////////
    // MVP
    ///////////////////////////////////////////////////////////////////////////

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

    //the keyboard goes as for the link sheet
    override fun showSections(sections: List<ForumType>, picked: ForumType?) {
        if (childFragmentManager.findFragmentByTag(SECTIONS_TAG) != null) return
        hideSoftInput()
        ChoiceDialog.newInstance(SECTIONS_TAG, getString(R.string.topic_new_section),
                sections.map { ChoiceDialog.Choice(it.type, getString(it.nameRes), it == picked) }, canBeEmpty = true)
                .show(childFragmentManager, SECTIONS_TAG)
    }

    override fun onChoiceClicked(requestKey: String, key: String) {
        NEW_TOPIC_SECTIONS.firstOrNull { it.type == key }?.let(getPresenter()::onSectionPicked)
    }
}
