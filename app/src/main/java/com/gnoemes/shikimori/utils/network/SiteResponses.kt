package com.gnoemes.shikimori.utils.network

import retrofit2.Response

private const val HTTP_FORBIDDEN = 403
private const val CENSORED_PAGE_CLASS = "b-age_restricted"

/**
 * Whether the site refused with its own page about 18+: what stands before the site can answer 403 too. Reads the error's body,
 * so it can be asked once.
 */
fun Response<*>.isCensoredPage(): Boolean =
        code() == HTTP_FORBIDDEN && errorBody()?.string()?.contains(CENSORED_PAGE_CLASS) == true
