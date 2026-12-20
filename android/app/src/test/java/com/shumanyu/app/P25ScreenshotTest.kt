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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.test.core.app.ApplicationProvider
import com.itos.coui.dialog.CouiDialogPlacement
import com.itos.coui.icons.CouiIcons
import com.itos.coui.layout.Group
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
 * 阶段2.5 截图（Robolectric 渲染，非真机）。Robolectric 跑不了 COUI 的 AGSL/RuntimeShader：
 * 凝光(Mesh)悬浮材质、ChipTab、SearchBar、顶栏胶囊按钮在这里都显示为同尺寸的不透明替身，
 * 不代表真机上的玻璃质感。弹窗：Robolectric 不按窗口 gravity 摆放 Dialog 窗口（总是贴在左上），
 * 这里把主窗口与弹窗窗口分别截图，再按代码里的 placement（Center=屏幕正中 / Bottom=底部）
 * 与 COUI 默认遮罩强度 0.2 合成，与真机 Window.setGravity 的结果一致。
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], application = Application::class, qualifiers = "zh-rCN-w411dp-h914dp-xxhdpi")
class P25ScreenshotTest {
    @get:Rule val rule = createAndroidComposeRule<ComponentActivity>()
    private val lang = "zh-CN"
    private val copy get() = copyOf(lang)

    @Before fun setup() { useFloatingChrome = false }
    @After fun restore() { useFloatingChrome = true }

    // ------------------------------------------------------------------ 图标总览
    @Config(qualifiers = "zh-rCN-w411dp-h1100dp-xxhdpi")
    @Test fun icons() = shot("icons-overview") {
        val coui = listOf(
            "返回" to CouiIcons.Outlined.Back, "添加" to CouiIcons.Outlined.Add, "更多" to CouiIcons.Outlined.More,
            "设置" to CouiIcons.Outlined.Setting, "搜索" to CouiIcons.Outlined.Search, "筛选" to CouiIcons.Outlined.ListFilter,
            "网格" to CouiIcons.Outlined.LayoutSpliced, "封面" to CouiIcons.Outlined.Photo, "日夜" to CouiIcons.Outlined.DarkLight,
            "书架·选中" to CouiIcons.Filled.BookOpen, "我的·选中" to CouiIcons.Filled.UserCircle, "浏览器" to CouiIcons.Outlined.CloudLink,
        )
        Column(Modifier.fillMaxSize().background(CouiTheme.colorScheme.background).statusBarsPadding()) {
            Text("新图标总览（非真机渲染）", Modifier.padding(start = 24.dp, top = 16.dp), fontSize = 22.sp, fontWeight = FontWeight.Medium)
            SmallTitle("自绘 · COUI 线框规范（24 栅格 · 1.4 线宽 · 圆头圆角）")
            IconGrid(ShuIcons.all)
            SmallTitle("COUI-Kit 官方 CouiIcons（直接复用）")
            IconGrid(coui)
        }
    }

    // ------------------------------------------------------------------ 主要页面
    @Test fun bookstore() {
        val items = liveCopy()
        shot("bookstore") {
            Scaffold(bottomBar = { NavStandIn(2) }) { pad ->
                DiscoverPane(
                    padding = pad, copy = copy, lang = lang, crawled = items,
                    webSites = listOf(Sites.copySite), storeSite = Sites.COPY, online = true, cols = 3,
                    onOpen = {}, onSearch = {}, onPickSource = {}, onWeb = {}, onToggleCols = {},
                    onCrawl = { _, _, done -> done() },
                    listState = rememberLazyListState(), catState = remember { mutableStateOf("推荐") },
                )
            }
        }
    }

