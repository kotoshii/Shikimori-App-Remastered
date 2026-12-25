package com.gnoemes.shikimori.presentation.view.settings.fragments

import android.content.Context
import android.content.SharedPreferences
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.View
import androidx.annotation.ArrayRes
import androidx.preference.PreferenceFragmentCompat
import com.afollestad.materialdialogs.list.ItemListener
import com.afollestad.materialdialogs.list.listItems
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.presentation.view.common.fragment.ChoiceDialog
import com.gnoemes.shikimori.presentation.view.common.widget.preferences.SettingSectionPreference
import com.gnoemes.shikimori.presentation.view.settings.SettingsPage
import com.gnoemes.shikimori.utils.colorAttr
import com.gnoemes.shikimori.utils.dp
import com.gnoemes.shikimori.utils.materialDialog
import com.gnoemes.shikimori.utils.preference
import com.gnoemes.shikimori.utils.prefs
import com.gnoemes.shikimori.utils.putString
import dagger.android.support.AndroidSupportInjection

/** A settings page made of rows. */
abstract class BaseSettingsFragment : PreferenceFragmentCompat(), SettingsPage, ChoiceDialog.ChoiceCallback {

    companion object {
        private const val CHOICES_TAG = "CHOICES_TAG"
    }

    //a field, since the preferences hold their listeners weakly
    private val changesListener = SharedPreferences.OnSharedPreferenceChangeListener { _, _ -> showRows() }

    //every page is listed in SettingsFragmentInjectionModule
    override fun onAttach(context: Context) {
        AndroidSupportInjection.inject(this)
        super.onAttach(context)
    }

    override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
        setPreferencesFromResource(preferenceScreen, rootKey)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        listView?.background = ColorDrawable(context?.colorAttr(R.attr.colorSurface)!!)

        setDivider(ColorDrawable(Color.TRANSPARENT))
        setDividerHeight(0)

        //a section's label has room of its own over it
        val startsWithSection = preferenceManager.preferenceScreen.getPreference(0) is SettingSectionPreference
        listView?.setPadding(0, if (startsWithSection) 0 else view.dp(8), 0, view.dp(8))
    }

    override fun onStart() {
        super.onStart()
        prefs().registerOnSharedPreferenceChangeListener(changesListener)
        showRows()
    }

    override fun onStop() {
        prefs().unregisterOnSharedPreferenceChangeListener(changesListener)
        super.onStop()
    }

    /**
     * Shows what the rows cannot show by themselves: why a row cannot be used, the value a row without a switch has.
     * Always from what is saved; called when the page comes on screen and after every change of the settings.
     */
    protected open fun showRows() = Unit

    /**
     * The "pick one" sheet of the row [key], under the row's name. A choice's key is the value to save: the sheet's
     * answer goes into the settings as it is.
     */
    protected fun showChoices(key: String, choices: List<ChoiceDialog.Choice>) {
        ChoiceDialog.newInstance(key, preference(key)!!.title.toString(), choices)
                .show(childFragmentManager, CHOICES_TAG)
    }

    override fun onChoiceClicked(requestKey: String, key: String) = prefs().putString(requestKey, key)

    protected fun showListDialog(@ArrayRes items: Int, listener: ItemListener): Boolean {
        context!!.materialDialog().show {
            listItems(items, selection = listener)
        }
        return true
    }

    abstract val preferenceScreen : Int
}
