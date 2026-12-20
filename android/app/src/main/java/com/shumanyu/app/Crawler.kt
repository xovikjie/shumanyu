package com.shumanyu.app

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.os.Build
import java.io.BufferedInputStream
import java.io.InputStream
import java.util.zip.GZIPInputStream
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.concurrent.Executors
import org.json.JSONArray
import org.json.JSONObject
import android.content.Context

data class WebSite(
    val id: String,
    val name: String,
    val url: String,
    var enabled: Boolean = true,
    var lastError: String = "",
    var itemCount: Int = 0,
    val kind: String = "html",
)

data class CrawledWork(
    val id: String,
    val siteId: String,
    val title: String,
    val cover: String,
    val href: String,
    val author: String = "",
    val genres: String = "其他",
    val cat: String = "",
    val tags: List<String> = emptyList(),
    val description: String = "",
    val described: Boolean = false,
    val listed: List<String> = emptyList(),
)

data class Progress(
    val chapterId: String,
    val page: Int,
    val percent: Int,
    val at: Long,
)


object AppLog {
    private val lines = ArrayDeque<String>(400)
    private var file: java.io.File? = null
    @Volatile private var ready = false

    fun init(context: Context) {
        if (ready) return
        ready = true
        val f = java.io.File(context.applicationContext.filesDir, "app.log")
        file = f
        val old = runCatching { if (f.exists()) f.readLines().takeLast(320) else emptyList() }.getOrDefault(emptyList())
        synchronized(lines) {
            lines.clear()
            old.forEach { lines.addLast(it) }
        }
        val prev = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { t, e ->
            add("crash", "${t.name} ${e.javaClass.simpleName}: ${e.message}")
            add("crash", e.stackTraceToString().lineSequence().take(12).joinToString(" | "))
            prev?.uncaughtException(t, e)
        }
        add("app", "start ${Build.MANUFACTURER} ${Build.MODEL} sdk=${Build.VERSION.SDK_INT}")
    }

    @Synchronized
    fun add(tag: String, msg: String) {
        val ts = java.text.SimpleDateFormat("MM-dd HH:mm:ss", java.util.Locale.US).format(java.util.Date())
        val line = "$ts [$tag] ${msg.replace("\n", " ").take(300)}"
        lines.addLast(line)
        while (lines.size > 400) lines.removeFirst()
        val f = file ?: return
        runCatching {
            f.appendText(line + "\n")
            if (f.length() > 160_000) {
                f.writeText(lines.joinToString("\n") + "\n")
            }
        }
    }

    @Synchronized
    fun dump(context: Context, sites: List<WebSite> = emptyList()): String {
        init(context)
        val b = StringBuilder()
        b.appendLine("书漫屿 ${appVersion(context)}")
        b.appendLine(java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.US).format(java.util.Date()))
        b.appendLine("device ${Build.MANUFACTURER} ${Build.MODEL} sdk=${Build.VERSION.SDK_INT}")
        b.appendLine("pkg ${context.packageName}")
        if (sites.isNotEmpty()) {
            b.appendLine("sites:")
            for (s in sites) {
                b.appendLine("  ${s.name} kind=${s.kind} enabled=${s.enabled} count=${s.itemCount} err=${s.lastError} url=${s.url}")
            }
        }
        b.appendLine("--- app log ---")
        val stored = runCatching { file?.takeIf { it.exists() }?.readText()?.takeLast(80_000) }.getOrNull().orEmpty()
        if (stored.isBlank() && lines.isEmpty()) b.appendLine("(no app events yet)")
        else if (stored.isNotBlank()) b.appendLine(stored.trim())
        else for (l in lines) b.appendLine(l)
        b.appendLine("--- logcat ---")
        val cat = runCatching {
            val pid = android.os.Process.myPid()
            val proc = Runtime.getRuntime().exec(arrayOf("logcat", "-d", "-t", "250", "--pid=$pid", "*:V"))
            val text = proc.inputStream.bufferedReader().use { it.readText() }
            proc.waitFor()
            text
        }.getOrElse { "logcat failed: ${it.message}" }
        b.appendLine(if (cat.isBlank()) "(logcat empty)" else cat.take(60_000))
        val out = b.toString()
        if (out.isBlank()) return "书漫屿 ${appVersion(context)}\n(empty dump)\n"
        return out
    }

    private fun appVersion(context: Context): String = runCatching {
        val info = if (Build.VERSION.SDK_INT >= 33) {
            context.packageManager.getPackageInfo(
                context.packageName,
                android.content.pm.PackageManager.PackageInfoFlags.of(0),
            )
        } else {
            @Suppress("DEPRECATION")
            context.packageManager.getPackageInfo(context.packageName, 0)
        }
        info.versionName?.ifBlank { null }
    }.getOrNull() ?: "?"
}

