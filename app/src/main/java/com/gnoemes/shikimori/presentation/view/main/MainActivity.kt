package com.gnoemes.shikimori.presentation.view.main

import android.content.Context
import android.content.Intent
import android.graphics.Rect
import android.os.Bundle
import android.os.Handler
import android.util.Log
import android.view.ViewGroup
import android.view.ViewTreeObserver
import android.view.WindowManager
import android.widget.Toast
import androidx.core.view.updateLayoutParams
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentTransaction
import com.arellomobile.mvp.presenter.InjectPresenter
import com.arellomobile.mvp.presenter.ProvidePresenter
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.databinding.ActivityMainBinding
import com.gnoemes.shikimori.data.repository.app.AppUpdateSource
import com.gnoemes.shikimori.entity.app.domain.Constants
import com.gnoemes.shikimori.entity.app.domain.Theme
import com.gnoemes.shikimori.entity.main.BottomScreens
import com.gnoemes.shikimori.presentation.view.update.ChangelogDialog
import com.gnoemes.shikimori.presentation.presenter.main.MainPresenter
import com.gnoemes.shikimori.presentation.view.base.activity.BaseActivity
import com.gnoemes.shikimori.presentation.view.base.fragment.RouterProvider
import com.gnoemes.shikimori.presentation.view.base.fragment.TabContainer
import com.gnoemes.shikimori.presentation.view.bottom.BottomTabContainer
import com.gnoemes.shikimori.utils.*
import com.gnoemes.shikimori.utils.navigation.SupportAppNavigator
import com.gnoemes.shikimori.utils.navigation.startOutsideActivity
import ru.terrakok.cicerone.Navigator
import ru.terrakok.cicerone.NavigatorHolder
import ru.terrakok.cicerone.Router
import ru.terrakok.cicerone.commands.Command
import ru.terrakok.cicerone.commands.Replace
import javax.inject.Inject

class MainActivity : BaseActivity<MainPresenter, MainView>(), MainView, RouterProvider, KeyboardHost {

    companion object {
        /** Set by the "Изменения" action of the update notification. */
        const val EXTRA_SHOW_CHANGELOG = "EXTRA_SHOW_CHANGELOG"

        //the part of the screen's height the window loses to an open keyboard at least; the navigation bar is less
        //than a tenth, a keyboard about a third or more (inferred)
        private const val KEYBOARD_SHARE = 0.15
    }

    @InjectPresenter
    lateinit var mainPresenter: MainPresenter

    @ProvidePresenter
    fun providePresenter(): MainPresenter = presenterProvider.get().apply { isRestored = restoring }

    //this screen comes from saved state - after a rotation, or after Android killed the app in the
    //background. Read when the presenter is made, which after a rotation it is not
    private var restoring = false

    @Inject
    lateinit var localNavigatorHolder: NavigatorHolder

    @Inject
    lateinit var appUpdateSource: AppUpdateSource

    private val tabs = arrayOf(
            Tab(R.id.tab_rates, BottomScreens.RATES),
            Tab(R.id.tab_calendar, BottomScreens.CALENDAR),
            Tab(R.id.tab_search, BottomScreens.SEARCH),
            Tab(R.id.tab_main, BottomScreens.MAIN),
            Tab(R.id.tab_more, BottomScreens.MORE)
    )

    private val binding by viewBinding(ActivityMainBinding::bind)

    override fun onCreate(savedInstanceState: Bundle?) {
        restoring = savedInstanceState != null
        super.onCreate(savedInstanceState)
        initBottomNav()
        initContainer()
        showChangelogIfRequested()
    }

    override fun onResume() {
        super.onResume()
        //Android 13+'s notification permission dialog is an activity over this one: the update notification
        //posted while it asked was dropped, so post it again once it closes with notifications allowed
        appUpdateSource.notifyIfMissed()
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        //the notification reuses this activity rather than stacking a second copy of the app
        setIntent(intent)
        showChangelogIfRequested()
    }

