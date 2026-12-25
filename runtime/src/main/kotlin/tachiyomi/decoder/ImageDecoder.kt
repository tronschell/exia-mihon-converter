package tachiyomi.decoder

import android.graphics.Bitmap
import android.graphics.Rect
import java.io.InputStream

/** The host's image decoder, on the app's image engine. */
class ImageDecoder private constructor(private val image: Bitmap) {
    val width: Int get() = image.getWidth()
    val height: Int get() = image.getHeight()

    fun decode(region: Rect = Rect(0, 0, width, height), sampleSize: Int = 1): Bitmap? =
        Bitmap.createScaledBitmap(
            Bitmap.createBitmap(image, region.left, region.top, region.width(), region.height()),
            maxOf(1, region.width() / sampleSize), maxOf(1, region.height() / sampleSize), true,
        )

    fun recycle() { image.recycle() }

    companion object {
        fun newInstance(stream: InputStream, cropBorders: Boolean = false, displayProfile: ByteArray? = null): ImageDecoder? =
            Bitmap.decode(stream.readBytes())?.let(::ImageDecoder)
    }
}
