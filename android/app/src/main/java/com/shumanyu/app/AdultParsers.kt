package com.shumanyu.app

import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import java.security.MessageDigest
import java.util.Base64

/**
 * Pure parsers for the two adult sources (JM / IKAN).
 *
 * This file deliberately has NO Android imports so the parsers can be unit
 * tested on the JVM. Network fetching lives in [AdultSources]; mapping to
 * [CrawledWork]/[FetchedWork] lives there too.
 *
 * Sources (verified 2026-12-10, see PACKAGING_AND_SOURCES_REPORT.md):
 * - IKAN (愛看韓漫, https://www.ikanhm.top/): plain HTML, Jsoup selectors
 *   taken from the live pages (/book/{id}, /chapter/{id}, /booklist, /search).
 * - JM (禁漫天堂, https://18comic.vip/): HTML client of the open-source
 *   JMComic-Crawler-Python project (MIT): /album/{id}, /photo/{id},
 *   /search/photos, /albums. The encrypted mobile API client of that project
 *   (AES-ECB + request signing) is NOT reimplemented here.
 */

data class ParsedWork(
    val id: String,
    val title: String,
    val cover: String,
    val href: String,
    val author: String = "",
    val genres: String = "其他",
    val tags: List<String> = emptyList(),
    val description: String = "",
)

data class ParsedChapter(
    val id: String,
    val title: String,
    val href: String,
    val index: Int,
)

object AdultParsers {

    // ------------------------------------------------------------------ IKAN
    const val IKAN_WEB = "https://www.ikanhm.top"
    const val IKAN_IMG = "https://www.jjmhw13.one"

    fun ikanCover(bookId: String): String = "$IKAN_IMG/static/upload/book/$bookId/cover.jpg"

    /** List pages: /booklist?page=N, /update?page=N, /rank, /search?keyword=..., / . */
    fun parseIkanList(html: String, siteId: String, cat: String): List<ParsedWork> {
        val doc: Document = Jsoup.parse(html, IKAN_WEB)
        val out = LinkedHashMap<String, ParsedWork>()
        for (a in doc.select("a[href~=/book/\\d+][title]")) {
            val m = Regex("""/book/(\d+)""").find(a.attr("href")) ?: continue
            val bookId = m.groupValues[1]
            if (out.containsKey(bookId)) continue
            val title = a.attr("title").trim().ifBlank { a.text().trim() }
            if (title.isBlank()) continue
            val li = a.parents().firstOrNull { it.tagName() == "li" }
            var cover = ""
            if (li != null) {
                val mh = li.selectFirst(".mh-cover")
                if (mh != null) {
                    cover = Regex("""url\((https?://[^)]+)\)""").find(mh.attr("style"))?.groupValues?.get(1).orEmpty()
                }
                if (cover.isBlank()) {
                    cover = li.selectFirst("img[src*=cover]")?.attr("abs:src").orEmpty()
                }
            }
            cover = normalizeIkanCover(bookId, cover)
            out[bookId] = ParsedWork(
                id = "ik$bookId",
                title = title.take(60),
                cover = cover,
                href = "$IKAN_WEB/book/$bookId",
                genres = "韩漫",
                tags = emptyList(),
            )
        }
        // Homepage / banner-only pages have no [title] anchors; fall back to
        // any /book/{id} anchor with visible text.
        if (out.isEmpty()) {
            for (a in doc.select("a[href~=/book/\\d+]")) {
                val m = Regex("""/book/(\d+)""").find(a.attr("href")) ?: continue
                val bookId = m.groupValues[1]
                val title = a.text().trim()
                if (bookId.isBlank() || title.isBlank() || out.containsKey(bookId)) continue
                out[bookId] = ParsedWork(
                    id = "ik$bookId",
                    title = title.take(60),
                    cover = ikanCover(bookId),
                    href = "$IKAN_WEB/book/$bookId",
                    genres = "韩漫",
                )
            }
        }
        return out.values.map { it.copy() }
    }

