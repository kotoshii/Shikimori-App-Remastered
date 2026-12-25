package com.gnoemes.shikimori.data.local.draft

import android.content.Context
import com.gnoemes.shikimori.entity.topic.presentation.TopicDraft
import com.gnoemes.shikimori.utils.putString
import com.google.gson.Gson
import com.google.gson.JsonParseException
import javax.inject.Inject
import javax.inject.Singleton

/**
 * The new topic that the user has not sent yet (P15-T6 Q3 a), on the phone until it is sent, deleted, or the user signs out
 * (`AuthHolder.forgetLogin`); the comments' drafts are in memory only ([CommentDraftStore]).
 *
 * A settings file of its own: Android waits until such a file is written before it may close an app that has left the screen. Android's
 * backup does not keep it (backup_rules.xml).
 */
@Singleton
class TopicDraftStore @Inject constructor(
        private val context: Context,
        private val gson: Gson
) {

    private val prefs by lazy { context.getSharedPreferences("topic_draft", Context.MODE_PRIVATE) }

    /** How many times the user has signed out: a form that is still open then must not keep the other login's topic (`CommentDraftStore.clears`). */
    @Volatile
    var clears = 0
        private set

    fun get(): TopicDraft? {
        val json = prefs.getString(DRAFT, null) ?: return null
        return try {
            gson.fromJson(json, TopicDraft::class.java)
        } catch (e: JsonParseException) {
            null
        }
    }

    /** Null for none. */
    fun put(draft: TopicDraft?) = prefs.putString(DRAFT, draft?.let { gson.toJson(it) })

    @Synchronized
    fun clear() {
        put(null)
        clears++
    }

    private companion object {
        const val DRAFT = "DRAFT"
    }
}
