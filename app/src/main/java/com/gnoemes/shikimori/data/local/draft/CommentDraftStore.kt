package com.gnoemes.shikimori.data.local.draft

import com.gnoemes.shikimori.entity.comment.presentation.input.CommentDraft
import javax.inject.Inject
import javax.inject.Singleton

/**
 * The comment input's unsent texts, one per target (`InputTarget.draftKey`), kept in memory while the app runs:
 * leaving a topic and coming back finds the text where it was (P15-T1 spec §6.3, S9 §6.7). Nothing is written to
 * the phone's storage. All of them go when the user signs out (`AuthHolder.forgetLogin`), so another account
 * never sees them.
 */
@Singleton
class CommentDraftStore @Inject constructor() {

    private val drafts = HashMap<String, CommentDraft>()

    /**
     * How many times every draft went: an input still open on a screen left in another tab compares it when it is
     * shown again, and drops its own copy of the text if the user signed out meanwhile.
     */
    @Volatile
    var clears = 0
        private set

    @Synchronized
    fun get(key: String): CommentDraft? = drafts[key]

    @Synchronized
    fun put(key: String, draft: CommentDraft) {
        drafts[key] = draft
    }

    @Synchronized
    fun remove(key: String) {
        drafts.remove(key)
    }

    @Synchronized
    fun clear() {
        drafts.clear()
        clears++
    }
}
