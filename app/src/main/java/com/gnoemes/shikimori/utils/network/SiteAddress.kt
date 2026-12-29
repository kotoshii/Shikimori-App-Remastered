package com.gnoemes.shikimori.utils.network

import android.annotation.SuppressLint
import android.content.Context
import com.gnoemes.shikimori.BuildConfig
import com.gnoemes.shikimori.entity.app.domain.SettingsExtras
import com.gnoemes.shikimori.utils.getDefaultSharedPreferences
import okhttp3.HttpUrl

/**
 * Where the app finds shikimori: at the domain the user has set in the settings, or at the build's own. Whatever needs the site's
 * address takes it from here.
 *
 * It is read once, as the app starts: the clients, the caches and the open screens keep whole addresses. So a new domain needs a new
 * start of the app ([SiteChange]).
 */
object SiteAddress {

    /** The build's own domain. */
    val default: String = HttpUrl.parse(BuildConfig.ShikimoriBaseUrl)!!.host()

    //shikimori's own domains, the old ones too: old texts still link to them, and the app has signed in on some of them. Not
    //shikimori.net and .rip, which are another site
    private val known = listOf("shiki-mori.com", "shikimori.io", "shikimori.org", "shikimori.one", "shikimori.me", "shiki.one")

    /** The one in use. */
    var domain: String = default
        private set

    @JvmStatic
    val url: String
        get() = "https://$domain/"

    /** Every domain that is the site: shikimori's own and the one in use. */
    val all: List<String>
        get() = (known + domain).distinct()

    /** Whether a page at [host] is a page of the site. */
    fun isSite(host: String): Boolean = all.any { it.withoutWww() == host.withoutWww() }

    /** Before anything asks for the address. */
    fun load(context: Context) = use(context.getDefaultSharedPreferences().getString(SettingsExtras.SITE_DOMAIN, null))

    /**
     * For the next start of the app. The build's own domain is not saved: whoever is on it moves on with an update that has another.
     * Written at once, as the process ends right after.
     */
    @SuppressLint("ApplySharedPref")
    fun save(context: Context, domain: String) {
        context.getDefaultSharedPreferences().edit()
                .putString(SettingsExtras.SITE_DOMAIN, domain.takeIf { it != default })
                .commit()
    }

    /** Null for the build's own. */
    internal fun use(domain: String?) {
        this.domain = domain ?: default
    }

    private fun String.withoutWww(): String = removePrefix("www.")
}
