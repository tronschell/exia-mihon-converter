package ca.mpreg.imagedecoder

import java.io.Closeable
import java.io.InputStream
import java.nio.ByteBuffer

/** Mihon's newer decoder, reported missing as on older apps: extensions then use tachiyomi.decoder.ImageDecoder. */
class ImageDecoder private constructor() : Closeable {
    val isHdr: Boolean get() = false
    fun decodeNext(): Frame = throw NoClassDefFoundError("ca.mpreg.imagedecoder.ImageDecoder")
    override fun close() {}

    class Frame private constructor(val width: Int, val height: Int, val image: ByteBuffer) : Closeable {
        override fun close() {}
    }

    companion object {
        fun open(stream: InputStream, hdr: Boolean = false): ImageDecoder =
            throw NoClassDefFoundError("ca.mpreg.imagedecoder.ImageDecoder")
    }
}
