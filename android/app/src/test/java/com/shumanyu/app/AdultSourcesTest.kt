package com.shumanyu.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Base64

/**
 * Pure-parser tests for the JM / IKAN adult sources. Samples are synthetic
 * and neutral (no adult titles or image content); they mirror the HTML
 * structures verified against the live IKAN site and the open-source
 * JMComic-Crawler-Python patterns on 2026-12-10. No network is used.
 */
class AdultSourcesTest {

    private val ikanListHtml = """
        <html><body><ul class="mh-list col7">
          <li><div class="mh-item">
            <a href="/book/101" title="示例作品甲"><p class="mh-cover" style="background-image: url(https://www.jjmhw13.one/static/upload/book/101/cover.jpg)"></p></a>
            <div class="mh-item-detali"><h2 class="title"><a href="/book/101" title="示例作品甲">示例作品甲</a></h2>
            <p class="chapter">第10話</p></div>
          </div></li>
          <li><div class="mh-item">
            <a href="/book/102" title="示例作品乙"><p class="mh-cover" style=""></p></a>
            <div class="mh-item-detali"><h2 class="title"><a href="/book/102" title="示例作品乙">示例作品乙</a></h2></div>
          </div></li>
        </ul></body></html>
    """.trimIndent()

    private val ikanBookHtml = """
        <html><head><meta name="description" content="提供示例作品甲最新话更新，漫画简介：这是一部示例漫画简介。"></head><body>
        <div class="info"><h1>示例作品甲</h1>
        <p class="subtitle">别名：示例甲</p>
        <p class="subtitle">作者：示例作者</p>
        <p class="tip"><span class="block">状态：<span>连载中</span></span></p>
        <p class="tip"><span class="block">标签：<a href="/booklist/?tag=都市">都市</a></span></p>
        <img src="https://www.jjmhw13.one/static/upload/book/101/cover.jpg">
        </div>
        <ul class="view-win-list detail-list-select">
          <li><a href="/chapter/201">第1話</a></li>
          <li><a href="/chapter/202">第2話</a></li>
          <li><a href="/chapter/203">第10話</a></li>
        </ul>
        </body></html>
    """.trimIndent()

    private val ikanChapterHtml = """
        <html><body><div id="content"><div class="comiclist">
          <div class="comicpage"><div><img class="lazy" data-original="https://www.jjmhw13.one/static/upload/book/101/201/1001.jpg"></div></div>
          <div class="comicpage"><div><img class="lazy" data-original="https://www.jjmhw13.one/static/upload/book/101/201/1002.jpg"></div></div>
          <div class="comicpage"><div><img class="lazy" data-original="https://www.jjmhw13.one/static/upload/book/101/201/1003.jpg"></div></div>
        </div></div></body></html>
    """.trimIndent()

    private val jmSearchHtml = """
        <html><body><div class="well well-sm">
        <div><a href="/album/123/"><img data-original="https://cdn-msp.jmdanjonproxy.vip/media/albums/123_3x4.jpg"></a>
        <a href="/album/123/" title="示例本子甲"></a>
        <div class="title-truncate tags "><a>标签一</a><a>标签二</a></div></div>
        <div><a href="/album/456/"><img data-original="https://cdn-msp.jmdanjonproxy.vip/media/albums/456_3x4.jpg"></a>
        <a href="/album/456/" title="示例本子乙"></a>
        <div class="title-truncate tags "><a>标签三</a></div></div>
        </div><div class="row"></div></body></html>
    """.trimIndent()

    private val jmAlbumHtml = """
        <html><head><title>示例本子甲 | 禁漫天堂</title></head><body>
        <span class="number">本子：JM123</span>
        <h2 id="book-name">示例本子甲</h2>
        <span itemprop="author" data-type="author"><a>作者甲</a></span>
        <span itemprop="genre" data-type="tags"><a>标签一</a><a>标签二</a></span>
        <span itemprop="author" data-type="actor"><a>角色甲</a></span>
        <h2>敘述：这是一部示例作品。</h2>
        <script>var scramble_id = 220980;</script>
        <div class="episode"><a href="/photo/1001">第1話</a><a href="/photo/1002">第2話</a></div>
        <img data-original="https://cdn-msp.jmdanjonproxy.vip/media/albums/123.jpg">
        </body></html>
    """.trimIndent()

    private val jmPhotoHtml = """
        <html><head><title>示例本子甲 第1話 | 禁漫天堂</title></head><body>
        <script>var scramble_id = 220980; var series_id = 123; var sort = 1;</script>
        <img data-original="https://cdn-msp.jmdanjonproxy.vip/media/photos/1001/00001.jpg" id="album_photo_1" data-page="0">
        <img data-original="https://cdn-msp.jmdanjonproxy.vip/media/photos/1001/00002.jpg" id="album_photo_2" data-page="1">
        </body></html>
    """.trimIndent()

