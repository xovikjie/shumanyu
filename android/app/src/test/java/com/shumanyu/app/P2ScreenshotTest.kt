package com.shumanyu.app

import android.app.Application
import android.graphics.Bitmap
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.test.core.app.ApplicationProvider
import com.itos.coui.icons.CouiIcons
import com.itos.coui.shape.CouiCapsuleShape
import com.itos.coui.theme.CouiTheme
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
 * 阶段2 截图（Robolectric 渲染，非真机）。Robolectric 跑不了 COUI 的 AGSL 着色器，
 * 所以顶栏/底栏的凝光(Mesh)材质不会出现；这里渲染的是 App 里的真实页面组件，
 * 底栏为同尺寸的替身。
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], application = Application::class, qualifiers = "zh-rCN-w411dp-h914dp-xxhdpi")
class P2ScreenshotTest {
    @get:Rule val rule = createAndroidComposeRule<ComponentActivity>()
    private val lang = "zh-CN"

    @Before fun setup() {
        useFloatingChrome = false
    }

    @After fun restore() {
        useFloatingChrome = true
    }

    @Test fun bookstoreCopy() {
        val (items, err) = Crawler.fetch(Sites.copySite.url, Sites.COPY, "推荐")
        check(items.isNotEmpty()) { "拷贝漫画 returned nothing: $err" }
        runBlocking { items.take(12).forEach { Crawler.awaitCover(it.cover) } }
        shot("bookstore-copy") {
            StoreShell { pad -> Store(pad, items, Sites.COPY) }
        }
    }

    @Test fun storeNovelEmpty() = shot("store-novel-empty") {
        StoreShell { pad -> Store(pad, emptyList(), Sites.NOVEL) }
    }

    @Test fun sourcePicker() = shot("source-picker") {
        SourcePickPane(lang = lang, selected = Sites.COPY, onPick = {}, onBack = {})
    }

    @Test fun permissionFirstLaunch() = shot("permission-first-launch") {
        Box(Modifier.fillMaxSize()) {
            Scaffold(bottomBar = { P2NavBar(0) }) { pad ->
                Box(Modifier.fillMaxSize().padding(pad)) { EmptyState("¯\\_(ツ)_/¯", "书架空空如也") }
            }
            PermissionDialog(permissionCopy(lang), onAllow = {}, onLater = {})
        }
    }

    @Test fun themeSettings() = shot("theme-settings") {
        ThemePane(copyOf(lang), lang, ColorSchemeMode.System, {}, {}, {})
    }

    @Test fun intro() = shot("intro") {
        IntroPane(copyOf(lang), onBack = {}, onNotes = {})
    }

    @Test fun storage() {
        val context = ApplicationProvider.getApplicationContext<Application>()
        LocalStore.init(context)
        // Fill every kind of cache the cleanup has to cover.
        File(LocalStore.cachePath(), "covers/a.jpg").writeBytes(ByteArray(2_400_000))
        File(LocalStore.cachePath(), "listings/copy.json").writeBytes(ByteArray(380_000))
        File(LocalStore.cachePath(), "works/kept.json").writeText("{\"work\":{\"id\":\"kept\",\"title\":\"书架上的书\"}}")
        File(LocalStore.cachePath(), "works/browsed.json").writeBytes(ByteArray(120_000))
        File(context.cacheDir, "pack-1.zip").writeBytes(ByteArray(900_000))
        File(LocalStore.downloadRoot(context), "book/001").apply { mkdirs() }.let { File(it, "003.jpg").writeBytes(ByteArray(300)) }
        val keep = setOf("kept")
        val before = LocalStore.clearableBytes(context, keep)
        check(before > 3_000_000) { "cache not filled: $before" }
        shot("storage") {
            StoragePane(lang = lang, keep = keep, onBack = {})
        }
        rule.onAllNodesWithText("清理")[0].performClick()
        rule.waitForIdle()
        rule.onAllNodesWithText("清理").let { it[it.fetchSemanticsNodes().size - 1].performClick() }
        rule.waitForIdle()
        val after = LocalStore.clearableBytes(context, keep)
        check(after < 1024) { "cache left after clear: $after" }
        check(File(LocalStore.cachePath(), "works/kept.json").exists()) { "shelf data was deleted" }
        capture("storage-after-clear")
    }

