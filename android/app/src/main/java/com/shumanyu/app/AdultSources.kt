package com.shumanyu.app

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Rect
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import org.jsoup.Jsoup
import kotlin.math.floor

/**
 * Network layer for the two adult sources (JM / IKAN).
 *
 * - IKAN: plain HTML over https://www.ikanhm.top/, images on
 *   https://www.jjmhw13.one/. Verified against the live site 2026-12-10.
 * - JM: HTML client only, mirroring the open-source JMComic-Crawler-Python
 *   project (MIT). Domains are tried in order; if they all fail, the
 *   permanent-domain redirect (jm365.work/3YeBdF, 301/302 -> current domain)
 *   is used for discovery. The encrypted mobile API client is NOT
 *   reimplemented. 18comic.vip could not be fetched from this environment
 *   (domain blocked by policy), so JM parsing is verified against local
 *   samples built from the upstream project's patterns, NOT against the
 *   live site — see PACKAGING_AND_SOURCES_REPORT.md.
 *
 * Both sources are adult content: they are only fetched when
 * [Crawler.adultEnabled] is true (see Crawler dispatch), and they are
 * disabled by default in [Prefs.webSites].
 */
object AdultSources {

    private const val TIMEOUT_MS = 15000
    private val JM_DOMAINS = listOf("18comic.vip", "www.18comic.vip", "18comic.org")
    private const val JM_REDIRECT = "https://jm365.work/3YeBdF"

    private fun htmlHeaders(referer: String): Map<String, String> = mapOf(
        "User-Agent" to Crawler.UA,
        "Accept" to "text/html,application/xhtml+xml,application/xml;q=0.9,image/avif,image/webp,*/*;q=0.8",
        "Accept-Language" to "zh-CN,zh;q=0.9",
        "Referer" to referer,
    )

    private fun fetchHtml(url: String, referer: String): String? {
        return try {
            Jsoup.connect(url)
                .headers(htmlHeaders(referer))
                .timeout(TIMEOUT_MS)
                .followRedirects(true)
                .ignoreContentType(true)
                .get()
                .html()
        } catch (e: Exception) {
            AppLog.add("adult", "${runCatching { URL(url).host }.getOrDefault("?")} ${e.javaClass.simpleName}")
            null
        }
    }

    // ------------------------------------------------------------------ IKAN

    fun fetchIkanList(category: String): Pair<List<CrawledWork>, String?> {
        val path = when (category) {
            "最新" -> "/update?page=1"
            "全部" -> "/booklist?page=1"
            "排行" -> "/rank"
            else -> "/" // 推荐: homepage (banner + 最新更新 + 阅读排行)
        }
        val html = fetchHtml(AdultParsers.IKAN_WEB + path, AdultParsers.IKAN_WEB + "/")
            ?: return emptyList<CrawledWork>() to "无法连接漫小肆韩漫"
        val items = AdultParsers.parseIkanList(html, Sites.IKAN, category)
            .map { toWork(it, Sites.IKAN, category) }
        return items to if (items.isEmpty()) "未解析到目录" else null
    }

    fun searchIkan(query: String): List<CrawledWork> {
        val html = fetchHtml(
            AdultParsers.IKAN_WEB + "/search?keyword=" + URLEncoder.encode(query, "UTF-8"),
            AdultParsers.IKAN_WEB + "/",
        ) ?: return emptyList()
        return AdultParsers.parseIkanList(html, Sites.IKAN, "搜索")
            .map { toWork(it, Sites.IKAN, "搜索") }
    }

    fun fetchIkanWork(href: String): Pair<FetchedWork?, String?> {
        val html = fetchHtml(href, AdultParsers.IKAN_WEB + "/")
            ?: return null to "无法连接漫小肆韩漫"
        val work = AdultParsers.parseIkanBook(html, Sites.IKAN, href) ?: return null to "未解析到目录"
        val bookId = Regex("""/book/(\d+)""").find(href)?.groupValues?.get(1).orEmpty()
        val chapters = AdultParsers.parseIkanChapters(html, bookId).map {
            CachedChapter(it.id, it.title, it.href, it.index)
        }
        return FetchedWork(
            author = work.author,
            tags = work.tags,
            cover = work.cover,
            description = work.description,
            chapters = chapters,
            title = work.title,
        ) to if (chapters.isEmpty()) "未解析到目录" else null
    }

    fun fetchIkanPages(href: String): Pair<List<String>, String?> {
        val html = fetchHtml(href, AdultParsers.IKAN_WEB + "/")
            ?: return emptyList<String>() to "无法连接漫小肆韩漫"
        val pages = AdultParsers.parseIkanChapter(html)
        return pages to if (pages.isEmpty()) "未解析到图片" else null
    }

    // -------------------------------------------------------------------- JM

    /** Try the known JM web domains in order; fall back to permanent-domain discovery. */
    private var cachedJmDomain: String? = null
    private var jmDomainChecked = false

    private fun jmDomains(): List<String> {
        if (!jmDomainChecked) {
            jmDomainChecked = true
            cachedJmDomain = discoverJmDomain()
        }
        val base = ArrayList<String>()
        if (cachedJmDomain != null) base.add(cachedJmDomain!!)
        base.addAll(JM_DOMAINS)
        return base.distinct()
    }

    /** GET jm365.work/3YeBdF without following redirects; the Location header is the current domain. */
    private fun discoverJmDomain(): String? {
        return try {
            val conn = URL(JM_REDIRECT).openConnection() as HttpURLConnection
            conn.connectTimeout = 8000
            conn.readTimeout = 8000
            conn.instanceFollowRedirects = false
            conn.setRequestProperty("User-Agent", Crawler.UA)
            val loc = conn.getHeaderField("Location").orEmpty()
            conn.disconnect()
            val host = runCatching { URL(if (loc.startsWith("http")) loc else "https://$loc").host }.getOrNull()
            host?.takeIf { it.contains("comic") || it.contains("jm") }
        } catch (_: Exception) {
            null
        }
    }