    @Test fun shelf() {
        val items = liveCopy().take(9)
        val prefs = Prefs(ApplicationProvider.getApplicationContext())
        shot("shelf") {
            Scaffold(bottomBar = { NavStandIn(0) }) { pad ->
                Box(Modifier.fillMaxSize()) {
                    ShelfPane(
                        padding = PaddingValues(top = 132.dp, bottom = pad.calculateBottomPadding()), copy = copy,
                        library = items.map { it.id }, crawled = items, progress = emptyMap(), prefs = prefs,
                        opts = ShelfOpts(), selecting = false, selected = emptySet(),
                        onOpen = {}, onToggle = {}, onLong = {}, onManual = {}, onReorder = {}, onTrash = {},
                        onRefresh = {}, refreshing = false, listState = rememberLazyListState(),
                    )
                    FloatingTabHeader(backdrop = null, title = "书架", actions = {
                        IconButton(onClick = {}) { Icon(CouiIcons.Outlined.Search, contentDescription = null, modifier = Modifier.size(24.dp)) }
                        ToolbarGap()
                        IconButton(onClick = {}) { Icon(CouiIcons.Outlined.ListFilter, contentDescription = null, modifier = Modifier.size(24.dp)) }
                        ToolbarGap()
                        IconButton(onClick = {}) { Icon(ShuIcons.Refresh, contentDescription = null, modifier = Modifier.size(24.dp)) }
                        ToolbarGap()
                        IconButton(onClick = {}) { Icon(CouiIcons.Outlined.More, contentDescription = null, modifier = Modifier.size(24.dp)) }
                    })
                }
            }
        }
    }

    @Test fun shelfSelecting() {
        val items = liveCopy().take(6)
        val prefs = Prefs(ApplicationProvider.getApplicationContext())
        shot("shelf-select-delete") {
            Scaffold(bottomBar = { NavStandIn(0) }) { pad ->
                ShelfPane(
                    padding = PaddingValues(top = 40.dp, bottom = pad.calculateBottomPadding()), copy = copy,
                    library = items.map { it.id }, crawled = items, progress = emptyMap(), prefs = prefs,
                    opts = ShelfOpts(), selecting = true, selected = items.take(2).map { it.id }.toSet(),
                    onOpen = {}, onToggle = {}, onLong = {}, onManual = {}, onReorder = {}, onTrash = {},
                    onRefresh = {}, refreshing = false, listState = rememberLazyListState(),
                )
            }
        }
    }

    @Test fun shelfEmpty() = shot("shelf-empty") {
        Scaffold(bottomBar = { NavStandIn(0) }) { pad ->
            Box(Modifier.fillMaxSize().padding(pad)) { EmptyState("¯\\_(ツ)_/¯", "书架空空如也") }
        }
    }

    @Test fun storeStates() = shot("empty-loading-error") {
        Column(Modifier.fillMaxSize().background(CouiTheme.colorScheme.background).statusBarsPadding()) {
            Box(Modifier.fillMaxWidth().weight(1f)) { EmptyState(null, "加载中…", loading = true) }
            Box(Modifier.fillMaxWidth().weight(1f)) { EmptyState("(´・ω・`)", "网络不可用，请检查网络连接", actionText = "重试", onAction = {}) }
            Box(Modifier.fillMaxWidth().weight(1f)) { EmptyState("(; ￣Д￣)", "您暂时没有浏览记录") }
        }
    }

    @Test fun pullRefresh() = shot("pull-refresh") {
        Column(Modifier.fillMaxSize().background(CouiTheme.colorScheme.background)) {
            PullRefreshBox(refreshing = true, onRefresh = {}) {
                Column(Modifier.fillMaxSize().statusBarsPadding()) {
                    Group(title = "下拉刷新（刷新中，非真机渲染）") {
                        ArrowPreference("斗破苍穹", summary = "看到 第一章")
                        ArrowPreference("一人之下", summary = "看到 第12话")
                    }
                }
            }
        }
    }

