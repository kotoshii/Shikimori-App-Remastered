package com.gnoemes.shikimori.data.repository.common

import com.gnoemes.shikimori.entity.common.data.graphql.EntryResponse
import com.gnoemes.shikimori.entity.common.domain.NamedEntry
import com.gnoemes.shikimori.entity.common.domain.Type

/**
 * The names and posters of up to [MAX_ENTRIES] entries of one [type] in one request: the api gives 50 at most to one part
 * of a query, so it has several.
 *
 * Titles are asked for twice. Every entry has a name, but the posters follow the app's 18+ setting ([withCensored]), and
 * the api then leaves out the whole title, not only its poster.
 *
 * [withFacts]: an anime's kind, year and studio too.
 */
class EntriesQuery(
        private val type: Type,
        private val ids: List<Long>,
        private val withCensored: Boolean,
        private val withFacts: Boolean = false
) {

    private val isTitle: Boolean
        get() = type == Type.ANIME || type == Type.MANGA || type == Type.RANOBE

    val text: String
        get() = ids.chunked(MAX_PART).withIndex().joinToString(" ", "{", "}") { (index, part) ->
            if (isTitle) "$NAMES$index:${root(part)}){$nameFields} $POSTERS$index:${root(part)},censored:${!withCensored}){id $POSTER_FIELD}"
            else "$NAMES$index:${root(part)}){$NAME_FIELDS $POSTER_FIELD}"
        }

    private val nameFields: String
        get() = if (withFacts && type == Type.ANIME) "$NAME_FIELDS $FACT_FIELDS" else NAME_FIELDS

    //the limit is 2 without one; the api has ranobe among the manga; only people are asked for with a list
    private fun root(part: List<Long>): String {
        val ids = part.joinToString(",")
        return when (type) {
            Type.ANIME -> "animes(ids:\"$ids\",limit:$MAX_PART"
            Type.MANGA, Type.RANOBE -> "mangas(ids:\"$ids\",limit:$MAX_PART"
            Type.CHARACTER -> "characters(ids:\"$ids\",limit:$MAX_PART"
            Type.PERSON -> "people(ids:[${part.joinToString(",") { "\"$it\"" }}],limit:$MAX_PART"
            else -> error("no names of $type")
        }
    }

    /** Reads the answer. An answer with errors has no data, and one without a part of the query is no answer either. */
    fun read(data: Map<String, List<EntryResponse>>?): List<NamedEntry> {
        checkNotNull(data) { "no data in the answer" }
        val parts = (ids.size + MAX_PART - 1) / MAX_PART
        val names = (0 until parts).flatMap { checkNotNull(data["$NAMES$it"]) { "no names in the answer" } }
        val posters = (0 until parts).flatMap { data[(if (isTitle) POSTERS else NAMES) + it].orEmpty() }.associate { it.id to it.poster }

        return names.map {
            NamedEntry(
                    it.id,
                    it.name.orEmpty(),
                    it.nameRu,
                    posters[it.id]?.urlFor(POSTER_SIZE),
                    it.kind,
                    it.airedOn?.year,
                    it.studios?.firstOrNull()?.name
            )
        }
    }

    companion object {
        /** Went through in 0.4 s, 225 KB (live, 2026-12-21). */
        const val MAX_ENTRIES = 200

        private const val MAX_PART = 50
        private const val NAMES = "n"
        private const val POSTERS = "p"
        private const val NAME_FIELDS = "id name russian"
        private const val FACT_FIELDS = "kind airedOn{year} studios{name}"
        private const val POSTER_FIELD = "poster{previewAltUrl previewUrl mainAltUrl mainUrl originalUrl}"
        private const val POSTER_SIZE = "preview"
    }
}
