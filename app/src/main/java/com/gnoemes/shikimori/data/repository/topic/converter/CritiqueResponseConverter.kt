package com.gnoemes.shikimori.data.repository.topic.converter

import com.gnoemes.shikimori.data.repository.common.LinkedContentResponseConverter
import com.gnoemes.shikimori.entity.common.domain.Type
import com.gnoemes.shikimori.entity.topic.data.CritiqueResponse
import com.gnoemes.shikimori.entity.topic.domain.Critique
import com.gnoemes.shikimori.entity.topic.domain.CritiqueScore
import com.gnoemes.shikimori.entity.topic.domain.CritiqueScore.Kind
import com.google.gson.Gson
import com.google.gson.JsonElement
import javax.inject.Inject

/** A critique from its topic's raw `linked`; null when the topic has none. */
class CritiqueResponseConverter @Inject constructor(
        private val linkedConverter: LinkedContentResponseConverter,
        private val gson: Gson
) {

    fun convertResponse(linked: JsonElement?): Critique? {
        if (linked == null || !linked.isJsonObject) return null

        val response = gson.fromJson(linked, CritiqueResponse::class.java)
        val type = targetType(response.target) ?: return null
        val target = linkedConverter.convertResponse(response.target, type) ?: return null

        return Critique(target, scores(response, type), response.votesFor, response.votesCount - response.votesFor)
    }

    //a ranobe is a manga here: the manga converter tells them apart by the kind
    private fun targetType(target: JsonElement?): Type? {
        if (target == null || !target.isJsonObject) return null
        val url = target.asJsonObject.get("url")?.takeIf { it.isJsonPrimitive }?.asString ?: return null
        return if (url.contains("/animes/")) Type.ANIME else Type.MANGA
    }

    //the site's order; a manga has no music
    private fun scores(response: CritiqueResponse, type: Type): List<CritiqueScore> = listOf(
            Kind.STORYLINE to response.storyline,
            Kind.CHARACTERS to response.characters,
            Kind.ANIMATION to response.animation,
            Kind.MUSIC to response.music.takeIf { type == Type.ANIME },
            Kind.OVERALL to response.overall
    ).mapNotNull { (kind, value) -> value?.takeIf { it > 0 }?.let { CritiqueScore(kind, it) } }
}
