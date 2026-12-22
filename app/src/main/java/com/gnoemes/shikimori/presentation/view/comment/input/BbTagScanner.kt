package com.gnoemes.shikimori.presentation.view.comment.input

/**
 * Finds the BB markup the comment input tints in the accent (P15-T1 spec §3.11, S9 §3.5), so the words between
 * the tags stay readable: the server's bracket tags, opening or closing, on one line, and `[*]`; a line's markers
 * at its start (`> `, `- `, `+ `, `* `, `# `…) and a whole quote author line (`>?…`); `||` and runs of backticks.
 * Smiley codes are not tinted. No Android code: tested on the PC.
 */
object BbTagScanner {

    private const val NAMES = "b|i|u|s|url|img|image|poster|list|right|center|solid|quote|spoiler|spoiler_block|" +
            "spoiler_v1|code|color|size|div|span|hr|br|p|h3|user|mention|comment|topic|message|entry|review|anime|" +
            "manga|ranobe|character|person|animes|mangas|characters|people|video|wall|poll|replies|ban|broadcast"

    private val TAG = Regex("""\[/?(?:$NAMES)(?:]|[ =][^\]\n]*])|\[\*]""", RegexOption.IGNORE_CASE)
    private val AUTHOR_LINE = Regex("""^>\?[^\n]*""", RegexOption.MULTILINE)
    private val LINE_MARKERS = Regex("""^(?:> )*(?:[-+*] )?(?:#{1,5} )?""", RegexOption.MULTILINE)
    private val INLINE = Regex("""\|\||`+""")

    /**
     * The ranges to tint in the whole lines that hold `[start, end)` of [text], in [text]'s own positions (both
     * ends inside, as Kotlin's ranges). They may overlap.
     */
    fun ranges(text: CharSequence, start: Int, end: Int): List<IntRange> {
        val from = lineStart(text, start.coerceIn(0, text.length))
        val to = lineEnd(text, end.coerceIn(from, text.length))
        val lines = text.subSequence(from, to).toString()
        return listOf(TAG, AUTHOR_LINE, LINE_MARKERS, INLINE)
                .flatMap { it.findAll(lines).toList() }
                .filter { it.value.isNotEmpty() }
                .map { (it.range.first + from)..(it.range.last + from) }
    }

    /** The bracket tag that [position] stands inside, between its brackets; null outside one, and at its edges. */
    fun tagAround(text: CharSequence, position: Int): IntRange? {
        val from = lineStart(text, position)
        return TAG.findAll(text.subSequence(from, lineEnd(text, position)))
                .map { (it.range.first + from)..(it.range.last + from) }
                .firstOrNull { it.first < position && position <= it.last }
    }

    fun lineStart(text: CharSequence, position: Int): Int {
        var i = position
        while (i > 0 && text[i - 1] != '\n') i--
        return i
    }

    fun lineEnd(text: CharSequence, position: Int): Int {
        var i = position
        while (i < text.length && text[i] != '\n') i++
        return i
    }
}
