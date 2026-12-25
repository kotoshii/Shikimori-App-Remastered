package com.gnoemes.shikimori.entity.app.presentation

/** What the release notes sheet shows. */
sealed class ChangelogState {
    object Loading : ChangelogState()
    /** [markdown] is blank for a release published without notes: v0.8.6.51 was. */
    class Notes(val markdown: String?) : ChangelogState()
    /** The installed version was never released: a test build. */
    object NoRelease : ChangelogState()
    object Failed : ChangelogState()
}
