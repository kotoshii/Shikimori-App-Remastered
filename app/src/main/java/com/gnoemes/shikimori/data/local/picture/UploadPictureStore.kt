package com.gnoemes.shikimori.data.local.picture

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.net.Uri
import com.bumptech.glide.load.DecodeFormat
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.gnoemes.shikimori.entity.editor.domain.PreparedPicture
import com.gnoemes.shikimori.utils.images.GlideApp
import io.reactivex.Single
import java.io.File
import java.io.IOException
import java.util.UUID
import javax.inject.Inject

/**
 * Makes the user's pictures ready for the upload (P15-T1 spec §4.1). Every one is read and saved again, so what leaves
 * the phone is the pixels alone, without what the camera wrote next to them (EXIF: often the place and the time). It is
 * at most [MAX_SIDE] pixels on a side, all the server keeps, and at most [MAX_BYTES], the site's own limit.
 *
 * The files stay in the app's cache until the picture is uploaded or dropped; whoever asked for a file deletes it.
 */
class UploadPictureStore @Inject constructor(
        private val context: Context
) {

    private val folder: File
        get() = File(context.cacheDir, FOLDER)

    /** The picture at [address], a `content://` one from the phone's picker; an error when it cannot be read. */
    fun prepare(address: String): Single<PreparedPicture> = Single.create { emitter ->
        val picture = save(Uri.parse(address))
        //dropped while it was being saved: nobody is left to delete it
        if (emitter.isDisposed) picture.file.delete() else emitter.onSuccess(picture)
    }

    /** The files of uploads that ended with the app's process. Before any upload can run. */
    fun clear() {
        folder.deleteRecursively()
    }

    private fun save(address: Uri): PreparedPicture {
        folder.mkdirs()
        //read from a copy on the phone, not from the picker's stream: there Glide can go back over 10 MB at most, and
        //to learn a PNG's size Android may read all of it, so a bigger one could not be opened (P15-T1 stage 5)
        val source = newFile()
        try {
            copy(address, source)
            return save(source)
        } finally {
            source.delete()
        }
    }

    private fun copy(address: Uri, file: File) {
        val picked = context.contentResolver.openInputStream(address) ?: throw IOException("nothing to read at $address")
        picked.use { from -> file.outputStream().use { from.copyTo(it) } }
    }

    private fun save(source: File): PreparedPicture {
        val picked = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(source.path, picked)

        val requests = GlideApp.with(context)
        //Glide turns the picture upright by its EXIF, which the saved file does not have
        val request = requests.asBitmap()
                .load(source)
                //the app's default is a lighter format, for posters
                .format(DecodeFormat.PREFER_ARGB_8888)
                //the pixels of a picture that Android keeps in the graphics memory cannot be read
                .disallowHardwareConfig()
                .diskCacheStrategy(DiskCacheStrategy.NONE)
                .skipMemoryCache(true)
                .centerInside()
                .submit(MAX_SIDE, MAX_SIDE)
        try {
            val bitmap = request.get()
            val file = newFile()
            return PreparedPicture(
                    file = file,
                    mediaType = write(bitmap, picked.outMimeType, file),
                    width = bitmap.width,
                    height = bitmap.height,
                    isShrunk = maxOf(bitmap.width, bitmap.height) < maxOf(picked.outWidth, picked.outHeight)
            )
        } finally {
            requests.clear(request)
        }
    }

    private fun newFile() = File(folder, UUID.randomUUID().toString())

    //a PNG stays one, and a see-through picture of another type becomes one; the rest are photos
    private fun write(bitmap: Bitmap, pickedType: String?, file: File): String {
        val isPng = pickedType == PNG || pickedType != JPEG && bitmap.hasAlpha()
        try {
            if (isPng) {
                write(bitmap, Bitmap.CompressFormat.PNG, PNG_QUALITY, file)
                if (file.length() <= MAX_BYTES) return PNG
            }

            val photo = if (bitmap.hasAlpha()) onWhite(bitmap) else bitmap
            write(photo, Bitmap.CompressFormat.JPEG, JPEG_QUALITY, file)
            if (file.length() > MAX_BYTES) write(photo, Bitmap.CompressFormat.JPEG, JPEG_LOWER_QUALITY, file)
            return JPEG
        } catch (e: IOException) {
            file.delete()
            throw e
        }
    }

    private fun write(bitmap: Bitmap, format: Bitmap.CompressFormat, quality: Int, file: File) {
        val isWritten = file.outputStream().use { bitmap.compress(format, quality, it) }
        if (!isWritten) throw IOException("the picture could not be saved as $format")
    }

    //a JPEG has no see-through pixels: they would come out black
    private fun onWhite(bitmap: Bitmap): Bitmap =
            Bitmap.createBitmap(bitmap.width, bitmap.height, Bitmap.Config.ARGB_8888).also {
                it.eraseColor(Color.WHITE)
                Canvas(it).drawBitmap(bitmap, 0f, 0f, null)
            }

    private companion object {
        const val FOLDER = "upload"
        const val MAX_SIDE = 1920
        const val MAX_BYTES = 4L * 1024 * 1024

        const val JPEG = "image/jpeg"
        const val PNG = "image/png"

        const val PNG_QUALITY = 100
        const val JPEG_QUALITY = 90
        const val JPEG_LOWER_QUALITY = 80
    }
}
