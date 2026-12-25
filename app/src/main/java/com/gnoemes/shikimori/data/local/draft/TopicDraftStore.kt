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
 * (`AuthHolder.forgetLogin`); the comments' drafts are in memory only ([CommentDraftStore]). And the changes of topics whose form is open,
 * for when Android closes the app under it.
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

    fun get(): TopicDraft? = read(DRAFT)

    /** What the user has made of the topic [id] in a form that Android closed with the app. */
    fun getChange(id: Long): TopicDraft? = read(CHANGE + id)

    private fun read(key: String): TopicDraft? {
        val json = prefs.getString(key, null) ?: return null
        return try {
            gson.fromJson(json, TopicDraft::class.java)
        } catch (e: JsonParseException) {
            null
        }
    }

    /** Null for none. */
    fun put(draft: TopicDraft?) = write(DRAFT, draft)

    /** Null for none. */
    fun putChange(id: Long, draft: TopicDraft?) = write(CHANGE + id, draft)

    private fun write(key: String, draft: TopicDraft?) = prefs.putString(key, draft?.let { gson.toJson(it) })

    @Synchronized
    fun clear() {
        prefs.edit().clear().apply()
        clears++
    }

    private companion object {
        const val DRAFT = "DRAFT"
        const val CHANGE = "CHANGE_"
    }
}
