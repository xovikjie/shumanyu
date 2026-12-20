package com.shumanyu.app

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Rect
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.Calendar
import org.jsoup.Jsoup
import kotlin.math.floor

/**
 * Network layer for the two adult sources (JM / IKAN).
 *
 * - IKAN: plain HTML over https://www.ikanhm.top/, images on
 *   https://www.jjmhw13.one/. Verified against the live site 2026-12-20.
 *   Booklist `end=0` = 连载中, `end=1` = 已完结 (site manga-list-bar).
 * - JM: HTML client only, mirroring the open-source JMComic-Crawler-Python
 *   project (MIT). Domains come from the official publish page
 *   (jmcomicgo.org) plus a static fallback list; the permanent redirect
 *   (jm365.work/3YeBdF, follow 301 until 302) is a secondary discovery path.
 *   Cloudflare-challenged hosts are skipped. The encrypted mobile API
 *   client is NOT reimplemented.
 *
 * Both sources are adult content: they are only fetched when
 * [Crawler.adultEnabled] is true (see Crawler dispatch), and they are
 * disabled by default in [Prefs.webSites].
 */
object AdultSources {

    private const val TIMEOUT_MS = 15000
    /** Static fallbacks: SEA / mainland mirrors that currently serve HTML without a CF interstitial. */
    private val JM_DOMAINS = listOf(
        "jmcomic-zzz.one",
        "jmcomic-zzz.org",
        "comic18j-fufi.com",
        "comic18j-bubu.com",
        "comic18j-kiki.com",
        "18comic.vip",
    )
    private const val JM_REDIRECT = "https://jm365.work/3YeBdF"
    private const val JM_PUB_URL = "https://jmcomicgo.org"
    private val JM_DOMAIN_RE = Regex("""[\w-]+\.[\w.-]+(?:/[\w-]+)?""")

    private fun htmlHeaders(referer: String): Map<String, String> = mapOf(
        "User-Agent" to Crawler.UA,
        "Accept" to "text/html,application/xhtml+xml,application/xml;q=0.9,image/avif,image/webp,*/*;q=0.8",
        "Accept-Language" to "zh-CN,zh;q=0.9",
        "Referer" to referer,
        "Cache-Control" to "no-cache",
        "Upgrade-Insecure-Requests" to "1",
    )

    private fun looksLikeCfChallenge(html: String): Boolean {
        val h = html.take(4000)
        return h.contains("Just a moment", ignoreCase = true) ||
            h.contains("cf-mitigated", ignoreCase = true) ||
            h.contains("cdn-cgi/challenge", ignoreCase = true)
    }

    private fun fetchHtml(url: String, referer: String): String? {
        return try {
            val html = Jsoup.connect(url)
                .headers(htmlHeaders(referer))
                .timeout(TIMEOUT_MS)
                .followRedirects(true)
                .ignoreContentType(true)
                .get()
                .html()
            if (looksLikeCfChallenge(html)) {
                AppLog.add("adult", "${runCatching { URL(url).host }.getOrDefault("?")} CfChallenge")
                null
            } else {
                html
            }
        } catch (e: Exception) {
            AppLog.add("adult", "${runCatching { URL(url).host }.getOrDefault("?")} ${e.javaClass.simpleName}")
            null
        }
    }

    // ------------------------------------------------------------------ IKAN

    /**
     * Site booklist bar: end=-1 全部, end=0 连载中, end=1 已完结.
     * [page] is 1-based. Returns null when this category has no further page.
     */
    internal fun ikanListPath(category: String, page: Int = 1): String? {
        val p = page.coerceAtLeast(1)
        return when (category) {
            "最新" -> "/update?page=" + p
            // Site bar: end=-1 全部. Bare booklist matches 连载, so 全部 must pass end=-1.
            "全部" -> "/booklist?page=" + p + "&end=-1"
            "排行" -> if (p <= 1) "/rank" else null
            "连载", "连载中", "連載", "連載中" -> "/booklist?page=" + p + "&end=0"
            "完结", "已完结", "完結", "已完結" -> "/booklist?page=" + p + "&end=1"
            // 推荐: homepage first, then continue into booklist so scroll can keep going.
            else -> if (p <= 1) "/" else "/booklist?page=" + (p - 1) + "&end=0"
        }
    }

