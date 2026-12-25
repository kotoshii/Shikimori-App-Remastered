package com.gnoemes.shikimori.di.settings;

import com.gnoemes.shikimori.presentation.view.settings.fragments.BackupDialog;
import com.gnoemes.shikimori.presentation.view.settings.fragments.SettingsAppFragment;
import com.gnoemes.shikimori.presentation.view.settings.fragments.SettingsContentFragment;
import com.gnoemes.shikimori.presentation.view.settings.fragments.SettingsFragment;
import com.gnoemes.shikimori.presentation.view.settings.fragments.SettingsInfoFragment;
import com.gnoemes.shikimori.presentation.view.settings.fragments.SettingsListsFragment;
import com.gnoemes.shikimori.presentation.view.settings.fragments.SettingsPlayerFragment;
import com.gnoemes.shikimori.presentation.view.settings.fragments.SettingsThemeFragment;
import com.gnoemes.shikimori.presentation.view.settings.fragments.SettingsWatchFragment;
import com.gnoemes.shikimori.presentation.view.update.ChangelogDialog;

import dagger.Module;
import dagger.android.ContributesAndroidInjector;

/**
 * The settings pages, injected in {@code BaseSettingsFragment.onAttach}: every page that extends it
 * must be listed here, or opening it fails. «Информация», the backup dialog and the release
 * notes sheet inject themselves.
 */
@Module
public interface SettingsFragmentInjectionModule {

    @ContributesAndroidInjector
    SettingsFragment settingsFragmentInjector();

    @ContributesAndroidInjector
    SettingsAppFragment settingsAppFragmentInjector();

    @ContributesAndroidInjector
    SettingsContentFragment settingsContentFragmentInjector();

    @ContributesAndroidInjector
    SettingsListsFragment settingsListsFragmentInjector();

    @ContributesAndroidInjector
    SettingsWatchFragment settingsWatchFragmentInjector();

    @ContributesAndroidInjector
    SettingsPlayerFragment settingsPlayerFragmentInjector();

    @ContributesAndroidInjector
    SettingsThemeFragment settingsThemeFragmentInjector();

    @ContributesAndroidInjector
    SettingsInfoFragment settingsInfoFragmentInjector();

    @ContributesAndroidInjector
    BackupDialog backupDialogInjector();

    @ContributesAndroidInjector
    ChangelogDialog changelogDialogInjector();
}
