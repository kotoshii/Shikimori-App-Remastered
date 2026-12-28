package com.gnoemes.shikimori.entity.common.domain

/**
 * What a write came to (a comment, an edit, an upload, a preview), read from its answer by
 * `WriteAnswerReader`: one result for every place the comment input is shown (P15-T1 spec §4.3).
 * A write's Single never fails: a failure is [Failed].
 */
sealed class WriteResult<out T> {

    /** The server did it, and answered with what was expected. */
    data class Done<out T>(val value: T) : WriteResult<T>()

    /**
     * The server refused. [message] is its own words; null when the app shows its own text for the
     * action: the answer was empty or could not be read, or held no message the user can use.
     * [byParameters]: that text is for a refused request, not a refused user - the live server's only line
     * was «Invalid parameters» (P15-T1 Q25); otherwise a refusal with no words is the archived server's
     * answer to a ban or missing rights.
     * [isLimit]: there were too many of these, and the next one at once would be refused too (P15-T1 Q42).
     */
    data class Refused(
            val message: String?,
            val byParameters: Boolean = false,
            val isLimit: Boolean = false
    ) : WriteResult<Nothing>()

    /** 404: what was written to is gone, a deleted topic or comment. */
    object TargetGone : WriteResult<Nothing>()

    /**
     * No answer came, or the server failed. [error] is the app's exception for it, as the error handler
     * makes it, for the app's usual text (`BaseNetworkPresenter.errorMessage`).
     */
    data class Failed(val error: Throwable) : WriteResult<Nothing>()
}

/** Of a delete: what was to go is not there any more, also when it was gone before. */
val WriteResult<*>.isDeleted: Boolean
    get() = this is WriteResult.Done || this is WriteResult.TargetGone
