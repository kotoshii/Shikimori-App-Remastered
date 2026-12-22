package com.gnoemes.shikimori.data.local.smiley

import android.content.Context
import android.util.Log
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.entity.comment.domain.Smiley
import com.gnoemes.shikimori.utils.appendHostIfNeed
import org.json.JSONArray
import javax.inject.Inject
import javax.inject.Singleton

/**
 * The site's smileys, in its order. The app carries the list (`res/raw/smileys.json`), so their sheet opens full and
 * without a connection; the Live check says when the site's own changes (`tools/check_smileys.py`).
 */
@Singleton
class SmileySource @Inject constructor(
        private val context: Context
) {

    val smileys: List<Smiley> by lazy {
        try {
            val array = JSONArray(context.resources.openRawResource(R.raw.smileys).bufferedReader().use { it.readText() })
            (0 until array.length()).map { index ->
                val item = array.getJSONObject(index)
                //a space in an address, as the renderer writes it: `:very sad:`
                Smiley(item.getString("bbcode"), item.getString("path").replace(" ", "%20").appendHostIfNeed())
            }
        } catch (e: Exception) {
            //a broken list must not take the input down
            Log.e("SmileySource", "the smileys cannot be read", e)
            emptyList()
        }
    }
}
