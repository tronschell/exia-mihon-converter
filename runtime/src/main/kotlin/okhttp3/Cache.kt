package okhttp3

import java.io.Closeable
import java.io.File
import java.io.Flushable

/** An extension's own response cache: accepted and left empty, as the app's network stack does the caching. */
class Cache(private val directory: File, private val maxSize: Long) : Closeable, Flushable {
    fun directory(): File = directory
    fun maxSize(): Long = maxSize
    fun size(): Long = 0
    fun initialize() {}
    fun evictAll() {}
    fun delete() {}
    fun isClosed(): Boolean = false
    override fun flush() {}
    override fun close() {}
}