data class FetchedWork(
    val author: String,
    val tags: List<String>,
    val cover: String,
    val description: String,
    val chapters: List<CachedChapter>,
    val title: String = "",
)

/** Built-in sources. 拷贝漫画 is the default online source; JM and IKAN are
 *  adult sources, disabled by default and only fetched when the user enables
 *  them in settings ([Crawler.adultEnabled]); novels have no source yet. */
object Sites {
    const val COPY = "copy"
    const val JM = "jm"
    const val IKAN = "ik"
    /** Placeholder id for the 小说 shelf of the store: no novel source is wired in yet. */
    const val NOVEL = "novel"

    val copySite = WebSite(COPY, "拷贝漫画", "https://www.copy5000.com/", true, kind = COPY)
    val jmSite = WebSite(JM, "禁漫天堂", "https://jmcomic-zzz.one/", false, kind = JM)
    val ikanSite = WebSite(IKAN, "爱看韩漫", "https://www.ikanhm.top/", false, kind = IKAN)

    val copyCats = listOf("推荐", "最新", "日榜", "周榜", "月榜", "完结")
    val jmCats = listOf("推荐", "最新", "热门", "连载", "完结")
    val ikanCats = listOf("推荐", "最新", "排行", "全部", "连载", "完结")

    fun isAdultSite(siteId: String): Boolean = siteId == JM || siteId == IKAN

    fun kindOf(site: WebSite): String = if (site.id == COPY || site.kind == COPY) COPY else site.kind

    fun catsFor(site: WebSite?): List<String> = when {
        site == null -> listOf("推荐")
        kindOf(site) == COPY -> copyCats
        site.id == JM -> jmCats
        site.id == IKAN -> ikanCats
        else -> listOf("推荐")
    }

    /** UI label for a store category key. Request keys stay Simplified Chinese. */
    fun catLabel(lang: String, cat: String): String = when (lang) {
        "en" -> when (cat) {
            "推荐" -> "For You"
            "最新" -> "Latest"
            "热门" -> "Popular"
            "排行" -> "Ranking"
            "全部" -> "All"
            "连载" -> "Ongoing"
            "完结" -> "Completed"
            "日榜" -> "Daily"
            "周榜" -> "Weekly"
            "月榜" -> "Monthly"
            "搜索" -> "Search"
            else -> cat
        }
        "zh-TW" -> when (cat) {
            "推荐" -> "推薦"
            "最新" -> "最新"
            "热门" -> "熱門"
            "排行" -> "排行"
            "全部" -> "全部"
            "连载" -> "連載"
            "完结" -> "完結"
            "日榜" -> "日榜"
            "周榜" -> "週榜"
            "月榜" -> "月榜"
            "搜索" -> "搜尋"
            else -> cat
        }
        else -> cat
    }

    /**
     * Novel works open in the novel reader. No novel source exists now; works saved from the
     * removed 笔趣阁 source (site id "biquge") still route there and show its empty state.
     */
    fun isNovelSite(siteId: String): Boolean = siteId == NOVEL || siteId == "biquge"

    fun displayName(site: WebSite): String = site.name.trim()
}

object Crawler {
    const val UA =
        "Mozilla/5.0 (Linux; Android 10; K) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/153.0.0.0 Mobile Safari/537.36"
    private const val LISTING_CAP = 1200
    private const val REMOVED = "该书源已移除"

    /**
     * Master switch for the adult sources (JM / IKAN). Default false: the
     * adult sites are never fetched, listed or searched until the user turns
     * them on in settings. Set from prefs by the UI at startup and on toggle.
     */
    @Volatile var adultEnabled: Boolean = false

    // NOTE: there is deliberately no trust-all fallback here. Images/API use the
    // platform trust store (see network_security_config.xml: system + user anchors).
    // A certificate error now fails that single image/request gracefully (null /
    // friendly error) instead of silently accepting any certificate, which would
    // let a network attacker impersonate the source and serve arbitrary images.

    fun isSafe(raw: String): Boolean = safeSourceUrl(raw)

