package com.gnoemes.shikimori.data.repository.common

import com.gnoemes.shikimori.entity.app.domain.exceptions.ServiceCodeException
import com.gnoemes.shikimori.entity.comment.data.CommentResponse
import com.gnoemes.shikimori.entity.common.domain.WriteResult
import com.gnoemes.shikimori.entity.report.domain.ReportAnswer
import com.gnoemes.shikimori.utils.rx.ErrorProcessing
import com.google.gson.Gson
import com.google.gson.JsonElement
import com.google.gson.JsonParseException
import com.google.gson.JsonParser
import okhttp3.ResponseBody
import retrofit2.Response
import javax.inject.Inject

/**
 * Reads the answer of a write - a comment, a topic, an edit, a delete, an upload, a preview - into one [WriteResult], the
 * same for every place the comment input is shown (P15-T1 spec §4.3). The rest of the app keeps only an
 * error's HTTP code; a write needs the server's words too: why a comment was refused.
 *
 * - 2xx with what was expected: done. A 2xx without it (empty, unreadable, a comment with no `id`) is a
 *   refusal with the app's own text: the archived server answers a ban or a rights refusal so.
 * - 422: the server's messages, one per line. Comments send `{"errors": [...]}`, uploads a plain array.
 * - 403: the server's `message`.
 * - 404: what was written to is gone.
 * - 429 with the server's words, a plain array: its limit on this very action, as on uploads. Without them, a failure.
 * - anything else, and a request that got no answer: a failure, with the app's usual text.
 *
 * A message the user cannot use (an English stock line) is dropped, and the app's text is shown instead.
 */