    @Test fun buttonsProgress() = shot("buttons-inputs-progress") {
        Column(Modifier.fillMaxSize().background(CouiTheme.colorScheme.background).statusBarsPadding().padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text("按钮 · 输入 · 进度（非真机渲染）", fontSize = 20.sp, fontWeight = FontWeight.Medium)
            CouiButton("开始阅读", {}, Modifier.fillMaxWidth(), kind = CouiButtonKind.Primary)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                CouiButton("加入书架", {}, Modifier.weight(1f))
                CouiButton("收藏漫画", {}, Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                CouiButton("重试", {}, compact = true, kind = CouiButtonKind.Primary)
                CouiButton("返回目录", {}, compact = true)
                CouiButton("清空", {}, compact = true, kind = CouiButtonKind.Danger)
                CouiButton("取消", {}, kind = CouiButtonKind.Text)
            }
            CouiButton("不可用", {}, Modifier.fillMaxWidth(), kind = CouiButtonKind.Primary, enabled = false)
            CouiInputField("我的收藏", {}, label = "收藏夹名称")
            CouiInputField("", {}, placeholder = "收藏夹名称")
            Row(horizontalArrangement = Arrangement.spacedBy(20.dp), verticalAlignment = Alignment.CenterVertically) {
                CouiCircularProgress(Modifier.size(32.dp), progress = 0.65f)
                CouiCircularProgress(Modifier.size(32.dp))
                CouiCircularProgress(Modifier.size(22.dp), progress = 0.3f, strokeWidth = 2.dp)
            }
            CouiLinearProgress(0.42f)
            CouiLinearProgress(null)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                CouiDangerFab(ShuIcons.Trash, "删除", {})
            }
        }
    }

    @Test fun mine() = shot("mine") {
        Scaffold(bottomBar = { NavStandIn(3) }) { pad ->
            MinePane(
                padding = pad, copy = copy, lang = lang, lib = 3, fav = 1, hist = 5, langLabel = "跟随系统",
                onTheme = {}, onReading = {}, readingLabel = "阅读设置", readingSum = "阅读模式、翻页与显示",
                onLanguage = {}, onFolders = {}, onShelf = {}, onHistory = {}, onIntro = {}, onFeedback = {},
                onStorage = {}, onBackup = {}, onMore = {}, listState = rememberLazyListState(), banner = "",
            )
        }
    }

    @Config(qualifiers = "zh-rCN-w411dp-h2000dp-xxhdpi")
    @Test fun readingSettings() {
        val prefs = Prefs(ApplicationProvider.getApplicationContext())
        shot("reading-settings") { ReadingPane(prefs, lang, onBack = {}) }
    }

    @Test fun storage() {
        val context = ApplicationProvider.getApplicationContext<Application>()
        LocalStore.init(context)
        shot("storage") { StoragePane(lang = lang, keep = emptySet(), onBack = {}) }
    }

    @Test fun searchPage() {
        val items = liveCopy().take(4)
        shot("search-page") {
            SearchPage(query = "斗", onQuery = {}, hint = "搜索书名或关键词", cancel = "取消", onCancel = {}) { pad ->
                Column(Modifier.fillMaxSize().padding(pad)) {
                    CouiLinearProgress(null, Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp))
                    SmallTitle("搜索 · ${items.size}")
                    items.chunked(2).forEach { row ->
                        Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            row.forEach { w -> Box(Modifier.weight(1f)) { StoreCover(w.title, w.cover) } }
                        }
                    }
                }
            }
        }
    }

    @Config(qualifiers = "zh-rCN-w900dp-h600dp-xhdpi")
    @Test fun tabletRail() = shot("tablet-rail") {
        Row(Modifier.fillMaxSize().background(CouiTheme.colorScheme.background)) {
            TabletRail(Tab.Discover, copy) {}
            Box(Modifier.fillMaxSize().padding(16.dp)) {
                EmptyState("(・ω・)ノ", "平板侧栏：选中项为主题色胶囊（非真机渲染）")
            }
        }
    }

    // ------------------------------------------------------------------ 阅读器工具条
    @Test fun readerChrome() = shot("reader-toolbars") {
        Box(Modifier.fillMaxSize().background(Color.Black)) {
            FakeMangaPage()
            ReaderChrome(
                title = "一人之下", chapter = "第12话 · 张楚岚", bookmarked = false, index = 2, count = 18,
                onBack = {}, onBookmark = {}, onSeek = {}, onPrev = {}, onNext = {}, onMode = {}, onRotate = {},
                onSettings = {}, backdrop = null,
            )
        }
    }

    // ------------------------------------------------------------------ 轻提示
    @Test fun toast() {
        shot("toast", settleMs = 600) {
            Scaffold(bottomBar = { NavStandIn(0) }) { pad ->
                Box(Modifier.fillMaxSize().padding(pad)) { EmptyState("¯\\_(ツ)_/¯", "书架空空如也") }
            }
            CouiToastHost(null)
            androidx.compose.runtime.LaunchedEffect(Unit) { CouiToast.show("有章节更新快去通知栏看看是哪一本！", long = true) }
        }
    }

    // ------------------------------------------------------------------ 弹窗
    @Test fun permissionCentered() = dialogShot("permission-centered", CouiDialogPlacement.Center) { show ->
        ShelfBehind()
        if (show) PermissionDialog(permissionCopy(lang), onAllow = {}, onLater = {})
    }

    @Test fun confirmDialog() = dialogShot("dialog-confirm", CouiDialogPlacement.Bottom) { show ->
        ShelfBehind()
        if (show) ConfirmSheet("清空书架？", "书架上的作品会被移除，阅读进度会保留。", "清空", "取消", {}, {})
    }

    @Test fun inputDialog() = dialogShot("dialog-input", CouiDialogPlacement.Bottom) { show ->
        ShelfBehind()
        if (show) CouiNameDialog("新建收藏夹", "", "收藏夹名称", "创建", {}, {})
    }

    @Test fun choiceDialog() = dialogShot("dialog-choice", CouiDialogPlacement.Bottom) { show ->
        ShelfBehind()
        if (show) CouiChoiceDialog("旋转", listOf("auto" to "自动", "portrait" to "竖屏", "landscape" to "横屏"), "portrait", {}, {})
    }

    @Test fun folderPick() = dialogShot("dialog-folder-pick", CouiDialogPlacement.Bottom) { show ->
        ShelfBehind()
        if (show) FolderPickSheet(lang, listOf(BookFolder("a", "热血", listOf("1", "2")), BookFolder("b", "完结", listOf("3"))), {}, {}, {})
    }

    @Test fun shelfSheet() = dialogShot("dialog-shelf-sort", CouiDialogPlacement.Bottom) { show ->
        ShelfBehind()
        if (show) ShelfSheet(lang, ShelfOpts(), {}, {})
    }

    @Test fun readerSettings() = dialogShot("dialog-reader-settings", CouiDialogPlacement.Bottom) { show ->
        Box(Modifier.fillMaxSize().background(Color.Black)) { FakeMangaPage() }
        if (show) ReaderSettingsSheet(lang, moreOf(lang), ReadingPrefs(), "", "", {}, {}, {}, {}, {})
    }

    @Test fun pageActions() = dialogShot("dialog-page-actions", CouiDialogPlacement.Bottom) { show ->
        Box(Modifier.fillMaxSize().background(Color.Black)) { FakeMangaPage() }
        if (show) PageActionSheet(
            listOf(
                Triple(CouiIcons.Outlined.Photo, "设定为封面", "cover"),
                Triple(ShuIcons.Download, "储存", "save"),
                Triple(ShuIcons.Refresh, "重新加载图片", "reload"),
            ), {}, {},
        )
    }

    /** 切换书源：「拷贝漫画」行只有名称、无说明，名称在行内垂直居中。 */
    @Test fun sourcePickCopyRowCentered() {
        rule.setContent { Themed { SourcePickPane("zh-CN", Sites.COPY, {}, {}) } }
        rule.mainClock.advanceTimeBy(800)
        rule.waitForIdle()
        rule.onAllNodes(androidx.compose.ui.test.hasText("在线漫画源")).assertCountEquals(0)
        val title = rule.onNode(androidx.compose.ui.test.hasText("拷贝漫画"), useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
        val row = rule.onNode(androidx.compose.ui.test.hasText("拷贝漫画")).fetchSemanticsNode().boundsInRoot
        val off = kotlin.math.abs(title.center.y - row.center.y)
        org.junit.Assert.assertTrue("名称应垂直居中，偏移 $off px", off <= 2f)
    }

    /** 阅读页长按菜单：比普通底部弹窗再抬高 16dp（让开页码），且行没有默认选中底色。 */
    @Test fun readerSheetLiftedAboveFooter() {
        // 同时打开两个结构相同的长按菜单（一个不抬高、一个用阅读页抬高量），比较同位置的行。
        rule.setContent {
            Themed {
                Box(Modifier.fillMaxSize()) {
                    PageActionSheet(listOf(Triple(CouiIcons.Outlined.Photo, "平放", "a")), {}, {}, lift = 0.dp)
                    PageActionSheet(listOf(Triple(CouiIcons.Outlined.Photo, "抬高", "b")), {}, {})
                }
            }
        }
        rule.mainClock.advanceTimeBy(1500); rule.waitForIdle()
        fun bottomOf(t: String): Float {
            val n = rule.onAllNodes(androidx.compose.ui.test.hasText(t))[0].fetchSemanticsNode()
            return n.positionOnScreen.y + n.size.height
        }
        val dp = ApplicationProvider.getApplicationContext<Application>().resources.displayMetrics.density
        val diff = (bottomOf("平放") - bottomOf("抬高")) / dp
        org.junit.Assert.assertTrue("阅读页菜单应比普通底部弹窗抬高约 16dp，实际 $diff dp", diff in 14f..18f)
    }

    /**
     * 阅读器底栏「旋转」/「阅读模式」弹出菜单真实渲染：点开后弹层（Compose Popup）实际出现，
     * 菜单水平中心与被点按钮中心相差 ≤ 1dp，菜单底边在工具面板之上（不盖进度条），距屏幕左右 ≥ 16dp。
     * 屏幕参数取自用户 OPPO PMA110 的日志：1440×3168 px、smallestScreenWidthDp=360 → 密度 4.0（xxxhdpi）、360×792dp。
     */
    @Config(qualifiers = "zh-rCN-w360dp-h792dp-xxxhdpi")
    @Test fun readerToolbarMenuAnchoredToButton() {
        val dm = ApplicationProvider.getApplicationContext<Application>().resources.displayMetrics
        org.junit.Assert.assertEquals(4.0f, dm.density, 0.01f)
        val open = mutableStateOf(false)
        val current = mutableStateOf("旋转")
        rule.setContent {
            val which = current.value
            run {
                Themed {
                    Box(Modifier.fillMaxSize()) {
                        val opts = listOf("" to "预设", "auto" to "自动", "portrait" to "竖屏", "landscape" to "横屏")
                        ReaderChrome(
                            title = "t", chapter = "c", bookmarked = false, index = 2, count = 10,
                            onBack = {}, onBookmark = {}, onSeek = {}, onPrev = {}, onNext = {},
                            onMode = { open.value = true }, onRotate = { open.value = true }, onSettings = {}, backdrop = null,
                            modeMenu = { if (open.value && which == "阅读模式") ReaderPopupMenu(it, opts, "", {}, { open.value = false }) },
                            rotMenu = { if (open.value && which == "旋转") ReaderPopupMenu(it, opts, "", {}, { open.value = false }) },
                        )
                    }
                }
            }
        }
        for (which in listOf("旋转", "阅读模式")) {
            rule.runOnUiThread { open.value = false; current.value = which }
            rule.mainClock.advanceTimeBy(800); rule.waitForIdle()
            val btnNode = rule.onAllNodes(androidx.compose.ui.test.hasText(which) and androidx.compose.ui.test.hasClickAction())[0]
            btnNode.performClick()
            rule.mainClock.advanceTimeBy(800); rule.waitForIdle()
            val btn = btnNode.fetchSemanticsNode()
            val sliderTop = rule.onAllNodes(androidx.compose.ui.test.hasText("3"))[0].fetchSemanticsNode().positionOnScreen.y
            val rows = listOf("预设", "自动", "竖屏", "横屏").map { rule.onAllNodes(androidx.compose.ui.test.hasText(it) and androidx.compose.ui.test.hasClickAction())[0].fetchSemanticsNode() }
            val dp = dm.density
            val screenW = dm.widthPixels
            val left = rows.minOf { it.positionOnScreen.x } - 8 * dp
            val right = rows.maxOf { it.positionOnScreen.x + it.size.width } + 8 * dp
            val bottom = rows.maxOf { it.positionOnScreen.y + it.size.height }
            val btnCx = btn.positionOnScreen.x + btn.size.width / 2f
            val menuCx = (left + right) / 2f
            println("popup[$which] screenW=${screenW}px btn=${btnCx / dp}dp menu=${menuCx / dp}dp left=${left / dp} right=${(screenW - right) / dp} bottom=${bottom / dp} slider=${sliderTop / dp}")
            // 菜单中心对准按钮；只有按钮离屏幕边太近、居中会越过 16dp 边距时才夹在边上。
            if (left / dp > 16.5f && (screenW - right) / dp > 16.5f) org.junit.Assert.assertEquals("$which 菜单中心应对准按钮", btnCx / dp, menuCx / dp, 1f)
            else org.junit.Assert.assertTrue("$which 夹边时应正好贴 16dp", kotlin.math.abs(left / dp - 16f) <= 1f || kotlin.math.abs((screenW - right) / dp - 16f) <= 1f)
            if (which == "旋转") org.junit.Assert.assertEquals("旋转菜单应正好在屏幕中心", screenW / 2f / dp, menuCx / dp, 1f)
            org.junit.Assert.assertTrue("$which 距屏幕左边 ≥ 16dp", left / dp >= 15.5f)
            org.junit.Assert.assertTrue("$which 距屏幕右边 ≥ 16dp", (screenW - right) / dp >= 15.5f)
            org.junit.Assert.assertTrue("$which 菜单不应盖住进度条", bottom <= sliderTop)
        }
    }

    /**
     * 定位器本身，用用户手机的真实数字：窗口 1440×3168 px、密度 4.0。工具栏（左右 16dp 外边距 + 12dp 内边距、
     * 三个按钮等分 304dp 内宽）里「阅读模式」中心 78.67dp、「旋转」180dp、「设置」281.33dp；菜单 160×240dp。
     * 若把 dp 当 px（或反之）在密度 4 下会差出 3–4 倍，这里逐个按钮断言中心误差 ≤ 1dp。
     */
    @Test fun readerMenuPositionMath() {
        val d = 4.0f
        fun px(v: Float) = Math.round(v * d)
        val window = androidx.compose.ui.unit.IntSize(1440, 3168)
        val popup = androidx.compose.ui.unit.IntSize(px(160f), px(240f))
        val panelTop = 3168 - px(16f + 24f + 128f)
        fun place(cxDp: Float, wDp: Float): androidx.compose.ui.unit.IntOffset =
            ReaderMenuPosition(
                ReaderMenuSpot(androidx.compose.ui.unit.IntRect(px(cxDp - wDp / 2f), panelTop + px(64f), px(cxDp + wDp / 2f), panelTop + px(116f)), panelTop),
                margin = px(16f), gap = px(8f),
            ).calculatePosition(androidx.compose.ui.unit.IntRect.Zero, window, androidx.compose.ui.unit.LayoutDirection.Ltr, popup)
        for ((name, cx, w) in listOf(Triple("旋转", 180f, 44f), Triple("阅读模式", 78.67f, 68f))) {
            val p = place(cx, w)
            // 阅读模式中心 78.67dp − 半宽 80dp 会越过 16dp 边距 → 夹边；旋转在正中 → 精确居中。
            if (cx - 80f >= 16f) org.junit.Assert.assertEquals("$name 菜单中心", cx, (p.x + popup.width / 2f) / d, 1f)
            else org.junit.Assert.assertEquals("$name 左侧夹在 16dp", px(16f), p.x)
            org.junit.Assert.assertTrue("$name 左边距 ≥ 16dp", p.x / d >= 16f - 0.01f)
            org.junit.Assert.assertTrue("$name 右边距 ≥ 16dp", (window.width - p.x - popup.width) / d >= 16f - 0.01f)
            org.junit.Assert.assertEquals("$name 底边在面板顶边之上 8dp", panelTop - px(8f), p.y + popup.height)
        }
        // 贴边的按钮：两侧都夹在 16dp。
        org.junit.Assert.assertEquals(px(16f), place(40f, 44f).x)
        org.junit.Assert.assertEquals(1440 - px(16f) - popup.width, place(340f, 44f).x)
    }

    /** 漫画阅读器底部工具栏：三个按钮中心等间距（各占面板内宽 1/3），中间「旋转」正好在面板中心；用户手机密度 4.0、360dp 宽。 */
    @Config(qualifiers = "zh-rCN-w360dp-h792dp-xxxhdpi")
    @Test fun readerToolbarButtonsEvenlySpaced() {
        rule.setContent {
            Themed {
                Box(Modifier.fillMaxSize()) {
                    ReaderChrome(
                        title = "t", chapter = "c", bookmarked = false, index = 2, count = 10,
                        onBack = {}, onBookmark = {}, onSeek = {}, onPrev = {}, onNext = {},
                        onMode = {}, onRotate = {}, onSettings = {}, backdrop = null,
                    )
                }
            }
        }
        rule.mainClock.advanceTimeBy(800); rule.waitForIdle()
        val dm = ApplicationProvider.getApplicationContext<Application>().resources.displayMetrics
        org.junit.Assert.assertEquals(4.0f, dm.density, 0.01f)
        val dp = dm.density
        fun cx(label: String): Float {
            val n = rule.onAllNodes(androidx.compose.ui.test.hasText(label) and androidx.compose.ui.test.hasClickAction())[0].fetchSemanticsNode()
            return (n.positionOnScreen.x + n.size.width / 2f) / dp
        }
        val a = cx("阅读模式"); val b = cx("旋转"); val c = cx("设置")
        fun edge(desc: String) = rule.onAllNodes(androidx.compose.ui.test.hasContentDescription(desc) and androidx.compose.ui.test.hasClickAction())[0].fetchSemanticsNode()
        val prev = edge("上一话"); val next = edge("下一话")
        val innerLeft = prev.positionOnScreen.x / dp
        val innerRight = (next.positionOnScreen.x + next.size.width) / dp
        println("toolbar centres: $a $b $c inner=$innerLeft..$innerRight")
        org.junit.Assert.assertEquals("中间按钮应在面板中心", (innerLeft + innerRight) / 2f, b, 1f)
        org.junit.Assert.assertEquals("中间按钮应在屏幕中心", dm.widthPixels / 2f / dp, b, 1f)
        org.junit.Assert.assertEquals("三个按钮间距应相等", b - a, c - b, 1f)
        org.junit.Assert.assertEquals("每格应为内宽的 1/3", (innerRight - innerLeft) / 3f, b - a, 1f)
    }

    // ------------------------------------------------------------------ helpers
    private fun liveCopy(): List<CrawledWork> {
        val (items, err) = Crawler.fetch(Sites.copySite.url, Sites.COPY, "推荐")
        check(items.isNotEmpty()) { "拷贝漫画 returned nothing: $err" }
        runBlocking { items.take(12).forEach { Crawler.awaitCover(it.cover) } }
        return items
    }

    private fun shot(name: String, settleMs: Long = 1200, content: @Composable () -> Unit) {
        rule.setContent { Themed(content) }
        rule.mainClock.advanceTimeBy(settleMs)
        rule.waitForIdle()
        save(name, rule.onRoot().captureToImage().asAndroidBitmap())
    }

    private fun dialogShot(name: String, placement: CouiDialogPlacement, content: @Composable (Boolean) -> Unit) {
        // 系统遮罩（FLAG_DIM_BEHIND, COUI 浅色 0.2）在 Robolectric 不渲染，这里用同强度的黑色层代替。
        val show = mutableStateOf(false)
        rule.setContent {
            Themed {
                Box(Modifier.fillMaxSize()) {
                    content(show.value)
                    Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.2f)))
                }
            }
        }
        rule.mainClock.advanceTimeBy(1500)
        rule.waitForIdle()
        val base = rule.onRoot().captureToImage().asAndroidBitmap().copy(Bitmap.Config.ARGB_8888, true)
        show.value = true
        rule.mainClock.advanceTimeBy(2500)
        rule.waitForIdle()
        // Robolectric 把弹窗窗口合成在屏幕 (0,0)、忽略 Window gravity。取出弹窗窗口区域里与底图不同的像素
        // （卡片与投影），按代码里的 placement 放到真机 setGravity(CENTER / BOTTOM) 对应的位置。
        val views = windowViews()
        check(views.size >= 2) { "$name: dialog window not found" }
        val dialog = views.last()
        val withDialog = rule.onRoot().captureToImage().asAndroidBitmap()
        val w = minOf(dialog.width, base.width)
        val h = minOf(dialog.height, base.height)
        val dx = (base.width - w) / 2
        val dy = if (placement == CouiDialogPlacement.Center) (base.height - h) / 2 else base.height - h
        val top = IntArray(w * h)
        val under = IntArray(w * h)
        withDialog.getPixels(top, 0, w, 0, 0, w, h)
        base.getPixels(under, 0, w, 0, 0, w, h)
        val out = base.copy(Bitmap.Config.ARGB_8888, true)
        val dest = IntArray(w * h)
        out.getPixels(dest, 0, w, dx, dy, w, h)
        for (k in dest.indices) if (top[k] != under[k]) dest[k] = top[k]
        out.setPixels(dest, 0, w, dx, dy, w, h)
        save(name, out)
    }

    @Suppress("UNCHECKED_CAST")
    private fun windowViews(): List<android.view.View> {
        val global = Class.forName("android.view.WindowManagerGlobal")
        val instance = global.getMethod("getInstance").invoke(null)
        val field = global.getDeclaredField("mViews").apply { isAccessible = true }
        return (field.get(instance) as List<android.view.View>).filter { it.isAttachedToWindow && it.width > 0 }
    }

    private fun save(name: String, bmp: Bitmap) {
        val file = File("/workspace/shumanyu-coui/screenshots", "p25-$name.png")
        file.parentFile?.mkdirs()
        file.outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
        check(file.length() > 1000) { "${file.name} too small" }
    }
}

