package com.gnoemes.shikimori.utils

import android.content.Context
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.InsetDrawable
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.text.style.RelativeSizeSpan
import androidx.annotation.StringRes
import com.afollestad.materialdialogs.DialogCallback
import com.afollestad.materialdialogs.MaterialDialog
import com.afollestad.materialdialogs.WhichButton
import com.afollestad.materialdialogs.actions.getActionButton
import com.gnoemes.shikimori.R

/**
 * Every material-dialogs dialog of the app starts here. On Amoled a dialog is as black as the screen
 * behind it, so it gets a thin line around it, like the cards there (`themeStrokeWidth`, 0 on the
 * other themes). The library paints the window with its own rounded GradientDrawable and has no border
 * setting, so the line goes onto that drawable (BUGS #17). Its buttons get the app's looks: [keepButtonLooks].
 */
fun Context.materialDialog(): MaterialDialog = MaterialDialog(this).apply {
    val border = context.dimenAttr(R.attr.themeStrokeWidth)
    if (border > 0) {
        val background = window?.decorView?.background
        //newer Android versions can hand the window background back wrapped in an inset
        val shape = (background as? InsetDrawable)?.drawable ?: background
        (shape as? GradientDrawable)?.setStroke(border, context.colorAttr(R.attr.colorDivider))
    }
    keepButtonLooks()
}

/**
 * A dialog's cancel button, in the grey of secondary text, so the action next to it stands out (SPEC.md §5.5
 * `Dialog`). Use it instead of `negativeButton` wherever the negative button only cancels.
 */
fun MaterialDialog.cancelButton(
    @StringRes res: Int = R.string.common_cancel,
    click: DialogCallback? = null
): MaterialDialog {
    negativeButton(res = res, click = click)
    config[BUTTON_COLOR + WhichButton.NEGATIVE.name] = windowContext.colorAttr(R.attr.colorOnPrimarySecondary)
    return this
}

/**
 * The button of an action that deletes or cannot be undone, in `colorError` (SPEC.md §5.5 `Dialog`): the confirming one, or, where
 * the dialog asks to keep something, the negative [which].
 */
fun MaterialDialog.destructiveButton(
    @StringRes res: Int,
    which: WhichButton = WhichButton.POSITIVE,
    click: DialogCallback? = null
): MaterialDialog {
    if (which == WhichButton.NEGATIVE) negativeButton(res = res, click = click) else positiveButton(res = res, click = click)
    config[BUTTON_COLOR + which.name] = windowContext.colorAttr(R.attr.colorError)
    return this
}

/**
 * Offers a file or a folder on the phone, with its whole [path]: the user takes it ([onConfirm]) or picks another one
 * ([onOther], a choice and not a cancel, but drawn as one). Closing the dialog does neither.
 */
fun Context.pathDialog(
    @StringRes titleRes: Int,
    @StringRes textRes: Int,
    path: String,
    @StringRes confirmRes: Int,
    onConfirm: () -> Unit,
    @StringRes otherRes: Int,
    onOther: () -> Unit
) {
    val message = SpannableStringBuilder(getString(textRes)).append("\n")
    val pathStart = message.length
    //an invisible space after each slash: a long path wraps there, not in the middle of a name
    message.append("\n").append(path.replace("/", "/\u200b"))
    message.setSpan(RelativeSizeSpan(PATH_SIZE), pathStart, message.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
    message.setSpan(ForegroundColorSpan(colorAttr(R.attr.colorOnSurface)), pathStart, message.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)

    materialDialog().show {
        title(res = titleRes)
        message(text = message)
        positiveButton(res = confirmRes) { onConfirm() }
        cancelButton(res = otherRes) { onOther() }
    }
}

//14sp in the message's 16sp
private const val PATH_SIZE = 0.875f

//the key of a button's own colour in the dialog's config map, followed by the button's name
private const val BUTTON_COLOR = "shikimori.buttonColor."

/**
 * Each button in its own colour - the theme's `md_color_button_text`, or the one [cancelButton] or
 * [destructiveButton] gave it - and, while it is off, in that colour at 50%, the app's look for a control that is
 * off (`setUsable`). The library's own off look is a fixed grey, which looked like the grey cancel next to it.
 *
 * The library gives every button the theme's colour again each time it measures them
 * (`DialogActionButtonLayout.onMeasure` calls `DialogActionButton.update`), and its grey when it is turned off, so
 * the look is set again before every draw, which comes after any measure and any change; nothing repaints when it
 * is the same already. The colours come from the screen's theme (`windowContext`), where the library reads its
 * button colour too: the dialog's own context carries the library's theme, whose AppCompat parent sets a
 * `colorError` of its own.
 */
private fun MaterialDialog.keepButtonLooks() {
    val themeColor = windowContext.colorAttr(R.attr.md_color_button_text)
    for (which in WhichButton.values()) {
        val button = getActionButton(which)
        button.viewTreeObserver.addOnPreDrawListener {
            button.setTextColor(config[BUTTON_COLOR + which.name] as? Int ?: themeColor)
            button.alpha = if (button.isEnabled) 1f else 0.5f
            true
        }
    }
}
