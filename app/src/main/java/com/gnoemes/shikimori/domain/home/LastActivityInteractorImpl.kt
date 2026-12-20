package com.gnoemes.shikimori.domain.home

import com.gnoemes.shikimori.data.repository.rates.RatesRepository
import com.gnoemes.shikimori.data.repository.user.UserRepository
import com.gnoemes.shikimori.entity.common.domain.LinkedContent
import com.gnoemes.shikimori.entity.home.domain.LastActivity
import com.gnoemes.shikimori.entity.user.domain.UserHistory
import com.gnoemes.shikimori.utils.applyErrorHandlerAndSchedulers
import io.reactivex.Maybe
import javax.inject.Inject

class LastActivityInteractorImpl @Inject constructor(
        private val userRepository: UserRepository,
        private val ratesRepository: RatesRepository
) : LastActivityInteractor {

    override fun getLast(): Maybe<LastActivity> =
            userRepository.getMyUserId()
                    .flatMap { userRepository.getHistory(it, 1, HISTORY_SIZE) }
                    .flatMapMaybe { page -> findLast(page.items) }
                    .applyErrorHandlerAndSchedulers()

    private fun findLast(entries: List<UserHistory>): Maybe<LastActivity> {
        entries.forEach { entry -> entry.target?.let { return withRate(entry, it) } }
        return Maybe.empty()
    }

    private fun withRate(entry: UserHistory, title: LinkedContent): Maybe<LastActivity> =
            ratesRepository.getMyRate(title.linkedId, title.linkedType)
                    .map { LastActivity(entry, title, it) }
                    .defaultIfEmpty(LastActivity(entry, title, null))

    private companion object {
        //the registration, an import and a clearing of the history have no title: a few entries, to look past them
        const val HISTORY_SIZE = 5
    }
}
