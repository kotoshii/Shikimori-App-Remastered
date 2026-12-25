package com.gnoemes.shikimori.presentation.view.settings

import android.os.Bundle
import androidx.core.view.forEach
import androidx.fragment.app.Fragment
import androidx.preference.Preference
import androidx.preference.PreferenceFragmentCompat
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.databinding.ActivitySettingsBinding
import com.gnoemes.shikimori.presentation.view.base.activity.MvpActivity
import com.gnoemes.shikimori.presentation.view.base.fragment.viewBinding
import com.gnoemes.shikimori.presentation.view.settings.fragments.SettingsFragment
import com.gnoemes.shikimori.utils.addBackButton
import com.gnoemes.shikimori.utils.setTheme
import com.google.android.material.appbar.AppBarLayout
import dagger.android.AndroidInjection
import dagger.android.AndroidInjector
import dagger.android.DispatchingAndroidInjector
import dagger.android.support.HasSupportFragmentInjector
import javax.inject.Inject

/** The settings: one toolbar over the pages, each a [SettingsPage] that says its own title and button. */
class SettingsActivity : MvpActivity(), PreferenceFragmentCompat.OnPreferenceStartFragmentCallback,
        HasSupportFragmentInjector {

    @Inject
    lateinit var fragmentInjector: DispatchingAndroidInjector<Fragment>

    override fun supportFragmentInjector(): AndroidInjector<Fragment> = fragmentInjector

    private val binding by viewBinding(R.layout.activity_settings, ActivitySettingsBinding::bind)

    private val page: SettingsPage?
        get() = supportFragmentManager.findFragmentById(R.id.fragment_container) as? SettingsPage

    override fun onCreate(savedInstanceState: Bundle?) {
        AndroidInjection.inject(this)
        setTheme()
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        binding.appBarLayout.toolbar.apply {
            addBackButton { onBackPressed() }
            inflateMenu(R.menu.menu_setting)
            setOnMenuItemClickListener { page?.onActionClick(); true }
            layoutParams = (layoutParams as AppBarLayout.LayoutParams).apply { scrollFlags = 0 }
        }

        //only on a fresh start: Android brings the pages back by itself, and a second first page would cover the one the
        //user was on. Not on the back stack, so back from it leaves the settings
        if (savedInstanceState == null) {
            supportFragmentManager
                    .beginTransaction()
                    .replace(R.id.fragment_container, SettingsFragment())
                    .commitNow()
        }

        supportFragmentManager.addOnBackStackChangedListener { showPage() }
        showPage()
    }

    override fun onPreferenceStartFragment(caller: PreferenceFragmentCompat?, pref: Preference?): Boolean {

        val fragment = supportFragmentManager.fragmentFactory.instantiate(
                classLoader,
                pref?.fragment!!)
                .apply { setTargetFragment(caller, 0) }

        supportFragmentManager
                .beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .addToBackStack(fragment::class.toString())
                .commit()

        return true
    }

    /** The title and the button of the page on screen. */
    private fun showPage() {
        val page = page ?: return

        binding.appBarLayout.toolbar.setTitle(page.title)
        binding.appBarLayout.toolbar.menu.forEach { it.isVisible = it.itemId == page.action }
    }
}
