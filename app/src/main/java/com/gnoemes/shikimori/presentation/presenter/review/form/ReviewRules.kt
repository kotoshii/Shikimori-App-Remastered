package com.gnoemes.shikimori.presentation.presenter.review.form

import android.content.Context
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.entity.common.presentation.richtext.RichText
import com.gnoemes.shikimori.presentation.presenter.common.converter.HtmlContentParser
import javax.inject.Inject

/**
 * The rules of reviews. The app carries them (`res/raw/review_rules.html`): the site shows them only in its own form, from a page that is
 * closed to all others. They are the site's HTML of 2026-12-29, without two spoilers that held a picture and without «Как написать отзыв»,
 * which is about the site's form.
 */
class ReviewRules @Inject constructor(
        private val context: Context,
        private val parser: HtmlContentParser
) {

    /** Reads HTML: call it on a background thread. */
    fun get(): RichText = parser.parse(context.resources.openRawResource(R.raw.review_rules).bufferedReader().use { it.readText() }.trim())
}
