package com.gnoemes.shikimori.data.local.preference

import com.gnoemes.shikimori.entity.anime.domain.Anime
import com.gnoemes.shikimori.entity.common.domain.LinkedContent
import com.gnoemes.shikimori.entity.manga.domain.Manga
import com.gnoemes.shikimori.entity.roles.domain.Character
import com.gnoemes.shikimori.entity.roles.domain.Person
import com.gnoemes.shikimori.utils.nullIfEmpty

/**
 * Settings → «Русские названия»: on, the Russian name, or the original one when there is no Russian
 * name; off, the original. The one copy of this rule - every screen that shows a name calls it.
 */
fun SettingsSource.titleName(name: String, nameRu: String?): String =
        if (isRussianNaming) nameRu.nullIfEmpty() ?: name
        else name

/** The same for whatever a topic or a history entry is about; a club or a user has one name. */
fun SettingsSource.titleName(linked: LinkedContent): String = when (linked) {
    is Anime -> titleName(linked.name, linked.nameRu)
    is Manga -> titleName(linked.name, linked.nameRu)
    is Character -> titleName(linked.name, linked.nameRu)
    is Person -> titleName(linked.name, linked.nameRu)
    else -> linked.linkedName
}

/** The other name, shown under the main one on a title page. */
fun SettingsSource.secondTitleName(name: String, nameRu: String?): String =
        if (isRussianNaming) name
        else nameRu.nullIfEmpty() ?: name