    fun friendlyError(e: Throwable): String {
        val s = buildString {
            var t: Throwable? = e
            while (t != null) {
                append(t.javaClass.simpleName).append(' ').append(t.message ?: "").append(' ')
                t = t.cause
            }
        }
        return when {
            s.contains("CertPath", true) || s.contains("TrustAnchor", true) ||
                s.contains("SSLHandshake", true) || s.contains("Certificate", true) ||
                s.contains("certificatio", true) -> "网站证书异常，已尝试兼容连接"
            s.contains("UnknownHost") || s.contains("unable to resolve", true) -> "无法解析域名，请检查网络"
            s.contains("timeout", true) || s.contains("timed out", true) -> "连接超时"
            s.contains("ConnectException") || s.contains("Failed to connect") -> "无法连接该网站"
            s.contains("403") -> "源站拒绝访问"
            else -> "网络错误"
        }
    }

    fun fetch(
        url: String,
        siteId: String,
        category: String = "推荐",
        page: Int = 1,
        onPartial: ((List<CrawledWork>) -> Unit)? = null,
    ): Pair<List<CrawledWork>, String?> {
        if (Sites.isAdultSite(siteId) && !adultEnabled) return emptyList<CrawledWork>() to "成人源未开启"
        return try {
            when (siteId) {
                Sites.COPY -> tag(fetchCopy(siteId, category, page, onPartial), category)
                Sites.JM -> tag(AdultSources.fetchJmList(category, page), category)
                Sites.IKAN -> tag(AdultSources.fetchIkanList(category, page), category)
                else -> emptyList<CrawledWork>() to REMOVED
            }
        } catch (e: Exception) {
            val msg = friendlyError(e)
            AppLog.add("list", msg)
            emptyList<CrawledWork>() to msg
        }
    }

    fun search(query: String, sites: List<WebSite>): List<CrawledWork> {
        val q = query.trim()
        if (q.isEmpty()) return emptyList()
        val out = ArrayList<CrawledWork>()
        val seen = HashSet<String>()
        for (site in sites.filter { it.enabled }) {
            val chunk = runCatching {
                when (Sites.kindOf(site)) {
                    Sites.COPY -> searchCopy(q, site.id)
                    Sites.JM -> if (adultEnabled) AdultSources.searchJm(q) else emptyList()
                    Sites.IKAN -> if (adultEnabled) AdultSources.searchIkan(q) else emptyList()
                    else -> emptyList()
                }
            }.getOrDefault(emptyList())
            for (item in tag(chunk to null, "搜索").first) {
                if (seen.add(item.id)) out.add(item)
            }
            if (out.size >= LISTING_CAP) break
        }
        return out
    }

    private fun tag(result: Pair<List<CrawledWork>, String?>, cat: String): Pair<List<CrawledWork>, String?> {
        val (items, err) = result
        return items.map { if (it.cat.isBlank()) it.copy(cat = cat) else it } to err
    }

    fun fetchWork(href: String): Pair<FetchedWork?, String?> {
        if (href.isBlank() || !isSafe(href)) return null to "无法打开该作品"
        if (isAdultHref(href) && !adultEnabled) return null to "成人源未开启"
        return try {
            when {
                isCopyHref(href) -> fetchCopyWork(href)
                isJmHref(href) -> AdultSources.fetchJmWork(href)
                isIkanHref(href) -> AdultSources.fetchIkanWork(href)
                else -> return null to REMOVED
            }
        } catch (e: Exception) {
            val msg = friendlyError(e)
            AppLog.add("fetch", msg)
            null to msg
        }
    }

    fun fetchPages(href: String): Pair<List<String>, String?> {
        if (href.isBlank() || !isSafe(href)) return emptyList<String>() to "无法打开该章节"
        if (isAdultHref(href) && !adultEnabled) return emptyList<String>() to "成人源未开启"
        return try {
            when {
                isCopyChapter(href) -> fetchCopyPages(href)
                isJmChapter(href) -> AdultSources.fetchJmPages(href)
                isIkanChapter(href) -> AdultSources.fetchIkanPages(href)
                else -> emptyList<String>() to REMOVED
            }
        } catch (e: Exception) {
            emptyList<String>() to friendlyError(e)
        }
    }

    private fun isAdultHref(href: String): Boolean = isJmHref(href) || isIkanHref(href)

    private fun isJmHost(href: String): Boolean {
        val h = href.lowercase()
        return h.contains("18comic") || h.contains("jmcomic") || h.contains("comic18j")
    }

    private fun isJmHref(href: String): Boolean =
        isJmHost(href) && href.contains("/album/")

    private fun isJmChapter(href: String): Boolean =
        isJmHost(href) && href.contains("/photo/")

