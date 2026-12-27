package com.gnoemes.shikimori.entity.contest

import com.gnoemes.shikimori.data.repository.contest.converter.ContestResponseConverter
import com.gnoemes.shikimori.entity.contest.data.ContestQueryResponse
import com.gnoemes.shikimori.entity.contest.domain.ContestDetails
import com.google.gson.Gson
import org.joda.time.DateTimeZone

/** A finished contest as the api gave it on 2026-12-27, without its description: 185, 183, 179 (with draws) or 39 (with byes). */
fun contestSample(id: Int): ContestDetails {
    //the dates are read in the default zone, and joda has no zones off a phone
    DateTimeZone.setDefault(DateTimeZone.UTC)
    val json = (ContestDetails::class.java.getResourceAsStream("/contest/contest_$id.json") ?: error("no test file"))
            .bufferedReader(Charsets.UTF_8).readText()
    return ContestResponseConverter().convertDetails(Gson().fromJson(json, ContestQueryResponse::class.java).data!!.getValue("contests").single())
}
