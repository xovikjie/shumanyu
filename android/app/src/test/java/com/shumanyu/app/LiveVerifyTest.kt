package com.shumanyu.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Live network checks for JM / IKAN / Copy. These assert the same code paths the app uses.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class LiveVerifyTest {

    @Before
    fun enableAdult() {
        Crawler.adultEnabled = true
    }

    @Test
    fun ikanListPage1AndPage2Distinct() {
        val (p1, e1) = AdultSources.fetchIkanList("连载", 1)
        val (p2, e2) = AdultSources.fetchIkanList("连载", 2)
        assertTrue("ikan p1 err=$e1 size=${p1.size}", p1.size >= 10)
        assertTrue("ikan p2 err=$e2 size=${p2.size}", p2.size >= 10)
        val ids1 = p1.map { it.id }.toSet()
        val ids2 = p2.map { it.id }.toSet()
        assertEquals("ikan pages should not overlap", 0, ids1.intersect(ids2).size)
        println("IKAN_LIST p1=${p1.size} p2=${p2.size} overlap=0")
    }

    @Test
    fun ikanChapterParsesAndDownloadsImage() {
        val (list, err) = AdultSources.fetchIkanList("连载", 1)
        assertTrue("list empty: $err", list.isNotEmpty())
        val work = list.first()
        val (fetched, werr) = AdultSources.fetchIkanWork(work.href)
        assertNotNull("work null: $werr", fetched)
        val ch = fetched!!.chapters.firstOrNull()
        assertNotNull("no chapters", ch)
        val (pages, perr) = AdultSources.fetchIkanPages(ch!!.href)
        assertTrue("未解析到图片: $perr pages=${pages.size}", pages.size >= 10)
        println("IKAN_PAGES count=${pages.size} sample=${pages.first()}")
        // Cover list vs detail must match after normalize.
        val listCover = work.cover
        val detailCover = fetched.cover
        assertTrue(listCover.contains("cover.jpg"))
        assertEquals(listCover, detailCover)
        println("IKAN_COVER list==detail $listCover")
        val bmp = Crawler.downloadBitmap(pages.first(), force = true)
        assertNotNull("image download failed", bmp)
        assertTrue(bmp!!.width > 10 && bmp.height > 10)
        println("IKAN_IMG downloaded ${bmp.width}x${bmp.height}")
        bmp.recycle()
    }

    @Test
    fun jmConnectsListPagesAndPhotoImages() {
        val (p1, e1) = AdultSources.fetchJmList("最新", 1)
        val (p2, e2) = AdultSources.fetchJmList("最新", 2)
        assertTrue("jm p1 cannot connect: $e1 size=${p1.size}", p1.size >= 10)
        assertTrue("jm p2 cannot connect: $e2 size=${p2.size}", p2.size >= 10)
        val ids1 = p1.map { it.id }.toSet()
        val ids2 = p2.map { it.id }.toSet()
        val overlap = ids1.intersect(ids2).size
        assertTrue("jm p1/p2 almost identical overlap=$overlap", overlap < p1.size / 2)
        println("JM_LIST p1=${p1.size} p2=${p2.size} overlap=$overlap")
        val work = p1.first { !it.title.isBlank() && it.href.contains("/album/") }
        assertTrue("list cover should be _3x4", work.cover.contains("_3x4"))
        val (fetched, werr) = AdultSources.fetchJmWork(work.href)
        assertNotNull("jm work null: $werr", fetched)
        assertTrue("detail cover should be _3x4", fetched!!.cover.contains("_3x4"))
        assertEquals(work.cover, fetched.cover)
        println("JM_COVER list==detail ${work.cover}")
        assertTrue("jm no chapters", fetched.chapters.isNotEmpty())
        val (pages, perr) = AdultSources.fetchJmPages(fetched.chapters.first().href)
        assertTrue("jm 未解析到图片: $perr", pages.size >= 1)
        println("JM_PAGES count=${pages.size} sample=${pages.first()}")
        val bmp = Crawler.downloadBitmap(pages.first(), force = true)
        assertNotNull("jm image download failed", bmp)
        assertTrue(bmp!!.width > 10 && bmp.height > 10)
        println("JM_IMG downloaded ${bmp.width}x${bmp.height}")
        bmp.recycle()
    }

    @Test
    fun copyListPage1AndPage2Distinct() {
        val (p1, e1) = Crawler.fetch(Sites.copySite.url, Sites.COPY, "推荐", page = 1)
        val (p2, e2) = Crawler.fetch(Sites.copySite.url, Sites.COPY, "推荐", page = 2)
        assertTrue("copy p1 err=$e1 size=${p1.size}", p1.size >= 15)
        assertTrue("copy p2 err=$e2 size=${p2.size}", p2.size >= 15)
        val overlap = p1.map { it.id }.toSet().intersect(p2.map { it.id }.toSet()).size
        assertEquals(0, overlap)
        println("COPY_LIST p1=${p1.size} p2=${p2.size} overlap=0")
        val work = p1.first()
        val (fw, werr) = Crawler.fetchWork(work.href)
        assertNotNull("copy work null: $werr", fw)
        assertTrue(fw!!.chapters.isNotEmpty())
        val (pages, perr) = Crawler.fetchPages(fw.chapters.first().href)
        assertTrue("copy pages empty: $perr", pages.isNotEmpty())
        println("COPY_PAGES count=${pages.size}")
        val bmp = Crawler.downloadBitmap(pages.first(), force = true)
        assertNotNull(bmp)
        println("COPY_IMG ${bmp!!.width}x${bmp.height}")
        bmp.recycle()
    }

    @Test
    fun catsIncludeOngoingFinishedOnlyKeysStable() {
        assertEquals(listOf("推荐", "最新", "热门", "连载", "完结"), Sites.jmCats)
        assertEquals(listOf("推荐", "最新", "排行", "全部", "连载", "完结"), Sites.ikanCats)
        assertEquals("连载", Sites.catLabel("zh-CN", "连载"))
        assertEquals("連載", Sites.catLabel("zh-TW", "连载"))
        assertEquals("Ongoing", Sites.catLabel("en", "连载"))
        assertEquals("完结", Sites.catLabel("zh-CN", "完结"))
    }
}