    private fun isIkanHref(href: String): Boolean =
        href.contains("ikanhm.top", true) && href.contains("/book/")

    private fun isIkanChapter(href: String): Boolean =
        href.contains("ikanhm.top", true) && href.contains("/chapter/")

    /** No novel source is connected; the novel reader shows this as its empty state. */
    fun fetchNovel(@Suppress("UNUSED_PARAMETER") href: String): Pair<String, String?> = "" to NO_NOVEL_SOURCE

    const val NO_NOVEL_SOURCE = "暂无小说书源，小说书源后续再接入"

    private val pageRam = object : android.util.LruCache<String, Bitmap>(48 * 1024) {
        override fun sizeOf(key: String, value: Bitmap): Int = (value.byteCount / 1024).coerceAtLeast(1)
    }
    private val pageIo = java.util.concurrent.Executors.newFixedThreadPool(2)

    private fun pageKey(url: String): String {
        val clean = url.substringBefore('#').trim()
        val scramble = Regex("""[#&]s=(\d+)""").find(url)?.groupValues?.get(1) ?: "0"
        return "p8:$clean:$scramble"
    }

    fun peekPage(url: String): Bitmap? {
        if (url.isBlank() || !url.startsWith("http")) return null
        val hit = pageRam.get(pageKey(url)) ?: return null
        return if (hit.isRecycled) null else hit
    }

    fun prefetchPage(url: String) {
        if (url.isBlank() || peekPage(url) != null) return
        pageIo.execute { runCatching { downloadBitmap(url) } }
    }

    fun downloadBitmap(url: String, force: Boolean = false): Bitmap? {
        if (url.isBlank() || !url.startsWith("http")) return null
        val clean = url.substringBefore('#').trim()
        val key = pageKey(url)
        if (!force) {
            pageRam.get(key)?.takeIf { !it.isRecycled }?.let { return it }
            LocalStore.loadCover(key)?.let { disk ->
                val fit = scaleIfHuge(disk)
                if (fit !== disk && !disk.isRecycled) disk.recycle()
                val shown = lean565(fit)
                if (shown !== fit && !fit.isRecycled) fit.recycle()
                pageRam.put(key, shown)
                return shown
            }
        }
        val bytes = downloadBytes(clean) ?: return null
        if (bytes.size < 800) return null
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
        if (bounds.outWidth < 40 || bounds.outHeight < 40) return null
        val opts = BitmapFactory.Options().apply {
            inSampleSize = readerSample(bounds.outWidth, bounds.outHeight)
            inPreferredConfig = Bitmap.Config.RGB_565
            inScaled = false
            inDither = false
        }
        val raw0 = BitmapFactory.decodeByteArray(bytes, 0, bytes.size, opts) ?: return null
        val sample = opts.inSampleSize.coerceAtLeast(1)
        val expectW = (bounds.outWidth / sample).coerceAtLeast(1)
        val expectH = (bounds.outHeight / sample).coerceAtLeast(1)
        if (raw0.width * 10 < expectW * 9 || raw0.height * 10 < expectH * 9) {
            if (!raw0.isRecycled) raw0.recycle()
            return null
        }
        // JM chapter images are cut into horizontal strips in reverse order;
        // the strip count travels in the page URL fragment (#s=N, set by
        // AdultSources.parseJmPhoto). Reassemble before any scaling.
        val scrambleNum = Regex("""[#&]s=(\d+)""").find(url)?.groupValues?.get(1)?.toIntOrNull() ?: 0
        val raw = if (scrambleNum > 0) {
            val fixed = AdultSources.unscramble(raw0, scrambleNum)
            if (fixed !== raw0 && !raw0.isRecycled) raw0.recycle()
            fixed
        } else raw0
        val scaled = scaleIfHuge(raw)
        if (scaled !== raw && !raw.isRecycled) raw.recycle()
        val shown = lean565(scaled)
        if (shown !== scaled && !scaled.isRecycled) scaled.recycle()
        pageRam.put(key, shown)
        pageIo.execute { runCatching { LocalStore.saveCover(key, shown) } }
        return shown
    }

    /** Drops decoded pages and covers held in memory (used by 存储空间 → 清理缓存). */
    fun clearMemory() {
        pageRam.evictAll()
        coverRam.evictAll()
    }