    @Config(qualifiers = "zh-rCN-w411dp-h2000dp-xxhdpi")
    @Test fun readingSettings() {
        val prefs = Prefs(ApplicationProvider.getApplicationContext())
        shot("reading-settings") { ReadingPane(prefs, lang, onBack = {}) }
    }

    @Test fun mine() = shot("mine") {
        Scaffold(bottomBar = { P2NavBar(3) }) { pad ->
            MinePane(
                padding = pad, copy = copyOf(lang), lang = lang, lib = 3, fav = 1, hist = 5, langLabel = "跟随系统",
                onTheme = {}, onReading = {}, readingLabel = "阅读设置", readingSum = "阅读模式、翻页与显示",
                onLanguage = {}, onFolders = {}, onShelf = {}, onHistory = {}, onIntro = {}, onFeedback = {},
                onStorage = {}, onBackup = {}, onMore = {}, listState = rememberLazyListState(), banner = "",
            )
        }
    }

    @Composable
    private fun Store(pad: PaddingValues, items: List<CrawledWork>, site: String) {
        DiscoverPane(
            padding = pad, copy = copyOf(lang), lang = lang, crawled = items,
            webSites = listOf(Sites.copySite), storeSite = site, online = true, cols = 3,
            onOpen = {}, onSearch = {}, onPickSource = {}, onWeb = {}, onToggleCols = {},
            onCrawl = { _, _, _, done -> done(0, false) },
            listState = rememberLazyListState(), catState = remember { mutableStateOf("推荐") },
        )
    }

    @Composable
    private fun StoreShell(content: @Composable (PaddingValues) -> Unit) {
        Scaffold(bottomBar = { P2NavBar(2) }) { pad -> content(pad) }
    }

    private fun shot(name: String, content: @Composable () -> Unit) {
        rule.setContent {
            CouiTheme(darkTheme = false, colorScheme = couiScheme(false)) {
                content()
            }
        }
        rule.mainClock.advanceTimeBy(1200)
        rule.waitForIdle()
        capture(name)
    }

    private fun capture(name: String) {
        rule.mainClock.advanceTimeBy(800)
        rule.waitForIdle()
        val bmp = rule.onRoot().captureToImage().asAndroidBitmap()
        val file = File("/workspace/shumanyu-coui/screenshots", "p2-$name.png")
        file.parentFile?.mkdirs()
        file.outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
        check(file.length() > 1000) { "${file.name} too small" }
    }
}

/** Same capsule metrics as the shipping NavigationBar (COUI material can't render in Robolectric). */
@Composable
private fun P2NavBar(selectedIndex: Int) {
    val items = listOf(
        Triple("书架", ShuIcons.BookOpenOutlined, CouiIcons.Filled.BookOpen),
        Triple("历史", ShuIcons.HistoryOutlined, ShuIcons.HistoryFilled),
        Triple("书城", ShuIcons.StoreOutlined, ShuIcons.StoreFilled),
        Triple("我的", ShuIcons.UserCircleOutlined, CouiIcons.Filled.UserCircle),
    )
    run {
        Box(Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 24.dp), contentAlignment = Alignment.Center) {
            Row(
                Modifier.shadow(16.dp, CouiCapsuleShape).clip(CouiCapsuleShape).background(Color(0xE6F0F0F0))
                    .height(56.dp).fillMaxWidth().padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                items.forEachIndexed { index, (title, outlined, filled) ->
                    val on = index == selectedIndex
                    val tint = Color.Black.copy(alpha = if (on) 230f / 255f else 184f / 255f)
                    Column(Modifier.weight(1f).height(48.dp).padding(top = 4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(if (on) filled else outlined, contentDescription = title, tint = tint, modifier = Modifier.size(24.dp))
                        Spacer(Modifier.height(2.dp))
                        Text(title, color = tint, fontSize = 10.sp, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
    }
}
