package com.gnoemes.shikimori.presentation.presenter.link

import com.gnoemes.shikimori.data.local.preference.SettingsSource
import com.gnoemes.shikimori.data.local.preference.secondTitleName
import com.gnoemes.shikimori.data.local.preference.titleName
import com.gnoemes.shikimori.entity.anime.domain.Anime
import com.gnoemes.shikimori.entity.common.domain.LinkedContent
import com.gnoemes.shikimori.entity.common.presentation.LinkRow
import com.gnoemes.shikimori.entity.manga.domain.Manga
import com.gnoemes.shikimori.entity.roles.domain.Character
import com.gnoemes.shikimori.entity.roles.domain.Person
import com.gnoemes.shikimori.presentation.presenter.common.converter.TitleTextConverter
import org.joda.time.DateTime
import javax.inject.Inject

/** What a text or a topic can be linked to, as the link sheet and a topic's form show it; null for anything else, such as a club. */
class LinkRowConverter @Inject constructor(
        private val settings: SettingsSource,
        private val titleTexts: TitleTextConverter
) {

    fun convert(item: LinkedContent): LinkRow? = when (item) {
        is Anime -> title(item, item.nameRu, titleTexts.typeLabel(item.type), item.dateAired)
        is Manga -> title(item, item.nameRu, titleTexts.typeLabel(item.type), item.dateAired)
        is Character -> person(item, item.nameRu)
        is Person -> person(item, item.nameRu)
        else -> null
    }

    //«TV Сериал · 1995»
    private fun title(item: LinkedContent, nameRu: String?, kind: String?, aired: DateTime?) = row(item, nameRu,
            listOfNotNull(kind, aired?.year?.toString()).joinToString(" · ").takeIf { it.isNotEmpty() })

    private fun person(item: LinkedContent, nameRu: String?) = row(item, nameRu,
            settings.secondTitleName(item.linkedName, nameRu).takeIf { it != settings.titleName(item.linkedName, nameRu) })

    private fun row(item: LinkedContent, nameRu: String?, line: String?) =
            LinkRow(item.linkedType, item.linkedId, settings.titleName(item.linkedName, nameRu), line, item.imageUrl)
}
