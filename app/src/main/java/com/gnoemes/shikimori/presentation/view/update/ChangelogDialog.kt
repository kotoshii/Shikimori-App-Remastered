package com.gnoemes.shikimori.presentation.view.update

import android.content.Context
import android.os.Bundle
import android.text.method.LinkMovementMethod
import android.view.View
import com.arellomobile.mvp.presenter.InjectPresenter
import com.arellomobile.mvp.presenter.ProvidePresenter
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.databinding.DialogChangelogBinding
import com.gnoemes.shikimori.data.local.services.impl.AppUpdateService
import com.gnoemes.shikimori.entity.app.domain.AppUpdate
import com.gnoemes.shikimori.entity.app.presentation.ChangelogState
import com.gnoemes.shikimori.presentation.presenter.update.ChangelogPresenter
import com.gnoemes.shikimori.presentation.view.base.fragment.BaseBottomSheetDialogFragment
import com.gnoemes.shikimori.utils.MarkdownRenderer
import com.gnoemes.shikimori.utils.addBackButton
import com.gnoemes.shikimori.utils.dimenAttr
import com.gnoemes.shikimori.utils.installedVersion
import com.gnoemes.shikimori.utils.onClick
import com.gnoemes.shikimori.utils.visibleIf
import com.gnoemes.shikimori.utils.withArgs
import dagger.android.support.AndroidSupportInjection
import javax.inject.Inject
import javax.inject.Provider

/**
 * Release notes: of an update, with a button that starts its download, or of the installed version («Что нового» on
 * «Информация» of the settings).
 *
 * The text is github markdown rendered by [MarkdownRenderer], which covers exactly the constructs
 * this project's release notes are written with - see BUILD_AND_RELEASE.md, which pins that set as
 * an authoring rule so notes and renderer cannot drift apart.
 *
 * An update's notes are what the last check stored, not a fresh api call: the check runs at app start, and
 * the button can be tapped hours later, possibly offline. The installed version's are kept nowhere, so they load
 * each time ([ChangelogPresenter]).
 *
 * Opened from the settings and from the main screen (the update notification), so it is listed in both
 * activities' Dagger modules.
 */
class ChangelogDialog : BaseBottomSheetDialogFragment(), ChangelogView {

    companion object {
        const val TAG = "ChangelogDialog"

        private const val ARGUMENT_VERSION = "ARGUMENT_VERSION"
        private const val ARGUMENT_CHANGELOG = "ARGUMENT_CHANGELOG"
        private const val ARGUMENT_APK_URL = "ARGUMENT_APK_URL"

        /** The release the last update check found - see `AppUpdateSource.getAvailableUpdate`. */
        fun newInstance(update: AppUpdate) = ChangelogDialog().withArgs {
            putString(ARGUMENT_VERSION, update.version)
            putString(ARGUMENT_CHANGELOG, update.changelog)
            putString(ARGUMENT_APK_URL, update.apkUrl)
        }

        fun newInstanceForInstalled() = ChangelogDialog()
    }

    @Inject
    lateinit var presenterProvider: Provider<ChangelogPresenter>

    @InjectPresenter
    lateinit var presenter: ChangelogPresenter

    @ProvidePresenter
    fun providePresenter(): ChangelogPresenter = presenterProvider.get().apply { update = this@ChangelogDialog.update }

    private val binding by viewBinding(DialogChangelogBinding::bind)

    /** null: the sheet is about the installed version. An update can come without notes, so its version tells. */
    private val update: AppUpdate?
        get() = arguments?.getString(ARGUMENT_VERSION)?.let { version ->
            AppUpdate(version, arguments?.getString(ARGUMENT_CHANGELOG), arguments?.getString(ARGUMENT_APK_URL))
        }

    override fun onAttach(context: Context) {
        AndroidSupportInjection.inject(this)
        super.onAttach(context)
        peekHeight = context.dimenAttr(android.R.attr.actionBarSize)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        with(wrapper.toolbar) {
            title = getString(R.string.update_changelog_title, update?.version ?: installedVersion)
            addBackButton(R.drawable.ic_close) { dismiss() }
        }

        //without this the links render as links and do nothing when tapped
        binding.changelogView.movementMethod = LinkMovementMethod.getInstance()

        binding.changelogFailed.failedLineText.setText(R.string.update_changelog_failed)
        binding.changelogFailed.failedLineRetry.onClick { presenter.onRetryClicked() }

        setUpDownload()
    }

    /** Only for an update: the installed version has nothing to download. */
    private fun setUpDownload() {
        val update = update
        //blank is treated as absent. Nothing to download when the release has no apk attached; the notes are
        //still worth reading
        val apkUrl = update?.apkUrl?.takeIf { it.isNotBlank() }

        binding.downloadButton.visibleIf { apkUrl != null }
        if (update == null || apkUrl == null) return

        binding.downloadButton.onClick {
            context?.let { AppUpdateService.download(it, update.version, apkUrl) }
            //closing on download is deliberate: the progress is in the notification from here on
            dismiss()
        }
    }

    override fun showChangelog(state: ChangelogState) {
        val markdown = (state as? ChangelogState.Notes)?.markdown
        //in the place of the notes: a release can be published without them - v0.8.6.51 was
        val message = when {
            state == ChangelogState.NoRelease -> R.string.update_changelog_no_release
            state is ChangelogState.Notes && markdown.isNullOrBlank() -> R.string.update_changelog_empty
            else -> null
        }

        with(binding) {
            changelogView.visibleIf { !markdown.isNullOrBlank() }
            changelogView.text = MarkdownRenderer.render(markdown)

            changelogMessage.visibleIf { message != null }
            message?.let(changelogMessage::setText)

            changelogFailed.root.visibleIf { state == ChangelogState.Failed }

            val isLoading = state == ChangelogState.Loading
            changelogSkeleton.root.visibleIf { isLoading }
            if (isLoading) changelogSkeleton.root.startShimmer() else changelogSkeleton.root.stopShimmer()
        }
    }

    override fun getDialogLayout(): Int = R.layout.dialog_changelog
}
