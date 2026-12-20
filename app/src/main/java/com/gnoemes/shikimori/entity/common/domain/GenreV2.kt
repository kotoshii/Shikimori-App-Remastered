package com.gnoemes.shikimori.entity.common.domain

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

//saved on the device as JSON (HomeCopyStore): fixed names (BUGS #21)
/**
 * A genre as shikimori's v2 taxonomy describes it - the graphql `Genre` type.
 *
 * Replaced the old hardcoded genre list for everything the user sees. v2 splits one flat list into
 * three [Kind]s, and unlike the rest api it is populated for titles added from 2025 onward, where
 * `/api/animes/{id}` returns an empty `genres` array. See GENRES_V2_SPIKE.md.
 *
 * ⚠️ [id] only means something together with the entry type it was fetched for. Anime and manga
 * ids are separate namespaces, and five ids mean **different genres** in v1 and v2 (39 was Police,
 * it is now Detective), so an id must never be carried across vocabularies.
 */
@Parcelize
data class GenreV2(
        @field:SerializedName("id") val id: Long,
        @field:SerializedName("name") val name: String,
        @field:SerializedName("russianName") val russianName: String,
        @field:SerializedName("kind") val kind: Kind
) : Parcelable {

    companion object {

        /**
         * A genre from the api's fields, or null without an id or a russian label: such a genre
         * can be neither shown nor searched for. Shikimori declares both non-null, so this only
         * fires if the api changes.
         */
        fun of(id: String?, name: String?, russian: String?, kind: String?): GenreV2? {
            val genreId = id?.toLongOrNull() ?: return null
            val label = russian?.takeIf { it.isNotBlank() } ?: return null
            return GenreV2(genreId, name.orEmpty(), label, Kind.of(kind))
        }
    }

    /**
     * Declaration order is display order - demographic first, the long tail of themes last.
     * See the details chips in `AnimeDetailsViewModelConverterImpl`.
     */
    enum class Kind {
        DEMOGRAPHIC, GENRE, THEME, UNKNOWN;

        companion object {

            /**
             * [UNKNOWN] rather than null for a kind shikimori adds later: an unrecognised kind
             * still renders as an ordinary chip instead of the genre disappearing, which is how
             * the v1 converter lost every genre it did not know.
             */
            fun of(raw: String?): Kind = when (raw?.lowercase()) {
                "demographic" -> DEMOGRAPHIC
                "genre" -> GENRE
                "theme" -> THEME
                else -> UNKNOWN
            }
        }
    }
}