    /** Detail page: /book/{id}. */
    fun parseIkanBook(html: String, siteId: String, href: String): ParsedWork? {
        val doc: Document = Jsoup.parse(html, IKAN_WEB)
        val bookId = Regex("""/book/(\d+)""").find(href)?.groupValues?.get(1) ?: return null
        val title = doc.selectFirst("div.info h1")?.text()?.trim()
            ?: doc.title().substringBefore(",").trim()
        if (title.isBlank()) return null
        var author = ""
        var tags = emptyList<String>()
        for (p in doc.select("div.info p.subtitle")) {
            val t = p.text()
            if (t.startsWith("作者")) author = t.removePrefix("作者").trim().trimStart('：', ':').trim()
        }
        val tagLinks = doc.select("div.info a[href*=\"tag=\"]")
        if (tagLinks.isNotEmpty()) tags = tagLinks.map { it.text().trim() }.filter { it.isNotBlank() }
        var description = ""
        val meta = doc.selectFirst("meta[name=description]")?.attr("content").orEmpty()
        if (meta.contains("漫画简介")) {
            description = meta.substringAfter("漫画简介").trim().trimStart('：', ':').trim()
        }
        if (description.isBlank()) {
            description = doc.selectFirst("div.info p.intro")?.text()?.trim().orEmpty()
        }
        var cover = doc.selectFirst("img[src*=cover.jpg]")?.attr("abs:src").orEmpty()
        cover = normalizeIkanCover(bookId, cover)
        return ParsedWork(
            id = "ik$bookId",
            title = title.take(60),
            cover = cover,
            href = href,
            author = author.take(80),
            genres = tags.firstOrNull() ?: "韩漫",
            tags = tags,
            description = description.take(500),
        )
    }

    /** Detail page chapters: /book/{id} -> links /chapter/{chapterId} "第N話". */
    fun parseIkanChapters(html: String, bookId: String): List<ParsedChapter> {
        val doc: Document = Jsoup.parse(html, IKAN_WEB)
        val out = LinkedHashMap<String, ParsedChapter>()
        for (a in doc.select("a[href~=/chapter/\\d+]")) {
            val text = a.text().trim()
            val n = Regex("""第(\d+)[话話]""").find(text)?.groupValues?.get(1)?.toIntOrNull() ?: continue
            val m = Regex("""/chapter/(\d+)""").find(a.attr("href")) ?: continue
            val chapterId = m.groupValues[1]
            if (out.containsKey(chapterId)) continue
            out[chapterId] = ParsedChapter(
                id = "ik$chapterId",
                title = "第${n}話",
                href = "$IKAN_WEB/chapter/$chapterId",
                index = n,
            )
        }
        return out.values.sortedBy { it.index }
    }

    /**
     * Chapter page: /chapter/{id}.
     * Current site (2026-12): images live in `#cp_img.view-main-1 img.lazy[data-original]`.
     * Older markup used `.comiclist .comicpage` / `#content` — keep as fallbacks.
     */
    fun parseIkanChapter(html: String): List<String> {
        val doc: Document = Jsoup.parse(html, IKAN_WEB)
        val out = ArrayList<String>()
        val seen = HashSet<String>()
        fun take(selector: String) {
            for (img in doc.select(selector)) {
                val url = img.attr("data-original").trim().ifBlank { img.attr("abs:src").trim() }
                if (url.startsWith("http") && "/static/upload/" in url && seen.add(url)) out.add(url)
            }
        }
        take("#cp_img img[data-original]")
        if (out.isEmpty()) take("div.view-main-1 img[data-original], div.readForm img[data-original]")
        if (out.isEmpty()) take(".comiclist .comicpage img")
        if (out.isEmpty()) take("#content img[data-original]")
        if (out.isEmpty()) take("img.lazy[data-original]")
        return out
    }

    // -------------------------------------------------------------------- JM
    const val JM_WEB = "https://18comic.vip"
    const val JM_IMG_DOMAIN = "cdn-msp.jmdanjonproxy.vip"

    fun jmCover(albumId: String): String = "https://$JM_IMG_DOMAIN/media/albums/$albumId.jpg"
    fun jmCoverSearch(albumId: String): String = "https://$JM_IMG_DOMAIN/media/albums/${albumId}_3x4.jpg"

    /** Canonical JM card cover: always the 3x4 portrait used on list pages. */
    fun normalizeJmCover(albumId: String, raw: String): String {
        val u = raw.trim()
        if (albumId.isNotBlank() && (u.contains("/media/albums/") || u.isBlank())) return jmCoverSearch(albumId)
        return u.ifBlank { jmCoverSearch(albumId) }
    }

