package com.gnoemes.shikimori.utils.images

import android.graphics.Bitmap
import android.graphics.drawable.Drawable
import android.view.View
import android.widget.ImageView
import java.io.File

interface ImageLoader {

    fun setCircleImage(image : ImageView, url : String?)

    fun setImageWithPlaceHolder(image: ImageView, url: String?)

    /**
     * [blurred]: the picture hints at itself only (a collection marked as spoilers). [onReady] gets the picture once it is
     * shown, to read its colours.
     */
    fun setImageListItem(image: ImageView, url: String?, blurred: Boolean = false, onReady: ((Bitmap) -> Unit)? = null)

    fun setBlurredImage(image : ImageView, url : String?,  radius : Int = 25, sampling : Int = 1)

    fun setBlurredCircleImage(image : ImageView, url : String?, radius : Int = 25, sampling : Int = 1)

    /** A picture of the user's made ready for the upload (`UploadPictureStore`); no other copy of it is kept on the disk. */
    fun setPreparedPicture(image: ImageView, picture: File)

    fun clearImage(image: ImageView)

    /**
     * A picture drawn inside a line of user text (a smiley, an avatar), [size] pixels square at most. An
     * animated GIF comes as a drawable that animates once started. The load ends with [view]'s screen, or
     * with [ImageRequest.cancel].
     */
    fun loadTextPicture(view: View, url: String, size: Int, onReady: (Drawable) -> Unit): ImageRequest

    /**
     * An image in user text, never larger than [maxWidth]×[maxHeight] pixels and never enlarged; an
     * animated GIF animates. [onSize] gets the loaded picture's size in pixels, [onFailed] runs when it
     * could not load.
     */
    fun setTextImage(image: ImageView, url: String, maxWidth: Int, maxHeight: Int, onSize: (width: Int, height: Int) -> Unit, onFailed: () -> Unit)
}

/** A load that no view owns, stopped by hand. */
interface ImageRequest {
    fun cancel()
}