class WriteAnswerReader @Inject constructor(
        private val gson: Gson
) {

    /** [parse] turns the 2xx body into the result, or gives null when it is not what was expected. */
    fun <T : Any> read(response: Response<ResponseBody>, parse: (JsonElement) -> T?): WriteResult<T> {
        val body = if (response.isSuccessful) response.body() else response.errorBody()
        return read(response.code(), body?.string(), parse)
    }

    fun <T : Any> read(code: Int, body: String?, parse: (JsonElement) -> T?): WriteResult<T> = when {
        code in 200..299 -> json(body)?.let { safely(it, parse) }?.let { WriteResult.Done(it) } ?: WriteResult.Refused(null)
        code == HTTP_UNPROCESSABLE -> refusal(errorLines(json(body)))
        code == HTTP_FORBIDDEN -> WriteResult.Refused(forbiddenMessage(json(body)))
        code == HTTP_NOT_FOUND -> WriteResult.TargetGone
        code == HTTP_TOO_MANY_REQUESTS -> tooMany(errorLines(json(body)))
        else -> WriteResult.Failed(ServiceCodeException(code))
    }

    /** A write that got no answer: no connection, a timeout, the login gone. */
    fun failed(throwable: Throwable): WriteResult<Nothing> =
            WriteResult.Failed(ErrorProcessing<Any>().processed(throwable))

    /** A comment the server saved: it has an id and its author. */
    fun comment(json: JsonElement): CommentResponse? {
        val comment = json.takeIf { it.isJsonObject }?.asJsonObject ?: return null
        val id = comment.get("id")?.takeIf { it.isJsonPrimitive && it.asJsonPrimitive.isNumber }?.asLong ?: return null
        if (id <= 0 || comment.get("user")?.isJsonObject != true) return null
        return gson.fromJson(comment, CommentResponse::class.java)
    }

    /** The id of a topic or a review that the server saved, new or changed. */
    fun savedId(json: JsonElement): Long? =
            json.takeIf { it.isJsonObject }?.asJsonObject?.get("id")
                    ?.takeIf { it.isJsonPrimitive && it.asJsonPrimitive.isNumber }?.asLong?.takeIf { it > 0 }

    /** An upload's tag, `[image=<id>]`, inserted as given. */
    fun bbcode(json: JsonElement): String? = string(json, "bbcode")?.takeIf { it.isNotBlank() }

    /** What a delete is answered with: the server's own words that it is done. */
    fun notice(json: JsonElement): String? = string(json, "notice")

    /** Whether the user ignores the topic now. */
    fun ignored(json: JsonElement): Boolean? =
            json.takeIf { it.isJsonObject }?.asJsonObject?.get("is_ignored")
                    ?.takeIf { it.isJsonPrimitive && it.asJsonPrimitive.isBoolean }?.asBoolean

    /** A preview's rendered text. */
    fun html(json: JsonElement): String? = string(json, "html")

    /** A comment's «оффтоп» mark after it was asked to be changed. */
    fun offtopic(json: JsonElement): ReportAnswer? {
        val answer = json.takeIf { it.isJsonObject }?.asJsonObject ?: return null
        val value = answer.get("value")?.takeIf { it.isJsonPrimitive && it.asJsonPrimitive.isBoolean }?.asBoolean ?: return null
        val changed = answer.get("affected_ids")?.takeIf { it.isJsonArray }?.asJsonArray
        return ReportAnswer(value, changed?.map { it.asLong }.orEmpty())
    }

    private fun string(json: JsonElement, name: String): String? =
            json.takeIf { it.isJsonObject }?.asJsonObject?.get(name)
                    ?.takeIf { it.isJsonPrimitive && it.asJsonPrimitive.isString }?.asString

    //an answer that does not read as the expected one is "not what was expected", like an empty one
    private fun <T : Any> safely(json: JsonElement, parse: (JsonElement) -> T?): T? =
            try {
                parse(json)
            } catch (e: RuntimeException) {
                null
            }

    private fun json(body: String?): JsonElement? =
            if (body.isNullOrBlank()) null
            else try {
                JsonParser().parse(body)
            } catch (e: JsonParseException) {
                null
            }

    private fun errorLines(json: JsonElement?): List<String> {
        val list = when {
            json == null -> null
            json.isJsonArray -> json.asJsonArray
            json.isJsonObject -> json.asJsonObject.get("errors")?.takeIf { it.isJsonArray }?.asJsonArray
            else -> null
        } ?: return emptyList()
        return list.mapNotNull { line -> line.takeIf { it.isJsonPrimitive }?.asString?.trim()?.takeIf { it.isNotEmpty() } }
    }

    //the lines the user can read, one per line; none but the live server's «Invalid parameters» means the text was
    //refused, not the user (P15-T1 Q25)
    private fun refusal(lines: List<String>): WriteResult.Refused {
        val shown = lines.mapNotNull(::usable)
        return WriteResult.Refused(shown.joinToString("\n").ifEmpty { null },
                byParameters = shown.isEmpty() && INVALID_PARAMETERS in lines)
    }

    private fun tooMany(lines: List<String>): WriteResult<Nothing> {
        val shown = lines.mapNotNull(::usable)
        return if (shown.isEmpty()) WriteResult.Failed(ServiceCodeException(HTTP_TOO_MANY_REQUESTS))
        else WriteResult.Refused(shown.joinToString("\n"), isLimit = true)
    }

    private fun forbiddenMessage(json: JsonElement?): String? =
            json?.let { string(it, "message") }?.let(::usable)

    private fun usable(line: String): String? = line.trim().takeIf { it.isNotEmpty() && it !in STOCK_LINES }

    private companion object {
        const val HTTP_FORBIDDEN = 403
        const val HTTP_NOT_FOUND = 404
        const val HTTP_UNPROCESSABLE = 422
        const val HTTP_TOO_MANY_REQUESTS = 429
        const val INVALID_PARAMETERS = "Invalid parameters"

        /**
         * The server's English stock lines, which tell the user nothing: CanCan's 403, and the 422 the live
         * (Django) server sends for a text too short (P15-T1 Q23 a).
         */
        val STOCK_LINES = setOf("You are not authorized to access this page.", INVALID_PARAMETERS)
    }
}