    private val coverRam = object : android.util.LruCache<String, Bitmap>(32 * 1024) {
        override fun sizeOf(key: String, value: Bitmap): Int = (value.byteCount / 1024).coerceAtLeast(1)
    }
    private val coverPool = java.util.concurrent.Executors.newFixedThreadPool(8)
    private val coverDiskIo = Executors.newSingleThreadExecutor()
    private val coverRequests = SharedImageRequests(coverPool) { url -> peekCover(url) ?: fetchCover(url) }

    private fun coverUrl(url: String): String = url.trim().substringBefore('#').let {
        if (it.startsWith("//")) "https:$it" else it
    }

    fun peekCover(url: String): Bitmap? {
        if (url.isBlank()) return null
        val hit = coverRam.get(coverUrl(url)) ?: return null
        return if (hit.isRecycled) null else hit
    }

    fun prefetchCovers(urls: List<String>) {
        for (url in urls.map(::coverUrl).distinct().take(12)) {
            // Bound speculative work so scrolling cannot queue an entire catalogue.
            if (coverRequests.size >= 16) break
            if (!url.startsWith("http") || peekCover(url) != null || coverRequests.contains(url)) continue
            coverRequests.request(url)
        }
    }

    suspend fun awaitCover(url: String): Bitmap? {
        val normalized = coverUrl(url)
        if (!normalized.startsWith("http")) return null
        peekCover(normalized)?.let { return it }
        return coverRequests.await(normalized)
    }

    private fun fetchCover(url: String): Bitmap? {
        val key = "c2:" + url.substringBefore('#').trim()
        LocalStore.loadCover(key)?.let { disk ->
            if (disk.width > 0 && !disk.isRecycled) {
                coverRam.put(url, disk)
                return disk
            }
        }
        // Validate decoded dimensions: a 200 HTML challenge is not an image.
        val bytes = downloadBytes(url) ?: return null
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
        if (bounds.outWidth < 16 || bounds.outHeight < 16) return null
        val opts = BitmapFactory.Options().apply {
            inSampleSize = coverSample(bounds.outWidth, bounds.outHeight, 480)
            inPreferredConfig = Bitmap.Config.RGB_565
            inScaled = false
        }
        val raw = BitmapFactory.decodeByteArray(bytes, 0, bytes.size, opts) ?: return null
        coverRam.put(url, raw)
        coverDiskIo.execute { runCatching { LocalStore.saveCover(key, raw) } }
        return raw
    }

    private fun coverSample(width: Int, height: Int, maxPx: Int): Int {
        var sample = 1
        while (sample < 16 && (width / (sample * 2) >= maxPx || height / (sample * 2) >= maxPx)) sample *= 2
        return sample
    }

    private fun readerSample(width: Int, height: Int): Int {
        var sample = 1
        while (sample < 8 && (width / (sample * 2) >= 1440 || height / (sample * 2) >= 5200)) {
            sample *= 2
        }
        return sample
    }

    private fun lean565(src: Bitmap): Bitmap {
        if (src.config == Bitmap.Config.RGB_565) return src
        val out = Bitmap.createBitmap(src.width, src.height, Bitmap.Config.RGB_565)
        Canvas(out).drawBitmap(src, 0f, 0f, null)
        return out
    }

    private fun scaleIfHuge(src: Bitmap): Bitmap {
        val maxW = 1440
        val maxH = 5200
        if (src.width <= maxW && src.height <= maxH) return src
        val s = minOf(maxW.toFloat() / src.width, maxH.toFloat() / src.height)
        val w = (src.width * s).toInt().coerceAtLeast(1)
        val h = (src.height * s).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(src, w, h, true)
    }

    private fun downloadBytes(url: String): ByteArray? {
        val conn = openImage(url)
        val bytes = try {
            if (conn.responseCode !in 200..299) return null
            conn.inputStream.use { readCapped(it, conn.contentLength) }
        } catch (_: Exception) {
            null
        } finally {
            releaseConn(conn)
        }
        return bytes?.takeIf { it.size >= 800 }
    }

    private fun readCapped(stream: InputStream, expected: Int = -1, max: Int = 32_000_000, strict: Boolean = true): ByteArray? {
        val out = java.io.ByteArrayOutputStream()
        val buf = ByteArray(16 * 1024)
        var n = 0
        while (true) {
            val r = stream.read(buf)
            if (r < 0) break
            if (r == 0) continue
            if (n > max - r) {
                if (strict) return null
                break
            }
            out.write(buf, 0, r)
            n += r
        }
        if (n < 1) return null
        if (strict) {
            if (n < 800) return null
            if (expected > 800 && n + 64 < expected) return null
            val bytes = out.toByteArray()
            return if (imageComplete(bytes)) bytes else null
        }
        return out.toByteArray()
    }

