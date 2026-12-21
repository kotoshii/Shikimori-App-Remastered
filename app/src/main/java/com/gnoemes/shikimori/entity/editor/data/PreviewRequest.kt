package com.gnoemes.shikimori.entity.editor.data

import com.google.gson.annotations.SerializedName

/** `POST /api/shiki_editor/preview`: the BB text to render. */
data class PreviewRequest(
        @field:SerializedName("text") val text: String
)
