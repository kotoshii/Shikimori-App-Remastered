package com.gnoemes.shikimori.entity.app.presentation

import com.gnoemes.shikimori.entity.app.domain.AppUpdate

/** What «Информация» of the settings knows of a newer version. */
sealed class UpdateCheckState {
    /** Nothing newer is known, and nobody asked. */
    object Unknown : UpdateCheckState()
    object Checking : UpdateCheckState()
    object Latest : UpdateCheckState()
    object Failed : UpdateCheckState()
    class Available(val update: AppUpdate) : UpdateCheckState()
}
