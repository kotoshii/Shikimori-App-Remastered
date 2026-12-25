package com.gnoemes.shikimori.presentation.view.settings.fragments

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.fragment.app.Fragment
import com.gnoemes.shikimori.BuildConfig
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.data.repository.app.AppUpdateSource
import com.gnoemes.shikimori.databinding.FragmentSettingsInfoBinding
import com.gnoemes.shikimori.databinding.LayoutSettingsLinkBinding
import com.gnoemes.shikimori.entity.app.domain.Constants
import com.gnoemes.shikimori.presentation.view.base.fragment.ViewBindings
import com.gnoemes.shikimori.presentation.view.settings.SettingsPage
import com.gnoemes.shikimori.presentation.view.update.ChangelogDialog
import com.gnoemes.shikimori.utils.navigation.startOutsideActivity
import com.gnoemes.shikimori.utils.onClick
import com.gnoemes.shikimori.utils.toUri
import com.gnoemes.shikimori.utils.visibleIf
import dagger.android.support.AndroidSupportInjection
import javax.inject.Inject

/**
 * «Информация»: the installed version, a newer one when the last check found it, where to write about the app. A plain
 * `Fragment`: the page is one layout, not rows.
 */
class SettingsInfoFragment : Fragment(), SettingsPage {

    @Inject
    lateinit var appUpdateSource: AppUpdateSource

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
                BuildConfig.VERSION_NAME.replace(Regex("[^0-9.]"), ""), BuildConfig.VERSION_CODE)

        binding.githubLink.setUp(R.drawable.ic_github, R.string.settings_info_github,
                R.string.settings_info_github_summary, Constants.GITHUB_ISSUES_URL)
        binding.forumLink.setUp(R.drawable.ic_4pda, R.string.settings_info_forum,
                R.string.settings_info_forum_summary, Constants.FOUR_PDA_THEME_URL)
    }

    override fun onStart() {
        super.onStart()
        showUpdate()
    }

    private fun showUpdate() {
        val update = appUpdateSource.getAvailableUpdate()

        binding.updateBlock.visibleIf { update != null }
        if (update == null) return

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
