package com.gnoemes.shikimori.presentation.view.settings

import android.content.Context
import android.graphics.Rect
import android.text.InputType
import android.view.LayoutInflater
import android.view.WindowManager
import com.afollestad.materialdialogs.MaterialDialog
import com.afollestad.materialdialogs.WhichButton
import com.afollestad.materialdialogs.actions.setActionButtonEnabled
import com.afollestad.materialdialogs.customview.customView
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.databinding.DialogSiteDomainBinding
import com.gnoemes.shikimori.presentation.presenter.settings.SiteDomainForm
import com.gnoemes.shikimori.presentation.presenter.settings.SiteDomainState
import com.gnoemes.shikimori.utils.DialogField
import com.gnoemes.shikimori.utils.FieldBox
import com.gnoemes.shikimori.utils.FieldNote
import com.gnoemes.shikimori.utils.cancelButton
import com.gnoemes.shikimori.utils.materialDialog
import com.gnoemes.shikimori.utils.network.SiteAddress
import io.reactivex.Single

/**
 * «Домен Shikimori»: asks where the site is now. [check] says whether it answers at a domain, on the main thread; [onChange] gets the
 * domain to move to, which closes the app.
 *
 * As [com.gnoemes.shikimori.utils.fieldsDialog], it has to be closed with the screen that shows it.
 */
class SiteDomainDialog(
        private val context: Context,
        isSignedIn: Boolean,
        check: (String) -> Single<String>,
        private val onChange: (String) -> Unit
) {

    private val form = SiteDomainForm(check, ::show, ::save)

    private val content = DialogSiteDomainBinding.inflate(LayoutInflater.from(context))

    private val box = FieldBox(content.domainField, DialogField(
            value = SiteAddress.domain,
            note = R.string.settings_site_domain_input_hint,
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_URI,
            onTextChanged = { form.onTextChanged(it) }))

    private val dialog: MaterialDialog

    init {
        val notes = listOfNotNull(
                R.string.settings_site_domain_restart,
                R.string.settings_site_domain_sign_in.takeIf { isSignedIn })
        content.restartNote.text = notes.joinToString(" ") { context.getString(it) }

        dialog = context.materialDialog().show {
            title(R.string.settings_site_domain_title)
            customView(view = content.root, scrollable = true)
            noAutoDismiss()
            positiveButton(R.string.settings_site_domain_check) { form.onConfirm(box.text) }
            cancelButton { dismiss() }
            //the library advises against a third button; the user asked for it (P17-T6)
            @Suppress("DEPRECATION")
            neutralButton(R.string.settings_site_domain_reset) { change(SiteAddress.default) }
            setActionButtonEnabled(WhichButton.NEUTRAL, SiteAddress.domain != SiteAddress.default)
            setOnDismissListener { form.close() }
        }
        //after show(), which sets the window's mode itself: the page over the keyboard scrolls
        dialog.window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
    }

    fun dismiss() = dialog.dismiss()

    private fun show(state: SiteDomainState) {
        dialog.setActionButtonEnabled(WhichButton.POSITIVE, state != SiteDomainState.Checking)
        dialog.positiveButton(if (state is SiteDomainState.Available) R.string.settings_site_domain_save else R.string.settings_site_domain_check)

        when (state) {
            SiteDomainState.Unchecked -> box.showOwnNote()
            SiteDomainState.Empty -> showFound(R.string.settings_site_domain_empty, FieldNote.ERROR)
            SiteDomainState.NotDomain -> showFound(R.string.settings_hosting_filter_input_error, FieldNote.ERROR)
            SiteDomainState.Checking -> showFound(R.string.settings_site_domain_checking, FieldNote.PLAIN)
            SiteDomainState.Unavailable -> showFound(R.string.settings_site_domain_unavailable, FieldNote.ERROR)
            is SiteDomainState.Available -> showAvailable(state)
        }
    }

    private fun showAvailable(state: SiteDomainState.Available) {
        if (state.redirectedFrom == null) return showFound(R.string.settings_site_domain_available, FieldNote.GOOD)

        //the form hears of this text too, and says the same again
        if (box.text != state.domain) box.text = state.domain
        showFound(context.getString(R.string.settings_site_domain_redirected, state.redirectedFrom, state.domain), FieldNote.GOOD)
    }

    private fun showFound(note: Int, look: FieldNote) = showFound(context.getString(note), look)

    private fun showFound(note: String, look: FieldNote) {
        box.showFound(note, look)
        //with the keyboard open the line can be under the edge of the page
        content.domainField.root.let { it.post { it.requestRectangleOnScreen(Rect(0, 0, it.width, it.height)) } }
    }

    private fun save(domain: String) = if (domain == SiteAddress.domain) dismiss() else change(domain)

    private fun change(domain: String) {
        //until the downloads have stopped and the app closes
        WhichButton.values().forEach { dialog.setActionButtonEnabled(it, false) }
        onChange(domain)
    }
}