    @Test fun ikanListParsesWorksAndCovers() {
        val items = AdultParsers.parseIkanList(ikanListHtml, Sites.IKAN, "推荐")
        assertEquals(2, items.size)
        assertEquals("ik101", items[0].id)
        assertEquals("示例作品甲", items[0].title)
        assertEquals("https://www.jjmhw13.one/static/upload/book/101/cover.jpg", items[0].cover)
        assertEquals("https://www.ikanhm.top/book/101", items[0].href)
        // Missing cover in the style falls back to the constructed cover URL.
        assertEquals("https://www.jjmhw13.one/static/upload/book/102/cover.jpg", items[1].cover)
        assertTrue(AdultParsers.parseIkanList("<html></html>", Sites.IKAN, "推荐").isEmpty())
    }

    @Test fun ikanBookParsesDetailAndChapters() {
        val href = "https://www.ikanhm.top/book/101"
        val work = AdultParsers.parseIkanBook(ikanBookHtml, Sites.IKAN, href)
        assertEquals("ik101", work?.id)
        assertEquals("示例作品甲", work?.title)
        assertEquals("示例作者", work?.author)
        assertEquals(listOf("都市"), work?.tags)
        assertEquals("这是一部示例漫画简介。", work?.description)
        val chapters = AdultParsers.parseIkanChapters(ikanBookHtml, "101")
        assertEquals(listOf("第1話", "第2話", "第10話"), chapters.map { it.title })
        assertEquals(listOf(1, 2, 10), chapters.map { it.index })
        assertEquals("https://www.ikanhm.top/chapter/202", chapters[1].href)
        assertNull(AdultParsers.parseIkanBook("<html></html>", Sites.IKAN, href))
    }

    @Test fun ikanChapterParsesImagesInOrder() {
        val pages = AdultParsers.parseIkanChapter(ikanChapterHtml)
        assertEquals(3, pages.size)
        assertEquals("https://www.jjmhw13.one/static/upload/book/101/201/1001.jpg", pages[0])
        assertEquals("https://www.jjmhw13.one/static/upload/book/101/201/1003.jpg", pages[2])
    }

    @Test fun jmSearchParsesAlbumsAndTags() {
        val items = AdultParsers.parseJmList(jmSearchHtml, Sites.JM, "搜索")
        assertEquals(2, items.size)
        assertEquals("jm123", items[0].id)
        assertEquals("示例本子甲", items[0].title)
        assertEquals(listOf("标签一", "标签二"), items[0].tags)
        assertTrue(items[0].cover.contains("123_3x4.jpg"))
        assertEquals("jm456", items[1].id)
        assertTrue(AdultParsers.parseJmList("<html></html>", Sites.JM, "搜索").isEmpty())
    }

    @Test fun jmAlbumParsesDetailChaptersAndScramble() {
        val href = "https://18comic.vip/album/123"
        val parsed = AdultParsers.parseJmAlbum(jmAlbumHtml, Sites.JM, href)
        assertEquals("jm123", parsed?.first?.id)
        assertEquals("示例本子甲", parsed?.first?.title)
        assertEquals("作者甲", parsed?.first?.author)
        assertTrue(parsed?.first?.tags?.contains("标签一") == true)
        assertEquals("这是一部示例作品。", parsed?.first?.description)
        assertEquals(listOf("第1話", "第2話"), parsed?.second?.map { it.title })
        assertEquals("https://18comic.vip/photo/1001", parsed?.second?.get(0)?.href)
        assertEquals("220980", parsed?.third)
        // Base64-wrapped album pages (parse_jm_base64_html) unwrap first.
        val wrapped = "<script>const html = base64DecodeUtf8(\"" +
            Base64.getEncoder().encodeToString(jmAlbumHtml.toByteArray(Charsets.UTF_8)) + "\")</script>"
        assertEquals("示例本子甲", AdultParsers.parseJmAlbum(wrapped, Sites.JM, href)?.first?.title)
        assertNull(AdultParsers.parseJmAlbum("<html></html>", Sites.JM, href))
    }

    @Test fun jmScrambleNumMatchesUpstreamFormula() {
        // aid < scramble_id -> not scrambled.
        assertEquals(0, AdultParsers.jmScrambleNum(220980, 100000, "00001.jpg"))
        // scramble_id < aid < 268850 -> 10.
        assertEquals(10, AdultParsers.jmScrambleNum(220980, 250000, "00001.jpg"))
        // MD5 branch: md5("50000000001.jpg") ends in '5' (ord 53), x=8 -> 12.
        assertEquals(12, AdultParsers.jmScrambleNum(220980, 500000, "00001.jpg"))
        // md5("30000000002.webp") ends in '3' (ord 51), x=10 -> 4.
        assertEquals(4, AdultParsers.jmScrambleNum(220980, 300000, "00002.webp"))
    }

    @Test fun jmPhotoAppendsScrambleFragment() {
        // album 123 < scramble 220980 -> num 0, no fragment.
        val (pages, scramble) = AdultParsers.parseJmPhoto(jmPhotoHtml, "1001", "123")
        assertEquals("220980", scramble)
        assertEquals(2, pages.size)
        assertTrue(pages[0].endsWith("00001.jpg"))
        assertTrue(pages.none { it.contains("#s=") })
    }

