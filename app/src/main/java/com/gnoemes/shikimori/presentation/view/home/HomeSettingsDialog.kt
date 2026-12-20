package com.gnoemes.shikimori.presentation.view.home

import android.content.Context
import android.os.Bundle
import android.view.View
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.databinding.DialogHomeSettingsBinding
import com.gnoemes.shikimori.entity.home.domain.HomeAutoRefresh
import com.gnoemes.shikimori.entity.home.domain.HomeSettings
import com.gnoemes.shikimori.presentation.view.base.fragment.BaseBottomSheetDialogFragment
import com.gnoemes.shikimori.utils.addBackButton
import com.gnoemes.shikimori.utils.dimenAttr
import com.gnoemes.shikimori.utils.setUp
import com.gnoemes.shikimori.utils.setUsable
import com.gnoemes.shikimori.utils.withArgs

/**
 * «Настройки главной»: whether the page loads again by itself and how old it can be before that, and whether «Обновления аниме» has the new
 * episodes too. Works as the catalog's «Отображение»: each change goes to the page at once ([Callback]), and the sheet keeps
 * its own settings through a rotation.
 */
class HomeSettingsDialog : BaseBottomSheetDialogFragment() {

    companion object {
        private const val SETTINGS_KEY = "SETTINGS_KEY"

        fun newInstance(settings: HomeSettings) = HomeSettingsDialog().withArgs {
            putParcelable(SETTINGS_KEY, settings)
        }
    }

    private val binding by viewBinding(DialogHomeSettingsBinding::bind)

    private lateinit var settings: HomeSettings

    private val refreshButtons
        get() = listOf(
                HomeAutoRefresh.HOUR_1 to binding.hour1,
                HomeAutoRefresh.HOURS_3 to binding.hours3,
                HomeAutoRefresh.HOURS_8 to binding.hours8,
                HomeAutoRefresh.DAY_1 to binding.day1
        )

    //a short sheet: as tall as its content, and no taller than the screen
    override fun onAttach(context: Context) {
        super.onAttach(context)
        peekHeight = context.dimenAttr(android.R.attr.actionBarSize)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        settings = savedInstanceState?.getParcelable(SETTINGS_KEY)
                ?: arguments?.getParcelable(SETTINGS_KEY)
                ?: HomeSettings()

        with(wrapper.toolbar) {
            setTitle(R.string.home_settings)
            addBackButton(R.drawable.ic_close) { dismiss() }
        }

        binding.refreshRow.setUp(R.string.home_settings_refresh, refreshHint(), settings.isAutoRefreshOn) {
            change(settings.copy(isAutoRefreshOn = it))
            showAutoRefresh()
        }
        showAutoRefresh()
        //a checkable button turns itself off when tapped again: one of them is always on
        refreshButtons.forEach { (autoRefresh, button) ->
            button.setOnClickListener {
                change(settings.copy(autoRefresh = autoRefresh))
                showAutoRefresh()
            }
        }
        binding.episodesRow.setUp(R.string.home_episodes, getString(R.string.home_episodes_summary), settings.showEpisodes) {
            change(settings.copy(showEpisodes = it))
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        if (::settings.isInitialized) outState.putParcelable(SETTINGS_KEY, settings)
    }

    private fun showAutoRefresh() {
        refreshButtons.forEach { (autoRefresh, button) ->
            button.isChecked = autoRefresh == settings.autoRefresh
            button.setUsable(settings.isAutoRefreshOn)
        }
        binding.refreshRow.rowSummary.text = refreshHint()
    }

    private fun refreshHint(): String {
        if (!settings.isAutoRefreshOn) return getString(R.string.home_settings_manual_hint)
        val period = when (settings.autoRefresh) {
            HomeAutoRefresh.HOUR_1 -> R.string.home_settings_period_hour_1
            HomeAutoRefresh.HOURS_3 -> R.string.home_settings_period_hours_3
            HomeAutoRefresh.HOURS_8 -> R.string.home_settings_period_hours_8
            HomeAutoRefresh.DAY_1 -> R.string.home_settings_period_day_1
        }
        return getString(R.string.home_settings_refresh_hint, getString(period))
    }

    //a tap on the time that is chosen already is no change
    private fun change(newSettings: HomeSettings) {
        if (newSettings == settings) return
        settings = newSettings
        (parentFragment as? Callback)?.onHomeSettingsChanged(newSettings)
    }

    override fun getDialogLayout(): Int = R.layout.dialog_home_settings

    interface Callback {
        fun onHomeSettingsChanged(settings: HomeSettings)
    }
}
