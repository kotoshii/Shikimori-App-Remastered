package com.gnoemes.shikimori.utils

import android.annotation.SuppressLint
import android.content.Context
import android.content.res.ColorStateList
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.annotation.AttrRes
import androidx.annotation.ColorInt
import androidx.annotation.ColorRes
import androidx.annotation.DimenRes
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.appcompat.view.menu.MenuBuilder
import androidx.appcompat.widget.SearchView
import androidx.appcompat.widget.Toolbar
import androidx.coordinatorlayout.widget.CoordinatorLayout
import androidx.core.graphics.ColorUtils
import androidx.core.view.iterator
import androidx.fragment.app.Fragment
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.databinding.ItemActionTileBinding
import com.gnoemes.shikimori.databinding.LayoutSwitchRowBinding
import com.gnoemes.shikimori.entity.app.domain.Constants
import com.gnoemes.shikimori.utils.widgets.DebouncedOnClickListener
import com.gnoemes.shikimori.utils.widgets.DebouncedOnMenuClickListener
import com.gnoemes.shikimori.utils.widgets.OverlapHeaderScrollingBehavior
import com.google.android.material.chip.Chip
import com.google.android.material.snackbar.Snackbar
import com.willy.ratingbar.BaseRatingBar
import java.util.Locale

fun View.visible() {
    visibility = View.VISIBLE
}

fun View.gone() {
    visibility = View.GONE
}

fun View.isVisible(): Boolean = visibility == View.VISIBLE

inline fun View.visibleIf(block: () -> Boolean) {
    if (block()) visible() else gone()
}

/**
 * A control that cannot be used now stays in its place, greyed out, rather than going away. Half faded, so
 * it still reads: at 30% its text was barely visible and an outlined button lost its border (the user,
 * 2026-11-14).
 */
fun View.setUsable(usable: Boolean) {
    isEnabled = usable
    alpha = if (usable) 1f else 0.5f
}

/**
 * The tap on a chip with a ↗ at its end (SiteChipStyle, ExternalChipStyle): the ↗ is the chip's close icon, which has a
 * listener of its own. After the chip has its text.
 */
fun Chip.onSiteClick(action: () -> Unit) {
    onClick { action() }
    setOnCloseIconClickListener { performClick() }
    //TalkBack reads the close icon as «Remove …» otherwise
    closeIconContentDescription = text
}

/** The design system's `tone`, for a ToneChipStyle chip: the text in the colour, the ring and the fill in its shades. */
fun Chip.setTone(@ColorInt tone: Int) {
    fun shade(opacity: Float) = ColorStateList.valueOf(ColorUtils.setAlphaComponent(tone, (opacity * 255).toInt()))
    setTextColor(tone)
    chipStrokeColor = shade(0.45f)
    chipBackgroundColor = shade(0.1f)
    rippleColor = shade(0.25f)
}

inline fun View.onClick(mills: Long = Constants.DEFAULT_DEBOUNCE_INTERVAL, crossinline l: (v: View) -> Unit) {
    setOnClickListener(object : DebouncedOnClickListener(mills) {
        override fun onDebouncedClick(v: View?) {
            if (v != null) l.invoke(v)
        }
    })
}

/**
 * A long press that ends the press as it fires. A Material chip builds a new ripple background whenever its
 * size changes (an icon shown or hidden: `Chip.onChipDrawableSizeChange`), and a chip redrawn by its own long
 * press, with the finger still down, played its ripple again (P10-T4 Test 38).
 */
inline fun View.onLongPress(crossinline action: () -> Unit) {
    setOnLongClickListener {
        it.isPressed = false
        action()
        true
    }
}

inline fun Toolbar.onMenuClick(mills: Long = Constants.DEFAULT_DEBOUNCE_INTERVAL, crossinline l: (item: MenuItem?) -> Boolean) {
    setOnMenuItemClickListener(object : DebouncedOnMenuClickListener(mills) {
        override fun onDebouncedClick(v: MenuItem?): Boolean = l.invoke(v)
    })
}