    private fun fetchJm(path: String): Pair<String, String>? {
        for (domain in jmDomains()) {
            val html = fetchHtml("https://$domain$path", "https://$domain/")
            if (html != null && html.length > 200) return html to domain
        }
        return null
    }

    fun fetchJmList(category: String): Pair<List<CrawledWork>, String?> {
        val path = when (category) {
            "最新" -> "/albums?page=1&o=mr&t=a"
            "热门" -> "/albums?page=1&o=mv&t=a"
            else -> "/albums?page=1&o=mr&t=a" // 推荐
        }
        val got = fetchJm(path) ?: return emptyList<CrawledWork>() to "无法连接禁漫天堂"
        val items = AdultParsers.parseJmList(got.first, Sites.JM, category)
            .map { toWork(it, Sites.JM, category) }
        return items to if (items.isEmpty()) "未解析到目录" else null
    }

    fun searchJm(query: String): List<CrawledWork> {
        val q = query.trim()
        // A bare JM number redirects to the album page; handle it directly.
        if (Regex("""^(?:JM)?\d+$""", RegexOption.IGNORE_CASE).matches(q)) {
            val aid = q.filter { it.isDigit() }
            val got = fetchJm("/album/$aid")
            if (got != null) {
                val parsed = AdultParsers.parseJmAlbum(got.first, Sites.JM, AdultParsers.JM_WEB + "/album/$aid")
                if (parsed != null) return listOf(toWork(parsed.first, Sites.JM, "搜索"))
            }
            return emptyList()
        }
        val path = "/search/photos?main_tag=0&search_query=" + URLEncoder.encode(q, "UTF-8") +
            "&page=1&o=mr&t=a"
        val got = fetchJm(path) ?: return emptyList()
        return AdultParsers.parseJmList(got.first, Sites.JM, "搜索")
            .map { toWork(it, Sites.JM, "搜索") }
    }

    fun fetchJmWork(href: String): Pair<FetchedWork?, String?> {
        val albumId = Regex("""/album/(\d+)""").find(href)?.groupValues?.get(1)
            ?: return null to "无法打开该作品"
        val got = fetchJm("/album/$albumId") ?: return null to "无法连接禁漫天堂"
        val parsed = AdultParsers.parseJmAlbum(got.first, Sites.JM, href) ?: return null to "未解析到目录"
        val (work, chapters, _) = parsed
        return FetchedWork(
            author = work.author,
            tags = work.tags,
            cover = work.cover,
            description = work.description,
            chapters = chapters.map { CachedChapter(it.id, it.title, it.href, it.index) },
            title = work.title,
        ) to if (chapters.isEmpty()) "未解析到目录" else null
    }

    fun fetchJmPages(href: String): Pair<List<String>, String?> {
        val photoId = Regex("""/photo/(\d+)""").find(href)?.groupValues?.get(1)
            ?: return emptyList<String>() to "无法打开该章节"
        val got = fetchJm("/photo/$photoId") ?: return emptyList<String>() to "无法连接禁漫天堂"
        val html = got.first
        // series_id in the photo page is the album id used by the scramble formula.
        val albumId = Regex("""var series_id = (\d+);""").find(html)?.groupValues?.get(1) ?: photoId
        val (pages, _) = AdultParsers.parseJmPhoto(html, photoId, albumId)
        return pages to if (pages.isEmpty()) "未解析到图片" else null
    }

    // ---------------------------------------------------------------- helpers

    private fun toWork(p: ParsedWork, siteId: String, cat: String): CrawledWork = CrawledWork(
        id = p.id,
        siteId = siteId,
        title = p.title,
        cover = p.cover,
        href = p.href,
        author = p.author,
        genres = p.genres,
        cat = cat,
        tags = p.tags,
        description = p.description,
        described = p.description.isNotBlank(),
    )

    /**
     * Port of jmcomic JmImageTool.decode_and_save: the scrambled image is cut
     * into [num] horizontal strips in reverse order; reassemble them upright.
     * [num] == 0 means the image is not scrambled.
     */
    fun unscramble(src: Bitmap, num: Int): Bitmap {
        if (num <= 0) return src
        val w = src.width
        val h = src.height
        val out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(out)
        val over = h % num
        val moveBase = floor(h.toDouble() / num).toInt()
        for (i in 0 until num) {
            var move = moveBase
            val ySrc = h - (move * (i + 1)) - over
            var yDst = move * i
            if (i == 0) move += over else yDst += over
            if (ySrc < 0 || yDst < 0 || yDst + move > h) continue
            canvas.drawBitmap(
                src,
                Rect(0, ySrc, w, ySrc + move),
                Rect(0, yDst, w, yDst + move),
                null,
            )
        }
        return out
    }

    /** Referer for image downloads: the source site, not always 拷贝漫画. */
    fun refererForImage(url: String): String {
        val host = runCatching { URL(url).host.lowercase() }.getOrDefault("")
        return when {
            host.contains("jjmhw13") || host.contains("ikanhm") -> AdultParsers.IKAN_WEB + "/"
            host.contains("18comic") || host.contains("jmdanjonproxy") || host.contains("jmapiproxy") ||
                host.contains("cdn-msp") || host.contains("cdnutc") || host.contains("cdngwc") -> AdultParsers.JM_WEB + "/"
            host.contains("copy") -> "https://www.copy5000.com/"
            host.isNotBlank() -> "https://$host/"
            else -> AdultParsers.JM_WEB + "/"
        }
    }
}
