package com.gnoemes.shikimori.entity.auth

enum class AuthType {
    SIGN_IN, SIGN_UP,

    /** On the site alone, for a user of the app whose login there has ended: the app's own login stays as it is. */
    SITE_SIGN_IN
}