    /** Canonical IKAN cover for a book id (detail and list both use cover.jpg). */
    fun normalizeIkanCover(bookId: String, raw: String): String {
        // Parsers always pass the book id of the card/detail being parsed, so the
        // stable cover.jpg for that id is correct and matches list vs detail.
        if (bookId.isBlank()) return raw.trim()
        return ikanCover(bookId)
    }

    /**
     * JM album pages are sometimes wrapped: `const html = base64DecodeUtf8("...")`.
     * Unwrap that first, mirroring JmcomicText.parse_jm_base64_html.
     */
    fun unwrapJmHtml(html: String): String {
        val m = Regex("""base64DecodeUtf8\("([A-Za-z0-9+/=]+)"\)""").find(html) ?: return html
        return runCatching {
            String(Base64.getDecoder().decode(m.groupValues[1]), Charsets.UTF_8)
        }.getOrDefault(html)
    }

    /**
     * Search / category list pages. Ports jmcomic's
     * pattern_html_search_album_info_list:
     * `<a href="/album/(\d+)/...title="(.*?)"...<div class="title-truncate tags ...>(...)</div>`,
     * with a Jsoup anchor-scan fallback.
     */
    fun parseJmList(html: String, siteId: String, cat: String): List<ParsedWork> {
        val text = unwrapJmHtml(html)
        val out = LinkedHashMap<String, ParsedWork>()
        val pat = Regex(
            """<a href="/album/(\d+)/[\s\S]*?title="(.*?)"([\s\S]*?)<div class="title-truncate tags[^>]*>([\s\S]*?)</div>""",
        )
        for (m in pat.findAll(text)) {
            val albumId = m.groupValues[1]
            val title = m.groupValues[2].trim()
            if (albumId.isBlank() || title.isBlank() || out.containsKey(albumId)) continue
            val block = m.value
            val tags = Regex("""<a[^>]*?>(.*?)</a>""").findAll(m.groupValues[4])
                .map { it.groupValues[1].trim() }.filter { it.isNotBlank() }.toList()
            var cover = Regex("""(?:data-original|src)="(https?://[^"]+)"""").find(block)?.groupValues?.get(1).orEmpty()
            cover = normalizeJmCover(albumId, cover)
            out[albumId] = ParsedWork(
                id = "jm$albumId",
                title = title.take(60),
                cover = cover,
                href = "$JM_WEB/album/$albumId",
                genres = "漫画",
                tags = tags,
            )
        }
        if (out.isEmpty()) {
            val doc = Jsoup.parse(text, JM_WEB)
            for (a in doc.select("a[href~=/album/\\d+/?]")) {
                val id = Regex("""/album/(\d+)""").find(a.attr("href"))?.groupValues?.get(1) ?: continue
                val title = a.attr("title").trim().ifBlank { a.text().trim() }
                if (id.isBlank() || title.isBlank() || out.containsKey(id)) continue
                out[id] = ParsedWork(
                    id = "jm$id",
                    title = title.take(60),
                    cover = normalizeJmCover(id, ""),
                    href = "$JM_WEB/album/$id",
                    genres = "漫画",
                )
            }
        }
        return out.values.toList()
    }

    /** Album detail page: /album/{id}. */
    fun parseJmAlbum(html: String, siteId: String, href: String): Triple<ParsedWork, List<ParsedChapter>, String>? {
        val text = unwrapJmHtml(html)
        val albumId = Regex("""/album/(\d+)""").find(href)?.groupValues?.get(1)
            ?: Regex("""JM(\d+)""").find(text)?.groupValues?.get(1)
            ?: return null
        val doc = Jsoup.parse(text, JM_WEB)
        val title = doc.selectFirst("#book-name")?.text()?.trim()
            ?: doc.title().substringBefore("|").trim()
        if (title.isBlank()) return null
        fun spanTexts(type: String): List<String> {
            val span = doc.selectFirst("span[itemprop=author][data-type=$type], span[itemprop=genre][data-type=$type]")
                ?: return emptyList()
            return span.select("a").map { it.text().trim() }.filter { it.isNotBlank() }
        }
        val authors = spanTexts("author")
        val tags = spanTexts("tags")
        val actors = spanTexts("actor")
        var description = Regex("""[叙敘]述：([\s\S]*?)</h2>""").find(text)?.groupValues?.get(1).orEmpty()
        description = Jsoup.parse(description).text().trim()
        if (description.isBlank()) {
            description = doc.selectFirst("meta[name=description]")?.attr("content").orEmpty().trim()
        }
        var cover = doc.selectFirst("img[data-original*=media/albums]")?.attr("data-original").orEmpty()
        if (cover.isBlank()) cover = doc.selectFirst("img[src*=media/albums]")?.attr("abs:src").orEmpty()
        cover = normalizeJmCover(albumId, cover)
        val work = ParsedWork(
            id = "jm$albumId",
            title = title.take(60),
            cover = cover,
            href = href,
            author = authors.joinToString(" / ").take(80),
            genres = tags.firstOrNull() ?: "漫画",
            tags = (tags + actors).distinct(),
            description = description.take(500),
        )
        // Episodes: anchors to /photo/{id} whose text is 第N话.
        val chapters = LinkedHashMap<String, ParsedChapter>()
        for (a in doc.select("a[href~=/photo/\\d+]")) {
            val t = a.text().trim()
            val n = Regex("""第(\d+)[话話]""").find(t)?.groupValues?.get(1)?.toIntOrNull() ?: continue
            val photoId = Regex("""/photo/(\d+)""").find(a.attr("href"))?.groupValues?.get(1) ?: continue
            if (chapters.containsKey(photoId)) continue
            chapters[photoId] = ParsedChapter(
                id = "jm$photoId",
                title = "第${n}話",
                href = "$JM_WEB/photo/$photoId",
                index = n,
            )
        }
        val scrambleId = Regex("""var scramble_id = (\d+);""").find(text)?.groupValues?.get(1).orEmpty()
        return Triple(work, chapters.values.sortedBy { it.index }, scrambleId)
    }

    /**
     * Photo (chapter) page: /photo/{id}.
     * Returns (image urls with `#s={num}` appended when the image is scrambled,
     * scramble_id). Image urls come from data-original attributes, in order.
     */
    fun parseJmPhoto(html: String, photoId: String, albumId: String): Pair<List<String>, String> {
        val text = unwrapJmHtml(html)
        val scrambleId = Regex("""var scramble_id = (\d+);""").find(text)?.groupValues?.get(1).orEmpty()
        val doc = Jsoup.parse(text, JM_WEB)
        val out = ArrayList<String>()
        val seen = HashSet<String>()
        fun accept(url: String): Boolean =
            url.startsWith("http") && url.contains("/media/photos/") && seen.add(url)
        for (img in doc.select("img[data-original*=media/photos/]")) {
            val url = img.attr("data-original").trim()
            if (accept(url)) out.add(url)
        }
        if (out.isEmpty()) {
            for (img in doc.select("img[data-original*=media/]")) {
                val url = img.attr("data-original").trim()
                if (accept(url)) out.add(url)
            }
        }
        if (out.isEmpty()) {
            for (img in doc.select("img[src*=media/photos/]")) {
                val url = img.attr("abs:src").trim()
                if (accept(url)) out.add(url)
            }
        }
        val aid = albumId.toLongOrNull() ?: photoId.toLongOrNull() ?: 0L
        val sid = scrambleId.toLongOrNull() ?: 0L
        val pages = out.map { url ->
            val filename = url.substringBefore('?').substringAfterLast('/')
            val num = jmScrambleNum(sid, aid, filename)
            if (num > 0) "$url#s=$num" else url
        }
        return pages to scrambleId
    }

    /**
     * Port of jmcomic JmImageTool.get_num(scramble_id, aid, filename):
     * aid < scramble_id -> 0 (not scrambled); aid < 268850 -> 10;
     * otherwise x = 10 (aid < 421926) or 8, num = ord(md5("$aid$filename")[-1]) % x * 2 + 2.
     */
    fun jmScrambleNum(scrambleId: Long, aid: Long, filename: String): Int {
        if (aid < scrambleId) return 0
        if (aid < 268850L) return 10
        val x = if (aid < 421926L) 10 else 8
        val md5 = MessageDigest.getInstance("MD5").digest("$aid$filename".toByteArray(Charsets.UTF_8))
        val hex = md5.joinToString("") { "%02x".format(it) }
        val last = hex.last().code
        return (last % x) * 2 + 2
    }
}
