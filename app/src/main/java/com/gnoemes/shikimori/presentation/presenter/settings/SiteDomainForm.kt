package com.gnoemes.shikimori.presentation.presenter.settings

import com.gnoemes.shikimori.utils.HostingFilter
import io.reactivex.Single
import io.reactivex.disposables.Disposable

/** What the dialog «Домен Shikimori» knows about the text in its box. */
sealed class SiteDomainState {
    /** Nothing yet. */
    object Unchecked : SiteDomainState()
    object Empty : SiteDomainState()
    object NotDomain : SiteDomainState()
    object Checking : SiteDomainState()
    object Unavailable : SiteDomainState()

    /** The site answers at [domain], where [redirectedFrom], the domain in the box, sends on to; null when it does not. */
    data class Available(val domain: String, val redirectedFrom: String?) : SiteDomainState()
}

/** The dialog «Домен Shikimori»: a domain can be saved only once the site has answered there ([check]). */
class SiteDomainForm(
        private val check: (String) -> Single<String>,
        private val show: (SiteDomainState) -> Unit,
        private val save: (String) -> Unit
) {

    private var state: SiteDomainState = SiteDomainState.Unchecked
    private var checking: Disposable? = null

    //what the state is about
    private var text: String? = null

    fun onTextChanged(text: String) {
        //a keyboard can write the same text again; and after a redirect the dialog puts the domain into the box itself
        val isSame = text == this.text || text == (state as? SiteDomainState.Available)?.domain
        this.text = text
        if (isSame) return show(state)
        close()
        change(SiteDomainState.Unchecked)
    }

    /** «Проверить», or «Сохранить» after a good check. */
    fun onConfirm(text: String) {
        (state as? SiteDomainState.Available)?.let { return save(it.domain) }

        this.text = text
        val domain = HostingFilter.normalize(text)
        when {
            text.isBlank() -> change(SiteDomainState.Empty)
            domain == null -> change(SiteDomainState.NotDomain)
            else -> start(domain)
        }
    }

    /** Drops the check that is still running. */
    fun close() {
        checking?.dispose()
        checking = null
    }

    private fun start(domain: String) {
        close()
        change(SiteDomainState.Checking)
        checking = check(domain).subscribe(
                { answered -> change(SiteDomainState.Available(answered, domain.takeIf { it != answered })) },
                { change(SiteDomainState.Unavailable) }
        )
    }

    private fun change(state: SiteDomainState) {
        this.state = state
        show(state)
    }
}
