package android.media

import java.io.Closeable

abstract class MediaDataSource : Closeable {
    abstract fun readAt(position: Long, buffer: ByteArray, offset: Int, size: Int): Int
    abstract fun getSize(): Long
}

/** The app has no video frames to give, so a page that is a video fails as an unreadable one does on Android. */
open class MediaMetadataRetriever {
    fun setDataSource(source: MediaDataSource) { throw RuntimeException("Videos aren't supported") }
    fun extractMetadata(keyCode: Int): String? = null
    fun getFramesAtIndex(frameIndex: Int, numFrames: Int): List<android.graphics.Bitmap> = emptyList()
    fun release() {}
}
