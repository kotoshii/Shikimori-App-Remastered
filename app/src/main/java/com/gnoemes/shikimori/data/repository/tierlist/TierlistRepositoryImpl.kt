package com.gnoemes.shikimori.data.repository.tierlist

import com.gnoemes.shikimori.data.local.preference.SettingsSource
import com.gnoemes.shikimori.data.network.GraphqlApi
import com.gnoemes.shikimori.data.network.SiteApi
import com.gnoemes.shikimori.data.repository.common.SiteLogin
import com.gnoemes.shikimori.data.repository.tierlist.converter.TierlistCardsConverter
import com.gnoemes.shikimori.data.repository.tierlist.converter.TierlistPageConverter
import com.gnoemes.shikimori.entity.app.domain.exceptions.CensoredPageException
import com.gnoemes.shikimori.entity.common.data.graphql.GraphqlRequest
import com.gnoemes.shikimori.entity.common.domain.Page
import com.gnoemes.shikimori.entity.common.domain.Type
import com.gnoemes.shikimori.entity.tierlist.domain.Tierlist
import com.gnoemes.shikimori.entity.tierlist.domain.TierlistEntry
import com.gnoemes.shikimori.entity.tierlist.domain.TierlistFillers
import com.gnoemes.shikimori.entity.tierlist.domain.TierlistPreview
import com.gnoemes.shikimori.entity.topic.domain.TierlistCard
import com.gnoemes.shikimori.utils.network.isCensoredPage
import io.reactivex.Observable
import io.reactivex.Single
import okhttp3.ResponseBody
import retrofit2.HttpException
import retrofit2.Response
import javax.inject.Inject

class TierlistRepositoryImpl @Inject constructor(
        private val api: SiteApi,
        private val graphqlApi: GraphqlApi,
        private val cardsConverter: TierlistCardsConverter,
        private val pageConverter: TierlistPageConverter,
        private val siteLogin: SiteLogin,
        private val settingsSource: SettingsSource
) : TierlistRepository {

    override fun getCards(page: Int): Single<Map<Long, TierlistCard>> =
            Single.defer { api.getForumTierlists(page, siteLogin.cookies()) }
                    .map { cardsConverter.convert(it.content) }

    override fun getTierlists(query: Map<String, String>, page: Int): Single<Page<TierlistPreview>> =
            Single.defer { api.getTierlists(page, query, siteLogin.cookies()) }
                    .map { Page(cardsConverter.convertList(it.content), isLast = it.postloader.isNullOrBlank()) }

    override fun getTierlist(id: Long, userId: Long?, isCensored: Boolean): Single<Tierlist> =
            getPage(isCensored) { cookies -> if (userId == null) api.getTierlist(id, cookies) else api.getTierlist(id, userId, cookies) }
                    .map { page -> pageConverter.convert(page.html, page.url) }

    override fun getFillers(id: Long, page: Int, isCensored: Boolean): Single<TierlistFillers> =
            getPage(isCensored) { cookies -> api.getTierlistFillers(id, page, cookies) }
                    .map { pageConverter.convertFillers(it.html) }

    private class SitePage(val html: String, val url: String)

    //the site's cookies go only where a guest is refused: a tierlist that is not 18+ is asked for without them
    private fun getPage(isCensored: Boolean, request: (cookies: String?) -> Single<Response<ResponseBody>>): Single<SitePage> = Single.defer {
        val cookies = siteLogin.cookies()
        if (isCensored || cookies == null) request(cookies).map(this::readPage)
        else request(null).map(this::readPage)
                .onErrorResumeNext { e: Throwable -> if (e is CensoredPageException) request(cookies).map(this::readPage) else Single.error(e) }
    }

    private fun readPage(response: Response<ResponseBody>): SitePage {
        val body = response.body()
        if (!response.isSuccessful || body == null) throw pageError(response)
        return SitePage(body.string(), response.raw().request().url().toString())
    }

    private fun pageError(response: Response<ResponseBody>): Exception =
            if (response.isCensoredPage()) CensoredPageException() else HttpException(response)

    override fun getEntries(type: Type, ids: List<Long>): Single<Map<Long, TierlistEntry>> = Single.defer {
        val queries = ids.chunked(TierlistEntriesQuery.MAX_ENTRIES).map { TierlistEntriesQuery(type, it, settingsSource.allowR18Content) }
        Observable.fromIterable(queries)
                .concatMapSingle { query -> graphqlApi.getEntries(GraphqlRequest(query.text)).map { query.read(it.data) } }
                .collectInto(LinkedHashMap<Long, TierlistEntry>()) { all, entries -> entries.associateByTo(all) { it.id } }
                .map<Map<Long, TierlistEntry>> { it }
    }
}
