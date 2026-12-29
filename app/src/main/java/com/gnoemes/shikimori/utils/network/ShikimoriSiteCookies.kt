package com.gnoemes.shikimori.utils.network

import android.util.Log
import android.webkit.CookieManager
import javax.inject.Inject

/**
 * The shikimori site's session in the in-app browser's cookie store - what the sign-in page leaves
 * behind, valid for years. Without forgetting it, the next «Войти» signs the same account straight
 * back in, so there is no way to switch accounts (BUGS #4). Only shikimori's cookies go: «Веб-плеер»
 * logins, the Anime365 site and Mail.ru's video cookie stay.
 *
 * Android has no way to delete one site's cookies, so each is overwritten with an expired copy, which
 * deletes it. The store gives names only, not whether a cookie belongs to the host alone or to
 * `.host` and its subdomains, so both forms are expired. The names are read, not listed here: the site
 * is moving to new software, its old pages still set `_kawai_session` but the sign-in page is a new one
 * with cookies of its own, and which cookie holds the login after a sign-in is not known.
 */
class ShikimoriSiteCookies @Inject constructor() {

    companion object {
        private const val TAG = "SiteCookies"
        private const val EXPIRED = "Max-Age=0; Expires=Thu, 01 Jan 1970 00:00:00 GMT; Path=/; Secure"
    }

    /**
     * The cookies as a request to the site sends them, for what it shows only to its signed-in users; null when there are
     * none. The login among them can be too old: the site then answers as to a guest.
     */
    fun header(): String? = try {
        CookieManager.getInstance().getCookie(SiteAddress.url)
    } catch (e: Exception) {
        //a phone whose WebView is turned off or is being updated
        Log.w(TAG, "no cookies: $e")
        null
    }

    /** On every domain of the site: the app has signed in on others before the one in use. */
    fun forget() {
        val cookies = CookieManager.getInstance()

        SiteAddress.all.forEach { host ->
            val url = "https://$host/"
            val names = cookies.getCookie(url)
                    ?.split(";")
                    ?.map { it.substringBefore("=").trim() }
                    ?.filter { it.isNotEmpty() }
                    .orEmpty()

            names.forEach { name ->
                cookies.setCookie(url, "$name=; $EXPIRED")
                cookies.setCookie(url, "$name=; $EXPIRED; Domain=$host")
            }
            if (names.isNotEmpty()) Log.i(TAG, "expired ${names.size} cookies of $host")
        }
        cookies.flush()
    }
}
