package com.gnoemes.shikimori.entity.editor.data

import com.google.gson.annotations.SerializedName

/**
 * `GET /api/shiki_editor?topic=<id>` or `?comment=<id>`: `{"topic": {"<id>": {...}}}`, the entry
 * null for an id it does not know.
 */
data class EditorLookupResponse(
        @field:SerializedName("topic") val topics: Map<String, EditorLookupEntryResponse?>?,
        @field:SerializedName("comment") val comments: Map<String, EditorLookupEntryResponse?>?
)

/** A topic or a comment: [text] is its author's nickname. */
data class EditorLookupEntryResponse(
        @field:SerializedName("id") val id: Long,
        @field:SerializedName("userId") val userId: Long,
        @field:SerializedName("text") val text: String?
)