    private fun imageComplete(b: ByteArray): Boolean {
        if (b.size < 32) return false
        if (b[0] == 0xFF.toByte() && b[1] == 0xD8.toByte()) {
            val start = (b.size - 32).coerceAtLeast(1)
            var i = b.size - 1
            while (i >= start) {
                if (b[i] == 0xD9.toByte() && b[i - 1] == 0xFF.toByte()) return true
                i--
            }
            return false
        }
        if (b[0] == 0x89.toByte() && b[1] == 'P'.code.toByte()) {
            val from = (b.size - 24).coerceAtLeast(0)
            var i = from
            while (i + 4 <= b.size) {
                if (b[i] == 'I'.code.toByte() && b[i + 1] == 'E'.code.toByte() && b[i + 2] == 'N'.code.toByte() && b[i + 3] == 'D'.code.toByte()) {
                    return true
                }
                i++
            }
            return false
        }
        if (b[0] == 'G'.code.toByte() && b[1] == 'I'.code.toByte() && b[2] == 'F'.code.toByte()) {
            return b[b.size - 1] == 0x3B.toByte()
        }
        return true
    }

    private fun openImage(url: String): HttpURLConnection {
        val conn = URL(url).openConnection() as HttpURLConnection
        conn.connectTimeout = 12000
        conn.readTimeout = 22000
        conn.instanceFollowRedirects = true
        conn.setRequestProperty("Connection", "keep-alive")
        conn.setRequestProperty("User-Agent", UA)
        conn.setRequestProperty("Referer", AdultSources.refererForImage(url))
        conn.setRequestProperty("Accept", "image/avif,image/webp,image/apng,image/jpeg,image/png,image/*,*/*;q=0.8")
        return conn
    }

    private const val COPY_WEB = "https://www.copy5000.com"
    private const val COPY_VERSION = "2026.08.24"
    private val COPY_BOOT = listOf("api.copy202601.com", "api.copy2000.online", "api.mangacopy.com")

    private val copyRoutes = CopyApiRoutes(COPY_BOOT)

    private fun copyListPath(category: String, offset: Int): String {
        val lim = 21
        return when (category) {
            "最新" -> "/api/v3/update/newest?limit=$lim&offset=$offset&platform=1"
            "日榜" -> "/api/v3/ranks?limit=$lim&offset=$offset&date_type=day&platform=1"
            "周榜" -> "/api/v3/ranks?limit=$lim&offset=$offset&date_type=week&platform=1"
            "月榜" -> "/api/v3/ranks?limit=$lim&offset=$offset&date_type=month&platform=1"
            "完结" -> "/api/v3/comics?limit=$lim&offset=$offset&ordering=-datetime_updated&top=finish&platform=1"
            else -> "/api/v3/comics?limit=$lim&offset=$offset&ordering=-popular&platform=1"
        }
    }

    private fun copyGet(url: String): JSONObject? {
        var conn: HttpURLConnection? = null
        val host = runCatching { URL(url).host }.getOrDefault("copy")
        return try {
            conn = open(url, 5000, 8000)
            conn.setRequestProperty("Accept", "application/json")
            conn.setRequestProperty("webp", "1")
            conn.setRequestProperty("platform", "1")
            conn.setRequestProperty("version", COPY_VERSION)
            conn.setRequestProperty("region", "0")
            conn.setRequestProperty("Referer", "$COPY_WEB/")
            val status = conn.responseCode
            if (status !in 200..299) {
                AppLog.add("copy", "$host HTTP $status")
                return null
            }
            val json = JSONObject(readBody(conn))
            if (json.optInt("code") != 200) {
                AppLog.add("copy", "$host API ${json.optInt("code")} ${json.optString("message").take(80)}")
                return null
            }
            json
        } catch (error: Exception) {
            AppLog.add("copy", "$host ${error.javaClass.simpleName}: ${friendlyError(error)}")
            null
        } finally {
            releaseConn(conn)
        }
    }

    private fun ensureCopyHosts() {
        // Discovery is a recovery step, not a prerequisite for otherwise working APIs.
        if (!copyRoutes.beginDiscovery(android.os.SystemClock.elapsedRealtime())) return
        for (host in COPY_BOOT) {
            val json = copyGet("https://$host/api/v3/system/network2?platform=1") ?: continue
            val rows = json.optJSONObject("results")?.optJSONArray("api") ?: continue
            val found = ArrayList<String>()
            for (i in 0 until rows.length()) {
                val row = rows.opt(i)
                if (row is JSONArray) {
                    for (j in 0 until row.length()) {
                        (row.opt(j) as? String)?.let { found.add(it) }
                    }
                } else if (row is String) {
                    found.add(row)
                }
            }
            if (found.isNotEmpty()) {
                copyRoutes.discovered(found)
                return
            }
        }
    }

