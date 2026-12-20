package com.gnoemes.shikimori.domain.topic

import com.gnoemes.shikimori.entity.topic.domain.Topic
import io.reactivex.Single

/** «Контент» of the homepage: the topics of contests, critiques, articles and collections. */
interface ContentTopicsInteractor {

    /** The contests that go on now, then the newest critique, the newest article and the newest collection. */
    fun getNewest(): Single<List<Topic>>

    /** The whole list, as the site's home page has it: the contests that go on now, then 12 lines ([ContentLines]). */
    fun getAll(): Single<List<Topic>>
}
