package com.gnoemes.shikimori.presentation.view.settings.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.updatePadding
import androidx.fragment.app.Fragment
import androidx.transition.Fade
import androidx.transition.TransitionManager
import com.afollestad.materialdialogs.datetime.timePicker
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.databinding.FragmentSettingsThemeBinding
import com.gnoemes.shikimori.databinding.LayoutFieldSelectBinding
import com.gnoemes.shikimori.entity.app.domain.AscentTheme
import com.gnoemes.shikimori.entity.app.domain.Theme
import com.gnoemes.shikimori.entity.app.domain.ThemeSettings
import com.gnoemes.shikimori.presentation.view.base.fragment.ViewBindings
import com.gnoemes.shikimori.presentation.view.settings.SettingsPage
import com.gnoemes.shikimori.utils.activeTheme
import com.gnoemes.shikimori.utils.cancelButton
import com.gnoemes.shikimori.utils.dp
import com.gnoemes.shikimori.utils.gone
import com.gnoemes.shikimori.utils.materialDialog
import com.gnoemes.shikimori.utils.onClick
import com.gnoemes.shikimori.utils.saveThemeSettings
import com.gnoemes.shikimori.utils.setUp
import com.gnoemes.shikimori.utils.setUsable
import com.gnoemes.shikimori.utils.themeSettings
import com.gnoemes.shikimori.utils.visibleIf
import org.joda.time.LocalTime
import java.util.Calendar

/**
 * «Оформление»: the theme, the night theme, the accent. Each choice is saved and seen at once: the open screens, this one
 * too, are made again in the new look (BaseThemedActivity). Not a page of preferences, as «Информация» is not: its
 * controls are not rows.
 */
class SettingsThemeFragment : Fragment(), SettingsPage {

    companion object {
        private const val CHOSEN = "CHOSEN"
        private const val TIME_FORMAT = "HH:mm"
    }

    private val bindings = ViewBindings { view }
    private val binding by bindings.of(FragmentSettingsThemeBinding::bind)

    /**
     * The settings in use. In the page's saved state for the night theme that is turned off: the settings do not keep which
     * one it was, and turned on again it is the same one while the page is open.
     */
    private lateinit var chosen: ThemeSettings

    private val themeViews
        get() = mapOf(
                Theme.DEFAULT to binding.defaultThemeView,
                Theme.DARK to binding.darkThemeView,
                Theme.AMOLED to binding.amoledThemeView)

    private val nightViews
        get() = mapOf(
                Theme.DARK to binding.nightDarkView,
                Theme.AMOLED to binding.nightAmoledView)

    private val accentViews
        get() = mapOf(
                AscentTheme.RED to binding.redView,
                AscentTheme.ORANGE to binding.orangeView,
                AscentTheme.YELLOW to binding.yellowView,
                AscentTheme.GREEN to binding.greenView,
                AscentTheme.CYAN to binding.cyanView,
                AscentTheme.BLUE to binding.blueView,
                AscentTheme.PURPLE to binding.purpleView)

    override val title: Int
        get() = R.string.settings_theme

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        chosen = savedInstanceState?.getParcelable(CHOSEN) ?: requireContext().themeSettings
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putParcelable(CHOSEN, chosen)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? =
            inflater.inflate(R.layout.fragment_settings_theme, container, false)

    override fun onDestroyView() {
        super.onDestroyView()
        bindings.clear()
    }

    //the choices take plain listeners, not onClick: it drops a second tap that comes soon after the first, and a circle
    //has changed its own look by then
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.themeSection.title.setText(R.string.settings_theme_section)
        binding.themeSection.sectionLine.gone()
        themeViews.forEach { (theme, themeView) -> themeView.setOnClickListener { change(chosen.withTheme(theme)) } }

        binding.nightRow.setUp(R.string.settings_theme_night, "", chosen.isNightOn) { isOn ->
            TransitionManager.beginDelayedTransition(binding.content, Fade(Fade.IN))
            change(chosen.withNight(isOn))
        }
        nightViews.forEach { (theme, chip) -> chip.setOnClickListener { change(chosen.copy(nightPick = theme)) } }
        binding.nightStartField.setUp(R.string.settings_theme_night_start) {
            pickTime(chosen.nightStart) { change(chosen.copy(nightStart = it)) }
        }
        binding.nightEndField.setUp(R.string.settings_theme_night_end) {
            pickTime(chosen.nightEnd) { change(chosen.copy(nightEnd = it)) }
        }

        binding.accentSection.title.setText(R.string.settings_theme_accent)
        accentViews.forEach { (accent, circle) -> circle.setOnClickListener { change(chosen.copy(accent = accent)) } }

        show()
    }

    private fun LayoutFieldSelectBinding.setUp(label: Int, onTap: () -> Unit) {
        selectLabel.setText(label)
        //the section under the fields has 8 dp of its own over its line
        root.updatePadding(bottom = root.dp(8))
        root.onClick { onTap() }
    }

    private fun change(settings: ThemeSettings) {
        chosen = settings
        requireContext().saveThemeSettings(settings)
        show()
    }

    private fun show() {
        themeViews.forEach { (theme, themeView) -> themeView.isSelected = theme == chosen.theme }
        //in the night theme's hours a tap on a theme changes nothing on screen
        binding.nightNote.visibleIf { requireContext().activeTheme != chosen.theme }
        binding.nightNote.text = getString(R.string.settings_theme_night_now, chosen.nightEnd.toString(TIME_FORMAT))

        binding.nightRow.rowSummary.setText(
                if (chosen.isNightOn) R.string.settings_theme_night_on else R.string.settings_theme_night_off)
        nightViews.forEach { (theme, chip) ->
            chip.isSelected = theme == chosen.nightTheme
            //the night theme cannot be the main one
            chip.setUsable(theme != chosen.theme)
        }
        binding.nightStartField.selectBox.text = chosen.nightStart.toString(TIME_FORMAT)
        binding.nightEndField.selectBox.text = chosen.nightEnd.toString(TIME_FORMAT)
        binding.nightOptions.visibleIf { chosen.isNightOn }

        accentViews.forEach { (accent, circle) -> circle.isChecked = accent == chosen.accent }
    }

    private fun pickTime(current: LocalTime, onPicked: (LocalTime) -> Unit) {
        val shown = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, current.hourOfDay)
            set(Calendar.MINUTE, current.minuteOfHour)
        }
        requireContext().materialDialog().show {
            timePicker(currentTime = shown) { _, picked ->
                onPicked(LocalTime(picked.get(Calendar.HOUR_OF_DAY), picked.get(Calendar.MINUTE)))
            }
            //after timePicker, which sets the system's cancel
            cancelButton()
        }
    }
}
