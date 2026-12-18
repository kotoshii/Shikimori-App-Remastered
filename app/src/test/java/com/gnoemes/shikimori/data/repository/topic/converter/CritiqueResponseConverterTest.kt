package com.gnoemes.shikimori.data.repository.topic.converter

import com.gnoemes.shikimori.data.repository.common.LinkedContentResponseConverter
import com.gnoemes.shikimori.entity.common.data.LinkedContentResponse
import com.gnoemes.shikimori.entity.common.domain.LinkedContent
import com.gnoemes.shikimori.entity.common.domain.Type
import com.gnoemes.shikimori.entity.topic.domain.CritiqueScore
import com.gnoemes.shikimori.entity.topic.domain.CritiqueScore.Kind
import com.google.gson.Gson
import com.google.gson.JsonElement
import com.google.gson.JsonParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** A critique's `linked` as `/api/topics?forum=critiques` sends it (topics 648593 and 647699, 2026-12-18), its texts cut. */
class CritiqueResponseConverterTest {

    private class Title(type: Type) : LinkedContent(1, type, null, "")

    private val titles = object : LinkedContentResponseConverter {
        override fun convertResponse(it: LinkedContentResponse?): LinkedContent? = null
        override fun convertResponse(linked: JsonElement?, type: Type): LinkedContent? = Title(type)
    }

    private fun convert(json: String) = CritiqueResponseConverter(titles, Gson()).convertResponse(JsonParser().parse(json))

    private fun critique(url: String, scores: String) =
            """{"id": 2380, "target": {"id": 61990, "url": "$url"}, "votes_for": 35, "votes_count": 61, "body": "…", $scores}"""

    private val scores = """"overall": 5, "storyline": 4, "music": 6, "characters": 5, "animation": 7"""

    @Test
    fun `an anime's critique has its scores in the site's order, and the votes against counted`() {
        val critique = convert(critique("/animes/61990-cyberpunk-edgerunners-2", scores))!!
        assertEquals(Type.ANIME, critique.target.linkedType)
        assertEquals(listOf(CritiqueScore(Kind.STORYLINE, 4), CritiqueScore(Kind.CHARACTERS, 5),
                CritiqueScore(Kind.ANIMATION, 7), CritiqueScore(Kind.MUSIC, 6), CritiqueScore(Kind.OVERALL, 5)), critique.scores)
        assertEquals(35, critique.votesFor)
        assertEquals(26, critique.votesAgainst)
    }

    @Test
    fun `a manga has no music`() {
        val critique = convert(critique("/mangas/2-berserk", scores))!!
        assertEquals(Type.MANGA, critique.target.linkedType)
        assertEquals(listOf(Kind.STORYLINE, Kind.CHARACTERS, Kind.ANIMATION, Kind.OVERALL), critique.scores.map { it.kind })
    }

    @Test
    fun `a critique without scores has none`() {
        val critique = convert(critique("/animes/1065-touch",
                """"overall": null, "storyline": null, "music": null, "characters": null, "animation": null"""))!!
        assertEquals(emptyList<CritiqueScore>(), critique.scores)
    }

    @Test
    fun `no critique or no title gives none`() {
        assertNull(convert("null"))
        assertNull(convert("""{"id": 1, "target": null, "votes_for": 0, "votes_count": 0}"""))
    }
}