fun SwipeRefreshLayout.showRefresh() {
    isRefreshing = true
}

fun SwipeRefreshLayout.hideRefresh() {
    isRefreshing = false
}

fun ImageView.tint(@ColorInt colorInt: Int) = setColorFilter(colorInt)

fun ImageView.hasImage() = drawable != null

fun Toolbar.menuVisibleIf(block: () -> Boolean) {
    if (block.invoke()) showMenu()
    else hideMenu()
}

fun Toolbar.hideMenu() {
    this.menu?.iterator()?.forEach { menuItem -> menuItem.isVisible = false }
}

fun Toolbar.showMenu() {
    this.menu?.iterator()?.forEach { menuItem -> menuItem.isVisible = true }
}

/**
 * Every ⋮ option has an icon (SPEC.md §5.5 `Menu`), given in the menu XML with its tint. A row of the ⋮
 * popup draws its item's icon only when the menu asks for optional icons (appcompat's
 * `MenuItemImpl.shouldShowIcon`), which is off by default. Call it after each `inflateMenu` whose menu has
 * ⋮ options. `MenuBuilder` is marked for appcompat's own use (a lint error, not a build one), so the one
 * call to it lives here.
 */
@SuppressLint("RestrictedApi")
fun Toolbar.showMenuIcons() {
    (menu as? MenuBuilder)?.setOptionalIconsVisible(true)
}

/**
 * A number at the toolbar's end, such as how many clubs: one menu item, its title replaced each time.
 * Each screen added another item on every load, so a refresh piled them up (BUGS #45).
 * An empty list shows no number (SPEC §5.5 `Toolbar`): a count of 0 removes it. The screens send the
 * count only with loaded data, so there is none while the first load runs or after it failed.
 */
fun Toolbar.showCount(count: Int) {
    if (count <= 0) {
        menu.removeItem(R.id.item_count)
        return
    }
    if (menu.findItem(R.id.item_count) == null) inflateMenu(R.menu.menu_count)
    menu.findItem(R.id.item_count)?.title = count.toString()
}

/**
 * The app's look for a search field in a toolbar: no gap before the text, the hint in the faint
 * text colour and, with [closeButton], a padded close button in the toolbar's text colour.
 */
fun SearchView.applyAppStyle(startPaddingDp: Int = 0, closeButton: Boolean = true) {
    findViewById<SearchView.SearchAutoComplete>(R.id.search_src_text)?.apply {
        setPadding(context.dp(startPaddingDp), 0, context.dp(8), 0)
        setHintTextColor(context.colorStateList(context.attr(R.attr.colorOnPrimarySecondary).resourceId))
    }
    findViewById<LinearLayout>(R.id.search_edit_frame)?.apply {
        layoutParams = (layoutParams as? LinearLayout.LayoutParams)?.apply {
            marginStart = 0
            leftMargin = 0
        }
    }
    if (closeButton) {
        findViewById<ImageView>(R.id.search_close_btn)?.apply {
            setPadding(context.dp(12), 0, context.dp(12), 0)
            tint(context.colorAttr(R.attr.colorOnPrimary))
        }
    }
}

/**
 * The field of a `TypedSearch`: the app's look, and its text for the presenter. The keyboard goes with its own search key, as
 * [screen]'s other fields do it.
 */
fun SearchView.setUpTypedSearch(screen: Fragment, onTextChanged: (String) -> Unit, onSubmitted: (String?) -> Unit) {
    setOnQueryTextListener(object : SearchView.OnQueryTextListener {
        override fun onQueryTextSubmit(query: String?): Boolean {
            onSubmitted(query)
            screen.hideSoftInput()
            return true
        }

        override fun onQueryTextChange(newText: String?): Boolean {
            onTextChanged(newText.orEmpty())
            return true
        }
    })
    applyAppStyle()
}

/**
 * The text a `TypedSearch` sends back with every change of the field: set only when it differs, as setting the field's own
 * text again moves the cursor to the end.
 */
fun SearchView.showTypedText(text: String) {
    if (query.toString() != text) setQuery(text, false)
}

