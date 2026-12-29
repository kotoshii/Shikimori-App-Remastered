package com.gnoemes.shikimori.utils

import com.gnoemes.shikimori.BuildConfig

/** The installed version as the user knows it and as its tag has it (`1.0.0-dev2`): without the `-SNAPSHOT` of a debug build. */
val installedVersion: String
    get() = BuildConfig.VERSION_NAME.removeSuffix("-SNAPSHOT")

/**
 * Compares dotted version strings without caring how many parts each side has, so `0.8.8` and
 * `0.8.8.0` count as the same version. That keeps the update check working across the switch from
 * four-part to three-part version names.
 *
 * A test build is older than the release it comes before: `1.0.0-dev1`, `1.0.0-dev2`, `1.0.0`. Whoever
 * has one gets the release as an update.
 *
 * Anything else that is not a digit or a dot is ignored, which covers the `v` in a git tag and the
 * `-SNAPSHOT` suffix debug builds carry.
 *
 * Returns a positive number if [version] is newer than [other], 0 if they match.
 */
fun compareVersions(version: String?, other: String?): Int {
    val left = version.toVersionParts()
    val right = other.toVersionParts()

    for (i in 0 until maxOf(left.size, right.size)) {
        val diff = left.getOrElse(i) { 0 } - right.getOrElse(i) { 0 }
        if (diff != 0) return diff
    }

    return version.testBuild().compareTo(other.testBuild())
}

//without what follows the numbers: the 2 of "-dev2" is not a part of the version
private fun String?.toVersionParts(): List<Int> {
    if (this == null) return emptyList()
    return substringBefore('-')
            .replace(Regex("[^0-9.]"), "")
            .split('.')
            .map { it.toIntOrNull() ?: 0 }
}

/** The 2 of `1.0.0-dev2`. The release itself comes after all of its test builds. */
private fun String?.testBuild(): Int =
        this?.let { Regex("-dev(\\d+)").find(it) }?.groupValues?.get(1)?.toIntOrNull() ?: Int.MAX_VALUE