@Composable
private fun Themed(content: @Composable () -> Unit) {
    CouiTheme(darkTheme = false, colorScheme = couiScheme(false)) { content() }
}

@Composable
private fun ShelfBehind() {
    Scaffold(bottomBar = { NavStandIn(0) }) { pad ->
        Box(Modifier.fillMaxSize().padding(pad)) { EmptyState("¯\\_(ツ)_/¯", "书架空空如也") }
    }
}

@Composable
private fun FakeMangaPage() {
    Box(
        Modifier.fillMaxSize().padding(horizontal = 0.dp, vertical = 40.dp)
            .background(Brush.verticalGradient(listOf(Color(0xFFEDE7DA), Color(0xFFBFB6A4), Color(0xFF6E6656)))),
        contentAlignment = Alignment.Center,
    ) {
        Text("漫画页面（示意）", color = Color(0xFF3A342A), fontSize = 18.sp)
    }
}

@Composable
private fun IconGrid(icons: List<Pair<String, ImageVector>>) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
        icons.chunked(6).forEach { row ->
            Row(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                row.forEach { (label, icon) ->
                    Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(Modifier.size(52.dp).clip(CouiCapsuleShape).background(CouiTheme.colorScheme.card), contentAlignment = Alignment.Center) {
                            Icon(icon, contentDescription = label, tint = CouiTheme.colorScheme.onSurface, modifier = Modifier.size(28.dp))
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(label, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, color = CouiTheme.colorScheme.onSurfaceVariant)
                    }
                }
                repeat(6 - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

/** 与真机 NavigationBar 同尺寸的替身（COUI 材质无法在 Robolectric 渲染）。 */
@Composable
private fun NavStandIn(selectedIndex: Int) {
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