    private fun copyApi(path: String): JSONObject? {
        val attempted = HashSet<String>()
        fun tryCandidates(): JSONObject? {
            for (host in copyRoutes.candidates()) {
                if (!attempted.add(host)) continue
                val json = copyGet("https://$host$path") ?: continue
                val results = json.opt("results")
                if (results is JSONObject || results is JSONArray) {
                    copyRoutes.succeeded(host)
                    return json
                }
                AppLog.add("copy", "$host 响应缺少有效 results")
            }
            return null
        }
        tryCandidates()?.let { return it }
        ensureCopyHosts()
        return tryCandidates()
    }

    private fun copyAuthor(o: JSONObject): String {
        val arr = o.optJSONArray("author") ?: return ""
        return (0 until arr.length()).mapNotNull { i ->
            arr.optJSONObject(i)?.optString("name")?.takeIf { it.isNotBlank() }
                ?: arr.optString(i).takeIf { it.isNotBlank() }
        }.distinct().joinToString(" / ")
    }

    private fun copyThemes(o: JSONObject): List<String> {
        val arr = o.optJSONArray("theme") ?: return emptyList()
        return (0 until arr.length()).mapNotNull { i ->
            arr.optJSONObject(i)?.optString("name")?.takeIf { it.isNotBlank() }
        }
    }

    private fun parseCopyList(json: JSONObject, siteId: String, category: String): List<CrawledWork> {
        val list = json.optJSONObject("results")?.optJSONArray("list") ?: return emptyList()
        val out = ArrayList<CrawledWork>()
        for (i in 0 until list.length()) {
            val raw = list.optJSONObject(i) ?: continue
            val comic = raw.optJSONObject("comic") ?: raw
            val path = comic.optString("path_word")
            val title = comic.optString("name").trim()
            if (path.isBlank() || title.length < 1) continue
            val cover = comic.optString("cover")
            out.add(
                CrawledWork(
                    id = "cp$path",
                    siteId = siteId,
                    title = title.take(60),
                    cover = if (cover.startsWith("http")) cover else "",
                    href = "$COPY_WEB/comic/$path",
                    author = copyAuthor(comic),
                    genres = "漫画",
                    cat = category,
                    tags = copyThemes(comic),
                ),
            )
        }
        return out
    }

    private fun fetchCopy(
        siteId: String,
        category: String,
        page: Int = 1,
        onPartial: ((List<CrawledWork>) -> Unit)? = null,
    ): Pair<List<CrawledWork>, String?> {
        val p = page.coerceAtLeast(1)
        val offset = (p - 1) * 21
        val json = copyApi(copyListPath(category, offset))
            ?: return emptyList<CrawledWork>() to "无法连接拷贝漫画"
        val part = parseCopyList(json, siteId, category)
        if (part.isEmpty()) return emptyList<CrawledWork>() to "未解析到目录"
        onPartial?.invoke(part)
        return part to null
    }

    private fun searchCopy(query: String, siteId: String): List<CrawledWork> {
        val json = copyApi("/api/v3/search/comic?limit=21&offset=0&q=${enc(query)}&q_type=&platform=1") ?: return emptyList()
        return parseCopyList(json, siteId, "搜索")
    }

    private fun copyPath(href: String): String? =
        Regex("""/comic/([^/?#]+)""").find(href)?.groupValues?.get(1)

    private fun isCopyHref(href: String): Boolean =
        href.contains("copy5000.com", true) && href.contains("/comic/")

    private fun isCopyChapter(href: String): Boolean =
        isCopyHref(href) && href.contains("/chapter/")