    @Test fun jmPhotoScrambledAlbumGetsFragment() {
        val html = jmPhotoHtml.replace("var series_id = 123;", "var series_id = 500000;")
        val (pages, _) = AdultParsers.parseJmPhoto(html, "1001", "500000")
        // md5("50000000001.jpg") -> 12, md5("50000000002.jpg") -> compute below via the same rule.
        assertTrue(pages[0].endsWith("00001.jpg#s=12"))
        assertTrue(pages[1].contains("#s="))
    }

    @Test fun jmListPathMapsOngoingAndFinished() {
        assertTrue(AdultSources.jmListPath("连载")!!.contains("search_query="))
        assertTrue(AdultSources.jmListPath("连载")!!.contains("連載中") ||
            AdultSources.jmListPath("连载")!!.contains("%"))
        assertEquals("/serialization/0", AdultSources.jmListPath("完结"))
        assertEquals("/albums?page=1&o=mv&t=a", AdultSources.jmListPath("热门"))
        assertEquals("/albums?page=1&o=mv&t=a", AdultSources.jmListPath("全部"))
        assertEquals("/albums?page=1&o=mr&t=a", AdultSources.jmListPath("最新"))
        assertEquals("/", AdultSources.jmListPath("推荐"))
        assertEquals("/albums?page=2&o=mr&t=a", AdultSources.jmListPath("最新", 2))
        assertEquals("/albums?page=1&o=mr&t=a", AdultSources.jmListPath("推荐", 2))
        assertEquals(null, AdultSources.jmListPath("完结", 2))
    }

    @Test fun ikanListPathMapsOngoingAndFinished() {
        assertEquals("/booklist?page=1&end=0", AdultSources.ikanListPath("连载"))
        assertEquals("/booklist?page=1&end=1", AdultSources.ikanListPath("完结"))
        assertEquals("/booklist?page=1&end=-1", AdultSources.ikanListPath("全部"))
        assertEquals("/update?page=1", AdultSources.ikanListPath("最新"))
        assertEquals("/rank", AdultSources.ikanListPath("排行"))
        assertEquals("/", AdultSources.ikanListPath("推荐"))
        assertEquals("/booklist?page=3&end=0", AdultSources.ikanListPath("连载", 3))
        assertEquals("/booklist?page=1&end=0", AdultSources.ikanListPath("推荐", 2))
        assertEquals(null, AdultSources.ikanListPath("排行", 2))
    }

    @Test fun catsForAdultSourcesIncludeOngoingAndFinished() {
        assertEquals(
            listOf("推荐", "最新", "热门", "连载", "完结"),
            Sites.jmCats,
        )
        assertEquals(
            listOf("推荐", "最新", "排行", "全部", "连载", "完结"),
            Sites.ikanCats,
        )
    }

    @Test fun ikanChapterParsesCpImgLazyPages() {
        val html = """
        <div class="view-main-1 readForm" id="cp_img">
            <img class="lazy" data-original="https://www.jjmhw13.one/static/upload/book/1/2/a.jpg">
            <img class="lazy" data-original="https://www.jjmhw13.one/static/upload/book/1/2/b.jpg">
            <img class="view-fix-top-bar-back" src="/static/images/view-back-logo.png">
        </div>
        """.trimIndent()
        val pages = AdultParsers.parseIkanChapter(html)
        assertEquals(2, pages.size)
        assertTrue(pages[0].endsWith("/a.jpg"))
        assertTrue(pages[1].endsWith("/b.jpg"))
    }

    @Test fun normalizeJmCoverMatchesListAndDetail() {
        val id = "12345"
        val listLike = "https://cdn-msp.jmdanjonproxy.vip/media/albums/12345_3x4.jpg"
        val detailLike = "https://cdn-msp.jmdanjonproxy.vip/media/albums/12345.jpg"
        assertEquals(listLike, AdultParsers.normalizeJmCover(id, listLike))
        assertEquals(listLike, AdultParsers.normalizeJmCover(id, detailLike))
        assertEquals(listLike, AdultParsers.normalizeJmCover(id, ""))
    }

    @Test fun normalizeIkanCoverStable() {
        val id = "1054"
        val canon = AdultParsers.ikanCover(id)
        assertEquals(canon, AdultParsers.normalizeIkanCover(id, canon))
        assertEquals(canon, AdultParsers.normalizeIkanCover(id, "https://cdn.example/book/1054/cover_thumb.webp"))
        assertEquals(canon, AdultParsers.normalizeIkanCover(id, ""))
    }

    @Test fun catLabelFollowsLanguage() {
        assertEquals("推荐", Sites.catLabel("zh-CN", "推荐"))
        assertEquals("連載", Sites.catLabel("zh-TW", "连载"))
        assertEquals("完結", Sites.catLabel("zh-TW", "完结"))
        assertEquals("熱門", Sites.catLabel("zh-TW", "热门"))
        assertEquals("週榜", Sites.catLabel("zh-TW", "周榜"))
        assertEquals("Ongoing", Sites.catLabel("en", "连载"))
        assertEquals("Completed", Sites.catLabel("en", "完结"))
        assertEquals("For You", Sites.catLabel("en", "推荐"))
        assertEquals("Daily", Sites.catLabel("en", "日榜"))
    }
}
