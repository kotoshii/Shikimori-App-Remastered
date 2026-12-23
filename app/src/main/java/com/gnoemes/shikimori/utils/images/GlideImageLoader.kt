package com.gnoemes.shikimori.utils.images

import android.content.Context
import android.graphics.Bitmap
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.view.View
import android.widget.ImageView
import com.bumptech.glide.Priority
import com.bumptech.glide.load.DataSource
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.bumptech.glide.load.engine.GlideException
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.DownsampleStrategy
import com.bumptech.glide.load.resource.gif.GifDrawable
import com.bumptech.glide.request.RequestListener
import com.bumptech.glide.request.target.CustomTarget
import com.bumptech.glide.request.target.Target
import com.bumptech.glide.request.transition.Transition
import com.gnoemes.shikimori.utils.images.blur.BlurTransformation
import java.io.File
import javax.inject.Inject

class GlideImageLoader @Inject constructor(
        private val context: Context
) : ImageLoader {

    val glide = GlideApp.with(context)

    override fun setCircleImage(image: ImageView, url: String?) {
        val target = PictureTarget(image)
        GlideApp.with(image)
                .asBitmap()
                .load(url)
                .dontAnimate()
                .listener(target)
                .into(target)
    }

    override fun setImageWithPlaceHolder(image: ImageView, url: String?) {
        val target = PictureTarget(image)
        GlideApp.with(image)
                .asBitmap()
                .load(url)
                .listener(target)
                .centerCrop()
                .into(target)
    }

    //a list's poster, at the size the view is laid out at: one size per poster in a list, so a poster
    //scrolled back into view comes from memory. It was asked at half the measured size, and at full size
    //by a view not measured yet - two sizes of one poster in memory, and every one blurry (P10-T3 Q13)
    override fun setImageListItem(image: ImageView, url: String?, blurred: Boolean, onReady: ((Bitmap) -> Unit)?) {
        val target = PictureTarget(image, onReady).apply { waitForLayout() }
        GlideApp.with(image)
                .asBitmap()
                .dontAnimate()
                .run { if (blurred) transform(CenterCrop(), BlurTransformation()) else centerCrop() }
                //the pixels of a picture that Android keeps in the graphics memory cannot be read
                .run { if (onReady != null) disallowHardwareConfig() else this }
                .load(url)
                .listener(target)
                .into(target)
    }

    override fun setBlurredImage(image: ImageView, url: String?, radius : Int, sampling : Int) {
        GlideApp.with(image)
                .asBitmap()
                .load(url)
                .transform(BlurTransformation(radius, sampling))
                .priority(Priority.HIGH)
                .dontAnimate()
                .into(image)
    }

    //through PictureTarget as setCircleImage, so a failed logo follows the app's rule (design system SPEC §6 item 13)
    override fun setBlurredCircleImage(image: ImageView, url: String?, radius: Int, sampling: Int) {
        val target = PictureTarget(image)
        GlideApp.with(image)
                .asBitmap()
                .load(url)
                .transform(BlurTransformation(radius, sampling))
                .dontAnimate()
                .listener(target)
                .into(target)
    }

    override fun setPreparedPicture(image: ImageView, picture: File) {
        GlideApp.with(image)
                .asBitmap()
                .load(picture)
                .diskCacheStrategy(DiskCacheStrategy.NONE)
                .centerCrop()
                .into(image)
    }

    override fun clearImage(image: ImageView) {
        glide.clear(image)
    }

    override fun loadTextPicture(view: View, url: String, size: Int, onReady: (Drawable) -> Unit): ImageRequest {
        val target = object : CustomTarget<Drawable>(size, size) {
            override fun onResourceReady(resource: Drawable, transition: Transition<in Drawable>?) {
                (resource as? GifDrawable)?.setLoopCount(GifDrawable.LOOP_FOREVER)
                onReady(resource)
            }

            override fun onLoadCleared(placeholder: Drawable?) = Unit
        }
        val requests = GlideApp.with(view)
        //no dontAnimate(): in Glide 4 it decodes a GIF as one still frame (GifOptions.DISABLE_ANIMATION)
        requests.load(url).into(target)
        return object : ImageRequest {
            override fun cancel() = requests.clear(target)
        }
    }

    //the loaded size is read from the picture itself: a drawable's intrinsic size can be scaled by density
    override fun setTextImage(image: ImageView, url: String, maxWidth: Int, maxHeight: Int, onSize: (width: Int, height: Int) -> Unit, onFailed: () -> Unit) {
        GlideApp.with(image)
                .load(url)
                .override(maxWidth, maxHeight)
                //smaller than asked stays as it is; the view scales it to the size it gave itself
                .downsample(DownsampleStrategy.CENTER_INSIDE)
                .dontTransform()
                .listener(object : RequestListener<Drawable> {
                    override fun onLoadFailed(e: GlideException?, model: Any?, target: Target<Drawable>?, isFirstResource: Boolean): Boolean {
                        onFailed()
                        return false
                    }

                    override fun onResourceReady(resource: Drawable, model: Any?, target: Target<Drawable>?, dataSource: DataSource?, isFirstResource: Boolean): Boolean {
                        when (resource) {
                            is BitmapDrawable -> onSize(resource.bitmap.width, resource.bitmap.height)
                            else -> onSize(resource.intrinsicWidth, resource.intrinsicHeight)
                        }
                        return false
                    }
                })
                .into(image)
    }
}