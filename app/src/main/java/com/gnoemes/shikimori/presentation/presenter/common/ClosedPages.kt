package com.gnoemes.shikimori.presentation.presenter.common

import com.gnoemes.shikimori.domain.user.UserInteractor
import com.gnoemes.shikimori.entity.common.presentation.ClosedPageReason
import io.reactivex.Single

/** Asks the site whether it still knows the user, after it has refused to show something 18+. */
fun UserInteractor.whyClosed(): Single<ClosedPageReason> =
        if (!isSignedIn()) Single.just(ClosedPageReason.GUEST)
        else isSignedInOnSite().map { isKnown -> if (isKnown) ClosedPageReason.SITE_SETTINGS else ClosedPageReason.SITE_LOGIN }
