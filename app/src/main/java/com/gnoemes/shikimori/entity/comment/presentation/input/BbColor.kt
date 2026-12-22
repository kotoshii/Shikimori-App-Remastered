package com.gnoemes.shikimori.entity.comment.presentation.input

import androidx.annotation.StringRes
import com.gnoemes.shikimori.R

/** The site editor's ten colours, with its names (P15-T1 spec §3.6). [hex] is what goes into the text. */
enum class BbColor(val hex: String, @StringRes val label: Int) {
    YELLOW("#fff200", R.string.comment_color_yellow),
    ORANGE("#fc6600", R.string.comment_color_orange),
    RED("#d30000", R.string.comment_color_red),
    PINK("#fc0fc0", R.string.comment_color_pink),
    PURPLE("#b200de", R.string.comment_color_purple),
    BLUE("#0018f9", R.string.comment_color_blue),
    GREEN("#3bb143", R.string.comment_color_green),
    BROWN("#7c4700", R.string.comment_color_brown),
    GREY("#828282", R.string.comment_color_grey),
    BLACK("#000000", R.string.comment_color_black)
}
