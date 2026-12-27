package com.gnoemes.shikimori.entity.contest.domain

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/** Opens a contest's page. */
@Parcelize
data class ContestNavigationData(
        val id: Long,
        /** The round to open it on, as the site's address names it ([ContestRound.key]); null: the one the page itself picks. */
        val round: String? = null,
        /** Known to open on its final standings. */
        val hasResults: Boolean = false
) : Parcelable {

    constructor(contest: Contest) : this(
            contest.id,
            hasResults = contest.state == ContestState.FINISHED && contest.system == ContestSystem.SWISS
    )
}