    fun fetchIkanList(
        category: String,
        page: Int = 1,
    ): Pair<List<CrawledWork>, String?> {
        val p = page.coerceAtLeast(1)
        // Site end=-1 first page ≈ 连载; build 全部 as 连载∪完结 for this page.
        if (category == "全部") {
            val ongHtml = fetchHtml(AdultParsers.IKAN_WEB + "/booklist?page=" + p + "&end=0", AdultParsers.IKAN_WEB + "/")
            val finHtml = fetchHtml(AdultParsers.IKAN_WEB + "/booklist?page=" + p + "&end=1", AdultParsers.IKAN_WEB + "/")
            if (ongHtml == null && finHtml == null) return emptyList<CrawledWork>() to "无法连接爱看韩漫"
            val merged = LinkedHashMap<String, CrawledWork>()
            if (ongHtml != null) {
                for (w in AdultParsers.parseIkanList(ongHtml, Sites.IKAN, category).map { toWork(it, Sites.IKAN, category) }) {
                    merged.putIfAbsent(w.id, w)
                }
            }
            if (finHtml != null) {
                for (w in AdultParsers.parseIkanList(finHtml, Sites.IKAN, category).map { toWork(it, Sites.IKAN, category) }) {
                    merged.putIfAbsent(w.id, w)
                }
            }
            val items = merged.values.toList()
            return items to if (items.isEmpty()) "未解析到目录" else null
        }
        val path = ikanListPath(category, p) ?: return emptyList<CrawledWork>() to null
        val html = fetchHtml(AdultParsers.IKAN_WEB + path, AdultParsers.IKAN_WEB + "/")
            ?: return emptyList<CrawledWork>() to "无法连接爱看韩漫"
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
            ?: return null to "无法连接爱看韩漫"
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
            ?: return emptyList<String>() to "无法连接爱看韩漫"
        val pages = AdultParsers.parseIkanChapter(html)
        return pages to if (pages.isEmpty()) "未解析到图片" else null
    }

    // -------------------------------------------------------------------- JM

    private var cachedJmDomains: List<String> = emptyList()
    private var jmDomainChecked = false

    private fun jmDomains(): List<String> {
        if (!jmDomainChecked) {
            jmDomainChecked = true
            cachedJmDomains = discoverJmDomains()
        }
        val base = ArrayList<String>()
        base.addAll(cachedJmDomains)
        base.addAll(JM_DOMAINS)
        return base.distinct()
    }

    private fun isJmHost(host: String): Boolean {
        val h = host.lowercase()
        return (h.contains("comic") || h.contains("jm")) &&
            !h.contains("discord") &&
            !h.contains("telegram") &&
            !h.contains("t.me")
    }

    /** Prefer the official publish page; fall back to following the permanent redirect chain. */
    private fun discoverJmDomains(): List<String> {
        val fromPub = discoverJmDomainsFromPub()
        if (fromPub.isNotEmpty()) return fromPub
        val fromRedirect = discoverJmDomainFromRedirect()
        return if (fromRedirect != null) listOf(fromRedirect) else emptyList()
    }

    /**
     * GET jmcomicgo.org (publish page) and collect jm/comic hosts listed there.
     * Mirrors JMComic-Crawler-Python JmModuleConfig.get_html_domain_all.
     */
    private fun discoverJmDomainsFromPub(): List<String> {
        return try {
            val html = fetchHtml(JM_PUB_URL, JM_PUB_URL) ?: return emptyList()
            JM_DOMAIN_RE.findAll(html)
                .map { it.value.trim().trimEnd('/') }
                .map { it.substringBefore("/") } // drop path like jm-uu.cc/ZNPJam (APP download)
                .map { it.lowercase() }
                .filter { isJmHost(it) && '.' in it }
                .filter { !it.endsWith(".png") && !it.endsWith(".css") && !it.endsWith(".js") }
                .distinct()
                .toList()
        } catch (_: Exception) {
            emptyList()
        }
    }