    private fun initBottomNav() {
        binding.bottomNav.root.setOnNavigationItemSelectedListener { item ->
            val tab = tabs.find { it.id == item.itemId }!!
            presenter.onTabItemSelected(tab.screenKey)
            true
        }
        binding.bottomNav.root.setOnNavigationItemReselectedListener { item ->
            val tab = tabs.find { it.id == item.itemId }!!
            presenter.onTabItemReselected(tab.screenKey)
        }

        binding.bottomNav.navbarDivider.visibleIf { activeTheme != Theme.AMOLED }
    }

    private fun initContainer() {
        val fm = fragmentManager
        val ta = fm.beginTransaction()
        tabs.forEach { tab ->
            var fragment: Fragment? = fm.findFragmentByTag(tab.screenKey)
            if (fragment == null) {
                fragment = BottomTabContainer.newInstance()
                ta.add(R.id.activity_container, fragment, tab.screenKey)
                        .detach(fragment)
                        .commitNow()
            }
        }
        ta.commitNow()
    }

    private fun showChangelogIfRequested() {
        if (intent?.getBooleanExtra(EXTRA_SHOW_CHANGELOG, false) != true) return

        //dropped once handled, or a rotation would bring the dialog back
        intent.removeExtra(EXTRA_SHOW_CHANGELOG)
        showChangelog()
    }

    /** Falls back to the releases page when no check has stored a release yet. */
    private fun showChangelog() {
        val dialog = appUpdateSource.getAvailableUpdate()?.let { ChangelogDialog.newInstance(it) }

        if (dialog != null) dialog.show(supportFragmentManager, ChangelogDialog.TAG)
        else startOutsideActivity(Intent(Intent.ACTION_VIEW, Constants.GITHUB_RELEASES_URL.toUri()))
    }

    override fun tabRootActionOrClearBackStack(screenKey: String) {
        val fragment = fragmentManager.findFragmentByTag(screenKey) ?: return
        if (fragment is TabContainer && fragment.invokeTabRootAction()) return
        clearBackStack(screenKey)
    }

    override fun clearBackStack(screenKey: String) {
        val fragment = fragmentManager.findFragmentByTag(screenKey) ?: return
        (fragment as RouterProvider).localRouter.backTo(null)
    }

    ///////////////////////////////////////////////////////////////////////////
    // GETTERS
    ///////////////////////////////////////////////////////////////////////////

    override fun getLayoutActivity(): Int = R.layout.activity_main

    override val presenter: MainPresenter
        get() = mainPresenter

    override fun getNavigator(): Navigator = object : SupportAppNavigator(this@MainActivity, fragmentManager, R.id.activity_container) {

        override fun createActivityIntent(context: Context?, screenKey: String?, data: Any?): Intent? = null

        override fun unknownScreen(command: Command?) {
            val message = getString(R.string.error_not_realized)
            Log.e("ERR", message)
            showSystemMessage(message)
        }

        override fun createFragment(screenKey: String?, data: Any?): Fragment? = null

        override fun showSystemMessage(message: String?) {
            Toast.makeText(this@MainActivity, message, Toast.LENGTH_SHORT).show()
        }

        override fun replace(command: Replace) {
            val fm = fragmentManager
            val ta = fm.beginTransaction()
            tabs.forEach { tab ->
                val fragment = fm.findFragmentByTag(tab.screenKey)!!
                if (tab.screenKey == command.screenKey) {
                    if (fragment.isDetached) {
                        ta.attach(fragment)
                    }
                    ta.show(fragment)
                } else {
                    ta.detach(fragment)
                }
            }
            ta.commitNow()
        }

        var canExit = false

        override fun exit() {
            if (!canExit) {
                presenter.router.showSystemMessage(getString(R.string.main_exit_message))
                canExit = true
                Handler().postDelayed({ canExit = false }, Constants.EXIT_TIMEOUT)
            } else {
                finish()
            }
        }

        override fun setupFragmentTransactionAnimation(command: Command?, currentFragment: Fragment?, nextFragment: Fragment?, ft: FragmentTransaction?) {
            if (command is Replace) {
                ft?.setCustomAnimations(android.R.animator.fade_in, android.R.animator.fade_out)
            }
        }
    }

