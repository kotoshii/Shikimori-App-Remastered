package com.gnoemes.shikimori.data.repository.common

import com.gnoemes.shikimori.data.network.SiteApi
import com.gnoemes.shikimori.entity.app.domain.Constants
import io.reactivex.Single
import retrofit2.HttpException
import java.util.concurrent.TimeUnit
import javax.inject.Inject

/**
 * Whether the api answers at a domain. Nothing here looks at whose site it is: which domain to use is the user's own decision
 * (P17-T6 Q1).
 */
class SiteCheck @Inject constructor(
        private val api: SiteApi
) {

    /** The domain that answered: [domain] itself, or the one it redirects to. An error when none did. */
    fun check(domain: String): Single<String> =
            api.getAnswer("https://$domain/$ANY_ANSWER")
                    //in all: a blocked domain keeps each of its addresses waiting
                    .timeout(Constants.DEFAULT_TIMEOUT.toLong(), TimeUnit.SECONDS)
                    .map { response ->
                        val address = response.raw().request().url()
                        //the app asks over https only
                        if (response.code() != HTTP_OK || !address.isHttps) throw HttpException(response)
                        address.host()
                    }

    private companion object {
        //not the main page, which any site has
        const val ANY_ANSWER = "api/animes/1"
        const val HTTP_OK = 200
    }
}
