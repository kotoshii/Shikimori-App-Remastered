package com.gnoemes.shikimori.entity.common.domain

import org.joda.time.DateTime

/**
 * A season and its year, by the rule of shikimori's season filter (Rails `by_season.rb`): calendar
 * quarters starting 9 days early, so winter 2027 runs from 23 December 2026 to 22 March 2027. A
 * date's season name then matches the catalog chip that finds the title. The season "now" of the site's
 * home page follows another rule: [byMonth].
 */
data class SeasonYear(val season: SearchConstants.SEASONS, val year: Int) {

    /** The catalog's `season` value, «winter_2027». */
    val value: String
        get() = "${season}_$year"

    companion object {
        fun of(date: DateTime): SeasonYear {
            val shifted = date.plusDays(9)
            val season = when (shifted.monthOfYear) {
                in 1..3 -> SearchConstants.SEASONS.WINTER
                in 4..6 -> SearchConstants.SEASONS.SPRING
                in 7..9 -> SearchConstants.SEASONS.SUMMER
                else -> SearchConstants.SEASONS.FALL
            }
            return SeasonYear(season, shifted.year)
        }

        /**
         * The season [date] falls in by whole months, as the site names the seasons of its home page (Rails
         * `season_title.rb`): winter is December to February, and December belongs to the next year's. From
         * the 1st to the 22nd of December, March, June and September [of] still gives the season before.
         */
        fun byMonth(date: DateTime): SeasonYear {
            val season = when (date.monthOfYear) {
                12, 1, 2 -> SearchConstants.SEASONS.WINTER
                in 3..5 -> SearchConstants.SEASONS.SPRING
                in 6..8 -> SearchConstants.SEASONS.SUMMER
                else -> SearchConstants.SEASONS.FALL
            }
            return SeasonYear(season, if (date.monthOfYear == 12) date.year + 1 else date.year)
        }

        /**
         * The two seasons the site's home page offers on [now] (Rails `dashboard_view_v2.rb`, `anime_seasons`): the
         * first two that differ of the season a month from now, today's and the one three months ago. The older first.
         */
        fun offeredOn(now: DateTime): List<SeasonYear> =
                listOf(now.plusMonths(1), now, now.minusMonths(3))
                        .map { byMonth(it) }
                        .distinct()
                        .take(2)
                        .reversed()
    }
}
