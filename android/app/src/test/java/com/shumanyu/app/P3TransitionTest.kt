package com.shumanyu.app

import android.app.Application
import android.content.Context
import android.graphics.Bitmap
import androidx.activity.BackEventCompat
import androidx.activity.ComponentActivity
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * 阶段3：一镜到底展开 / 收回的关键帧（Robolectric 渲染，非真机）。
 * 直接运行完整的 ShuManYuApp，用测试时钟逐帧推进，按时间点截图；
 * 悬浮材质在这里是不透明替身，动画本身就是 App 里的真实代码路径。
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], application = Application::class, qualifiers = "zh-rCN-w411dp-h914dp-xxhdpi")
class P3TransitionTest {
    @get:Rule val rule = createAndroidComposeRule<ComponentActivity>()
    private val out = File("/workspace/shumanyu-coui/screenshots/p3-frames").apply { mkdirs() }

    @Before fun setup() {
        useFloatingChrome = false
        val ctx = ApplicationProvider.getApplicationContext<Application>()
        LocalStore.init(ctx)
        ctx.getSharedPreferences("shumanyu", Context.MODE_PRIVATE).edit().putBoolean("permissionOnboard010", true).apply()
    }
    @After fun restore() { useFloatingChrome = true }

    private fun seedShelf(): List<CrawledWork> {
        val (items, err) = Crawler.fetch(Sites.copySite.url, Sites.COPY, "推荐")
        check(items.isNotEmpty()) { "拷贝漫画 returned nothing: $err" }
        val picked = items.take(8)
        runBlocking { picked.forEach { Crawler.awaitCover(it.cover) } }
        LocalStore.saveListing(picked.first().siteId, items)
        Prefs(ApplicationProvider.getApplicationContext()).library = picked.map { it.id }
        return picked
    }

    private fun start() {
        rule.mainClock.autoAdvance = false
        rule.setContent { ShuManYuApp() }
        settle(2500)
    }

    private fun settle(ms: Long) {
        // Robolectric 主线程 looper 暂停：先让它把快照变更派发出去，测试时钟推进才会触发重组。
        rule.waitForIdle()
        var left = ms
        while (left > 0) { rule.mainClock.advanceTimeBy(100); left -= 100 }
        rule.waitForIdle()
    }

    /** 逐帧推进并在给定时间点（自动作开始起，毫秒）截图。 */
    private fun frames(name: String, at: List<Int>) {
        rule.waitForIdle()
        var t = 0
        at.forEach { target ->
            while (t < target) { rule.mainClock.advanceTimeByFrame(); t += 16 }
            rule.waitForIdle()
            snap("$name-${"%03d".format(target)}")
        }
    }

