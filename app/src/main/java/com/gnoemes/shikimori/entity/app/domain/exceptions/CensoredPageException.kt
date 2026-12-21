package com.gnoemes.shikimori.entity.app.domain.exceptions

/** A page of the site that it shows only to its signed-in users, as it is 18+. */
class CensoredPageException : BaseException(TAG) {

    companion object {
        const val TAG = "CensoredPageException"
    }
}
