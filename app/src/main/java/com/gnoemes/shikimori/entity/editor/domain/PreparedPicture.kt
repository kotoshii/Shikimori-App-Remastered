package com.gnoemes.shikimori.entity.editor.domain

import java.io.File

/**
 * A picture made ready for the upload (`UploadPictureStore`): a [file] in the app's cache with nothing but the pixels,
 * a JPEG or a PNG ([mediaType]), of [width] × [height] pixels. [isShrunk]: the picked one was bigger.
 */
data class PreparedPicture(
        val file: File,
        val mediaType: String,
        val width: Int,
        val height: Int,
        val isShrunk: Boolean
)
