package com.gnoemes.shikimori.presentation.view.settings

import androidx.annotation.IdRes
import androidx.annotation.StringRes

/**
 * A page of the settings: what the toolbar shows while the page is on screen. [SettingsActivity] reads it from the page.
 * A page never calls the activity: when Android restores the pages, they are made before the activity has its toolbar
 * (BUGS #98).
 *
 * The pages are named only in the preference screens' xml, which R8 does not read, so `proguard-rules.pro` keeps every
 * class with this interface.
 */
interface SettingsPage {

    @get:StringRes
    val title: Int

    /** The page's button in the toolbar, an item of `menu_setting`; null for none. */
    @get:IdRes
    val action: Int?
        get() = null

    fun onActionClick() = Unit
}