    private fun snap(name: String) {
        val bmp = rule.onAllNodes(isRoot())[0].captureToImage().asAndroidBitmap()
        File(out, "$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    @Test fun bookToDetail() {
        val books = seedShelf()
        start()
        snap("book-000-before")
        rule.onAllNodesWithText(books[1].title, substring = true)[0].performClick()
        frames("book", listOf(16, 80, 150, 230, 320, 480))
        settle(1500)
        snap("book-999-settled")
        // 返回：从详情收回到书架上那本书的位置
        rule.runOnUiThread { rule.activity.onBackPressedDispatcher.onBackPressed() }
        frames("bookback", listOf(16, 100, 200, 300, 420))
    }

    @Test fun settingToSubpage() {
        start()
        val mine = rule.onAllNodesWithText("我的")
        mine[mine.fetchSemanticsNodes().size - 1].performClick()
        settle(1200)
        snap("setting-000-before")
        rule.onAllNodesWithText("阅读")[0].performClick()
        frames("setting", listOf(16, 80, 150, 230, 320, 480))
        settle(1200)
        snap("setting-999-settled")
        // 预测性返回：手势按进度跟手收回，中途截图，然后松手完成收回。
        val d = rule.activity.onBackPressedDispatcher
        rule.runOnUiThread { d.dispatchOnBackStarted(BackEventCompat(0f, 1200f, 0f, BackEventCompat.EDGE_LEFT)) }
        listOf(0.15f, 0.3f, 0.45f, 0.6f).forEach { p ->
            rule.runOnUiThread { d.dispatchOnBackProgressed(BackEventCompat(p * 600f, 1200f, p, BackEventCompat.EDGE_LEFT)) }
            repeat(2) { rule.waitForIdle(); rule.mainClock.advanceTimeByFrame() }
            rule.waitForIdle()
            snap("predictive-${(p * 100).toInt()}")
        }
        rule.runOnUiThread { d.onBackPressed() }
        frames("predictive-release", listOf(16, 100, 200, 300, 420))
    }

    /** 弹窗在场时底栏滑出屏幕且吞掉触摸，弹窗关闭后回到原位。 */
    @Test fun bottomBarYieldsToDialogs() {
        start()
        fun barTop() = rule.onAllNodesWithText("历史", useUnmergedTree = true).fetchSemanticsNodes()
            .maxOf { it.boundsInRoot.top }
        val rest = barTop()
        val screen = rule.activity.window.decorView.height
        rule.runOnUiThread { BottomBarVeil.hold() }
        settle(600)
        org.junit.Assert.assertTrue("底栏应滑出屏幕", barTop() >= screen)
        rule.runOnUiThread { BottomBarVeil.release() }
        settle(700)
        org.junit.Assert.assertEquals(rest, barTop(), 0.5f)
        org.junit.Assert.assertFalse(BottomBarVeil.hidden)
    }

    /** 存储空间 → 清理：清完缓存后应用不崩，书架、书城、详情页仍能正常使用。 */
    @Test fun clearCacheThenKeepUsing() {
        val books = seedShelf()
        start()
        val mine = rule.onAllNodesWithText("我的")
        mine[mine.fetchSemanticsNodes().size - 1].performClick()
        settle(1200)
        rule.onAllNodesWithText("存储空间")[0].performClick()
        settle(1500)
        rule.onAllNodesWithText("清理")[0].performClick()
        settle(800)
        val confirm = rule.onAllNodesWithText("清理")
        confirm[confirm.fetchSemanticsNodes().size - 1].performClick()
        settle(2500)
        snap("clear-after")
        rule.runOnUiThread { rule.activity.onBackPressedDispatcher.onBackPressed() }
        settle(1500)
        val shelf = rule.onAllNodesWithText("书架")
        shelf[shelf.fetchSemanticsNodes().size - 1].performClick()
        settle(2500)
        rule.onAllNodesWithText(books[0].title, substring = true)[0].performClick()
        settle(3000)
        snap("clear-detail")
        rule.runOnUiThread { rule.activity.onBackPressedDispatcher.onBackPressed() }
        settle(1500)
        val store = rule.onAllNodesWithText("书城")
        store[store.fetchSemanticsNodes().size - 1].performClick()
        settle(3000)
        snap("clear-store")
    }

    /** 存储空间 → 下载 → 清理：下载内容与记录全部删除、占用归零，书架原样保留，之后应用仍可正常使用。 */
    @Test fun clearDownloadsThenKeepUsing() {
        val books = seedShelf()
        val ctx = ApplicationProvider.getApplicationContext<android.content.Context>()
        books.take(2).forEach { b ->
            val dir = File(LocalStore.downloadRoot(ctx), LocalStore.fileSafe(b.id)).apply { mkdirs() }
            File(dir, "meta.json").writeText(org.json.JSONObject().put("id", b.id).put("title", b.title).toString())
            File(dir, "001").mkdirs()
            File(dir, "001/001.jpg").writeBytes(ByteArray(64 * 1024) { 7 })
        }
        val shelfBefore = Prefs(ctx).library
        start()
        org.junit.Assert.assertTrue(LocalStore.downloadBytes(ctx) > 0)
        org.junit.Assert.assertTrue(LocalStore.isDownloaded(books[0].id))
        openMineRow("存储空间")
        rule.onAllNodesWithText("下载")[0].assertExists()
        rule.onAllNodesWithText("已下载的漫画或小说，清理后需重新下载", substring = true)[0].assertExists()
        org.junit.Assert.assertEquals(0, rule.onAllNodesWithText("已下载漫画或小说").fetchSemanticsNodes().size)
        org.junit.Assert.assertEquals(0, rule.onAllNodesWithText("已缓存作品").fetchSemanticsNodes().size)
        org.junit.Assert.assertEquals(0, rule.onAllNodesWithText("管理").fetchSemanticsNodes().size)
        // 第二个「清理」是下载卡片的按钮。
        rule.onAllNodesWithText("清理")[1].performClick()
        settle(800)
        rule.onAllNodesWithText("确定清理下载吗")[0].assertExists()
        val confirm = rule.onAllNodesWithText("清理")
        confirm[confirm.fetchSemanticsNodes().size - 1].performClick()
        repeat(60) { if (LocalStore.downloadBytes(ctx) > 0) { Thread.sleep(50); settle(100) } }
        settle(1500)
        org.junit.Assert.assertEquals(0L, LocalStore.downloadBytes(ctx))
        org.junit.Assert.assertFalse(LocalStore.isDownloaded(books[0].id))
        org.junit.Assert.assertEquals(shelfBefore, Prefs(ctx).library)
        rule.onAllNodesWithText("已清理", substring = true)[0].assertExists()
        rule.onAllNodesWithText("0 B")[0].assertExists()
        rule.runOnUiThread { rule.activity.onBackPressedDispatcher.onBackPressed() }
        settle(1500)
        val shelf = rule.onAllNodesWithText("书架")
        shelf[shelf.fetchSemanticsNodes().size - 1].performClick()
        settle(2500)
        rule.onAllNodesWithText(books[0].title, substring = true)[0].assertExists().performClick()
        settle(3000)
        rule.runOnUiThread { rule.activity.onBackPressedDispatcher.onBackPressed() }
        settle(1500)
        val store = rule.onAllNodesWithText("书城")
        store[store.fetchSemanticsNodes().size - 1].performClick()
        settle(2000)
    }

    /** 文件选择器返回一个可写的 file:// 地址，模拟用户在系统「保存」界面选好位置。 */
    private fun answerCreateDocument(target: File) {
        val shadow = org.robolectric.Shadows.shadowOf(rule.activity)
        val started = shadow.nextStartedActivityForResult
        org.junit.Assert.assertNotNull("应打开系统保存界面", started)
        org.junit.Assert.assertEquals(android.content.Intent.ACTION_CREATE_DOCUMENT, started.intent.action)
        rule.runOnUiThread {
            shadow.receiveResult(started.intent, android.app.Activity.RESULT_OK, android.content.Intent().setData(android.net.Uri.fromFile(target)))
        }
    }

    private fun openMineRow(label: String) {
        val mine = rule.onAllNodesWithText("我的")
        mine[mine.fetchSemanticsNodes().size - 1].performClick()
        settle(1200)
        rule.onAllNodesWithText(label)[0].performClick()
        settle(1500)
    }

    private fun assertZipHas(target: File, entry: String) {
        // 写出在 Dispatchers.IO 上进行：真实时间等它完成，同时推进主线程把结果派发回来。
        repeat(60) { if (target.length() <= 22) { Thread.sleep(50); settle(100) } }
        org.junit.Assert.assertTrue("应写出 zip", target.length() > 22)
        java.util.zip.ZipFile(target).use { org.junit.Assert.assertNotNull(it.getEntry(entry)) }
    }

    /** 反馈 → 提取问题日志 → 选好保存位置：日志写出、轻提示出现，之后应用仍可正常返回、切页。 */
    @Test fun saveFeedbackLogThenKeepUsing() {
        start()
        openMineRow("反馈")
        val rows = rule.onAllNodesWithText("提取问题日志")
        rows[rows.fetchSemanticsNodes().size - 1].performClick()
        settle(400)
        val target = File(rule.activity.cacheDir.parentFile, "feedback-test.zip").apply { delete() }
        answerCreateDocument(target)
        settle(3000)
        assertZipHas(target, "log.txt")
        rule.onAllNodesWithText("日志已保存")[0].assertExists()
        rule.runOnUiThread { rule.activity.onBackPressedDispatcher.onBackPressed() }
        settle(1500)
        val shelf = rule.onAllNodesWithText("书架")
        shelf[shelf.fetchSemanticsNodes().size - 1].performClick()
        settle(1500)
    }

    /** 备份与恢复 → 创建备份 → 选好保存位置：备份写出、轻提示出现，之后应用仍可正常使用。 */
    @Test fun createBackupThenKeepUsing() {
        seedShelf()
        start()
        openMineRow("备份与恢复")
        rule.onAllNodesWithText("创建备份")[0].performClick()
        settle(400)
        val target = File(rule.activity.cacheDir.parentFile, "backup-test.zip").apply { delete() }
        answerCreateDocument(target)
        settle(2000)
        assertZipHas(target, "backup.json")
        rule.onAllNodesWithText("备份已创建")[0].assertExists()
        rule.runOnUiThread { rule.activity.onBackPressedDispatcher.onBackPressed() }
        settle(1500)
        val shelf = rule.onAllNodesWithText("书架")
        shelf[shelf.fetchSemanticsNodes().size - 1].performClick()
        settle(1500)
    }
}