    private fun fetchCopyWork(href: String): Pair<FetchedWork?, String?> {
        val path = copyPath(href) ?: return null to "无法打开该作品"
        val json = copyApi("/api/v3/comic2/$path?platform=1") ?: return null to "无法连接拷贝漫画"
        val results = json.optJSONObject("results") ?: return null to "未解析到目录"
        val comic = results.optJSONObject("comic") ?: return null to "未解析到目录"
        val groups = results.optJSONObject("groups")
        val chapters = ArrayList<CachedChapter>()
        if (groups != null) {
            val groupKeys = ArrayList<String>()
            if (groups.has("default")) groupKeys.add("default")
            else {
                val keys = groups.keys()
                while (keys.hasNext()) groupKeys.add(keys.next())
            }
            for (key in groupKeys) {
                val g = groups.optJSONObject(key) ?: continue
                val gpath = g.optString("path_word").ifBlank { "default" }
                val total = g.optInt("count", 0)
                var offset = 0
                while (offset < 3000) {
                    val page = copyApi("/api/v3/comic/$path/group/$gpath/chapters?limit=100&offset=$offset&platform=1")
                        ?: break
                    val list = page.optJSONObject("results")?.optJSONArray("list") ?: break
                    if (list.length() == 0) break
                    for (i in 0 until list.length()) {
                        val ch = list.optJSONObject(i) ?: continue
                        val uuid = ch.optString("uuid")
                        val name = ch.optString("name").ifBlank { "第${chapters.size + 1}话" }
                        if (uuid.isBlank()) continue
                        chapters.add(
                            CachedChapter(
                                "cp$uuid",
                                name.take(80),
                                "$COPY_WEB/comic/$path/chapter/$uuid",
                                chapters.size + 1,
                            ),
                        )
                    }
                    offset += list.length()
                    val got = page.optJSONObject("results")?.optInt("total") ?: total
                    if (offset >= got || list.length() < 100) break
                }
            }
        }
        val cover = comic.optString("cover")
        val status = comic.optJSONObject("status")?.optString("display").orEmpty()
        val tags = (copyThemes(comic) + status).filter { it.isNotBlank() }.distinct()
        return FetchedWork(
            author = copyAuthor(comic),
            tags = tags,
            cover = if (cover.startsWith("http")) cover else "",
            description = comic.optString("brief"),
            chapters = chapters,
            title = comic.optString("name"),
        ) to if (chapters.isEmpty()) "未解析到目录" else null
    }

    private fun fetchCopyPages(href: String): Pair<List<String>, String?> {
        val path = copyPath(href) ?: return emptyList<String>() to "无法打开该章节"
        val uuid = Regex("""/chapter/([^/?#]+)""").find(href)?.groupValues?.get(1)
            ?: return emptyList<String>() to "无法打开该章节"
        val json = copyApi("/api/v3/comic/$path/chapter2/$uuid?platform=1")
            ?: return emptyList<String>() to "无法连接拷贝漫画"
        val chapter = json.optJSONObject("results")?.optJSONObject("chapter")
            ?: return emptyList<String>() to "未解析到图片"
        val contents = chapter.optJSONArray("contents") ?: return emptyList<String>() to "未解析到图片"
        val words = chapter.optJSONArray("words")
        val slots = arrayOfNulls<String>(contents.length())
        for (i in 0 until contents.length()) {
            val url = contents.optJSONObject(i)?.optString("url").orEmpty()
            if (!url.startsWith("http")) continue
            val dest = if (words != null && i < words.length()) words.optInt(i, i) else i
            val at = if (dest in slots.indices) dest else i
            slots[at] = url
        }
        val pages = slots.filterNotNull()
        return if (pages.isEmpty()) emptyList<String>() to "未解析到图片" else pages to null
    }

    private fun open(url: String, connectMs: Int = 10000, readMs: Int = 14000): HttpURLConnection {
        val conn = URL(url).openConnection() as HttpURLConnection
        conn.connectTimeout = connectMs
        conn.readTimeout = readMs
        conn.instanceFollowRedirects = true
        conn.setRequestProperty("User-Agent", UA)
        conn.setRequestProperty("Accept-Language", "zh-CN,zh;q=0.9,en;q=0.8")
        conn.setRequestProperty("Connection", "keep-alive")
        return conn
    }

    private fun readBody(conn: HttpURLConnection): String {
        val bytes = bodyStream(conn).use { readCapped(it, max = 2_600_000, strict = false) } ?: ByteArray(0)
        return String(bytes, Charsets.UTF_8)
    }

    private fun bodyStream(conn: HttpURLConnection): InputStream {
        val raw = BufferedInputStream(conn.inputStream)
        raw.mark(2)
        val b1 = raw.read()
        val b2 = raw.read()
        raw.reset()
        return if (b1 == 0x1f && b2 == 0x8b) GZIPInputStream(raw) else raw
    }

    private fun releaseConn(conn: HttpURLConnection?) {
        if (conn == null) return
        runCatching { conn.errorStream?.close() }
    }


    private fun enc(s: String) = URLEncoder.encode(s, "UTF-8")
}
