package eu.kanade.tachiyomi.source.model

import android.net.Uri
import kotlinx.serialization.json.JsonObject
import kotlin.time.Instant

interface SManga {
    var url: String
    var title: String
    var altTitles: List<String>
    var thumbnail_url: String?
    var banner: String?
    var artist: String?
    var author: String?
    var status: Int
    var language: String?
    var originalLanguage: String?
    var contentRating: ContentRating?
    var rating: Rating?
    var description: String?
    var genre: String?
    var genres: List<String>
        get() = genre.splitList()
        set(value) { genre = value.joinToString().ifEmpty { null } }
    var externalLinks: List<ExternalLink>
    var extraInfo: List<ExtraInfo>
    var trackers: Map<Tracker, String>
    var stats: Stats
    var readingMode: ReadingMode?
    var update_strategy: UpdateStrategy
    var memo: JsonObject
    var initialized: Boolean

    class Rating(val score: Int, val votes: Int? = null)

    class ExternalLink(val label: String, val url: String, val language: String? = null)

    class ExtraInfo(val label: String, val value: String)

    enum class Tracker {
        AniList, Bangumi, Comick, Hikka, Kitsu, MangaBaka, MangaUpdates, MyAnimeList, Shikimori, AnimePlanet, NovelUpdates,
    }

    data class Stats(val views: Long? = null, val likes: Long? = null, val followers: Long? = null)

    enum class ContentRating { Everyone, Teen, Mature, Adults }

    enum class ReadingMode { RightToLeft, LeftToRight, LongStrip }

    companion object {
        const val UNKNOWN = 0
        const val ONGOING = 1
        const val COMPLETED = 2
        const val LICENSED = 3
        const val PUBLISHING_FINISHED = 4
        const val CANCELLED = 5
        const val ON_HIATUS = 6
        const val DROPPED = 7
        const val UPCOMING = 8
        fun create(): SManga = SMangaImpl()
    }
}

class SMangaImpl : SManga {
    override var url: String = ""
    override var title: String = ""
    override var altTitles: List<String> = emptyList()
    override var thumbnail_url: String? = null
    override var banner: String? = null
    override var artist: String? = null
    override var author: String? = null
    override var status: Int = 0
    override var language: String? = null
    override var originalLanguage: String? = null
    override var contentRating: SManga.ContentRating? = null
    override var rating: SManga.Rating? = null
    override var description: String? = null
    override var genre: String? = null
    override var externalLinks: List<SManga.ExternalLink> = emptyList()
    override var extraInfo: List<SManga.ExtraInfo> = emptyList()
    override var trackers: Map<SManga.Tracker, String> = emptyMap()
    override var stats: SManga.Stats = SManga.Stats()
    override var readingMode: SManga.ReadingMode? = null
    override var update_strategy: UpdateStrategy = UpdateStrategy.ALWAYS_UPDATE
    override var memo: JsonObject = JsonObject(emptyMap())
    override var initialized: Boolean = false
}

interface SChapter {
    var url: String
    var name: String
    var volume: String?
    var chapter_number: Float
    var number: String?
    var scanlator: String?
    var scanlators: List<String>
        get() = scanlator.splitList()
        set(value) { scanlator = value.joinToString().ifEmpty { null } }
    var thumbnail: Thumbnail?
        get() = null
        set(value) {}
    var date_upload: Long
    var language: String?
    var contentAccess: ContentAccess
    var note: String?
    var stats: Stats
    var hasMusic: Boolean
    var memo: JsonObject

    class Thumbnail(val url: String, val aspectRatio: Double = 1.0)

    data class Stats(val views: Long? = null, val likes: Long? = null)

    sealed interface ContentAccess {
        data object Open : ContentAccess
        data object Unlocked : ContentAccess
        data object Locked : ContentAccess
        data class Scheduled(val unlockAt: Instant) : ContentAccess
    }

    companion object {
        fun create(): SChapter = SChapterImpl()
    }
}

private fun String?.splitList(): List<String> = this?.split(", ")?.map { it.trim() }?.filterNot { it.isBlank() }?.distinct().orEmpty()

class SChapterImpl : SChapter {
    override var url: String = ""
    override var name: String = ""
    override var volume: String? = null
    override var chapter_number: Float = -1f
    override var number: String? = null
    override var scanlator: String? = null
    override var date_upload: Long = 0
    override var language: String? = null
    override var contentAccess: SChapter.ContentAccess = SChapter.ContentAccess.Open
    override var note: String? = null
    override var stats: SChapter.Stats = SChapter.Stats()
    override var hasMusic: Boolean = false
    override var memo: JsonObject = JsonObject(emptyMap())
}

class Page(
    val index: Int,
    val url: String = "",
    var imageUrl: String? = null,
    var uri: Uri? = null,
) {
    var musicKey: String? = null

    constructor(url: String = "", imageUrl: String? = null, musicKey: String? = null) : this(0, url, imageUrl) {
        this.musicKey = musicKey
    }
}

sealed class Filter<T>(val name: String, var state: T) {
    open class Header(name: String) : Filter<Any>(name, 0)
    open class Separator(name: String = "") : Filter<Any>(name, 0)
    abstract class Select<V>(name: String, val values: Array<V>, state: Int = 0) : Filter<Int>(name, state)
    abstract class Text(name: String, state: String = "") : Filter<String>(name, state)
    abstract class CheckBox(name: String, state: Boolean = false) : Filter<Boolean>(name, state)
    abstract class TriState(name: String, state: Int = STATE_IGNORE) : Filter<Int>(name, state) {
        fun isIgnored() = state == STATE_IGNORE
        fun isIncluded() = state == STATE_INCLUDE
        fun isExcluded() = state == STATE_EXCLUDE

        companion object {
            const val STATE_IGNORE = 0
            const val STATE_INCLUDE = 1
            const val STATE_EXCLUDE = 2
        }
    }
    abstract class Group<V>(name: String, state: List<V>) : Filter<List<V>>(name, state)
    abstract class Sort(name: String, val values: Array<String>, state: Selection? = null) : Filter<Sort.Selection?>(name, state) {
        data class Selection(val index: Int, val ascending: Boolean)
    }

    override fun toString(): String = "${javaClass.simpleName}($name)"
}

data class FilterList(val list: List<Filter<*>>) : List<Filter<*>> by list {
    constructor(vararg fs: Filter<*>) : this(if (fs.isNotEmpty()) fs.asList() else emptyList())
}

class MangasPage(val mangas: List<SManga>, val hasNextPage: Boolean) {
    operator fun component1(): List<SManga> = mangas
    operator fun component2(): Boolean = hasNextPage
    fun copy(mangas: List<SManga> = this.mangas, hasNextPage: Boolean = this.hasNextPage): MangasPage = MangasPage(mangas, hasNextPage)
}

class SMangaUpdate(
    val manga: suspend () -> SManga,
    val chapters: suspend () -> List<SChapter>,
    val related: (suspend () -> List<SManga>)? = null,
) {
    constructor(manga: SManga, chapters: List<SChapter>, related: List<SManga>? = null) :
        this({ manga }, { chapters }, related?.let { list -> suspend { list } })

    constructor(manga: SManga, chapters: suspend () -> List<SChapter>, related: (suspend () -> List<SManga>)? = null) :
        this({ manga }, chapters, related)

    constructor(manga: SManga, chapters: List<SChapter>) : this({ manga }, { chapters })
}

enum class UpdateStrategy { ALWAYS_UPDATE, ONLY_FETCH_ONCE }
