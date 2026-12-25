package com.gnoemes.shikimori.presentation.view.settings.fragments

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.arellomobile.mvp.presenter.InjectPresenter
import com.arellomobile.mvp.presenter.ProvidePresenter
import com.gnoemes.shikimori.BuildConfig
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.databinding.FragmentSettingsInfoBinding
import com.gnoemes.shikimori.databinding.LayoutSettingsLinkBinding
import com.gnoemes.shikimori.entity.app.domain.AppUpdate
import com.gnoemes.shikimori.entity.app.domain.Constants
import com.gnoemes.shikimori.entity.app.presentation.UpdateCheckState
import com.gnoemes.shikimori.presentation.presenter.settings.SettingsInfoPresenter
import com.gnoemes.shikimori.presentation.view.base.fragment.MvpFragment
import com.gnoemes.shikimori.presentation.view.base.fragment.ViewBindings
import com.gnoemes.shikimori.presentation.view.settings.SettingsInfoView
import com.gnoemes.shikimori.presentation.view.settings.SettingsPage
import com.gnoemes.shikimori.presentation.view.update.ChangelogDialog
import com.gnoemes.shikimori.utils.installedVersion
import com.gnoemes.shikimori.utils.navigation.startOutsideActivity
import com.gnoemes.shikimori.utils.onClick
import com.gnoemes.shikimori.utils.toUri
import com.gnoemes.shikimori.utils.visibleIf
import dagger.android.support.AndroidSupportInjection
import javax.inject.Inject
import javax.inject.Provider

/**
 * «Информация»: the installed version, the check for a newer one, the installed one's release notes, where to write
 * about the app. Not a page of preferences, as the others are: it is one layout, not rows.
 */
class SettingsInfoFragment : MvpFragment(), SettingsInfoView, SettingsPage {

    @Inject
    lateinit var presenterProvider: Provider<SettingsInfoPresenter>

    @InjectPresenter
    lateinit var presenter: SettingsInfoPresenter

    @ProvidePresenter
    fun providePresenter(): SettingsInfoPresenter = presenterProvider.get()

    private val bindings = ViewBindings { view }
    private val binding by bindings.of(FragmentSettingsInfoBinding::bind)

    override val title: Int
        get() = R.string.settings_info

    override fun onAttach(context: Context) {
        AndroidSupportInjection.inject(this)
        super.onAttach(context)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? =
            inflater.inflate(R.layout.fragment_settings_info, container, false)

    override fun onDestroyView() {
        super.onDestroyView()
        bindings.clear()
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        //the build number tells apart test builds of one version: every release build raises it
        binding.versionView.text = getString(R.string.settings_info_version,
                installedVersion, BuildConfig.VERSION_CODE)

        binding.checkButton.onClick { presenter.onCheckClicked() }

        binding.notesNameView.text = getString(R.string.update_changelog_title, installedVersion)
        binding.notesRow.onClick {
            ChangelogDialog.newInstanceForInstalled().show(childFragmentManager, ChangelogDialog.TAG)
        }

        binding.githubLink.setUp(R.drawable.ic_github, R.string.settings_info_github,
                R.string.settings_info_github_summary, Constants.GITHUB_ISSUES_URL)
        binding.forumLink.setUp(R.drawable.ic_4pda, R.string.settings_info_forum,
                R.string.settings_info_forum_summary, Constants.FOUR_PDA_THEME_URL)
    }

    override fun showUpdateState(state: UpdateCheckState) {
        val update = (state as? UpdateCheckState.Available)?.update
        val isChecking = state == UpdateCheckState.Checking

        binding.updateButton.visibleIf { update != null }
        update?.let(::setUpUpdateButton)

        binding.checkButton.visibleIf { update == null }
        binding.checkButton.isEnabled = !isChecking
        binding.checkButton.setText(if (isChecking) R.string.update_checking else R.string.update_check)

        //an empty line keeps its height, so nothing under it moves
        binding.updateLineView.text = when (state) {
            is UpdateCheckState.Available -> getString(R.string.update_new_version)
            UpdateCheckState.Latest -> getString(R.string.update_latest)
            UpdateCheckState.Failed -> getString(R.string.update_check_failed)
            UpdateCheckState.Unknown, UpdateCheckState.Checking -> ""
        }
    }

    private fun setUpUpdateButton(update: AppUpdate) {
        binding.updateButton.text = getString(R.string.update_to_version, update.version)
        binding.updateButton.onClick { ChangelogDialog.newInstance(update).show(childFragmentManager, ChangelogDialog.TAG) }
    }

    private fun LayoutSettingsLinkBinding.setUp(@DrawableRes icon: Int, @StringRes name: Int, @StringRes summary: Int, url: String) {
        linkIconView.setImageResource(icon)
        linkNameView.setText(name)
        linkSummaryView.setText(summary)
        root.onClick { it.context.startOutsideActivity(Intent(Intent.ACTION_VIEW, url.toUri())) }
    }
}