    /**
     * Follow jm365.work/3YeBdF: continue on 301, stop on 302 (upstream get_html_url).
     * Do not keep a one-hop host that only redirects onward to a dead mirror.
     */
    private fun discoverJmDomainFromRedirect(): String? {
        return try {
            var url = JM_REDIRECT
            repeat(8) {
                val conn = URL(url).openConnection() as HttpURLConnection
                conn.connectTimeout = 8000
                conn.readTimeout = 8000
                conn.instanceFollowRedirects = false
                conn.setRequestProperty("User-Agent", Crawler.UA)
                val code = try {
                    conn.responseCode
                } catch (_: Exception) {
                    conn.disconnect()
                    return null
                }
                val loc = conn.getHeaderField("Location").orEmpty()
                conn.disconnect()
                if (code !in listOf(301, 302, 303, 307, 308) || loc.isBlank()) return null
                val next = if (loc.startsWith("http")) loc else URL(URL(url), loc).toString()
                url = next
                if (code == 302) {
                    val host = runCatching { URL(next).host }.getOrNull() ?: return null
                    return host.takeIf { isJmHost(it) }
                }
            }
            runCatching { URL(url).host }.getOrNull()?.takeIf { isJmHost(it) }
        } catch (_: Exception) {
            null
        }
    }

    private fun usableJmHtml(html: String): Boolean {
        if (html.length <= 200 || looksLikeCfChallenge(html)) return false
        // List / album / photo / serialization / search pages all reference /album/ or book-name.
        return html.contains("/album/") || html.contains("book-name") || html.contains("/photo/")
    }

    private fun fetchJm(path: String): Pair<String, String>? {
        for (domain in jmDomains()) {
            val html = fetchHtml("https://$domain$path", "https://$domain/")
            if (html != null && usableJmHtml(html)) {
                // Prefer a domain that actually answered for subsequent calls.
                if (cachedJmDomains.firstOrNull() != domain) {
                    cachedJmDomains = listOf(domain) + cachedJmDomains.filter { it != domain }
                }
                return html to domain
            }
        }
        return null
    }

    /**
     * JM list paths:
     * - 最新 / 推荐: /albums order mr
     * - 热门: /albums order mv
     * - 推荐: homepage / (distinct from 最新)
     * - 连载: site search 連載中
     * - 完结: /serialization/0 (site title: 每周連載更新 - 已完結)
     */
    internal fun jmListPath(category: String, page: Int = 1): String? {
        val p = page.coerceAtLeast(1)
        return when (category) {
            // 推荐: homepage first, then newest albums so the store can keep scrolling.
            "推荐", "推薦" -> if (p <= 1) "/" else "/albums?page=" + (p - 1) + "&o=mr&t=a"
            "最新" -> "/albums?page=" + p + "&o=mr&t=a"
            "热门", "全部" -> "/albums?page=" + p + "&o=mv&t=a"
            "连载", "连载中", "連載", "連載中" ->
                "/search/photos?main_tag=0&search_query=" + URLEncoder.encode("連載中", "UTF-8") + "&page=" + p + "&o=mr&t=a"
            "完结", "已完结", "完結", "已完結" -> if (p <= 1) "/serialization/0" else null
            "每日连载", "每日連載" -> if (p <= 1) "/serialization/" + jmSerializationWeekday() else null
            else -> "/albums?page=" + p + "&o=mr&t=a"
        }
    }

    /** JM serialization uses 1=Mon .. 7=Sun. */
    private fun jmSerializationWeekday(): Int {
        val cal = Calendar.getInstance()
        return when (cal.get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> 1
            Calendar.TUESDAY -> 2
            Calendar.WEDNESDAY -> 3
            Calendar.THURSDAY -> 4
            Calendar.FRIDAY -> 5
            Calendar.SATURDAY -> 6
            else -> 7
        }
    }

    fun fetchJmList(
        category: String,
        page: Int = 1,
    ): Pair<List<CrawledWork>, String?> {
        val path = jmListPath(category, page) ?: return emptyList<CrawledWork>() to null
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
        // series_id is album id for scramble; 0 means single-chapter album — use var aid / photoId.
        val seriesId = Regex("""var series_id = (\d+);""").find(html)?.groupValues?.get(1)
        val aidVar = Regex("""var aid = (\d+);""").find(html)?.groupValues?.get(1)
        val albumId = when {
            !seriesId.isNullOrBlank() && seriesId != "0" -> seriesId
            !aidVar.isNullOrBlank() && aidVar != "0" -> aidVar
            else -> photoId
        }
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
            host.contains("18comic") || host.contains("jmcomic") || host.contains("comic18j") ||
                host.contains("jmdanjonproxy") || host.contains("jmapiproxy") ||
                host.contains("cdn-msp") || host.contains("cdnutc") || host.contains("cdngwc") ->
                "https://jmcomic-zzz.one/"
            host.contains("copy") -> "https://www.copy5000.com/"
            host.isNotBlank() -> "https://$host/"
            else -> "https://jmcomic-zzz.one/"
        }
    }
}
