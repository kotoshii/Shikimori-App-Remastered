package com.gnoemes.shikimori.presentation.presenter.review.form

import com.gnoemes.shikimori.entity.common.domain.Type
import com.gnoemes.shikimori.entity.common.presentation.richtext.LinkTarget
import com.gnoemes.shikimori.presentation.presenter.common.converter.HtmlContentReader
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** The rules that the app carries (`res/raw/review_rules.html`), as the parser reads them. */
class ReviewRulesTest {

    private val rules = HtmlContentReader { name, _ -> name }.read(
            File("src/main/res/raw/review_rules.html").readText().trim()).toString()

    @Test
    fun `all of them are there, with the note and the link to the site's rules`() {
        assertTrue(rules, "Что такое отзывы на Shikimori?" in rules && "[spoiler]Текст[/spoiler]" in rules)
        assertTrue(rules, "Несоблюдение данного пункта" in rules)
        assertTrue(rules, LinkTarget.Screen(Type.TOPIC, 588641).toString() in rules)
        assertFalse(rules, "Image" in rules)
        assertEquals(1, Regex("LabelledSpoiler\\(").findAll(rules).count())
    }
}
