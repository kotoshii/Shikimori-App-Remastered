package com.gnoemes.shikimori.entity.comment.presentation.input

import com.gnoemes.shikimori.entity.common.domain.Type

/**
 * What a format button of the comment input, or a row of its sheet, does to the text (P15-T1 spec §3, S9 §3.3).
 * The forms written are the ones the site's own editor writes; `BbTextEdits` applies them.
 */
sealed class BbFormat {

    //around the selected words, line by line
    object Bold : BbFormat()
    object Italic : BbFormat()
    object Underline : BbFormat()
    object Strike : BbFormat()
    object Spoiler : BbFormat()
    object Code : BbFormat()

    /** [hex] as the server takes it: `#d30000`. */
    data class Color(val hex: String) : BbFormat()
    data class Size(val pixels: Int) : BbFormat()

    //one pair around the whole selection
    object Center : BbFormat()
    object Right : BbFormat()
    data class LabelledSpoiler(val label: String) : BbFormat()

    //tags on lines of their own around the selected lines
    /** [label] is the text of its button; null is the site's «спойлер». */
    data class SpoilerBlock(val label: String?) : BbFormat()
    object CodeBlock : BbFormat()
    object Quote : BbFormat()

    //at the start of each selected line
    object BulletList : BbFormat()
    data class Heading(val level: Int) : BbFormat()

    //put in after the selection; a link takes the selected words as its text
    object Line : BbFormat()
    data class Picture(val address: String) : BbFormat()
    data class Video(val address: String) : BbFormat()
    data class Poster(val address: String) : BbFormat()
    /** An empty [text]: the site shows the address itself. */
    data class Link(val address: String, val text: String) : BbFormat()
    /** A title, a character or a person; the link's text is the selected words, or the [name] with none. */
    data class EntryLink(val type: Type, val id: Long, val name: String) : BbFormat()
    /** Cards with posters: titles, characters or people, all of one [type]. */
    data class EntryGrid(val type: Type, val ids: List<Long>) : BbFormat()
    /** A link to a comment or a topic; the site shows its author's nickname. */
    data class Post(val isComment: Boolean, val id: Long) : BbFormat()
    /** [code] as the server knows it: `:lol:`. */
    data class Smiley(val code: String) : BbFormat()
    /** The `@` that opens the list of users once a letter follows it. */
    object At : BbFormat()
}
