package com.gnoemes.shikimori.presentation.view.screenshots

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import androidx.core.view.ViewCompat
import androidx.transition.Fade
import androidx.transition.TransitionManager
import androidx.viewpager.widget.ViewPager
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.databinding.ActivityScreenshotsBinding
import com.gnoemes.shikimori.presentation.view.base.fragment.viewBinding
import com.gnoemes.shikimori.data.local.services.impl.DownloadService
import com.gnoemes.shikimori.entity.anime.domain.ScreenshotsNavigationData
import com.gnoemes.shikimori.entity.app.domain.SettingsExtras
import com.gnoemes.shikimori.entity.download.DownloadFileData
import com.gnoemes.shikimori.presentation.view.base.activity.MvpActivity
import com.gnoemes.shikimori.presentation.view.screenshots.adapter.ScreenshotPagerAdapter
import com.gnoemes.shikimori.utils.*
import com.gnoemes.shikimori.utils.navigation.startOutsideActivityForResult


class ScreenshotsActivity : MvpActivity() {

    companion object {
        private const val CURRENT_PAGE = "CURRENT_PAGE"
        private const val UI_VISIBLE = "UI_VISIBLE"
        private const val SCREENSHOTS_DATA_KEY = "SCREENSHOTS_DATA_KEY"
        private const val WAITING_URL = "WAITING_URL"
        private const val FOLDER_REQUEST = 1

        //next to the episodes' "anime" folder, with a folder per anime inside as well
        private const val SCREENSHOTS_FOLDER = "screenshots"
        fun newIntent(context: Context?, data: ScreenshotsNavigationData): Intent {
            val intent = Intent(context, ScreenshotsActivity::class.java)
            intent.putExtra(SCREENSHOTS_DATA_KEY, data)
            return intent
        }
    }

    private val binding by viewBinding(R.layout.activity_screenshots, ActivityScreenshotsBinding::bind)

    private var adapter: ScreenshotPagerAdapter? = null
    private var itemCount = 0
    private val formatString by lazy { getString(R.string.common_count_format) }
    private var uiVisible = true
    private var folderName = ""

    //the picture to save once a folder is picked. Android can rebuild the screen while its picker is open
    private var waitingUrl: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        setTheme(R.style.ShikimoriAppTheme_Screenshots)
        theme.applyStyle(getCurrentAscentTheme, true)
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_screenshots)

        binding.toolbar.run {
            addBackButton(R.drawable.ic_close) { finish() }
            inflateMenu(R.menu.menu_screenshots)
            onMenuClick {
                when (it?.itemId) {
                    R.id.item_share -> share(getCurrentScreenshot())
                    R.id.item_download -> download(getCurrentScreenshot())
                }
                true
            }
        }
        with(binding.viewpager) {
            offscreenPageLimit = 5
            addOnPageChangeListener(pageChangeCallback)
        }

        if (intent != null) {
            val data: ScreenshotsNavigationData = intent.getParcelableExtra(SCREENSHOTS_DATA_KEY)!!
            adapter = ScreenshotPagerAdapter(data.items, this::toggleUI, this::onSwipe, this::onDismiss)
            itemCount = data.items.size
            folderName = data.name
            val pos = savedInstanceState?.getInt(CURRENT_PAGE, data.selected) ?: data.selected
            binding.viewpager.adapter = this@ScreenshotsActivity.adapter
            binding.viewpager.setCurrentItem(pos, false)
            binding.toolbar.title = String.format(formatString, pos + 1, data.items.size)
        }

        ViewCompat.setOnApplyWindowInsetsListener(binding.appBarLayout) { v, insets ->
            v.setPadding(0, insets.systemWindowInsetTop, insets.systemWindowInsetRight, 0)
            insets
        }

        waitingUrl = savedInstanceState?.getString(WAITING_URL)
        uiVisible = savedInstanceState?.getBoolean(UI_VISIBLE, true) ?: true
        if (uiVisible) showUi()
        else hideUi()
    }

    private fun getCurrentScreenshot(): String? {
        return (binding.viewpager.adapter as? ScreenshotPagerAdapter)?.items?.getOrNull(binding.viewpager.currentItem)?.original
    }

    private fun onSwipe() {
        hideUi(false)
    }

    private fun onDismiss() {
        finish()
        overridePendingTransition(0, 0)
    }

    private fun share(url: String?) {
        val intent = Intent.createChooser(Intent(Intent.ACTION_SEND).apply { type = "text/plain"; putExtra(Intent.EXTRA_TEXT, url) }, getString(R.string.common_share))
        startActivity(intent)
    }

    private fun download(url: String?) {
        if (url == null) return

        askStoragePermission { save(url) }
    }

    /**
     * Through the app's own downloader into the user's download folder, with the same prompts as an
     * episode. Android's `DownloadManager` used to put these in the app's private folder, which
     * gallery apps do not show and which is deleted with the app.
     */
    private fun save(url: String) {
        val folder = getDefaultSharedPreferences().getString(SettingsExtras.DOWNLOAD_FOLDER, "").orEmpty()
        if (folder.isEmpty()) {
            askDownloadFolder(onSaved = { save(url) }, onOther = {
                waitingUrl = url
                startOutsideActivityForResult(downloadFolderPicker(), FOLDER_REQUEST)
            })
            return
        }

        val data = DownloadFileData(url,
                listOf(SCREENSHOTS_FOLDER, folderName).filter { it.isNotBlank() },
                //the url ends in a "?<timestamp>" query, which is not part of the name
                Uri.parse(url).lastPathSegment ?: url.substringAfterLast('/'),
                getString(R.string.download_screenshot_title, folderName))
        DownloadService.enqueue(this, data, folder)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != FOLDER_REQUEST) return

        if (saveDownloadFolder(resultCode, data)) waitingUrl?.let { save(it) }
        waitingUrl = null
    }

    private fun toggleUI() {
        if (uiVisible) hideUi()
        else showUi()
        uiVisible = !uiVisible
    }

    private fun showUi() {
        window.decorView.systemUiVisibility = (View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN)
        TransitionManager.beginDelayedTransition(binding.coordinator, Fade().apply { duration = 110 })
        binding.appBarLayout.visible()
    }


    private fun hideUi(animate : Boolean = true) {
        window.decorView.systemUiVisibility = (
                // Set the content to appear under the system bars so that the
                // content doesn't resize when the system bars hide and show.
                View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                        or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                        or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                        // Hide the nav bar and status bar
                        or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        or View.SYSTEM_UI_FLAG_FULLSCREEN
                        or View.SYSTEM_UI_FLAG_IMMERSIVE)
        if (animate) TransitionManager.beginDelayedTransition(binding.coordinator, Fade().apply { duration = 110 })
        binding.appBarLayout.gone()
    }

    override fun onDestroy() {
        super.onDestroy()

        binding.viewpager.removeOnPageChangeListener(pageChangeCallback)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)

        outState.putInt(CURRENT_PAGE, binding.viewpager.currentItem)
        outState.putBoolean(UI_VISIBLE, uiVisible)
        outState.putString(WAITING_URL, waitingUrl)
    }

    private val pageChangeCallback = object : ViewPager.SimpleOnPageChangeListener() {
        override fun onPageSelected(position: Int) {
            binding.toolbar.title = String.format(formatString, position + 1, itemCount)
        }
    }
}