/**
 * A list under a floating search bar (layout_floating_search_bar): it lies behind the bar, and a pull's circle starts there
 * too and stops below it. The list's own top padding or spacing keeps its first row clear of the bar.
 */
fun SwipeRefreshLayout.placeUnderSearchBar() {
    layoutParams = (layoutParams as? CoordinatorLayout.LayoutParams)?.apply { behavior = OverlapHeaderScrollingBehavior() }
    setProgressViewOffset(false, context.dp(24), context.dp(96))
}


fun Snackbar.floatingStyle(context: Context, @DimenRes margins: Int = R.dimen.snackbar_margin, @DrawableRes background: Int = R.drawable.bg_snackbar): Snackbar {
    val params = this.view.layoutParams as ViewGroup.MarginLayoutParams
    val margin = context.dimen(margins).toInt()
    params.setMargins(margin, margin, margin, margin)
    this.view.findViewById<Button>(R.id.snackbar_action)?.run {
        isAllCaps = false
        letterSpacing = 0.03f
    }
    this.view.findViewById<TextView>(R.id.snackbar_text)?.setTextColor(context.color(R.color.player_controls))
    this.view.layoutParams = params
    this.view.background = context.drawable(background)
    return this
}

/** A message with «Отменить», for a list entry's change that waits before it is sent (`PendingRateChanges`). */
fun View.showUndoMessage(message: String, onUndo: () -> Unit) {
    Snackbar.make(this, message, Snackbar.LENGTH_LONG)
            .floatingStyle(context)
            .setActionTextColor(context.colorAttr(R.attr.colorSecondary))
            .setAction(R.string.common_cancel_variant) { onUndo() }
            .show()
}

fun View.dp(dp: Int): Int = context.dp(dp)

@ColorInt
fun View.color(@ColorRes colorRes: Int): Int = context.color(colorRes)

/** The pictures of a bar with `ScoreStarsStyle`: its style cannot give them the theme's colours. */
fun BaseRatingBar.setUpScoreStars() {
    fun star(@AttrRes color: Int) = context.drawable(R.drawable.ic_small_star_filled)?.apply { tint(context.colorAttr(color)) }
    setEmptyDrawable(star(R.attr.colorTrack))
    setFilledDrawable(star(R.attr.colorSecondary))
}

/**
 * Hides the keyboard when it types into this fragment. Found by the fragment's own view, so a screen
 * and a bottom sheet work alike: a sheet is a window of its own, and the activity's focus is not in it
 * (BUGS #27).
 *
 * The field it typed into lets go of the focus too. Left focused, AppCompat's search field asks for the
 * keyboard again whenever its window gets the focus back: a sheet closing, a rotation - after a search
 * was sent or a sheet opened, the keyboard came back (P10-T2 Q13).
 */
fun Fragment.hideSoftInput() {
    val root = view ?: return
    root.findFocus()?.clearFocus()
    val window = root.windowToken ?: return
    context?.inputMethodManager()?.hideSoftInputFromWindow(window, 0)
}

/** A tile of a grid; [opensSite]: with the mark of a page of the site. */
fun ItemActionTileBinding.setUp(@DrawableRes icon: Int, @StringRes label: Int, opensSite: Boolean) {
    tileIconView.setImageResource(icon)
    tileLabelView.setText(label)
    //the labels are Russian on a phone in any language: a word too long for its line is broken by these rules
    tileLabelView.textLocale = Locale("ru")
    tileSiteView.visibleIf { opensSite }
}

/**
 * A settings sheet's switch row (layout_switch_row). Its value first, then the listener: setting the value would report it
 * as a change.
 */
fun LayoutSwitchRowBinding.setUp(@StringRes title: Int, summary: String, isChecked: Boolean, onChange: (Boolean) -> Unit) {
    rowTitle.setText(title)
    rowSummary.text = summary
    rowSwitch.isChecked = isChecked
    rowSwitch.setOnCheckedChangeListener { _, checked -> onChange(checked) }
    root.setOnClickListener { rowSwitch.toggle() }
}
