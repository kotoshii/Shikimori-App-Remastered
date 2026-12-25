package com.gnoemes.shikimori.presentation.view.settings.fragments

import android.os.Bundle
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.data.local.preference.SettingsSource
import com.gnoemes.shikimori.data.repository.series.smotretanime.Anime365TokenSource
import com.gnoemes.shikimori.entity.app.domain.SettingsExtras
import com.gnoemes.shikimori.entity.series.domain.TranslationType
import com.gnoemes.shikimori.presentation.view.auth.AuthActivity
import com.gnoemes.shikimori.presentation.view.common.fragment.ChoiceDialog
import com.gnoemes.shikimori.presentation.view.common.widget.preferences.SettingAnime365Preference
import com.gnoemes.shikimori.utils.cancelButton
import com.gnoemes.shikimori.utils.labelRes
import com.gnoemes.shikimori.utils.materialDialog
import com.gnoemes.shikimori.utils.preference
import javax.inject.Inject

/** «Онлайн-просмотр»: which translations are shown and which open first, the Anime 365 login. */
class SettingsWatchFragment : BaseSettingsFragment() {

    companion object {
        //the card's key in preferences_watch.xml
        private const val ANIME_365_CARD = "anime_365_card"
    }

    @Inject
    lateinit var settingsSource: SettingsSource

    @Inject
    lateinit var anime365TokenSource: Anime365TokenSource

    override val title: Int
        get() = R.string.settings_watch

    override val preferenceScreen: Int
        get() = R.xml.preferences_watch

    private val anime365Card: SettingAnime365Preference
        get() = preference(ANIME_365_CARD) as SettingAnime365Preference

    override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
        super.onCreatePreferences(savedInstanceState, rootKey)

        preference(SettingsExtras.TRANSLATION_TYPE)?.setOnPreferenceClickListener {
            showTranslationTypes(it.key)
            true
        }

        with(anime365Card) {
            onSignInClick = { startActivity(AuthActivity.anime365Auth(context)) }
            onSignOutClick = { confirmSignOut() }
        }
    }

    override fun showRows() {
        preference(SettingsExtras.TRANSLATION_TYPE)?.summary = label(settingsSource.translationType)
        anime365Card.isSignedIn = !anime365TokenSource.getToken().isNullOrBlank()
    }

    private fun showTranslationTypes(key: String) =
            showChoices(key, listOf(TranslationType.VOICE_RU, TranslationType.SUB_RU, TranslationType.RAW)
                    .map { ChoiceDialog.Choice(it.type!!, label(it)!!, it == settingsSource.translationType) })

    private fun label(type: TranslationType): String? = type.labelRes?.let { getString(it) }

    private fun confirmSignOut() {
        context!!.materialDialog().show {
            title(R.string.settings_anime_365_sign_out_title)
            message(R.string.settings_anime_365_sign_out_message)
            positiveButton(R.string.user_sign_out) {
                anime365TokenSource.clearToken()
                //the login is not kept with the settings, so their listener does not hear of it
                showRows()
            }
            cancelButton()
        }
    }
}
