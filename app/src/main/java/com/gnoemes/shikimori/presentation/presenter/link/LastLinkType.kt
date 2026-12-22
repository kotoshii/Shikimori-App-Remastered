package com.gnoemes.shikimori.presentation.presenter.link

import com.gnoemes.shikimori.entity.common.domain.Type
import javax.inject.Inject
import javax.inject.Singleton

/** The kind the link sheet was last left on, while the app runs: the sheet opens on it again (S9 §3.8). */
@Singleton
class LastLinkType @Inject constructor() {
    var type = Type.ANIME
}