    override fun getNavigatorHolder(): NavigatorHolder = localNavigatorHolder

    override val localRouter: Router
        get() = presenter.router

    override val localNavigator: Navigator
        get() = getNavigator()

    ///////////////////////////////////////////////////////////////////////////
    // MVP
    ///////////////////////////////////////////////////////////////////////////

    ///////////////////////////////////////////////////////////////////////////
    // THE KEYBOARD, FOR A SCREEN WITH THE COMMENT INPUT (S9 §6.6)
    ///////////////////////////////////////////////////////////////////////////

    override val overlayParent: ViewGroup
        get() = binding.root

    //the bottom margin the tabs keep for the bottom bar, read before it is first taken away
    private var tabsBottomMargin: Int? = null

    private var isKeyboardShown = false
    private var onKeyboardClosed: (() -> Unit)? = null

    private val keyboardListener = ViewTreeObserver.OnGlobalLayoutListener {
        val open = isKeyboardOpen
        if (showBottomBar(!open && hasBottomBar)) skipFrame()
        if (isKeyboardShown && !open) onKeyboardClosed?.invoke()
        isKeyboardShown = open
    }

    //this app has no keyboard signal of its own (its androidx core is older than the insets' keyboard type): with
    //adjustResize the window shrinks by the keyboard, so a window much shorter than the screen means it is open
    override fun followKeyboard(onClosed: () -> Unit) {
        val observer = window.decorView.viewTreeObserver
        observer.removeOnGlobalLayoutListener(keyboardListener)
        onKeyboardClosed = onClosed
        isKeyboardShown = false
        window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
        observer.addOnGlobalLayoutListener(keyboardListener)
    }

    override fun stopFollowingKeyboard() {
        window.decorView.viewTreeObserver.removeOnGlobalLayoutListener(keyboardListener)
        onKeyboardClosed = null
        window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN)
        showBottomBar(hasBottomBar)
    }

    override var hasBottomBar: Boolean = true
        set(value) {
            field = value
            showBottomBar(value)
        }

    //the layout just made has the bottom bar as it was: drawn, it showed the comment input a bar's height off its place for one
    //frame (P15-T1 Q61). The next layout, with the bar changed, is the one drawn
    private fun skipFrame() {
        val decor = window.decorView
        decor.viewTreeObserver.addOnPreDrawListener(object : ViewTreeObserver.OnPreDrawListener {
            override fun onPreDraw(): Boolean {
                decor.viewTreeObserver.removeOnPreDrawListener(this)
                return false
            }
        })
    }

    override val isKeyboardOpen: Boolean
        get() {
            val root = window.decorView
            val visible = Rect().also { root.getWindowVisibleDisplayFrame(it) }
            return root.height - visible.bottom > root.height * KEYBOARD_SHARE
        }

    /** False when the bar is so already. */
    private fun showBottomBar(show: Boolean): Boolean {
        val bar = binding.bottomNav.root
        if (bar.isVisible() == show) return false
        val tabs = binding.activityContainer.root
        val margin = tabsBottomMargin ?: (tabs.layoutParams as ViewGroup.MarginLayoutParams).bottomMargin.also { tabsBottomMargin = it }
        bar.visibleIf { show }
        binding.bottomNavLine.visibleIf { show }
        tabs.updateLayoutParams<ViewGroup.MarginLayoutParams> { bottomMargin = if (show) margin else 0 }
        return true
    }

    override fun setTitle(title: String) = Unit


    data class Tab(
            val id: Int,
            val screenKey: String
    )
}
