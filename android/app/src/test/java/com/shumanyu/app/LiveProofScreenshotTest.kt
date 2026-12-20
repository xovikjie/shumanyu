package com.shumanyu.app

import android.app.Application
import android.graphics.Bitmap
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.itos.coui.icons.CouiIcons
import com.itos.coui.shape.CouiCapsuleShape
import com.itos.coui.theme.CouiTheme
import java.io.File
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], application = Application::class, qualifiers = "zh-rCN-w411dp-h914dp-xxhdpi")
class LiveProofScreenshotTest {
    @get:Rule val rule = createAndroidComposeRule<ComponentActivity>()
    private val lang = "zh-CN"
    private val copy get() = copyOf(lang)
    private val outDir = File("/workspace/shumanyu-fix-20261220/dist-deliver/screenshots").apply { mkdirs() }

    @Before fun setup() { useFloatingChrome = false; Crawler.adultEnabled = true }
    @After fun restore() { useFloatingChrome = true }

    @Test fun proofCopyBookstorePagedScrolled() {
        val (p1, _) = Crawler.fetch(Sites.copySite.url, Sites.COPY, "推荐", page = 1)
        val (p2, _) = Crawler.fetch(Sites.copySite.url, Sites.COPY, "推荐", page = 2)
        val items = (p1 + p2).distinctBy { it.id }
        assertTrue(items.size >= 35)
        runBlocking { items.forEach { Crawler.awaitCover(it.cover) } }
        shot("proof-copy-bookstore-paged") {
            val state = rememberLazyListState()
            LaunchedEffect(Unit) {
                val rows = (items.size + 2) / 3
                state.scrollToItem((rows - 5).coerceAtLeast(0))
            }
            Scaffold(bottomBar = { WideNavStandIn(2) }) { pad ->
                DiscoverPane(
                    padding = pad, copy = copy, lang = lang, crawled = items,
                    webSites = listOf(Sites.copySite), storeSite = Sites.COPY, online = true, cols = 3,
                    onOpen = {}, onSearch = {}, onPickSource = {}, onWeb = {}, onToggleCols = {},
                    onCrawl = { _, _, _, done -> done(0, false) },
                    listState = state, catState = remember { mutableStateOf("推荐") },
                )
            }
        }
    }

    @Test fun proofAdultCatsZhAndWideBar() {
        shot("proof-adult-cats-widebar") {
            CouiTheme {
                Box(Modifier.fillMaxSize().background(Color(0xFFF7F7F7))) {
                    Column(Modifier.fillMaxSize()) {
                        StoreHeaderBar(
                            backdrop = null, title = "书城", lang = lang, siteLabel = "爱看韩漫",
                            cats = Sites.ikanCats, selected = "连载", showGrid = true, menuOpen = false,
                            onMenu = {}, onToggleCols = {}, onPickSource = {}, onWeb = null, onSearch = {}, onCat = {},
                        )
                        Spacer(Modifier.height(16.dp))
                        StoreHeaderBar(
                            backdrop = null, title = "书城", lang = lang, siteLabel = "禁漫天堂",
                            cats = Sites.jmCats, selected = "完结", showGrid = true, menuOpen = false,
                            onMenu = {}, onToggleCols = {}, onPickSource = {}, onWeb = null, onSearch = {}, onCat = {},
                        )
                        Spacer(Modifier.weight(1f))
                        WideNavStandIn(2)
                    }
                }
            }
        }
    }

    @Test fun proofNetworkArtifactsExist() {
        for (n in listOf("proof-copy-reader-images.png", "proof-copy-cover-same.png", "proof-jm-ok-card.png", "proof-adult-cats-widebar.png", "proof-paging-counts.txt")) {
            val f = File(outDir, n)
            assertTrue("missing " + n, f.exists() && f.length() > 100)
        }
    }

    private fun shot(name: String, settleMs: Long = 1800, content: @Composable () -> Unit) {
        rule.setContent { CouiTheme { content() } }
        rule.mainClock.advanceTimeBy(settleMs)
        rule.waitForIdle()
        val bmp = rule.onRoot().captureToImage().asAndroidBitmap()
        val file = File(outDir, name + ".png")
        java.io.FileOutputStream(file).use { out -> bmp.compress(Bitmap.CompressFormat.PNG, 100, out) }
        println("WROTE " + file.absolutePath)
    }
}

@Composable
private fun WideNavStandIn(selectedIndex: Int) {
    val items = listOf(
        Triple("书架", ShuIcons.BookOpenOutlined, CouiIcons.Filled.BookOpen),
        Triple("历史", ShuIcons.HistoryOutlined, ShuIcons.HistoryFilled),
        Triple("书城", ShuIcons.StoreOutlined, ShuIcons.StoreFilled),
        Triple("我的", ShuIcons.UserCircleOutlined, CouiIcons.Filled.UserCircle),
    )
    Box(
        Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 24.dp)
            .graphicsLayer { scaleX = 1.12f },
        contentAlignment = Alignment.Center,
    ) {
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
