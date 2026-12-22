package com.gnoemes.shikimori.presentation.presenter.comment.input

/**
 * What the format dialogs take: each function gives the value as it goes into its tag, or null when the server could
 * not read the tag with it (P15-T1 spec §3.4). No Android code: tested on the PC.
 */
object FormatValues {

    /** The biggest size the site draws; it cuts a bigger one down to it (`size_tag.rb`). */
    const val MAX_SIZE = 35

    //an address ends at the first of these on the server, and a space after it starts a CSS class
    private val NOT_IN_ADDRESS = Regex("""[\s"'<>\[\]]""")
    private val SCHEME = Regex("""^[a-zA-Z][a-zA-Z0-9+.-]*:.*""")

    /** An address without a scheme gets https; one from the site's root (`/animes/1`) stays. */
    fun address(input: String): String? {
        val address = input.trim()
        return when {
            address.isEmpty() || NOT_IN_ADDRESS.containsMatchIn(address) -> null
            address.startsWith("/") || SCHEME.matches(address) -> address
            else -> "https://$address"
        }
    }

    /** A spoiler's label: one line without square brackets, which would end its tag. */
    fun label(input: String): String? = input.trim().takeIf { it.isNotEmpty() && it.none { char -> char in "[]\n\r" } }

    fun size(input: String): Int? = input.trim().toIntOrNull()?.takeIf { it in 1..MAX_SIZE }
}
