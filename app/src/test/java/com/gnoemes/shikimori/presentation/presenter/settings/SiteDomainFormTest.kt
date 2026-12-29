package com.gnoemes.shikimori.presentation.presenter.settings

import io.reactivex.subjects.SingleSubject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test
import java.io.IOException

class SiteDomainFormTest {

    private val checks = ArrayList<Pair<String, SingleSubject<String>>>()
    private val shown = ArrayList<SiteDomainState>()
    private val saved = ArrayList<String>()

    private val form = SiteDomainForm(
            check = { domain -> SingleSubject.create<String>().also { checks.add(domain to it) } },
            show = { shown.add(it) },
            save = { saved.add(it) }
    )

    private val available = SiteDomainState.Available("shikimori.io", null)

    @Test
    fun `a good check turns the button into a save`() {
        form.onConfirm("https://www.shikimori.io/animes")
        assertEquals("shikimori.io", checks.single().first)
        checks.single().second.onSuccess("shikimori.io")
        assertEquals(listOf(SiteDomainState.Checking, available), shown)
        assertEquals(emptyList<String>(), saved)

        form.onConfirm("https://www.shikimori.io/animes")
        assertEquals(listOf("shikimori.io"), saved)
        assertEquals(1, checks.size)
    }

    @Test
    fun `a site that does not answer can be checked again`() {
        form.onConfirm("shikimori.io")
        checks.single().second.onError(IOException())
        assertEquals(SiteDomainState.Unavailable, shown.last())

        form.onConfirm("shikimori.io")
        assertEquals(2, checks.size)
        assertEquals(emptyList<String>(), saved)
    }

    @Test
    fun `no check without a domain, and each mistake has its own answer`() {
        form.onConfirm("  ")
        form.onConfirm("shikimori")
        assertEquals(listOf(SiteDomainState.Empty, SiteDomainState.NotDomain), shown)
        assertEquals(0, checks.size)
    }

    @Test
    fun `another text needs a check of its own`() {
        form.onConfirm("shikimori.io")
        checks.single().second.onSuccess("shikimori.io")
        form.onTextChanged("shikimori.i")
        assertEquals(SiteDomainState.Unchecked, shown.last())

        form.onTextChanged("shikimori.io")
        assertEquals(SiteDomainState.Unchecked, shown.last())
        form.onConfirm("shikimori.io")
        assertEquals(2, checks.size)
        assertEquals(emptyList<String>(), saved)
    }

    @Test
    fun `another text drops the check that runs`() {
        form.onConfirm("shikimori.io")
        val check = checks.single().second
        form.onTextChanged("shikimori.org")
        assertFalse(check.hasObservers())
        check.onSuccess("shikimori.io")
        assertEquals(listOf(SiteDomainState.Checking, SiteDomainState.Unchecked), shown)
    }

    @Test
    fun `the same text again changes nothing`() {
        form.onConfirm("shikimori.io")
        form.onTextChanged("shikimori.io")
        assertEquals(SiteDomainState.Checking, shown.last())
        checks.single().second.onSuccess("shikimori.io")
        form.onTextChanged("shikimori.io")
        assertEquals(available, shown.last())
    }

    @Test
    fun `after a redirect the domain in the box is the one to save`() {
        form.onConfirm("shikimori.one")
        checks.single().second.onSuccess("shikimori.io")
        val moved = SiteDomainState.Available("shikimori.io", "shikimori.one")
        assertEquals(moved, shown.last())

        //the dialog writes it into the box
        form.onTextChanged("shikimori.io")
        assertEquals(moved, shown.last())
        form.onConfirm("shikimori.io")
        assertEquals(listOf("shikimori.io"), saved)
    }

    @Test
    fun `a closed dialog hears nothing`() {
        form.onConfirm("shikimori.io")
        form.close()
        assertFalse(checks.single().second.hasObservers())
    }
}
