package com.shumanyu.app

import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.unit.IntRect
import androidx.compose.foundation.selection.selectable

import com.itos.coui.shape.CouiCapsuleShape

import com.itos.coui.effect.couiButtonFeedback

import androidx.compose.foundation.border

import com.itos.coui.shape.CouiShape

import com.itos.coui.topappbar.TopAppBarSurface

import com.itos.coui.text.Text as CouiText

import com.itos.coui.text.CouiTextKind

import com.itos.coui.layout.Item

import com.itos.coui.checkbox.Checkbox

import com.itos.coui.theme.CouiTheme

import com.itos.coui.dialog.CouiDialogPlacement

import com.itos.coui.dialog.CouiDialogAction


import com.itos.coui.scroll.rememberCouiOverscrollEffect

import com.itos.coui.scroll.couiVerticalScroll

import com.itos.coui.layout.Group

import com.itos.coui.icons.CouiIcons
import com.itos.coui.effect.CouiFloatingRenderer
import com.itos.coui.menu.CouiMenuItem
import com.itos.coui.menu.Menu
import com.itos.coui.menu.couiMenuAnchor
import com.itos.coui.menu.rememberCouiMenuAnchor
import com.itos.coui.navigation.CouiNavigationItem
import com.itos.coui.navigation.NavigationBar
import com.itos.coui.backdrop.CouiBackdrop
import com.itos.coui.backdrop.couiBackdrop
import com.itos.coui.backdrop.rememberCouiBackdrop

import android.app.Activity
import androidx.lifecycle.repeatOnLifecycle
import androidx.compose.ui.layout.layout
import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.content.ContentValues
import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.graphics.drawable.ColorDrawable
import android.view.WindowManager
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.changedToUpIgnoreConsumed
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.foundation.focusable
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import android.os.Handler
import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.key
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.ui.semantics.Role
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntSize
import java.io.File
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.zIndex
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.navigationevent.NavigationEvent
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.NavigationEventTransitionState
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import androidx.compose.runtime.snapshots.Snapshot
import kotlin.math.roundToInt
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density

private val LocalScreenLive = compositionLocalOf { true }

internal enum class Tab { Shelf, History, Discover, Mine }

private sealed interface Screen {
    data object Tabs : Screen
    data object Search : Screen
    /** Independent local search page for 书架 ("shelf") or 历史 ("history"). */
    data class LocalSearch(val scope: String) : Screen
    data class Remote(val id: String) : Screen
    data class RemoteReader(val workId: String, val chapterId: String, val page: Int = 0) : Screen
    data object SourcePick : Screen
    data object Backup : Screen
    data object Theme : Screen
    data object Reading : Screen
    data object Language : Screen
    data object Feedback : Screen
    data object Intro : Screen
    data object More : Screen
    data object Folders : Screen
    data object Notes : Screen
    data object Font : Screen
    data class Folder(val id: String) : Screen
    data object Banner : Screen
    data object Storage : Screen
}

internal data class Copy(
    val shelf: String,
    val discover: String,
    val search: String,
    val mine: String,
    val favOnly: String,
    val all: String,
    val emptyShelf: String,
    val followSystem: String,
    val light: String,
    val dark: String,
    val backup: String,
    val backupSum: String,
    val appearance: String,
    val language: String,
    val startRead: String,
    val addShelf: String,
    val inShelf: String,
    val catalogTitle: String,
    val next: String,
    val reset: String,
    val zhCN: String,
    val zhTW: String,
    val en: String,
    val history: String,
    val historySub: String,
    val bookstore: String,
    val emptyCat: String,
    val emptyHistory: String,
    val offline: String,
    val loading: String,
    val newChapters: String,
    val cancel: String,
    val feedback: String,
    val feedbackSum: String,
    val themeSettings: String,
    val themeSettingsSum: String,
    val intro: String,
    val introBody: String,
    val noNewChapters: String,
)

internal fun copyOf(lang: String) = when (lang) {
    "zh-TW" -> Copy(
        "書架", "書城", "搜尋", "我的",
        "收藏", "全部", "書架空空如也", "跟隨系統",
        "淺色", "深色", "備份與還原", "匯出 / 還原本機資料",
        "介面", "語言", "開始閱讀", "加入書架",
        "已加入書架", "目錄", "下一頁", "重設本機資料",
        "簡體中文", "繁體中文", "English", "歷史",
        "看過的都會留在這裡", "書城", "該分類暫無內容", "您暫時沒有瀏覽記錄",
        "目前沒有網路，已顯示離線內容", "正在載入…", "發現新章節", "取消",
        "回饋", "提取問題日誌", "主題設定", "深色模式與背景欄",
        "軟體介紹", "書漫嶼是一款集成漫畫和小說源的應用，目前還處於早期階段，漫畫源、小說源以及各項功能還在持續更新中....\n\n軟體僅供學習交流，請勿用於商業用途。\n\n建議與反饋：https://t.me/shumanyu1", "暫無新章節",
    )
    "en" -> Copy(
        "Library", "Store", "Search", "Me",
        "Favorites", "All", "Your shelf is empty", "Follow system",
        "Light", "Dark", "Backup & restore", "Export or restore local data",
        "Appearance", "Language", "Read", "Add to shelf",
        "On shelf", "Chapters", "Next", "Reset local data",
        "Simplified Chinese", "Traditional Chinese", "English", "History",
        "Everything you’ve read stays here", "Store", "Nothing in this category yet", "No browsing history yet",
        "You're offline — showing saved titles", "Loading…", "New chapters", "Cancel",
        "Feedback", "Export problem logs", "Theme", "Dark mode and header",
        "About", "ShuManYu is an early app for manga and novel sources. Sources and features are still being updated....\n\nFor study and exchange only. Not for commercial use.\n\nFeedback: https://t.me/shumanyu1", "No new chapters",
    )
    else -> Copy(
        "书架", "书城", "搜索", "我的",
        "收藏", "全部", "书架空空如也", "跟随系统",
        "浅色", "深色", "备份与恢复", "导出 / 恢复本地数据",
        "界面", "语言", "开始阅读", "加入书架",
        "已加入书架", "目录", "下一页", "重置本地数据",
        "简体中文", "繁体中文", "English", "历史",
        "看过的都会留在这里", "书城", "该分类暂无内容", "您暂时没有浏览记录",
        "当前没有网络，已显示离线内容", "正在加载…", "发现新章节", "取消",
        "反馈", "提取问题日志", "主题设置", "深色模式与背景栏",
        "软件介绍", "书漫屿是一款集成漫画和小说源的应用，目前还处于早期阶段，漫画源、小说源以及各项功能还在持续更新中....\n\n软件仅供学习交流，请勿用于商业用途。\n\n建议与反馈：https://t.me/shumanyu1", "暂无新章节",
    )
}

@Composable
fun ShuManYuApp() {
    val context = LocalContext.current
    val prefs = remember { Prefs(context) }
    var colorMode by remember { mutableStateOf(prefs.colorMode) }
    var langPref by remember { mutableStateOf(prefs.lang) }
    val lang = resolveLang(langPref, LocalConfiguration.current)
    var incognito by remember { mutableStateOf(prefs.incognito) }
    var peekGuard by remember { mutableStateOf(prefs.peekGuard) }
    val forceTablet = remember { prefs.forceTablet }
    var tabletAsked by remember { mutableStateOf(prefs.forceTablet) }
    var fontGear by remember { mutableStateOf(prefs.fontGear) }
    var histLayout by remember { mutableStateOf(prefs.histLayout) }
    var mineBanner by remember { mutableStateOf(prefs.mineBanner) }
    val copy = remember(lang) { copyOf(lang) }
    val systemDark = isSystemInDarkTheme()
    val dark = when (colorMode) {
        ColorSchemeMode.Dark -> true
        ColorSchemeMode.Light -> false
        ColorSchemeMode.System -> systemDark
    }
    com.itos.coui.theme.CouiTheme(darkTheme = dark, colorScheme = couiScheme(dark)) {
        val baseDensity = LocalDensity.current
        val fontScale = when (fontGear) {
            "s" -> 0.85f
            "m" -> 1f
            "l" -> 1.18f
            else -> baseDensity.fontScale
        }
        CompositionLocalProvider(androidx.compose.foundation.LocalIndication provides NoPressIndication, LocalDensity provides Density(baseDensity.density, fontScale = fontScale)) {
        FirstLaunchPermissions(lang)
        val view = LocalView.current
        SideEffect {
            val window = (view.context as Activity).window
            val insets = WindowCompat.getInsetsController(window, view)
            insets.isAppearanceLightStatusBars = !dark
            insets.isAppearanceLightNavigationBars = !dark
            (view.context as? MainActivity)?.applyPeek(peekGuard)
        }
        DisposableEffect(dark) {
            (view.context as? ComponentActivity)?.enableEdgeToEdge(
                statusBarStyle = SystemBarStyle.auto(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT) { dark },
                navigationBarStyle = SystemBarStyle.auto(
                    android.graphics.Color.argb(0xe6, 0xFF, 0xFF, 0xFF),
                    android.graphics.Color.argb(0x80, 0x1b, 0x1b, 0x1b),
                ) { dark },
            )
            onDispose {}
        }

        var screen by remember { mutableStateOf<Screen>(Screen.Tabs) }
        var tab by remember { mutableStateOf(if(prefs.openStoreOnFirstLaunch())Tab.Discover else Tab.Shelf) }
        val library = remember { mutableStateListOf<String>().also { it.addAll(prefs.library.filter { id -> id !in NOVEL_IDS }) } }
        val favorites = remember { mutableStateListOf<String>().also { it.addAll(prefs.favorites.filter { id -> id !in NOVEL_IDS }) } }
        val history = remember { mutableStateListOf<String>().also { it.addAll(prefs.history.filter { id -> id !in NOVEL_IDS }) } }
        val readProgress = remember { mutableStateMapOf<String, Progress>().also { it.putAll(prefs.progress) } }
        val webSites = remember { mutableStateListOf<WebSite>().also { it.addAll(prefs.webSites()) } }
        val crawled = remember { mutableStateListOf<CrawledWork>().also { it.addAll(LocalStore.loadAllListings()) } }
        var storeSite by remember { mutableStateOf(prefs.lastSiteId.takeIf { it == Sites.NOVEL || it == Sites.JM || it == Sites.IKAN } ?: Sites.COPY) }
        var adultEnabled by remember { mutableStateOf(prefs.adultSourcesEnabled) }
        LaunchedEffect(Unit) {
            Crawler.adultEnabled = prefs.adultSourcesEnabled
            prefs.customCover = true
            prefs.savePhotos = true
            applyCoverMode(context, prefs, crawled, true)
        }
        var query by remember { mutableStateOf("") }
        var discoverCols by remember { mutableIntStateOf(2) }
        var online by remember { mutableStateOf(Net.online(context)) }

        fun persistLibrary() { prefs.library = library.toList() }
        fun persistFav() { prefs.favorites = favorites.toList() }
        fun persistHistory() {
            prefs.history = history.toList()
            prefs.progress = readProgress.toMap()
        }
        val appScope = rememberCoroutineScope()
        val appUpdater=remember { AppUpdateController(context.applicationContext) }
        val updateLifecycle=androidx.lifecycle.compose.LocalLifecycleOwner.current
        LaunchedEffect(updateLifecycle) {
            updateLifecycle.lifecycle.repeatOnLifecycle(androidx.lifecycle.Lifecycle.State.RESUMED) {
                appUpdater.check(immediate=true)
                while(true) {
                    delay(15_000L)
                    appUpdater.check()
                }
            }
        }
        val historyPending = remember { java.util.concurrent.atomic.AtomicBoolean(false) }
        DisposableEffect(Unit) {
            onDispose { persistHistory() }
        }
        fun persistSites() { prefs.setWebSites(webSites.toList()) }
        val folders = remember { mutableStateListOf<BookFolder>().also { it.addAll(prefs.folders) } }
        var folderBook by remember { mutableStateOf<String?>(null) }
        fun saveFolders() { prefs.folders = folders.toList() }
        fun openFolderSheet(id: String) { folderBook = id }
        var histMenu by remember { mutableStateOf(false) }
        var histQ by remember { mutableStateOf("") }
        var histPick by remember { mutableStateOf(false) }
        val histSelected = remember { mutableStateListOf<String>() }
        var histAsk by remember { mutableStateOf("") }
        var shelfQ by remember { mutableStateOf("") }
        var shelfPick by remember { mutableStateOf(false) }
        val shelfSelected = remember { mutableStateListOf<String>() }
        var shelfAsk by remember { mutableStateOf(false) }
        var shelfAskAll by remember { mutableStateOf(false) }
        var shelfMenu by remember { mutableStateOf(false) }
        var shelfBusy by remember { mutableStateOf(false) }
        var shelfOpts by remember { mutableStateOf(prefs.shelfOpts) }
        var shelfSheet by remember { mutableStateOf(false) }
        LaunchedEffect(tab) {
            if (tab != Tab.History) {
                histMenu = false
                histPick = false
                histSelected.clear()
                histAsk = ""
            }
            if (tab != Tab.Shelf) {
                shelfSheet = false
                shelfPick = false
                shelfSelected.clear()
                shelfAsk = false
                shelfAskAll = false
                shelfMenu = false
            }
        }
        fun crawlSite(
            site: WebSite,
            category: String = "推荐",
            silent: Boolean = true,
            page: Int = 1,
            onDone: (added: Int, hasMore: Boolean) -> Unit = { _, _ -> },
        ) {
            if (!Net.online(context)) {
                if (!silent) CouiToast.show(copy.offline)
                onDone(0, false)
                return
            }
            fun applyListing(category: String, items: List<CrawledWork>): Int {
                if (items.isEmpty()) return 0
                val ranked = category != "推荐" && category != "推薦"
                val tagged = items.map { item ->
                    val withCat = if (item.cat.isBlank()) item.copy(cat = category) else item
                    if (ranked) withCat.copy(listed = withCat.listed.filterNot { tagEq(it, category) } + category) else withCat
                }
                val byId = LinkedHashMap<String, CrawledWork>()
                crawled.filter { it.siteId == site.id && it.cat != "搜索" }.forEach { byId[it.id] = it }
                var added = 0
                for (item in tagged) {
                    val prev = byId[item.id]
                    if (prev == null) {
                        byId[item.id] = item
                        added++
                    } else {
                        byId[item.id] = mergeListed(prev, item, category)
                    }
                }
                crawled.removeAll { it.siteId == site.id && it.cat != "搜索" }
                crawled.addAll(byId.values)
                return added
            }
            fun patchCovers(items: List<CrawledWork>) {
                for (item in items) {
                    if (item.cover.isBlank()) continue
                    val i = crawled.indexOfFirst { it.id == item.id }
                    if (i < 0) continue
                    val cur = crawled[i]
                    if (cur.cover.isNotBlank()) continue
                    crawled[i] = cur.copy(cover = item.cover)
                }
            }
            val reqPage = page.coerceAtLeast(1)
            val worker = Thread {
                val main = Handler(Looper.getMainLooper())
                var pending: List<CrawledWork>? = null
                val flush = Runnable {
                    val snap = pending ?: return@Runnable
                    pending = null
                    applyListing(category, snap)
                }
                val (items, err) = Crawler.fetch(site.url, site.id, category, page = reqPage) { partial ->
                    if (partial.isEmpty()) return@fetch
                    main.post {
                        patchCovers(partial)
                        pending = partial
                        main.removeCallbacks(flush)
                        main.postDelayed(flush, 80)
                    }
                }
                if (Thread.currentThread().isInterrupted) {
                    main.post { main.removeCallbacks(flush); onDone(0, false) }
                    return@Thread
                }
                main.post {
                    main.removeCallbacks(flush)
                    pending = null
                    val i = webSites.indexOfFirst { it.id == site.id }
                    var added = 0
                    if (items.isNotEmpty()) {
                        added = applyListing(category, items)
                        patchCovers(items)
                        LocalStore.saveListing(site.id, crawled.filter { it.siteId == site.id })
                    } else if (err != null) {
                        AppLog.add("crawl", "${site.name}/$category $err")
                    }
                    if (i >= 0) {
                        val shown = crawled.count { it.siteId == site.id && it.cat != "搜索" }
                        webSites[i] = webSites[i].copy(lastError = err.orEmpty(), itemCount = shown)
                    }
                    persistSites()
                    if (!silent && err != null && items.isEmpty()) {
                        CouiToast.show(err)
                    }
                    val maybeMore = when {
                        items.isEmpty() -> false
                        site.id == Sites.COPY -> items.size >= 21
                        site.id == Sites.JM -> AdultSources.jmListPath(category, reqPage + 1) != null
                        site.id == Sites.IKAN -> category == "全部" || AdultSources.ikanListPath(category, reqPage + 1) != null
                        else -> false
                    }
                    val hasMore = if (reqPage <= 1) maybeMore && items.isNotEmpty() else maybeMore && added > 0
                    onDone(added, hasMore)
                }
            }
            worker.start()
        }
        LaunchedEffect(Unit) {
            online = Net.online(context)
        }
        var detailBack by remember { mutableStateOf<Screen>(Screen.Tabs) }
        fun pinDetailBack() {
            detailBack = when (val s = screen) {
                Screen.Search -> Screen.Search
                is Screen.LocalSearch -> s
                Screen.Folders -> Screen.Folders
                is Screen.Folder -> s
                is Screen.Remote, is Screen.RemoteReader -> detailBack
                else -> Screen.Tabs
            }
        }
        fun openWork(id: String) {
            pinDetailBack()
            screen = Screen.Remote(id)
        }
        fun openRead(id: String) {
            val disk = LocalStore.loadWork(id)
            val chs = disk?.chapters?.sortedBy { it.index }.orEmpty()
            val saved = readProgress[id]
            val ch = chs.find { it.id == saved?.chapterId } ?: chs.firstOrNull()
            if (ch != null) {
                pinDetailBack()
                prefs.markChapterRead(id, ch.id)
                screen = Screen.RemoteReader(id, ch.id, if (ch.id == saved?.chapterId) saved?.page ?: 0 else 0)
            } else {
                openWork(id)
            }
        }
        /** Opens a page in the system browser (the in-app browser was removed in 0.1.0). */
        fun openSite(url: String) {
            if (url.isBlank()) return
            runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
        }
        fun markRead(id: String, chapterId: String, page: Int) {
            // (Old in-memory catalogue removed: it was always empty, so progress percent was always 0.)
            readProgress[id] = Progress(chapterId, page, 0, System.currentTimeMillis())
            if (!prefs.incognito) {
                history.remove(id)
                history.add(0, id)
                while (history.size > 80) history.removeAt(history.lastIndex)
            }
            if (historyPending.compareAndSet(false, true)) {
                appScope.launch {
                    delay(480)
                    historyPending.set(false)
                    persistHistory()
                }
            }
        }

        fun startRefreshLibrary() {
            if (shelfBusy) return
            if (!Net.online(context)) {
                CouiToast.show(copy.offline)
                return
            }
            val ids = library.toList()
            shelfBusy = true
            CouiToast.hold("更新中...")
            Notify.live(context, 0, ids.size, "更新中...")
            Thread {
                val news = ArrayList<ChapterBump>()
                ids.forEachIndexed { index, id ->
                    val seed = crawled.find { it.id == id } ?: LocalStore.loadWork(id)?.work
                    val href = seed?.href
                    val bump = if (href.isNullOrBlank()) null else Updates.refresh(id, href, seed)
                    if (bump != null && bump.added > 0) news.add(bump)
                    Notify.live(context, index + 1, ids.size.coerceAtLeast(1), bump?.title ?: "更新中...")
                }
                val found = news.toList()
                Handler(Looper.getMainLooper()).post {
                    shelfBusy = false
                    Notify.liveClear(context)
                    crawled.clear()
                    crawled.addAll(
                        LocalStore.loadAllListings().filter { w ->
                            w.siteId != "ru" && !w.href.contains("rumanhua", true) && !w.id.startsWith("ru")
                        },
                    )
                    if (found.isEmpty()) {
                        CouiToast.show("没有章节更新诶😩")
                    } else {
                        CouiToast.show("有章节更新快去通知栏看看是哪一本！")
                        found.forEach { Notify.chapter(context, it.title, it.index, it.chapterTitle) }
                    }
                }
            }.start()
        }
        fun refreshLibrary() = startRefreshLibrary()

        val shelfScroll = rememberLazyListState()
        val histScroll = rememberLazyListState()
        val discoverScroll = rememberLazyListState()
        val discoverCat = remember { mutableStateOf("推荐") }
        val mineScroll = rememberLazyListState()
        val libraryKey = library.joinToString(",")
        val historyKey = history.joinToString(",")
        val gateLibrary = remember(libraryKey) { library.toList() }
        val gateHistory = remember(historyKey) { history.toList() }
        val tabContent: @Composable (PaddingValues) -> Unit = { padding ->
            Column(Modifier.fillMaxSize()) {
                if (!online) {
                    Text(
                        copy.offline,
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(AppTheme.colorScheme.surface)
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        fontSize = 13.sp,
                        color = AppTheme.colorScheme.primary,
                    )
                }
                Box(Modifier.weight(1f)) {
                    when (tab) {
                        Tab.Shelf -> ShelfPane(
                            padding = padding,
                            copy = copy,
                            library = gateLibrary,
                            crawled = crawled,
                            progress = readProgress,
                            prefs = prefs,
                            opts = shelfOpts,
                            selecting = shelfPick,
                            selected = shelfSelected.toSet(),
                            refreshing = shelfBusy,
                            tablet = forceTablet,
                            onOpen = { openWork(it) },
                            onToggle = { id ->
                                if (shelfSelected.contains(id)) shelfSelected.remove(id) else shelfSelected.add(id)
                            },
                            onLong = { id ->
                                if (!shelfPick) {
                                    shelfPick = true
                                    shelfSelected.clear()
                                }
                                if (shelfSelected.contains(id)) shelfSelected.remove(id) else shelfSelected.add(id)
                            },
                            onManual = { order ->
                                if (shelfOpts.sort != "manual") {
                                    val keep = library.filter { it !in order }
                                    library.clear()
                                    library.addAll(order + keep)
                                    shelfOpts = shelfOpts.copy(sort = "manual")
                                    prefs.shelfOpts = shelfOpts
                                }
                            },
                            onReorder = { order ->
                                val pending = order.iterator()
                                val keep = order.toSet()
                                val next = library.map { id -> if (id in keep) pending.next() else id }
                                library.clear()
                                library.addAll(next)
                                if (shelfOpts.sort != "manual") {
                                    shelfOpts = shelfOpts.copy(sort = "manual")
                                    prefs.shelfOpts = shelfOpts
                                }
                                persistLibrary()
                            },
                            onTrash = { if (shelfSelected.isNotEmpty()) shelfAsk = true },
                            onRefresh = { refreshLibrary() },
                            listState = shelfScroll,
                        )
                        Tab.History -> HistoryPane(
                            padding = padding,
                            copy = copy,
                            lang = lang,
                            history = gateHistory,
                            progress = readProgress,
                            crawled = crawled,
                            selecting = histPick,
                            selected = histSelected.toSet(),
                            onOpen = { openWork(it) },
                            onToggle = { id ->
                                if (histSelected.contains(id)) histSelected.remove(id) else histSelected.add(id)
                            },
                            onLong = { id ->
                                if (!histPick) {
                                    histPick = true
                                    histSelected.clear()
                                }
                                if (histSelected.contains(id)) histSelected.remove(id) else histSelected.add(id)
                            },
                            onTrash = { if (histSelected.isNotEmpty()) histAsk = "some" },
                            layout = histLayout,
                            listState = histScroll,
                        )
                        Tab.Discover -> DiscoverPane(
                            padding = padding,
                            copy = copy,
                            lang = lang,
                            crawled = crawled,
                            webSites = webSites,
                            storeSite = storeSite,
                            online = online,
                            cols = discoverCols,
                            asList = forceTablet,
                            onOpen = { openWork(it) },
                            onSearch = { screen = Screen.Search },
                            onPickSource = { screen = Screen.SourcePick },
                            onWeb = { openSite(it) },
                            onToggleCols = { discoverCols = if (discoverCols == 2) 3 else 2 },
                            onCrawl = { site, cat, page, done -> crawlSite(site, cat, silent = true, page = page, onDone = done) },
                            listState = discoverScroll,
                            catState = discoverCat,
                            bleedBottom = !forceTablet,
                        )
                        Tab.Mine -> MinePane(
                            padding = padding,
                            copy = copy,
                            lang = lang,
                            lib = gateLibrary.size,
                            fav = favorites.size,
                            hist = gateHistory.size,
                            langLabel = when (langPref) {
                                "system" -> copy.followSystem
                                "zh-TW" -> copy.zhTW
                                "en" -> copy.en
                                else -> copy.zhCN
                            },
                            onTheme = { screen = Screen.Theme },
                            onReading = { screen = Screen.Reading },
                            readingLabel = moreOf(lang).reading,
                            readingSum = when (lang) {
                                "en" -> "Mode, display and page controls"
                                "zh-TW" -> "閱讀模式、顯示與翻頁"
                                else -> "阅读模式、显示与翻页"
                            },
                            onLanguage = { screen = Screen.Language },
                            onFolders = { screen = Screen.Folders },
                            onShelf = { tab = Tab.Shelf },
                            onHistory = { tab = Tab.History },
                            onIntro = { screen = Screen.Intro },
                            onFeedback = { screen = Screen.Feedback },
                            onStorage = { screen = Screen.Storage },
                            onBackup = { screen = Screen.Backup },
                            onMore = { screen = Screen.More },
                            listState = mineScroll,
                            banner = mineBanner,
                        )
                    }
                }
            }
        }

        fun visibleHistoryIds(): List<String> = history.toList()
        fun titleHits(ids: List<String>, raw: String): List<String> {
            val q = raw.trim()
            if (q.isBlank()) return emptyList()
            return ids.filter { id ->
                val w = crawled.find { it.id == id }
                val diskTitle = LocalStore.loadWork(id)?.work?.title
                keywordHit(realTitle(w?.title, diskTitle, id), q)
            }
        }
        fun parentScreen(s: Screen): Screen = when (s) {
            Screen.Search -> Screen.Tabs
            is Screen.Remote -> detailBack
            is Screen.RemoteReader -> Screen.Remote(s.workId)
            is Screen.Folder -> Screen.Folders
            Screen.Notes -> Screen.Intro
            Screen.Font -> Screen.More
            Screen.Banner -> Screen.Theme
            else -> Screen.Tabs
        }
        fun leaveScreen() {
            when (val s = screen) {
                Screen.Tabs -> Unit
                Screen.Search -> {
                    query = ""
                    screen = Screen.Tabs
                }
                is Screen.LocalSearch -> {
                    if (s.scope == "shelf") shelfQ = "" else histQ = ""
                    screen = Screen.Tabs
                }
                is Screen.Remote -> screen = detailBack
                is Screen.RemoteReader -> screen = Screen.Remote(s.workId)
                is Screen.Folder -> screen = Screen.Folders
                Screen.Notes -> screen = Screen.Intro
                Screen.Font -> screen = Screen.More
                Screen.Banner -> screen = Screen.Theme
                else -> screen = Screen.Tabs
            }
        }
        val navState = rememberNavigationEventState(currentInfo = NavigationEventInfo.None)
        val backTransition = navState.transitionState
        val backActive = backTransition is NavigationEventTransitionState.InProgress
        val backEvent = (backTransition as? NavigationEventTransitionState.InProgress)?.latestEvent
        val backProgress = backEvent?.progress ?: 0f
        val backEdge = backEvent?.swipeEdge ?: NavigationEvent.EDGE_NONE
        val windowInfo = LocalWindowInfo.current
        val density = LocalDensity.current
        val backShift = remember(windowInfo.containerSize, density) {
            with(density) { windowInfo.containerSize.width.toDp() } / 20f - 8.dp
        }
        NavigationBackHandler(
            state = navState,
            isBackEnabled = screen != Screen.Tabs,
            onBackCompleted = { leaveScreen() },
        )
        fun screenToken(s: Screen): String = when (s) {
            Screen.Tabs -> "tabs"
            Screen.Search -> "search"
            is Screen.LocalSearch -> "local-search:${s.scope}"
            is Screen.Remote -> "remote:${s.id}"
            is Screen.RemoteReader -> "reader:${s.workId}:${s.chapterId}"
            Screen.SourcePick -> "source-pick"
            Screen.Backup -> "backup"
            Screen.Theme -> "theme"
            Screen.Reading -> "reading"
            Screen.Language -> "language"
            Screen.Feedback -> "feedback"
            Screen.Intro -> "intro"
            Screen.More -> "more"
            Screen.Folders -> "folders"
            Screen.Notes -> "notes"
            Screen.Font -> "font"
            Screen.Banner -> "banner"
            is Screen.Folder -> "folder:${s.id}"
            Screen.Storage -> "storage"
        }
        fun layerChain(s: Screen): List<Screen> {
            val out = ArrayList<Screen>(4)
            var cur = s
            val guard = HashSet<String>()
            while (true) {
                val token = screenToken(cur)
                if (!guard.add(token)) break
                out.add(cur)
                val parent = parentScreen(cur)
                if (screenToken(parent) == token) break
                cur = parent
            }
            out.reverse()
            return out
        }
        @Composable
        fun Draw(which: Screen, live: Boolean) {
        when (val s = which) {
            Screen.Tabs -> {
                val topBar: @Composable (CouiBackdrop?) -> Unit = { tabBackdrop ->
                    when (tab) {
                        Tab.Discover -> Unit
                        Tab.History -> FloatingTabHeader(
                            backdrop = tabBackdrop,
                            title = if (histPick) "已选 ${histSelected.size}" else copy.history,
                            actions = {
                                if (histPick) {
                                    ToolbarTextButton(if (lang == "en") "Cancel" else "取消") {
                                        histPick = false
                                        histSelected.clear()
                                    }
                                    ToolbarGap()
                                    ToolbarTextButton(if (lang == "en") "All" else "全选", accent = true) {
                                        histSelected.clear()
                                        histSelected.addAll(visibleHistoryIds())
                                    }
                                } else {
                                    IconButton(onClick = { histQ = ""; screen = Screen.LocalSearch("history") }) {
                                        Icon(CouiIcons.Outlined.Search, contentDescription = if (lang == "en") "Search" else "搜索", tint = AppTheme.colorScheme.onSurface, modifier = Modifier.size(24.dp))
                                    }
                                    ToolbarGap()
                                    CornerMenu(
                                        expanded = histMenu,
                                        onExpandedChange = { histMenu = it },
                                        actions = listOf(
                                            MenuAction(
                                                if (histLayout == "h") (if (lang == "en") "Vertical layout" else "切换竖排") else (if (lang == "en") "Horizontal layout" else "切换横排"),
                                                ShuIcons.Rows,
                                            ) {
                                                histLayout = if (histLayout == "h") "v" else "h"
                                                prefs.histLayout = histLayout
                                            },
                                            MenuAction(moreOf(lang).batchDeleteHistory, ShuIcons.SelectMany) {
                                                histPick = true
                                                histSelected.clear()
                                                histSelected.addAll(visibleHistoryIds())
                                            },
                                            MenuAction(moreOf(lang).clearAllHistory, ShuIcons.Trash, dividerBefore = true) { histAsk = "all" },
                                        ),
                                    )
                                }
                            },
                        )
                        Tab.Shelf -> FloatingTabHeader(
                            backdrop = tabBackdrop,
                            title = if (shelfPick) "已选 ${shelfSelected.size}" else copy.shelf,
                            actions = {
                                if (shelfPick) {
                                    ToolbarTextButton(if (lang == "en") "Cancel" else "取消") {
                                        shelfPick = false
                                        shelfSelected.clear()
                                    }
                                    ToolbarGap()
                                    ToolbarTextButton(if (lang == "en") "All" else "全选", accent = true) {
                                        shelfSelected.clear()
                                        shelfSelected.addAll(library)
                                    }
                                } else {
                                    IconButton(onClick = { shelfQ = ""; screen = Screen.LocalSearch("shelf") }) {
                                        Icon(CouiIcons.Outlined.Search, contentDescription = if (lang == "en") "Search" else "搜索", tint = AppTheme.colorScheme.onSurface, modifier = Modifier.size(24.dp))
                                    }
                                    ToolbarGap()
                                    IconButton(onClick = { shelfSheet = true }) {
                                        Icon(
                                            CouiIcons.Outlined.ListFilter,
                                            contentDescription = "筛选",
                                            tint = if (shelfOpts.filtering) AppTheme.colorScheme.primary else AppTheme.colorScheme.onSurface,
                                            modifier = Modifier.size(24.dp),
                                        )
                                    }
                                    ToolbarGap()
                                    IconButton(onClick = { refreshLibrary() }) {
                                        Icon(ShuIcons.Refresh, contentDescription = "刷新", tint = AppTheme.colorScheme.onSurface, modifier = Modifier.size(24.dp))
                                    }
                                    ToolbarGap()
                                    CornerMenu(
                                        expanded = shelfMenu,
                                        onExpandedChange = { shelfMenu = it },
                                        actions = listOf(
                                            MenuAction(if (lang == "en") "Select to remove" else if (lang == "zh-TW") "批量刪除" else "批量删除", ShuIcons.SelectMany) {
                                                shelfPick = true
                                                shelfSelected.clear()
                                            },
                                            MenuAction(if (lang == "en") "Clear shelf" else if (lang == "zh-TW") "清空書架" else "清空书架", ShuIcons.Trash, dividerBefore = true) {
                                                shelfAskAll = true
                                            },
                                        ),
                                    )
                                }
                            },
                        )
                        Tab.Mine -> Unit
                    }
                }
        val floatingBar = !forceTablet
        Box(Modifier.fillMaxSize()) {
                key(colorMode, dark) {
                Box(Modifier.fillMaxSize()) {
                Row(
                    Modifier.fillMaxSize(),
                ) {
                    if (forceTablet) {
                        TabletRail(tab = tab, copy = copy, onTab = { tab = it })
                    }
                    Scaffold(
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        containerColor = AppTheme.colorScheme.surface,
                        topBar = {},
                        bottomBar = {
                            Box(Modifier.bottomBarVeil().graphicsLayer { scaleX = 1.12f }) {
                            if (floatingBar && !useFloatingChrome) {
                                    NavigationBarStandIn(
                                        listOf(
                                            Triple(copy.shelf, ShuIcons.BookOpenOutlined, CouiIcons.Filled.BookOpen),
                                            Triple(copy.history, ShuIcons.HistoryOutlined, ShuIcons.HistoryFilled),
                                            Triple(copy.discover, ShuIcons.StoreOutlined, ShuIcons.StoreFilled),
                                            Triple(copy.mine, ShuIcons.UserCircleOutlined, CouiIcons.Filled.UserCircle),
                                        ),
                                        tab.ordinal,
                                    ) { tab = Tab.entries[it] }
                            } else if (floatingBar) {
                                val renderer = androidx.compose.runtime.remember { CouiFloatingRenderer() }
                                NavigationBar(
                                    renderer = renderer,
                                    items = listOf(
                                        CouiNavigationItem(copy.shelf, icon = ShuIcons.BookOpenOutlined, selectedIcon = CouiIcons.Filled.BookOpen),
                                        CouiNavigationItem(copy.history, icon = ShuIcons.HistoryOutlined, selectedIcon = ShuIcons.HistoryFilled),
                                        CouiNavigationItem(copy.discover, icon = ShuIcons.StoreOutlined, selectedIcon = ShuIcons.StoreFilled),
                                        CouiNavigationItem(copy.mine, icon = ShuIcons.UserCircleOutlined, selectedIcon = CouiIcons.Filled.UserCircle),
                                    ),
                                    selectedIndex = tab.ordinal,
                                    onSelection = { tab = Tab.entries[it] },
                                    dark = dark,
                                )
                            }
                            }
                        },
                    ) { scaffoldPad ->
                        var headPx by remember { mutableIntStateOf(0) }
                        val density = LocalDensity.current
                        val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
                        val bottomPad = scaffoldPad.calculateBottomPadding()
                        val barShown = tab == Tab.Shelf || tab == Tab.History
                        val barTop = if (headPx == 0) statusTop + 56.dp else with(density) { headPx.toDp() }
                        val contentPad = when (tab) {
                            Tab.Mine -> PaddingValues(bottom = bottomPad)
                            Tab.Discover -> PaddingValues(top = statusTop, bottom = bottomPad)
                            else -> PaddingValues(top = barTop, bottom = bottomPad)
                        }
                        val tabBackdrop = rememberCouiBackdrop()
                        Box(Modifier.fillMaxSize()) {
                            Box(
                                Modifier
                                    .fillMaxSize()
                                    .then(if (barShown) Modifier.couiBackdrop(tabBackdrop) else Modifier)
                                    .background(AppTheme.colorScheme.surface),
                            ) { tabContent(contentPad) }
                            if (barShown) {
                                Box(
                                    Modifier
                                        .align(Alignment.TopCenter)
                                        .fillMaxWidth()
                                        .onSizeChanged { headPx = it.height },
                                ) {
                                    topBar(tabBackdrop)
                                }
                            }
                        }
                    }
                }
                }
                }
                if (live) BackHandler(enabled = histAsk.isNotEmpty() || histMenu || histPick || shelfSheet || shelfPick || shelfAsk || shelfAskAll || shelfMenu) {
                    when {
                        histAsk.isNotEmpty() -> histAsk = ""
                        shelfAsk -> shelfAsk = false
                        shelfAskAll -> shelfAskAll = false
                        histMenu -> histMenu = false
                        shelfMenu -> shelfMenu = false
                        shelfSheet -> shelfSheet = false
                        shelfPick -> {
                            shelfPick = false
                            shelfSelected.clear()
                        }
                        else -> {
                            histPick = false
                            histSelected.clear()
                        }
                    }
                }
                val more = moreOf(lang)
                if (histAsk.isNotEmpty()) {
                    val askTitle = when (lang) {
                        "en" -> "Delete?"
                        "zh-TW" -> "確定刪除嗎"
                        else -> "确定删除吗"
                    }
                    ConfirmSheet(
                        title = askTitle,
                        message = if (histAsk == "all") more.confirmClear else more.confirmBatch,
                        confirm = more.confirm,
                        cancel = copy.cancel,
                        onConfirm = {
                            if (histAsk == "all") {
                                history.clear()
                            } else {
                                val drop = histSelected.toSet()
                                history.removeAll { it in drop }
                                drop.forEach { readProgress.remove(it) }
                            }
                            persistHistory()
                            histPick = false
                            histSelected.clear()
                            histAsk = ""
                        },
                        onDismiss = { histAsk = "" },
                    )
                }
                if (shelfAsk) {
                    val askTitle = when (lang) {
                        "en" -> "Remove?"
                        "zh-TW" -> "確定移出書架嗎"
                        else -> "确定移出书架吗"
                    }
                    val askMsg = when (lang) {
                        "en" -> "Remove the selected titles from the shelf?"
                        "zh-TW" -> "確定把所選漫畫移出書架？"
                        else -> "确定把所选漫画移出书架？"
                    }
                    ConfirmSheet(
                        title = askTitle,
                        message = askMsg,
                        confirm = more.confirm,
                        cancel = copy.cancel,
                        onConfirm = {
                            val drop = shelfSelected.toSet()
                            library.removeAll { it in drop }
                            persistLibrary()
                            shelfPick = false
                            shelfSelected.clear()
                            shelfAsk = false
                        },
                        onDismiss = { shelfAsk = false },
                    )
                }
                if (shelfAskAll) {
                    ConfirmSheet(
                        title = when (lang) {
                            "en" -> "Remove all?"
                            "zh-TW" -> "確定全部移出書架嗎"
                            else -> "确定全部移出书架吗"
                        },
                        message = when (lang) {
                            "en" -> "Every title on the shelf will be removed."
                            "zh-TW" -> "書架上的漫畫都會移出，不會刪除已下載的檔案。"
                            else -> "书架上的漫画都会移出，不会删除已下载的文件。"
                        },
                        confirm = more.confirm,
                        cancel = copy.cancel,
                        onConfirm = {
                            library.clear()
                            persistLibrary()
                            shelfPick = false
                            shelfSelected.clear()
                            shelfAskAll = false
                        },
                        onDismiss = { shelfAskAll = false },
                    )
                }
                if (shelfSheet) {
                    ShelfSheet(
                        lang = lang,
                        opts = shelfOpts,
                        onChange = {
                            shelfOpts = it
                            prefs.shelfOpts = it
                        },
                        onDismiss = { shelfSheet = false },
                    )
                }
                }
            }
            is Screen.LocalSearch -> {
                val shelfScope = s.scope == "shelf"
                val q = if (shelfScope) shelfQ else histQ
                val hits = remember(q, library.toList(), gateHistory, crawled.size) {
                    titleHits(if (shelfScope) gateLibrary else gateHistory, q)
                }
                val searchList = rememberLazyListState()
                SearchPage(
                    query = q,
                    onQuery = { if (shelfScope) shelfQ = it else histQ = it },
                    hint = if (shelfScope) {
                        if (lang == "en") "Search this shelf" else if (lang == "zh-TW") "搜尋書架" else "搜索书架"
                    } else {
                        if (lang == "en") "Search history" else if (lang == "zh-TW") "搜尋瀏覽記錄" else "搜索浏览记录"
                    },
                    cancel = copy.cancel,
                    onCancel = { leaveScreen() },
                ) { pad ->
                    when {
                        q.isBlank() -> Unit
                        hits.isEmpty() -> EmptyState("(´・ω・`)", if (lang == "en") "No matching titles" else "没有找到相关的书", Modifier.padding(pad))
                        shelfScope -> ShelfPane(
                            padding = pad,
                            copy = copy,
                            library = hits,
                            crawled = crawled,
                            progress = readProgress,
                            prefs = prefs,
                            opts = ShelfOpts(),
                            selecting = false,
                            selected = emptySet(),
                            onOpen = { openWork(it) },
                            onToggle = {},
                            onLong = {},
                            onManual = {},
                            onReorder = {},
                            onTrash = {},
                            onRefresh = {},
                            refreshing = false,
                            tablet = forceTablet,
                            listState = searchList,
                        )
                        else -> HistoryPane(
                            padding = pad,
                            copy = copy,
                            lang = lang,
                            history = hits,
                            progress = readProgress,
                            crawled = crawled,
                            selecting = false,
                            selected = emptySet(),
                            onOpen = { openWork(it) },
                            onToggle = {},
                            onLong = {},
                            onTrash = {},
                            layout = histLayout,
                            listState = searchList,
                        )
                    }
                }
            }
            Screen.Search -> 
                SearchPane(
                    copy = copy,
                    query = query,
                    onQuery = { query = it },
                    crawled = crawled,
                    webSites = webSites,
                    onBack = {
                        query = ""
                        screen = Screen.Tabs
                    },
                    onOpen = { openWork(it) },
                    onHits = { hits ->
                        hits.forEach { w ->
                            val i = crawled.indexOfFirst { it.id == w.id }
                            if (i < 0) {
                                crawled.add(w)
                            } else {
                                val cur = crawled[i]
                                val t = realTitle(cur.title, w.title)
                                val cover = cur.cover.ifBlank { w.cover }
                                if ((t.isNotBlank() && t != cur.title) || (cur.cover.isBlank() && cover.isNotBlank())) {
                                    crawled[i] = cur.copy(title = t.ifBlank { cur.title }, cover = cover)
                                }
                            }
                        }
                    },
                )
            
            is Screen.Remote -> 
                RemotePane(
                    id = s.id,
                    copy = copy,
                    crawled = crawled,
                    webSites = webSites,
                    inLib = library.contains(s.id),
                    online = online,
                    resume = readProgress[s.id],
                    readKeys = prefs.readChapterKeys(),
                    onBack = { screen = detailBack },
                    onLib = {
                        if (library.contains(s.id)) library.remove(s.id) else {
                            library.add(0, s.id)
                            prefs.noteAdded(s.id)
                        }
                        persistLibrary()
                    },
                    onReadChapter = { chId, page ->
                        prefs.markChapterRead(s.id, chId)
                        markRead(s.id, chId, page)
                        screen = Screen.RemoteReader(s.id, chId, page)
                    },
                    onWeb = { url, _ -> openSite(url) },
                    foldersOn = true,
                    isFavorite = s.id in favorites,
                    onFolder = {
                        if(s.id in favorites) favorites.remove(s.id) else favorites.add(0,s.id)
                        persistFav()
                    },
                )
            
            is Screen.RemoteReader ->
                ReadDispatch(
                    workId = s.workId,
                    chapterId = s.chapterId,
                    startPage = s.page,
                    crawled = crawled,
                    copy = copy,
                    prefs = prefs,
                    bookmarked = favorites.contains(s.workId),
                    onBookmark = {
                        if (favorites.contains(s.workId)) favorites.remove(s.workId) else favorites.add(0, s.workId)
                        persistFav()
                    },
                    onClose = { screen = Screen.Remote(s.workId) },
                    onChapter = { ch -> screen = Screen.RemoteReader(s.workId, ch, 0) },
                    onProgress = { ch, page -> markRead(s.workId, ch, page) },
                    onFolder = { if(s.workId !in favorites) { favorites.add(0,s.workId);persistFav() } },
                    onCoverSaved = { path ->
                        val i = crawled.indexOfFirst { it.id == s.workId }
                        if (i >= 0) {
                            val site = crawled[i].siteId
                            crawled[i] = crawled[i].copy(cover = path)
                            LocalStore.saveListing(site, crawled.filter { it.siteId == site })
                        }
                    },
                )
            
            Screen.SourcePick ->
                SourcePickPane(
                    lang = lang,
                    selected = storeSite,
                    onPick = {
                        storeSite = it
                        prefs.lastSiteId = it
                        screen = Screen.Tabs
                    },
                    onBack = { screen = Screen.Tabs },
                    adultEnabled = adultEnabled,
                    onAdultToggle = {
                        adultEnabled = it
                        prefs.adultSourcesEnabled = it
                        Crawler.adultEnabled = it
                        webSites.clear()
                        webSites.addAll(prefs.webSites())
                        if (!it && Sites.isAdultSite(storeSite)) {
                            storeSite = Sites.COPY
                            prefs.lastSiteId = Sites.COPY
                        }
                    },
                )

            Screen.Backup -> 
                BackupPane(
                    copy = copy,
                    prefs = prefs,
                    library = library,
                    favorites = favorites,
                    onBack = { screen = Screen.Tabs },
                    onImported = { data ->
                        library.clear(); library.addAll(data.library.filter { it !in NOVEL_IDS }); persistLibrary()
                        favorites.clear(); favorites.addAll(data.favorites.filter { it !in NOVEL_IDS }); persistFav()
                        history.clear(); history.addAll(data.history.filter { it !in NOVEL_IDS })
                        readProgress.clear(); readProgress.putAll(prefs.progress)
                        persistHistory()
                        webSites.clear(); webSites.addAll(prefs.webSites())
                        colorMode = prefs.colorMode
                        langPref = prefs.lang
                    },
                )
            
            Screen.Theme -> 
                ThemePane(
                    copy = copy,
                    lang = lang,
                    colorMode = colorMode,
                    onMode = { colorMode = it; prefs.colorMode = it },
                    onBanner = { screen = Screen.Banner },
                    onBack = { screen = Screen.Tabs },
                )
            
            Screen.Reading -> 
                ReadingPane(prefs = prefs, lang = lang, onBack = { screen = Screen.Tabs })
            
            Screen.Intro -> 
                IntroPane(
                    copy = copy,
                    onBack = { screen = Screen.Tabs },
                    onNotes = { screen = Screen.Notes },
                )
            
            Screen.Language -> 
                LanguagePane(
                    copy = copy,
                    lang = langPref,
                    onLang = { langPref = it; prefs.lang = it },
                    onBack = { screen = Screen.Tabs },
                )
            
            Screen.Feedback -> 
                FeedbackPane(
                    copy = copy,
                    sites = webSites,
                    onBack = { screen = Screen.Tabs },
                )
            
            Screen.Storage -> 
                StoragePane(
                    lang = lang,
                    keep = (library + favorites + history + folders.flatMap { it.books }).toSet(),
                    onBack = { screen = Screen.Tabs },
                )
            
            Screen.More -> 
                MorePane(
                    lang = lang,
                    incognito = incognito,
                    onIncognito = {
                        incognito = it
                        prefs.incognito = it
                    },
                    peekGuard = peekGuard,
                    onPeek = {
                        peekGuard = it
                        prefs.peekGuard = it
                        (context as? MainActivity)?.applyPeek(it)
                    },
                    adultEnabled = adultEnabled,
                    onAdult = {
                        adultEnabled = it
                        prefs.adultSourcesEnabled = it
                        Crawler.adultEnabled = it
                        webSites.clear()
                        webSites.addAll(prefs.webSites())
                        if (!it && Sites.isAdultSite(storeSite)) {
                            storeSite = Sites.COPY
                            prefs.lastSiteId = Sites.COPY
                        }
                    },
                    fontGear = fontGear,
                    onFont = { screen = Screen.Font },
                    forceTablet = tabletAsked,
                    onForceTablet = {
                        tabletAsked = it
                        prefs.forceTablet = it
                        val msg = when (lang) {
                            "en" -> "Restart the app to apply"
                            "zh-TW" -> "重新開啟應用後生效"
                            else -> "重启应用后生效"
                        }
                        CouiToast.show(msg)
                    },
                    onBack = { screen = Screen.Tabs },
                )

            is Screen.Folder -> {
                val folder = folders.find { it.id == s.id }
                FolderPane(
                    lang = lang,
                    name = folder?.name ?: "",
                    ids = folder?.books ?: emptyList(),
                    layout = folder?.layout ?: "list",
                    crawled = crawled,
                    onBack = { screen = Screen.Folders },
                    onOpen = { openRead(it) },
                    onRemove = { id ->
                        val i = folders.indexOfFirst { it.id == s.id }
                        if (i >= 0) {
                            folders[i] = folders[i].copy(books = folders[i].books.filter { it != id })
                            saveFolders()
                        }
                    },
                    onRename = { next ->
                        val title = next.trim()
                        val i = folders.indexOfFirst { it.id == s.id }
                        if (i >= 0 && title.isNotBlank()) {
                            folders[i] = folders[i].copy(name = title)
                            saveFolders()
                        }
                    },
                    onLayout = { next ->
                        val i = folders.indexOfFirst { it.id == s.id }
                        if (i >= 0) {
                            folders[i] = folders[i].copy(layout = next)
                            saveFolders()
                        }
                    },
                )
            }
            
            Screen.Folders -> 
                FoldersPane(
                    lang = lang,
                    folders = folders.toList(),
                    favoriteIds = favorites.toList(),
                    crawled = crawled,
                    webSites = webSites,
                    onFavoriteRemove = { id -> favorites.remove(id);persistFav();folders.indices.forEach { i -> folders[i]=folders[i].copy(books=folders[i].books.filterNot { it==id }) };saveFolders() },
                    onAssign = { id -> openFolderSheet(id) },
                    onBack = { screen = Screen.Tabs },
                    onOpen = { screen = Screen.Folder(it) },
                    onCover = { openWork(it) },
                    onDelete = { id ->
                        folders.removeAll { it.id == id }
                        saveFolders()
                    },
                    onCreate = { name ->
                        val title = name.trim()
                        if (title.isNotBlank()) {
                            folders.add(BookFolder("f${System.currentTimeMillis()}", title))
                            saveFolders()
                        }
                    },
                )
            
            Screen.Notes ->
                NotesPane(lang = lang, onBack = { screen = Screen.Intro })
            
            Screen.Font -> 
                FontPane(
                    lang = lang,
                    gear = fontGear,
                    onGear = {
                        fontGear = it
                        prefs.fontGear = it
                    },
                    onBack = { screen = Screen.More },
                )

            Screen.Banner ->
                BannerPane(
                    lang = lang,
                    path = mineBanner,
                    onPick = { uriText ->
                        val uri = Uri.parse(uriText)
                        val dest = File(context.filesDir, "mine-banner.jpg")
                        val copied = runCatching {
                            val input = context.contentResolver.openInputStream(uri) ?: return@runCatching false
                            input.use { src -> dest.outputStream().use { src.copyTo(it) } }
                            dest.length() > 0L
                        }.getOrDefault(false)
                        if (copied) {
                            mineBanner = dest.absolutePath
                            prefs.mineBanner = dest.absolutePath
                        }
                    },
                    onClear = {
                        mineBanner = ""
                        prefs.mineBanner = ""
                        File(context.filesDir, "mine-banner.jpg").delete()
                    },
                    onBack = { screen = Screen.Theme },
                )
            
        }
        }
        val layers = remember(screen, detailBack) { layerChain(screen) }
        val pageBg = AppTheme.colorScheme.surface.copy(alpha = 1f)
        val shellBg = if (screen is Screen.RemoteReader) Color.Black else pageBg
        SideEffect {
            val window = (view.context as Activity).window
            window.setBackgroundDrawable(ColorDrawable(shellBg.toArgb()))
        }
        // ---- 页面转场：一镜到底展开 / 收回（Expand.kt），与预测性返回手势整合 ----
        val rootSize = remember { arrayOf(androidx.compose.ui.geometry.Size.Zero) }
        val gesture = remember { androidx.compose.animation.core.Animatable(0f) }
        val lastEdge = remember { intArrayOf(NavigationEvent.EDGE_NONE) }
        if (backActive) lastEdge[0] = backEdge
        LaunchedEffect(backActive, backProgress) {
            if (backActive) gesture.snapTo(backProgress)
            else if (gesture.value > 0f) gesture.animateTo(0f, tween(220, easing = PageMotion.FadeEase))
        }
        val shiftPx = with(density) { backShift.toPx() }
        fun edgeShift(edge: Int, t: Float): Float = when (edge) {
            NavigationEvent.EDGE_LEFT -> shiftPx * t
            NavigationEvent.EDGE_RIGHT -> -shiftPx * t
            else -> 0f
        }
        val nav = remember { PageNav(layers) { screenToken(it) } }
        var navTick by remember { mutableIntStateOf(0) }
        // 读一次 navTick：转场结束时 +1，触发重组以回到静止的单层绘制。
        check(navTick >= 0)
        val gNow = androidx.compose.runtime.snapshots.Snapshot.withoutReadObservation { gesture.value }
        val transit = nav.update(
            layers,
            rootSize[0],
            gestureV = 1f - PageMotion.GESTURE_SHRINK * gNow,
            fallbackScale = 1f - 0.1f * gNow,
            fallbackShift = edgeShift(lastEdge[0], gNow),
        )
        val anim = remember(transit?.id) { androidx.compose.animation.core.Animatable(transit?.from ?: 1f) }
        LaunchedEffect(transit?.id) {
            val t = transit ?: return@LaunchedEffect
            // 新页在进度 0（不可见）的那一帧里完成首次组合与测量；之后每帧只改图层参数，不再重组二级页。
            val ms = when {
                t.origin == null -> PageMotion.FALLBACK_MS
                t.kind == TransitKind.Open -> PageMotion.OPEN_MS
                else -> PageMotion.CLOSE_MS
            }
            anim.animateTo(if (t.kind == TransitKind.Open) 1f else 0f, tween(ms, easing = PageMotion.MoveEase))
            nav.finish(t.id)
            navTick++
        }
        val gestureOn = backActive || gesture.isRunning
        val gestureOrigin = if (transit == null && gestureOn && layers.size >= 2) {
            nav.originOf(screenToken(layers.last()), screenToken(layers[layers.lastIndex - 1]), rootSize[0])
        } else null
        // 0 = 静止的顶层，1 = 下层，2 = 正在展开/收回的页，3 = 预测性返回中跟手的顶层
        val drawn: List<Pair<Screen, Int>> = when {
            transit != null -> listOf(transit.under to 1, transit.page to 2)
            gestureOn && layers.size >= 2 -> listOf(layers[layers.lastIndex - 1] to 1, layers.last() to 3)
            else -> listOf(layers.last() to 0)
        }
        val toastBackdrop = rememberCouiBackdrop()
        val screenCorner = rememberScreenCornerPx()
        Box(
            Modifier
                .fillMaxSize()
                .onSizeChanged { rootSize[0] = androidx.compose.ui.geometry.Size(it.width.toFloat(), it.height.toFloat()) }
                .background(shellBg),
        ) {
            // 轻提示的玻璃材质只采样「页面层」：录制背景的这一层里不能包含轻提示自己，
            // 否则提示胶囊会去画一张含有它自己的快照（0.1.0/0.1.1 真机上弹出轻提示即闪退）。
            // 常开录制：轻提示弹出的那一帧背景就已录好，不会去画一张还没录过的空层。
            Box(Modifier.fillMaxSize().then(if (useFloatingChrome) Modifier.couiBackdrop(toastBackdrop) else Modifier)) {
            drawn.forEach { (layer, role) ->
                key(screenToken(layer)) {
                    val bg = if (layer is Screen.RemoteReader) Color.Black else pageBg
                    val motion = when (role) {
                        2 -> transit!!.let { t ->
                            Modifier.expandTransform(t.origin, bg, t.fallbackScale, t.fallbackShift, screenCorner) { anim.value }
                        }
                        3 -> if (gestureOrigin != null) {
                            Modifier.expandTransform(gestureOrigin, bg, screenCorner = screenCorner) { 1f - PageMotion.GESTURE_SHRINK * gesture.value }
                        } else {
                            Modifier.graphicsLayer {
                                val p = gesture.value
                                val sc = 1f - 0.1f * p
                                scaleX = sc
                                scaleY = sc
                                translationX = edgeShift(lastEdge[0], p)
                                transformOrigin = TransformOrigin.Center
                                // 跟手缩小时保持屏幕圆角（随缩放换算，视觉半径不变），松手回满屏后才恢复直角。
                                roundedPage(p > 0f, screenCorner / sc)
                            }
                        }
                        else -> Modifier
                    }
                    val live = when (role) {
                        1 -> transit?.kind == TransitKind.Close
                        2 -> transit?.kind == TransitKind.Open
                        else -> true
                    }
                    Box(Modifier.fillMaxSize().then(motion).background(bg)) {
                        CompositionLocalProvider(LocalScreenLive provides live) {
                            Draw(layer, live = live)
                        }
                    }
                    if (role == 1) {
                        // 下层随上层展开轻微压暗（COUI 一镜到底的背景层），只在绘制阶段读进度。
                        Box(
                            Modifier.fillMaxSize().drawBehind {
                                val v = if (transit != null) anim.value else 1f - PageMotion.GESTURE_SHRINK * gesture.value
                                drawRect(Color.Black.copy(alpha = 0.12f * v.coerceIn(0f, 1f)))
                            }.then(
                                if (transit == null) Modifier.pointerInput(Unit) {
                                    awaitPointerEventScope {
                                        while (true) awaitPointerEvent(PointerEventPass.Initial).changes.forEach { it.consume() }
                                    }
                                } else Modifier,
                            ),
                        )
                    }
                }
            }
            if (transit != null) {
                // 转场期间不接受点按，避免在动画中途再次跳转。
                Box(
                    Modifier.fillMaxSize().pointerInput(Unit) {
                        awaitPointerEventScope {
                            while (true) awaitPointerEvent(PointerEventPass.Initial).changes.forEach { it.consume() }
                        }
                    },
                )
            }
            }
        if (folderBook != null) {
            FolderPickSheet(
                lang = lang,
                folders = folders.toList(),
                onCreate = { name ->
                    val book = folderBook ?: return@FolderPickSheet
                    val title = name.trim()
                    if (title.isBlank()) return@FolderPickSheet
                    folders.add(BookFolder("f${System.currentTimeMillis()}", title, listOf(book)))
                    saveFolders()
                    folderBook = null
                },
                onPick = { fid ->
                    val book = folderBook ?: return@FolderPickSheet
                    val i = folders.indexOfFirst { it.id == fid }
                    if (i >= 0 && book !in folders[i].books) {
                        folders[i] = folders[i].copy(books = folders[i].books + book)
                        saveFolders()
                    }
                    folderBook = null
                },
                onDismiss = { folderBook = null },
            )
        }
        appUpdater.available?.let { release ->
            BackHandler { appUpdater.later() }
            ConfirmSheet(
                title = "发现新版本 ${release.version}",
                message = release.notes.take(240).let { if(release.notes.length>240)it+"…" else it }.ifBlank { "新版已发布，前往 GitHub 查看更新内容并下载。" },
                confirm = "前往下载",
                cancel = "稍后",
                onConfirm = { appUpdater.download() },
                onDismiss = { appUpdater.later() },
            )
        }
        CouiToastHost(if (useFloatingChrome) toastBackdrop else null)
        }
        }
    }
}

internal enum class BarTitle { Below, End, Center }

@Composable
internal fun SubTopBar(
    title: String,
    onBack: () -> Unit,
    align: BarTitle = BarTitle.End,
    actions: @Composable () -> Unit = {},
) {
    val large = align == BarTitle.Below
    if (large) {
        TopAppBar(
            title = title,
            navigationIcon = {
                IconButton(onClick = onBack) { Icon(CouiIcons.Outlined.Back, contentDescription = "返回") }
            },
            actions = { actions() },
        )
    } else {
        SmallTopAppBar(
            title = title,
            navigationIcon = {
                IconButton(onClick = onBack) { Icon(CouiIcons.Outlined.Back, contentDescription = "返回") }
            },
            actions = { actions() },
        )
    }
}

@Composable
internal fun CornerMenu(expanded: Boolean, onExpandedChange: (Boolean) -> Unit, actions: List<MenuAction>) {
    val anchor = rememberCouiMenuAnchor()
    val anchorAt = remember { arrayOfNulls<androidx.compose.ui.layout.LayoutCoordinates>(1) }
    val anchorRadius = with(LocalDensity.current) { 20.dp.toPx() }
    Box(Modifier.couiMenuAnchor(anchor).onPlaced { anchorAt[0] = it }) {
        IconButton(onClick = { onExpandedChange(!expanded) }) {
            Icon(CouiIcons.Outlined.More, contentDescription = "更多", tint = AppTheme.colorScheme.onSurface, modifier = Modifier.size(24.dp))
        }
        Menu(
            expanded = expanded && actions.isNotEmpty(),
            onDismissRequest = { onExpandedChange(false) },
            items = actions.mapIndexed { index, a ->
                CouiMenuItem(value = index, text = a.label, icon = a.icon, dividerBefore = a.dividerBefore)
            },
            onItemClick = { item ->
                onExpandedChange(false)
                // 菜单项打开的页面从右上角菜单按钮处展开。
                anchorAt[0]?.takeIf { it.isAttached }?.let { c ->
                    val p = c.positionInRoot()
                    ExpandOrigin.arm(androidx.compose.ui.geometry.Rect(p.x, p.y, p.x + c.size.width, p.y + c.size.height), anchorRadius)
                }
                actions[item.value].onClick()
            },
            anchor = anchor,
        )
    }
}

/** One entry of a page's 更多 (COUI floating) menu. */
internal data class MenuAction(
    val label: String,
    val icon: ImageVector,
    val dividerBefore: Boolean = false,
    val onClick: () -> Unit,
)

@Composable
internal fun ShelfPane(
    padding: PaddingValues,
    copy: Copy,
    library: List<String>,
    crawled: List<CrawledWork>,
    progress: Map<String, Progress>,
    prefs: Prefs,
    opts: ShelfOpts,
    selecting: Boolean,
    selected: Set<String>,
    onOpen: (String) -> Unit,
    onToggle: (String) -> Unit,
    onLong: (String) -> Unit,
    onManual: (List<String>) -> Unit,
    onReorder: (List<String>) -> Unit,
    onTrash: () -> Unit,
    onRefresh: () -> Unit,
    refreshing: Boolean,
    tablet: Boolean = false,
    listState: LazyListState,
) {
    val lang = resolveLang(prefs.lang, LocalConfiguration.current)
    val metas = remember(library.joinToString(","), progress.entries.joinToString { "${it.key}:${it.value.chapterId}:${it.value.page}:${it.value.at}" }, crawled.joinToString { "${it.id}:${it.title}" }, opts, LocalStore.downloadRev) {
        library.mapIndexedNotNull { index, id -> shelfMeta(index, id, crawled, progress, prefs) }
    }
    val shown = remember(metas, opts) { filterShelf(metas, opts) }
    var dragId by remember { mutableStateOf<String?>(null) }
    var hover by remember { mutableIntStateOf(-1) }
    var finger by remember { mutableStateOf(Offset.Zero) }
    var touchInItem by remember { mutableStateOf(Offset.Zero) }
    var boxWin by remember { mutableStateOf(Offset.Zero) }
    var boxH by remember { mutableFloatStateOf(0f) }
    var itemW by remember { mutableFloatStateOf(0f) }
    var itemH by remember { mutableFloatStateOf(0f) }
    val slots = remember { mutableStateMapOf<String, Offset>() }
    val shownNow = rememberUpdatedState(shown)
    val reorderNow = rememberUpdatedState(onReorder)
    val longNow = rememberUpdatedState(onLong)
    val density = LocalDensity.current
    val cols = when {
        opts.layout == "list" -> 1
        tablet && opts.layout == "comfortable" -> 4
        tablet -> 6
        opts.layout == "comfortable" -> 2
        else -> 3
    }
    val gapX = with(density) { (if (cols == 2) 14.dp else 10.dp).toPx() }
    val gapY = with(density) { (if (opts.layout == "list") 0.dp else if (cols == 2) 16.dp else 12.dp).toPx() }
    val strideX = itemW + if (opts.layout == "list") 0f else gapX
    val strideY = (itemH + gapY).coerceAtLeast(1f)
    val follow = rememberUpdatedState<(String) -> Unit>({ id ->
        val slot = slots[id] ?: return@rememberUpdatedState
        val origin = shownNow.value.indexOfFirst { it.id == id }
        if (origin < 0 || strideX < 1f) return@rememberUpdatedState
        val rel = (finger - touchInItem) - slot
        val col0 = origin % cols
        val row0 = origin / cols
        val dCol = (rel.x / strideX).roundToInt()
        val dRow = (rel.y / strideY).roundToInt()
        val col = (col0 + dCol).coerceIn(0, cols - 1)
        val row = (row0 + dRow).coerceIn(0, shownNow.value.lastIndex / cols)
        hover = (row * cols + col).coerceIn(0, shownNow.value.lastIndex)
    })
    LaunchedEffect(dragId) {
        val id = dragId ?: return@LaunchedEffect
        while (isActive && dragId == id) {
            val top = with(density) { padding.calculateTopPadding().toPx() }
            val bottom = boxH - with(density) { padding.calculateBottomPadding().toPx() }
            val edge = with(density) { 56.dp.toPx() }
            val y = finger.y - boxWin.y
            val delta = when {
                y < top + edge -> -22f * (1f - ((y - top) / edge).coerceIn(0f, 1f))
                y > bottom - edge -> 22f * (((y - (bottom - edge)) / edge).coerceIn(0f, 1.4f))
                else -> 0f
            }
            if (delta != 0f) {
                listState.scroll { scrollBy(delta) }
                follow.value(id)
            }
            delay(16)
        }
    }
    fun commitDrag() {
        val id = dragId ?: return
        val list = shownNow.value
        val from = list.indexOfFirst { it.id == id }
        val to = hover
        if (from < 0 || to < 0 || from == to) return
        val ids = list.map { it.id }.toMutableList()
        val item = ids.removeAt(from)
        ids.add(to.coerceIn(0, ids.size), item)
        val base = filterShelf(
            metas,
            opts.copy(fDl = false, fUnread = false, fDone = false),
        ).map { it.id }
        onManual(base)
        reorderNow.value(ids)
    }
    val fromIndex = shown.indexOfFirst { it.id == dragId }
    Box(
        Modifier
            .fillMaxSize()
            .onGloballyPositioned {
                boxWin = it.positionInWindow()
                boxH = it.size.height.toFloat()
            },
    ) {
    PullRefreshBox(
        refreshing = refreshing,
        onRefresh = onRefresh,
        modifier = Modifier.fillMaxSize(),
    ) {
        if (library.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(padding)) {
                EmptyState("¯\\_(ツ)_/¯", copy.emptyShelf)
            }
        } else if (shown.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(padding)) {
                EmptyState("(´・ω・`)", copy.emptyCat)
            }
        } else if (opts.layout == "list") {
            LazyColumn(overscrollEffect = rememberCouiOverscrollEffect(), state = listState, contentPadding = padding, modifier = Modifier.fillMaxSize()) {
                if (opts.count) {
                    item {
                        Text(
                            shelfWord(lang, "total").replace("%d", shown.size.toString()),
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                            color = AppTheme.colorScheme.onSurfaceVariantSummary,
                            fontSize = 13.sp,
                        )
                    }
                }
                items(shown, key = { it.id }) { m ->
                    val self = shown.indexOfFirst { it.id == m.id }
                    val visual = shelfShift(self, fromIndex, hover)
                    val sy = if (dragId == null || self < 0 || self == fromIndex) 0f else (visual - self) * strideY
                    if (selecting) {
                        ShelfListRow(m, opts, lang, selecting, m.id in selected, onOpen, onToggle, onLong)
                    } else {
                        ShelfCell(
                            id = m.id,
                            shiftX = 0f,
                            shiftY = sy,
                            dragging = dragId != null,
                            hidden = dragId == m.id,
                            onPlace = { slots[m.id] = it },
                            onSize = { w, h -> itemW = w; itemH = h },
                            onClick = { onOpen(m.id) },
                            onDragStart = { local ->
                                val slot = slots[m.id] ?: Offset.Zero
                                touchInItem = local
                                finger = slot + local
                                hover = shownNow.value.indexOfFirst { it.id == m.id }
                            },
                            onDrag = { amount, engaged ->
                                finger += amount
                                if (engaged && dragId != m.id) dragId = m.id
                                if (dragId == m.id) follow.value(m.id)
                            },
                            onDragEnd = { engaged ->
                                if (engaged && dragId == m.id) commitDrag()
                                else if (!engaged) longNow.value(m.id)
                                dragId = null
                                hover = -1
                            },
                            onDragCancel = {
                                dragId = null
                                hover = -1
                            },
                        ) {
                            ShelfListRow(m, opts, lang, selecting, m.id in selected, {}, {}, {}, hits = false)
                        }
                    }
                }
                item { Spacer(Modifier.height(28.dp)) }
            }
        } else {
            LazyColumn(overscrollEffect = rememberCouiOverscrollEffect(), state = listState, contentPadding = padding, modifier = Modifier.fillMaxSize()) {
                if (opts.count) {
                    item {
                        Text(
                            shelfWord(lang, "total").replace("%d", shown.size.toString()),
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                            color = AppTheme.colorScheme.onSurfaceVariantSummary,
                            fontSize = 13.sp,
                        )
                    }
                }
                items(shown.chunked(cols), key = { row -> row.joinToString { it.id } }) { row ->
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = if (cols == 2) 16.dp else 12.dp, vertical = if (cols == 2) 8.dp else 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(if (cols == 2) 14.dp else 10.dp),
                    ) {
                        row.forEach { m ->
                            val self = shown.indexOfFirst { it.id == m.id }
                            val visual = shelfShift(self, fromIndex, hover)
                            val sx = if (dragId == null || self < 0 || self == fromIndex) 0f else ((visual % cols) - (self % cols)) * strideX
                            val sy = if (dragId == null || self < 0 || self == fromIndex) 0f else ((visual / cols) - (self / cols)) * strideY
                            Box(Modifier.weight(1f)) {
                                if (selecting) {
                                    ShelfGridTile(m, opts, selecting, m.id in selected, onOpen, onToggle, onLong)
                                } else {
                                    ShelfCell(
                                        id = m.id,
                                        shiftX = sx,
                                        shiftY = sy,
                                        dragging = dragId != null,
                                        hidden = dragId == m.id,
                                        onPlace = { slots[m.id] = it },
                                        onSize = { w, h -> itemW = w; itemH = h },
                                        onClick = { onOpen(m.id) },
                                        onDragStart = { local ->
                                            val slot = slots[m.id] ?: Offset.Zero
                                            touchInItem = local
                                            finger = slot + local
                                            hover = shownNow.value.indexOfFirst { it.id == m.id }
                                        },
                                        onDrag = { amount, engaged ->
                                            finger += amount
                                            if (engaged && dragId != m.id) dragId = m.id
                                            if (dragId == m.id) follow.value(m.id)
                                        },
                                        onDragEnd = { engaged ->
                                            if (engaged && dragId == m.id) commitDrag()
                                            else if (!engaged) longNow.value(m.id)
                                            dragId = null
                                            hover = -1
                                        },
                                        onDragCancel = {
                                            dragId = null
                                            hover = -1
                                        },
                                    ) {
                                        ShelfGridTile(m, opts, selecting, m.id in selected, {}, {}, {}, hits = false)
                                    }
                                }
                            }
                        }
                        repeat(cols - row.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
                item { Spacer(Modifier.height(28.dp)) }
            }
        }
    }
    val ghost = shown.find { it.id == dragId }
    if (ghost != null && itemW > 0f) {
        val local = (finger - touchInItem) - boxWin
        Box(
            Modifier
                .zIndex(30f)
                .offset { IntOffset(local.x.roundToInt(), local.y.roundToInt()) }
                .width(with(density) { itemW.toDp() })
                .shadow(10.dp, RoundedCornerShape(16.dp))
                .graphicsLayer {
                    val sx = if (itemW > 1f) (touchInItem.x / itemW).coerceIn(0f, 1f) else 0.5f
                    val sy = if (itemH > 1f) (touchInItem.y / itemH).coerceIn(0f, 1f) else 0.5f
                    transformOrigin = TransformOrigin(sx, sy)
                    scaleX = 1.04f
                    scaleY = 1.04f
                },
        ) {
            if (opts.layout == "list") {
                ShelfListRow(ghost, opts, lang, false, false, {}, {}, {}, hits = false)
            } else {
                ShelfGridTile(ghost, opts, false, false, {}, {}, {}, hits = false)
            }
        }
    }
    if (selecting && selected.isNotEmpty()) {
        CouiDangerFab(ShuIcons.Trash, "移除", onTrash, Modifier.align(Alignment.BottomEnd).padding(end = 20.dp, bottom = padding.calculateBottomPadding() + 16.dp))
    }
    }
}

private data class ShelfMeta(
    val id: String,
    val title: String,
    val cover: String,
    val author: String,
    val genre: String,
    val local: Boolean,
    val downloaded: Boolean,
    val unread: Int,
    val done: Boolean,
    val readAt: Long,
    val checkedAt: Long,
    val chapters: Int,
    val latest: Int,
    val seen: Int,
    val chapterTitle: String,
    val addedAt: Long,
    val acquiredAt: Long,
)

private fun shelfMeta(
    index: Int,
    id: String,
    crawled: List<CrawledWork>,
    progress: Map<String, Progress>,
    prefs: Prefs,
): ShelfMeta? {
    val w = crawled.find { it.id == id }
    val disk = LocalStore.loadWork(id)
    if (w == null && disk == null) return null
    val synthetic = 9_000_000_000_000L - index
    val chapters = disk?.chapters ?: emptyList()
    val total = chapters.size
    val p = progress[id]
    val readIdx = if (p == null) -1 else chapters.indexOfFirst { it.id == p.chapterId }
    val rawSeen = if (readIdx >= 0) chapters[readIdx].index else 0
    val seen = when {
        rawSeen > 0 -> rawSeen
        readIdx >= 0 -> readIdx + 1
        else -> 0
    }
    val unread = when {
        total <= 0 -> if (p == null || p.percent < 100) -1 else 0
        p == null -> total
        readIdx < 0 -> total
        p.percent >= 100 -> (total - readIdx - 1).coerceAtLeast(0)
        else -> (total - readIdx).coerceAtLeast(0)
    }
    val blob = listOfNotNull(w?.cat, w?.genres, w?.tags?.joinToString(" "), disk?.work?.genres).joinToString(" ")
    val genre = w?.tags?.filter { it.isNotBlank() }?.take(2)?.joinToString(" ")?.ifBlank { null }
        ?: w?.cat?.takeIf { it.isNotBlank() && it != "推荐" }
        ?: w?.genres?.takeIf { it.isNotBlank() && it != "其他" }
        ?: disk?.work?.genres?.takeIf { it.isNotBlank() && it != "其他" }
        ?: ""
    return ShelfMeta(
        id = id,
        title = realTitle(w?.title, disk?.work?.title, id).ifBlank { id },
        cover = w?.cover ?: disk?.work?.cover.orEmpty(),
        author = w?.author?.takeIf { it.isNotBlank() } ?: disk?.work?.author.orEmpty(),
        genre = genre,
        local = disk != null,
        downloaded = LocalStore.isDownloaded(id),
        unread = unread,
        done = blob.contains("完结") || blob.contains("完結"),
        readAt = p?.at ?: 0L,
        checkedAt = disk?.fetchedAt ?: 0L,
        chapters = total,
        latest = chapters.maxOfOrNull { it.index } ?: 0,
        seen = seen,
        chapterTitle = when {
            readIdx >= 0 -> chapters[readIdx].title
            else -> chapters.find { it.id == p?.chapterId }?.title.orEmpty()
        },
        addedAt = prefs.addedAt(id).takeIf { it > 0 } ?: synthetic,
        acquiredAt = disk?.fetchedAt?.takeIf { it > 0 } ?: synthetic,
    )
}

private fun filterShelf(items: List<ShelfMeta>, opts: ShelfOpts): List<ShelfMeta> {
    val filtered = items.filter { m ->
        if (opts.fDl && !m.downloaded) return@filter false
        if (opts.fUnread && m.unread == 0) return@filter false
        if (opts.fDone && !m.done) return@filter false
        true
    }
    if (opts.sort == "manual") return filtered
    val dir = if (opts.asc) 1 else -1
    return filtered.sortedWith { a, b ->
        val c = when (opts.sort) {
            "name" -> a.title.compareTo(b.title, ignoreCase = true)
            "recentRead" -> a.readAt.compareTo(b.readAt)
            "recentCheck" -> a.checkedAt.compareTo(b.checkedAt)
            "unread" -> a.unread.compareTo(b.unread)
            "chapters" -> a.chapters.compareTo(b.chapters)
            "latest" -> a.latest.compareTo(b.latest)
            "added" -> a.addedAt.compareTo(b.addedAt)
            else -> a.acquiredAt.compareTo(b.acquiredAt)
        }
        c * dir
    }
}

private fun shelfShift(index: Int, from: Int, to: Int): Int {
    if (index < 0 || from < 0 || to < 0 || from == to) return index
    if (index == from) return to
    if (from < to && index in (from + 1)..to) return index - 1
    if (to < from && index in to until from) return index + 1
    return index
}

@Composable
private fun ShelfCell(
    id: String,
    shiftX: Float,
    shiftY: Float,
    dragging: Boolean,
    hidden: Boolean,
    onPlace: (Offset) -> Unit,
    onSize: (Float, Float) -> Unit,
    onClick: () -> Unit,
    onDragStart: (Offset) -> Unit,
    onDrag: (Offset, Boolean) -> Unit,
    onDragEnd: (Boolean) -> Unit,
    onDragCancel: () -> Unit,
    content: @Composable () -> Unit,
) {
    val placeN = rememberUpdatedState(onPlace)
    val sizeN = rememberUpdatedState(onSize)
    val clickN = rememberUpdatedState(onClick)
    val startN = rememberUpdatedState(onDragStart)
    val dragN = rememberUpdatedState(onDrag)
    val endN = rememberUpdatedState(onDragEnd)
    val cancelN = rememberUpdatedState(onDragCancel)
    val ax = animateFloatAsState(if (dragging) shiftX else 0f, if (dragging) tween(170) else snap(), label = "sx$id")
    val ay = animateFloatAsState(if (dragging) shiftY else 0f, if (dragging) tween(170) else snap(), label = "sy$id")
    Box(
        Modifier
            .zIndex(if (shiftX != 0f || shiftY != 0f) 1f else 0f)
            .expandSource(16.dp)
            .onGloballyPositioned { placeN.value(it.positionInWindow()) }
            .onSizeChanged { sizeN.value(it.width.toFloat(), it.height.toFloat()) },
    ) {
        Box(
            Modifier.graphicsLayer {
                translationX = ax.value
                translationY = ay.value
                alpha = if (hidden) 0f else 1f
            },
        ) {
            content()
            Box(
                Modifier
                    .matchParentSize()
                    .couiClickable { clickN.value() }
                    .pointerInput(id) {
                        var moved = false
                        var travel = 0f
                        detectDragGesturesAfterLongPress(
                            onDragStart = { local ->
                                moved = false
                                travel = 0f
                                startN.value(local)
                            },
                            onDragEnd = { endN.value(moved) },
                            onDragCancel = { cancelN.value() },
                            onDrag = { change, amount ->
                                change.consume()
                                travel += amount.getDistance()
                                if (travel > viewConfiguration.touchSlop * 1.4f) moved = true
                                dragN.value(amount, moved)
                            },
                        )
                    },
            )
        }
    }
}

@Composable
private fun ShelfGridTile(
    m: ShelfMeta,
    opts: ShelfOpts,
    selecting: Boolean,
    selected: Boolean,
    onOpen: (String) -> Unit,
    onToggle: (String) -> Unit,
    onLong: (String) -> Unit,
    hits: Boolean = true,
) {
    Card(
        Modifier.couiPress(hits),
        cornerRadius = 16.dp,
        onClick = if (!hits) null else {
            { if (selecting) onToggle(m.id) else onOpen(m.id) }
        },
        onLongPress = if (!hits) null else {
            { onLong(m.id) }
        },
    ) {
        Box {
            SmartCover(m.cover, Modifier.fillMaxWidth().aspectRatio(2f / 3f))
            if (selecting) {
                Box(Modifier.align(Alignment.TopStart).padding(6.dp)) { Checkbox(checked = selected) }
            }
            ShelfBadges(m, opts)
        }
        Text(m.title, Modifier.padding(start = 6.dp, end = 6.dp, top = 6.dp), maxLines = 1)
        if (opts.genre && m.genre.isNotBlank()) {
            Text(m.genre, Modifier.padding(start = 6.dp, end = 6.dp), fontSize = 11.sp, color = AppTheme.colorScheme.onSurfaceVariantSummary, maxLines = 1)
        }
        Text(
            m.author.ifBlank { "在线" },
            Modifier.padding(start = 6.dp, end = 6.dp, bottom = 8.dp),
            fontSize = 11.sp,
            color = AppTheme.colorScheme.onSurfaceVariantSummary,
            maxLines = 1,
        )
    }
}

@Composable
private fun ShelfListRow(
    m: ShelfMeta,
    opts: ShelfOpts,
    lang: String,
    selecting: Boolean,
    selected: Boolean,
    onOpen: (String) -> Unit,
    onToggle: (String) -> Unit,
    onLong: (String) -> Unit,
    hits: Boolean = true,
) {
    val stamp = shelfStamp(m, lang)
    Card(
        Modifier.padding(horizontal = 12.dp, vertical = 4.dp).fillMaxWidth(),
        onClick = if (!hits) null else {
            { if (selecting) onToggle(m.id) else onOpen(m.id) }
        },
        onLongPress = if (!hits) null else {
            { onLong(m.id) }
        },
    ) {
        Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
            if (selecting) {
                Checkbox(checked = selected)
                Spacer(Modifier.width(8.dp))
            }
            Box {
                SmartCover(m.cover, Modifier.width(56.dp).height(78.dp).clip(RoundedCornerShape(8.dp)))
                ShelfBadges(m, opts, compact = true)
            }
            Column(Modifier.padding(start = 12.dp).weight(1f)) {
                Text(m.title, maxLines = 2, fontWeight = FontWeight.Medium)
                if (m.author.isNotBlank()) {
                    Text(m.author, fontSize = 12.sp, color = AppTheme.colorScheme.onSurfaceVariantSummary, maxLines = 1)
                }
                if (stamp.isNotBlank()) {
                    Text(
                        stamp,
                        fontSize = 12.sp,
                        color = AppTheme.colorScheme.onSurfaceVariantSummary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (opts.genre && m.genre.isNotBlank()) {
                    Text(m.genre, fontSize = 12.sp, color = AppTheme.colorScheme.primary, maxLines = 1)
                }
            }
        }
    }
}

private fun shelfStamp(m: ShelfMeta, lang: String): String {
    val ch = when {
        m.seen > 0 -> when (lang) {
            "en" -> "Ep. ${m.seen}"
            "zh-TW" -> "第${m.seen}話"
            else -> "第${m.seen}话"
        }
        m.chapterTitle.isNotBlank() -> m.chapterTitle
        else -> ""
    }
    val day = if (m.readAt > 0L) dayLabel(m.readAt, lang) else ""
    val clock = if (m.readAt > 0L) watchClock(m.readAt, lang) else ""
    return listOf(ch, day, clock).filter { it.isNotBlank() }.joinToString(" · ")
}

@Composable
private fun BoxScope.ShelfBadges(m: ShelfMeta, opts: ShelfOpts, compact: Boolean = false) {
    val showSeen = opts.markUnread && m.seen > 0
    if (showSeen) {
        Text(
            "${m.seen}",
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(4.dp)
                .background(AppTheme.colorScheme.primary, RoundedCornerShape(6.dp))
                .padding(horizontal = if (compact) 4.dp else 6.dp, vertical = 1.dp),
            color = Color.White,
            fontSize = if (compact) 10.sp else 11.sp,
        )
    }
    if (opts.markLocal && m.local) {
        Text(
            "本",
            modifier = Modifier
                .align(if (showSeen) Alignment.TopStart else Alignment.TopEnd)
                .padding(4.dp)
                .background(Color(0xCC000000), RoundedCornerShape(4.dp))
                .padding(horizontal = 4.dp, vertical = 1.dp),
            color = Color.White,
            fontSize = 10.sp,
        )
    }
    if (opts.markDl && m.downloaded) {
        Text(
            "↓",
            modifier = Modifier.align(Alignment.BottomEnd).padding(4.dp),
            color = Color.White,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun BannerPane(
    lang: String,
    path: String,
    onPick: (String) -> Unit,
    onClear: () -> Unit,
    onBack: () -> Unit,
) {
    val title = if (lang == "en") "Header background" else if (lang == "zh-TW") "背景欄" else "背景栏"
    val pick = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) onPick(uri.toString())
    }
    val choose = if (lang == "en") "Choose from gallery" else if (lang == "zh-TW") "從相簿選擇" else "从相册选择"
    val reset = if (lang == "en") "Use the default" else if (lang == "zh-TW") "恢復預設" else "恢复默认"
    Scaffold(topBar = { SubTopBar(title, onBack, BarTitle.End) }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(Modifier.fillMaxWidth().height(196.dp).clip(RoundedCornerShape(18.dp))) {
                if (path.isNotBlank() && File(path).exists()) {
                    SmartCover(path, Modifier.fillMaxSize())
                } else {
                    Image(
                        painter = painterResource(R.drawable.mine_snow),
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop,
                    )
                }
            }
            CouiButton(choose, { pick.launch(androidx.activity.result.PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }, Modifier.fillMaxWidth(), kind = CouiButtonKind.Primary)
            CouiButton(reset, onClear, Modifier.fillMaxWidth())
        }
    }
}

@Composable
internal fun FolderPickSheet(
    lang: String,
    folders: List<BookFolder>,
    onCreate: (String) -> Unit,
    onPick: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var name by remember { mutableStateOf("") }
    val title = when (lang) { "en" -> "Collection"; "zh-TW" -> "收藏夾"; else -> "收藏夹" }
    val create = when (lang) { "en" -> "Create"; "zh-TW" -> "建立並加入"; else -> "创建并加入" }
    Dialog(
        onDismissRequest = onDismiss,
        title = title,
        confirmAction = CouiDialogAction(text = when (lang) { "en" -> "Cancel"; else -> "取消" }, onClick = onDismiss),
        placement = CouiDialogPlacement.Bottom,
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = true),
    ) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            CouiInputField(
                value = name,
                onValueChange = { name = it },
                placeholder = when (lang) { "en" -> "Name"; "zh-TW" -> "收藏夾名稱"; else -> "收藏夹名称" },
            )
            CouiButton(create, { onCreate(name) }, Modifier.fillMaxWidth(), kind = CouiButtonKind.Primary, enabled = name.isNotBlank())
        }
        if (folders.isNotEmpty()) Column(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp)) {
            folders.forEach { folder ->
                ArrowPreference(folder.name, summary = "${folder.books.size}", onClick = { onPick(folder.id) })
            }
        }
    }
}

@Composable
private fun FolderPane(
    lang: String,
    name: String,
    ids: List<String>,
    layout: String,
    crawled: List<CrawledWork>,
    onBack: () -> Unit,
    onOpen: (String) -> Unit,
    onRemove: (String) -> Unit,
    onRename: (String) -> Unit,
    onLayout: (String) -> Unit,
) {
    var menu by remember { mutableStateOf(false) }
    var renaming by remember { mutableStateOf(false) }
    var picking by remember { mutableStateOf(false) }
    val selected = remember { mutableStateListOf<String>() }
    var ask by remember { mutableStateOf(false) }
    var draft by remember(name) { mutableStateOf(name) }
    val title = name.ifBlank { if (lang == "en") "Collection" else "收藏夹" }
    fun label(zh: String, tw: String, en: String) = if (lang == "en") en else if (lang == "zh-TW") tw else zh
    BackHandler(enabled = ask || renaming || menu || picking) {
        when {
            ask -> ask = false
            renaming -> renaming = false
            menu -> menu = false
            else -> {
                picking = false
                selected.clear()
            }
        }
    }
    fun arm(id: String) {
        if (!picking) {
            picking = true
            menu = false
            selected.clear()
        }
        if (selected.contains(id)) selected.remove(id) else selected.add(id)
    }
    Box(Modifier.fillMaxSize()) {
        Scaffold(
            topBar = {
                SmallTopAppBar(
                    title = if (picking) {
                        if (lang == "en") "Selected ${selected.size}" else "已选 ${selected.size}"
                    } else {
                        title
                    },
                    navigationIcon = {
                        IconButton(onClick = {
                            if (picking) {
                                picking = false
                                selected.clear()
                            } else {
                                onBack()
                            }
                        }) { Icon(CouiIcons.Outlined.Back, contentDescription = "返回") }
                    },
                    actions = {
                        if (picking) {
                            ToolbarTextButton(label("取消", "取消", "Cancel")) {
                                picking = false
                                selected.clear()
                            }
                            ToolbarGap()
                            ToolbarTextButton(label("全选", "全選", "All"), accent = true) {
                                selected.clear()
                                selected.addAll(ids)
                            }
                        } else {
                            CornerMenu(
                                expanded = menu,
                                onExpandedChange = { menu = it },
                                actions = listOf(
                                    MenuAction(label("改名", "改名", "Rename"), ShuIcons.Edit) {
                                        draft = name
                                        renaming = true
                                    },
                                    if (layout == "v") MenuAction(label("改为列表", "改為列表", "List"), ShuIcons.Rows) { onLayout("list") }
                                    else MenuAction(label("改为竖版", "改為豎版", "Vertical"), CouiIcons.Outlined.LayoutSpliced) { onLayout("v") },
                                ),
                            )
                        }
                    },
                )
            },
        ) { padding ->
            if (ids.isEmpty()) {
                EmptyState("(´・ω・`)", label("这里还没有漫画", "這裡還沒有漫畫", "Nothing here"), Modifier.fillMaxSize().padding(padding))
            } else if (layout == "v") {
                LazyColumn(overscrollEffect = rememberCouiOverscrollEffect(), contentPadding = padding, modifier = Modifier.fillMaxSize()) {
                    items(ids.chunked(2)) { row ->
                        Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            row.forEach { id ->
                                val w = crawled.find { it.id == id }
                                val disk = LocalStore.loadWork(id)?.work
                                val book = realTitle(w?.title, disk?.title, id)
                                Column(
                                    Modifier.weight(1f).expandSource(16.dp).couiClickable(
                                        onClick = { if (picking) arm(id) else onOpen(id) },
                                        onLongClick = { arm(id) },
                                    ),
                                ) {
                                    Box {
                                        SmartCover(coverOf(id, crawled), Modifier.fillMaxWidth().aspectRatio(3f / 4f).clip(RoundedCornerShape(8.dp)))
                                        if (picking) Box(Modifier.padding(6.dp)) { Checkbox(checked = id in selected) }
                                    }
                                    Text(book, modifier = Modifier.padding(top = 6.dp), maxLines = 2, overflow = TextOverflow.Ellipsis, fontSize = 13.sp)
                                }
                            }
                            if (row.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                    item { Spacer(Modifier.height(88.dp)) }
                }
            } else {
                LazyColumn(overscrollEffect = rememberCouiOverscrollEffect(), contentPadding = padding, modifier = Modifier.fillMaxSize()) {
                    items(ids, key = { it }) { id ->
                        val w = crawled.find { it.id == id }
                        val disk = LocalStore.loadWork(id)?.work
                        val book = realTitle(w?.title, disk?.title, id)
                        Card(Modifier.padding(horizontal = 12.dp, vertical = 4.dp).fillMaxWidth()) {
                            Row(
                                Modifier.fillMaxWidth().couiClickable(
                                    onClick = { if (picking) arm(id) else onOpen(id) },
                                    onLongClick = { arm(id) },
                                ).padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                if (picking) {
                                    Checkbox(checked = id in selected)
                                    Spacer(Modifier.width(10.dp))
                                }
                                SmartCover(
                                    coverOf(id, crawled),
                                    Modifier.width(52.dp).height(72.dp).clip(RoundedCornerShape(6.dp)),
                                )
                                Spacer(Modifier.width(12.dp))
                                Text(book, modifier = Modifier.weight(1f), maxLines = 2, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                    item { Spacer(Modifier.height(88.dp)) }
                }
            }
        }
        if (picking && selected.isNotEmpty()) {
            CouiDangerFab(ShuIcons.Trash, "删除", { ask = true }, Modifier.align(Alignment.BottomEnd).navigationBarsPadding().padding(end = 20.dp, bottom = 16.dp))
        }
        if (renaming) {
            CouiNameDialog(
                title = label("改名", "改名", "Rename"),
                initial = draft,
                placeholder = label("收藏夹名称", "收藏夾名稱", "Name"),
                confirm = label("保存", "儲存", "Save"),
                cancel = label("取消", "取消", "Cancel"),
                onConfirm = { onRename(it); renaming = false },
                onDismiss = { renaming = false },
            )
        }
        if (ask) {
            ConfirmSheet(
                title = label("移出收藏夹？", "移出收藏夾？", "Remove?"),
                message = label("所选漫画会离开这个收藏夹。", "所選漫畫會離開這個收藏夾。", "Selected titles leave this folder."),
                confirm = label("删除", "刪除", "Delete"),
                cancel = label("取消", "取消", "Cancel"),
                onConfirm = {
                    selected.toList().forEach { onRemove(it) }
                    selected.clear()
                    picking = false
                    ask = false
                },
                onDismiss = { ask = false },
            )
        }
    }
}

@Composable
private fun MorePane(
    lang: String,
    incognito: Boolean,
    onIncognito: (Boolean) -> Unit,
    peekGuard: Boolean,
    onPeek: (Boolean) -> Unit,
    adultEnabled: Boolean = false,
    onAdult: (Boolean) -> Unit = {},
    fontGear: String,
    onFont: () -> Unit,
    forceTablet: Boolean,
    onForceTablet: (Boolean) -> Unit,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val title = when (lang) { "en" -> "More settings"; "zh-TW" -> "更多設定"; else -> "更多设置" }
    Scaffold(topBar = { SubTopBar(title, onBack, BarTitle.End) }) { padding ->
        LazyColumn(overscrollEffect = rememberCouiOverscrollEffect(), contentPadding = padding, modifier = Modifier.fillMaxSize()) {
            item {
                val fontSum = when (fontGear) {
                    "s" -> if (lang == "en") "Small" else "小"
                    "m" -> if (lang == "en") "Medium" else "中"
                    "l" -> if (lang == "en") "Large" else "大"
                    else -> if (lang == "en") "Follow system" else if (lang == "zh-TW") "跟隨系統" else "跟随系统"
                }
                Group(title = when (lang) { "en" -> "Display"; "zh-TW" -> "顯示"; else -> "显示" }) {
                    ArrowPreference(
                        title = when (lang) { "en" -> "Adjust type"; "zh-TW" -> "調整字體"; else -> "调整字体" },
                        summary = fontSum,
                        onClick = onFont,
                    )
                    SwitchPreference(
                        checked = forceTablet,
                        onCheckedChange = onForceTablet,
                        title = when (lang) { "en" -> "Force tablet layout"; "zh-TW" -> "強制使用平板界面"; else -> "强制使用平板界面" },
                        summary = when (lang) {
                            "en" -> "Restart to apply. Store then uses a list"
                            "zh-TW" -> "開啟後需要重新啟動應用才生效。書城改為列表"
                            else -> "打开后需要重启应用才生效。书城改为列表"
                        },
                    )
                }
            }
            item { Spacer(Modifier.height(8.dp)) }
            item {
                Group(title = when (lang) { "en" -> "Privacy"; "zh-TW" -> "隱私"; else -> "隐私" }) {
                    SwitchPreference(
                        checked = incognito,
                        onCheckedChange = onIncognito,
                        title = when (lang) { "en" -> "Incognito"; "zh-TW" -> "隱身模式"; else -> "隐身模式" },
                        summary = when (lang) {
                            "en" -> "Don't record reading history"
                            "zh-TW" -> "開啟後不記錄閱讀歷史"
                            else -> "开启后不记录阅读历史"
                        },
                    )
                    SwitchPreference(
                        checked = peekGuard,
                        onCheckedChange = onPeek,
                        title = when (lang) { "en" -> "Anti-peek"; "zh-TW" -> "防窺"; else -> "防窥" },
                        summary = when (lang) {
                            "en" -> "Hide the preview when switching apps, and block screenshots and recording"
                            "zh-TW" -> "切換應用時隱藏預覽，並禁止截屏錄屏"
                            else -> "切换应用时隐藏预览，并禁止截屏录屏"
                        },
                    )
                    SwitchPreference(
                        checked = adultEnabled,
                        onCheckedChange = onAdult,
                        title = when (lang) { "en" -> "Adult sources (18+)"; "zh-TW" -> "成人書源（18+）"; else -> "成人书源（18+）" },
                        summary = when (lang) {
                            "en" -> "Off by default. When on, JM and IKAN can be enabled in the store."
                            "zh-TW" -> "預設關閉；開啟後才能在書城切換禁漫天堂、愛看韓漫。"
                            else -> "默认关闭；开启后才能在书城切换禁漫天堂、爱看韩漫。"
                        },
                    )

                }
            }
            item { Spacer(Modifier.height(8.dp)) }
            item { Spacer(Modifier.height(28.dp)) }
        }
    }
}

@Composable
internal fun TabletRail(tab: Tab, copy: Copy, onTab: (Tab) -> Unit) {
    val bookOpen = CouiIcons.Filled.BookOpen
    val userCircle = CouiIcons.Filled.UserCircle
    val items = listOf(
        Triple(Tab.Shelf, if (tab == Tab.Shelf) bookOpen else ShuIcons.BookOpenOutlined, copy.shelf),
        Triple(Tab.History, if (tab == Tab.History) ShuIcons.HistoryFilled else ShuIcons.HistoryOutlined, copy.history),
        Triple(Tab.Discover, if (tab == Tab.Discover) ShuIcons.StoreFilled else ShuIcons.StoreOutlined, copy.discover),
        Triple(Tab.Mine, if (tab == Tab.Mine) userCircle else ShuIcons.UserCircleOutlined, copy.mine),
    )
    Column(
        Modifier
            .width(88.dp)
            .fillMaxHeight()
            .background(CouiTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(top = 20.dp, bottom = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items.forEach { (dest, icon, label) ->
            TabletRailItem(icon, label, tab == dest) { onTab(dest) }
        }
    }
}

/** 平板侧栏项：COUI 选中胶囊（主题色 12% 底）+ 线框/实心图标切换 + COUI 字体，按压缩放与反馈。 */
@Composable
private fun TabletRailItem(icon: ImageVector, label: String, on: Boolean, onClick: () -> Unit) {
    val accent = CouiTheme.colorScheme.accent
    val tint = if (on) accent else CouiTheme.colorScheme.onSurface.copy(alpha = 0.72f)
    val source = remember { MutableInteractionSource() }
    val pill by androidx.compose.animation.animateColorAsState(if (on) accent.copy(alpha = 0.12f) else Color.Transparent, label = "rail")
    Column(
        Modifier
            .width(72.dp)
            .couiPress()
            .clip(CouiShape(18.dp, 3f))
            .couiButtonFeedback(CouiTheme.isDark, source, true, list = true)
            .selectable(on, source, null, role = androidx.compose.ui.semantics.Role.Tab, onClick = onClick)
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(Modifier.size(width = 56.dp, height = 32.dp).clip(CouiCapsuleShape).background(pill), contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(24.dp))
        }
        Spacer(Modifier.height(4.dp))
        CouiText(text = label, kind = CouiTextKind.GroupTitle, color = tint, maxLines = 1)
    }
}

private fun shelfWord(lang: String, key: String): String {
    val zh = mapOf(
        "filter" to "筛选",
        "sort" to "排序",
        "display" to "显示",
        "downloaded" to "已下载",
        "unread" to "未读",
        "done" to "已完结",
        "name" to "名称",
        "recentRead" to "最近阅读",
        "recentCheck" to "最近检查",
        "unreadSort" to "未读",
        "chapters" to "章节数",
        "latest" to "最新章节",
        "acquired" to "获取日期",
        "added" to "新增日期",
        "manual" to "手动",
        "mode" to "显示模式",
        "compact" to "紧凑网格",
        "comfortable" to "松散网格",
        "list" to "列表",
        "marks" to "标记",
        "markDl" to "已下载标记",
        "markUnread" to "未读标记",
        "markLocal" to "本地标记",
        "labels" to "标签",
        "genre" to "显示分类标签",
        "count" to "显示漫画数目",
        "total" to "共 %d 部",
    )
    val tw = zh + mapOf(
        "filter" to "篩選",
        "display" to "顯示",
        "downloaded" to "已下載",
        "unread" to "未讀",
        "done" to "已完結",
        "recentRead" to "最近閱讀",
        "recentCheck" to "最近檢查",
        "unreadSort" to "未讀",
        "chapters" to "章節數",
        "latest" to "最新章節",
        "acquired" to "獲取日期",
        "added" to "新增日期",
        "manual" to "手動",
        "mode" to "顯示模式",
        "compact" to "緊湊網格",
        "comfortable" to "鬆散網格",
        "marks" to "標記",
        "markDl" to "已下載標記",
        "markUnread" to "未讀標記",
        "markLocal" to "本地標記",
        "labels" to "標籤",
        "genre" to "顯示分類標籤",
        "count" to "顯示漫畫數目",
        "total" to "共 %d 部",
    )
    val en = mapOf(
        "filter" to "Filter",
        "sort" to "Sort",
        "display" to "Display",
        "downloaded" to "Downloaded",
        "unread" to "Unread",
        "done" to "Completed",
        "name" to "Title",
        "recentRead" to "Last read",
        "recentCheck" to "Last check",
        "unreadSort" to "Unread",
        "chapters" to "Chapters",
        "latest" to "Latest chapter",
        "acquired" to "Date fetched",
        "added" to "Date added",
        "manual" to "Manual",
        "mode" to "Display mode",
        "compact" to "Compact grid",
        "comfortable" to "Comfortable grid",
        "list" to "List",
        "marks" to "Badges",
        "markDl" to "Downloaded badge",
        "markUnread" to "Unread badge",
        "markLocal" to "Local badge",
        "labels" to "Labels",
        "genre" to "Show categories",
        "count" to "Show manga count",
        "total" to "%d titles",
    )
    val table = when (lang) {
        "en" -> en
        "zh-TW" -> tw
        else -> zh
    }
    return table[key] ?: key
}

@Composable
internal fun ShelfSheet(
    lang: String,
    opts: ShelfOpts,
    onChange: (ShelfOpts) -> Unit,
    onDismiss: () -> Unit,
) {
    var page by remember { mutableStateOf(0) }
    Dialog(
        onDismissRequest = onDismiss,
        confirmAction = CouiDialogAction(text = if (lang == "en") "Done" else "完成", onClick = onDismiss),
        placement = CouiDialogPlacement.Bottom,
    ) {
        CouiTabs(
            items = listOf("filter", "sort", "display").mapIndexed { i, key -> i to shelfWord(lang, key) },
            selected = page,
            onSelect = { page = it },
            background = CouiTheme.colorScheme.menuSurface,
        )
        Column(
            Modifier
                .fillMaxWidth()
                .heightIn(max = 420.dp)
                .couiVerticalScroll(rememberScrollState())
                .padding(horizontal = 8.dp, vertical = 8.dp),
        ) {
            when (page) {
                0 -> {
                    CheckboxPreference(shelfWord(lang, "downloaded"), opts.fDl, { onChange(opts.copy(fDl = it)) })
                    CheckboxPreference(shelfWord(lang, "unread"), opts.fUnread, { onChange(opts.copy(fUnread = it)) })
                    CheckboxPreference(shelfWord(lang, "done"), opts.fDone, { onChange(opts.copy(fDone = it)) })
                }
                1 -> {
                    listOf(
                        "manual", "name", "recentRead", "recentCheck", "unread", "chapters", "latest", "acquired", "added",
                    ).forEach { key ->
                        val on = opts.sort == key
                        RadioButtonPreference(
                            title = shelfWord(lang, if (key == "unread") "unreadSort" else key),
                            selected = on,
                            summary = if (on) (if (opts.asc) (if (lang == "en") "Ascending · tap to flip" else "升序 · 再点切换") else (if (lang == "en") "Descending · tap to flip" else "降序 · 再点切换")) else null,
                            onClick = { onChange(if (on) opts.copy(asc = !opts.asc) else opts.copy(sort = key)) },
                        )
                    }
                }
                else -> {
                    SmallTitle(shelfWord(lang, "mode"))
                    listOf("compact", "comfortable", "list").forEach { id ->
                        RadioButtonPreference(shelfWord(lang, id), opts.layout == id, { onChange(opts.copy(layout = id)) })
                    }
                    SmallTitle(shelfWord(lang, "marks"))
                    CheckboxPreference(shelfWord(lang, "markDl"), opts.markDl, { onChange(opts.copy(markDl = it)) })
                    CheckboxPreference(shelfWord(lang, "markUnread"), opts.markUnread, { onChange(opts.copy(markUnread = it)) })
                    CheckboxPreference(shelfWord(lang, "markLocal"), opts.markLocal, { onChange(opts.copy(markLocal = it)) })
                    SmallTitle(shelfWord(lang, "labels"))
                    CheckboxPreference(shelfWord(lang, "genre"), opts.genre, { onChange(opts.copy(genre = it)) })
                    CheckboxPreference(shelfWord(lang, "count"), opts.count, { onChange(opts.copy(count = it)) })
                }
            }
        }
    }
}

@Composable
internal fun HistoryPane(
    padding: PaddingValues,
    copy: Copy,
    lang: String,
    history: List<String>,
    progress: Map<String, Progress>,
    crawled: List<CrawledWork>,
    selecting: Boolean,
    selected: Set<String>,
    onOpen: (String) -> Unit,
    onToggle: (String) -> Unit,
    onLong: (String) -> Unit,
    onTrash: () -> Unit,
    layout: String = "v",
    listState: LazyListState,
) {
    Box(Modifier.fillMaxSize()) {
        if (history.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(padding)) {
                EmptyState("(; ￣Д￣)", copy.emptyHistory)
            }
        } else {
            LazyColumn(overscrollEffect = rememberCouiOverscrollEffect(), state = listState, contentPadding = padding, modifier = Modifier.fillMaxSize()) {
                val visible = history
                val groups = visible.groupBy { dayLabel(progress[it]?.at ?: 0L, lang) }
                groups.forEach { (day, ids) ->
                    item(key = "day-$day") {
                        Text(
                            day,
                            modifier = Modifier.padding(start = 20.dp, top = 14.dp, bottom = 6.dp),
                            fontSize = 13.sp,
                            color = AppTheme.colorScheme.onSurfaceVariantSummary,
                        )
                    }
                    item(key = "card-$day") {
                        if (layout == "h") {
                            Column(Modifier.padding(horizontal = 12.dp)) {
                                ids.chunked(3).forEach { row ->
                                    Row(Modifier.fillMaxWidth().padding(bottom = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        row.forEach { id ->
                                            val w = crawled.find { it.id == id }
                                            val disk = LocalStore.loadWork(id)?.work
                                            val title = realTitle(w?.title, disk?.title, id)
                                            val cover = w?.cover ?: disk?.cover
                                            Column(
                                                Modifier.weight(1f).expandSource(16.dp).couiClickable(
                                                    onClick = { if (selecting) onToggle(id) else onOpen(id) },
                                                    onLongClick = { onLong(id) },
                                                ),
                                            ) {
                                                Box {
                                                    if (!cover.isNullOrBlank()) {
                                                        SmartCover(cover, Modifier.fillMaxWidth().aspectRatio(3f / 4f).clip(RoundedCornerShape(8.dp)))
                                                    } else {
                                                        Box(Modifier.fillMaxWidth().aspectRatio(3f / 4f).background(AppTheme.colorScheme.surface))
                                                    }
                                                    if (selecting) {
                                                        Box(Modifier.padding(6.dp)) { Checkbox(checked = id in selected) }
                                                    }
                                                }
                                                Text(title, maxLines = 2, overflow = TextOverflow.Ellipsis, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))
                                            }
                                        }
                                        repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
                                    }
                                }
                            }
                        } else {
                        Group {
                            ids.forEach { id ->
                                val w = crawled.find { it.id == id }
                                val diskTitle = LocalStore.loadWork(id)?.work?.title
                                val title = realTitle(w?.title, diskTitle, id)
                                val summary = historyLine(id, progress[id], lang, copy.historySub)
                                val cover = w?.cover ?: LocalStore.loadWork(id)?.work?.cover
                                Row(
                                    Modifier
                                        .fillMaxWidth()
                                        .expandSource(16.dp)
                                        .pointerInput(id, selecting) {
                                            detectTapGestures(
                                                onLongPress = { onLong(id) },
                                                onTap = { if (selecting) onToggle(id) else onOpen(id) },
                                            )
                                        }
                                        .padding(horizontal = 16.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    if (selecting) {
                                        Checkbox(checked = id in selected)
                                        Spacer(Modifier.width(10.dp))
                                    }
                                    if (!cover.isNullOrBlank()) {
                                        SmartCover(cover, Modifier.width(40.dp).height(56.dp).clip(RoundedCornerShape(8.dp)))
                                        Spacer(Modifier.width(12.dp))
                                    }
                                    Column(Modifier.weight(1f)) {
                                        Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(
                                            summary,
                                            fontSize = 12.sp,
                                            color = AppTheme.colorScheme.onSurfaceVariantSummary,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                            }
                        }
                        }
                    }
                }
                item { Spacer(Modifier.height(88.dp)) }
            }
        }
        if (selecting && selected.isNotEmpty()) {
            CouiDangerFab(ShuIcons.Trash, "删除", onTrash, Modifier.align(Alignment.BottomEnd).padding(end = 20.dp, bottom = padding.calculateBottomPadding() + 16.dp))
        }
    }
}

private fun keywordHit(title: String, q: String): Boolean {
    if (q.isBlank()) return true
    return title.contains(q, ignoreCase = true)
}

private fun historyLine(id: String, p: Progress?, lang: String, fallback: String): String {
    if (p == null) return fallback
    val disk = LocalStore.loadWork(id)
    val cached = disk?.chapters?.find { it.id == p.chapterId }
    val title = cached?.title.orEmpty()
    val idx = cached?.index?.takeIf { it > 0 }
        ?: Regex("(\\d+)").find(title)?.groupValues?.getOrNull(1)?.toIntOrNull()
    val unit = when {
        title.contains("章") -> if (lang == "en") "ch." else "章"
        lang == "en" -> "ep."
        else -> "话"
    }
    val head = if (idx != null) {
        if (lang == "en") "At $unit $idx" else "看到第${idx}$unit"
    } else if (title.isNotBlank()) title else if (lang == "en") "Read" else "已阅读"
    return listOf(head, dayLabel(p.at, lang), watchClock(p.at, lang)).filter { it.isNotBlank() }.joinToString(" · ")
}

private fun watchClock(at: Long, lang: String): String {
    if (at <= 0L) return ""
    val cal = java.util.Calendar.getInstance().apply { timeInMillis = at }
    val hour24 = cal.get(java.util.Calendar.HOUR_OF_DAY)
    val minute = cal.get(java.util.Calendar.MINUTE).toString().padStart(2, '0')
    val am = hour24 < 12
    val h12 = when (val h = hour24 % 12) { 0 -> 12; else -> h }
    return if (lang == "en") {
        "$h12:$minute ${if (am) "AM" else "PM"}"
    } else {
        "${if (am) "上午" else "下午"}$h12:$minute"
    }
}

private fun dayLabel(at: Long, lang: String): String {
    if (at <= 0L) return if (lang == "en") "Earlier" else if (lang == "zh-TW") "更早" else "更早"
    val now = java.util.Calendar.getInstance()
    val day = java.util.Calendar.getInstance().apply { timeInMillis = at }
    fun same(a: java.util.Calendar, b: java.util.Calendar) =
        a.get(java.util.Calendar.YEAR) == b.get(java.util.Calendar.YEAR) &&
            a.get(java.util.Calendar.DAY_OF_YEAR) == b.get(java.util.Calendar.DAY_OF_YEAR)
    if (same(now, day)) return if (lang == "en") "Today" else if (lang == "zh-TW") "今天" else "今天"
    now.add(java.util.Calendar.DAY_OF_YEAR, -1)
    if (same(now, day)) return if (lang == "en") "Yesterday" else if (lang == "zh-TW") "昨天" else "昨天"
    val month = day.get(java.util.Calendar.MONTH) + 1
    val date = day.get(java.util.Calendar.DAY_OF_MONTH)
    return if (lang == "en") "$month/$date" else "${month}月${date}日"
}

@Composable
internal fun DiscoverPane(
    padding: PaddingValues,
    copy: Copy,
    lang: String,
    crawled: List<CrawledWork>,
    webSites: List<WebSite>,
    storeSite: String,
    online: Boolean,
    cols: Int,
    asList: Boolean = false,
    onOpen: (String) -> Unit,
    onSearch: () -> Unit,
    onPickSource: () -> Unit,
    onWeb: (String) -> Unit,
    onToggleCols: () -> Unit,
    onCrawl: (WebSite, String, Int, (Int, Boolean) -> Unit) -> Unit,
    listState: LazyListState,
    catState: androidx.compose.runtime.MutableState<String>,
    bleedBottom: Boolean = false,
) {
    val novel = storeSite == Sites.NOVEL
    val site = if (novel) null else webSites.firstOrNull { it.id == storeSite }
    var cat by catState
    var busy by remember { mutableStateOf(false) }
    var activeRequest by remember { mutableStateOf<Any?>(null) }
    var retryListing by remember { mutableIntStateOf(0) }
    val fetchedAt = remember { mutableStateMapOf<String, Long>() }
    val fetchedPages = remember { mutableStateMapOf<String, Int>() }
    val hasMoreMap = remember { mutableStateMapOf<String, Boolean>() }
    var loadedPage by remember(storeSite, cat) { mutableIntStateOf(0) }
    var hasMore by remember(storeSite, cat) { mutableStateOf(true) }
    var loadingMore by remember { mutableStateOf(false) }
    val cats = if (site == null) emptyList() else Sites.catsFor(site)
    val siteLabel = when {
        novel -> if (lang == "en") "Novels" else if (lang == "zh-TW") "小說" else "小说"
        site != null -> Sites.displayName(site)
        else -> copy.bookstore
    }
    val cards = if (site == null) emptyList() else crawled.filter { w ->
        if (w.siteId != site.id || w.cat == "搜索") return@filter false
        if (cat == "推荐" || cat == "推薦") w.cat == "推荐" || w.cat == "推薦"
        else w.cat == cat || w.listed.any { tagEq(it, cat) }
    }.distinctBy { it.id }
    val screenLive = LocalScreenLive.current
    LaunchedEffect(listState, cards, cols, asList, screenLive) {
        if (!screenLive) return@LaunchedEffect
        snapshotFlow {
            val info = listState.layoutInfo
            val first = info.visibleItemsInfo.firstOrNull()?.index ?: 0
            val last = info.visibleItemsInfo.lastOrNull()?.index ?: first
            first to last
        }.collect { (first, last) ->
            val itemsPerRow = if (asList) 1 else cols
            val from = (first * itemsPerRow).coerceAtMost(cards.size)
            val to = ((last + 3) * itemsPerRow).coerceAtMost(cards.size)
            if (from < to) Crawler.prefetchCovers(cards.subList(from, to).map { it.cover })
        }
    }
    LaunchedEffect(storeSite) {
        if (cats.isNotEmpty() && cat !in cats) cat = cats.first()
    }
    val keepPlace = remember { mutableStateOf(true) }
    LaunchedEffect(storeSite, cat) {
        if (keepPlace.value) {
            keepPlace.value = false
            return@LaunchedEffect
        }
        listState.scrollToItem(0)
    }
    LaunchedEffect(storeSite, cat, online, screenLive, retryListing) {
        if (!screenLive) return@LaunchedEffect
        val s = site ?: return@LaunchedEffect
        if (!online || cat !in cats) return@LaunchedEffect
        val key = "${s.id}:$cat"
        val requestToken = Any()
        activeRequest = requestToken
        loadingMore = false
        val age = System.currentTimeMillis() - (fetchedAt[key] ?: 0L)
        val has = cards.isNotEmpty()
        if (has && age in 1..180_000) {
            busy = false
            loadedPage = fetchedPages[key] ?: 1
            hasMore = hasMoreMap[key] ?: true
            return@LaunchedEffect
        }
        busy = !has
        onCrawl(s, cat, 1) { _, more ->
            if (activeRequest === requestToken) busy = false
            loadedPage = 1
            hasMore = more
            fetchedPages[key] = 1
            hasMoreMap[key] = more
            fetchedAt[key] = System.currentTimeMillis()
        }
    }
    LaunchedEffect(listState, cards.size, hasMore, loadingMore, busy, storeSite, cat, online, screenLive, loadedPage) {
        if (!screenLive || !online || site == null) return@LaunchedEffect
        if (!hasMore || busy || loadingMore || loadedPage < 1) return@LaunchedEffect
        snapshotFlow {
            val info = listState.layoutInfo
            val last = info.visibleItemsInfo.lastOrNull()?.index ?: 0
            val total = info.totalItemsCount
            // Include total so growing the list re-checks while still near the bottom.
            Triple(total > 0 && last >= (total - 2).coerceAtLeast(0), total, loadedPage)
        }.collect { (nearEnd, _, _) ->
            if (!nearEnd || !hasMore || busy || loadingMore || loadedPage < 1) return@collect
            val s = site ?: return@collect
            val key = "${s.id}:$cat"
            val next = loadedPage + 1
            loadingMore = true
            onCrawl(s, cat, next) { added, more ->
                loadedPage = next
                hasMore = more
                fetchedPages[key] = next
                hasMoreMap[key] = more
                loadingMore = false
            }
        }
    }
    var storeMenu by remember { mutableStateOf(false) }
    var discoverHead by remember { mutableIntStateOf(0) }
    val discoverTop = with(LocalDensity.current) {
        if (discoverHead == 0) padding.calculateTopPadding() + 96.dp else discoverHead.toDp()
    }
    val discoverBackdrop = rememberCouiBackdrop()
    Box(Modifier.fillMaxSize().then(if (bleedBottom) Modifier else Modifier.padding(bottom = padding.calculateBottomPadding()))) {
        Box(Modifier.fillMaxSize().couiBackdrop(discoverBackdrop).background(AppTheme.colorScheme.surface)) {
            when {
                novel -> EmptyState("(・ω・)ノ", if (lang == "en") "No novel source yet. Novels will come back later." else Crawler.NO_NOVEL_SOURCE, Modifier.padding(top = discoverTop))
                !online && cards.isEmpty() -> EmptyState("(´・ω・`)", copy.offline, Modifier.padding(top = discoverTop), actionText = if (lang == "en") "Retry" else "重试", onAction = { retryListing++ })
                busy && cards.isEmpty() -> EmptyState(null, copy.loading, Modifier.padding(top = discoverTop), loading = true)
                site != null && cards.isEmpty() ->
                    EmptyState("(´・ω・`)", site.lastError.ifBlank { copy.emptyCat }, Modifier.padding(top = discoverTop), actionText = if (lang == "en") "Retry" else "重试", onAction = { retryListing++ })
                asList -> LazyColumn(overscrollEffect = rememberCouiOverscrollEffect(), 
                    state = listState,
                    contentPadding = PaddingValues(top = discoverTop, bottom = if (bleedBottom) padding.calculateBottomPadding() else 0.dp),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    items(cards, key = { "${it.id}#${it.cover.hashCode()}" }) { w ->
                        DiscoverListRow(w, lang) { onOpen(w.id) }
                    }
                    if (loadingMore || (hasMore && cards.isNotEmpty())) {
                        item(key = "store-load-more") {
                            Box(Modifier.fillMaxWidth().padding(vertical = 16.dp), contentAlignment = Alignment.Center) {
                                if (loadingMore) CouiCircularProgress(Modifier.size(28.dp))
                                else Spacer(Modifier.height(28.dp))
                            }
                        }
                    } else {
                        item { Spacer(Modifier.height(24.dp)) }
                    }
                }
                else -> {
                    val rows = remember(cards, cols) { cards.chunked(cols) }
                    LazyColumn(overscrollEffect = rememberCouiOverscrollEffect(), 
                        state = listState,
                        contentPadding = PaddingValues(top = discoverTop, bottom = if (bleedBottom) padding.calculateBottomPadding() else 0.dp),
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        items(rows.size, key = { index -> rows[index].joinToString("|") { "${it.id}#${it.cover.hashCode()}" } + "@$index" }) { index ->
                            val row = rows[index]
                            Row(
                                Modifier.fillMaxWidth().padding(start = 10.dp, end = 10.dp, top = 4.dp, bottom = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                row.forEach { w ->
                                    Box(Modifier.weight(1f).expandSource(16.dp).couiClickable(press = true, list = false, shape = null) { onOpen(w.id) }) { StoreCover(w.title, w.cover) }
                                }
                                repeat(cols - row.size) { Spacer(Modifier.weight(1f)) }
                            }
                        }
                        if (loadingMore || (hasMore && cards.isNotEmpty())) {
                            item(key = "store-load-more-grid") {
                                Box(Modifier.fillMaxWidth().padding(vertical = 16.dp), contentAlignment = Alignment.Center) {
                                    if (loadingMore) CouiCircularProgress(Modifier.size(28.dp))
                                    else Spacer(Modifier.height(28.dp))
                                }
                            }
                        } else {
                            item { Spacer(Modifier.height(24.dp)) }
                        }
                    }
                }
            }
        }
        Box(
            Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .onSizeChanged { discoverHead = it.height },
        ) {
            StoreHeaderBar(
                backdrop = discoverBackdrop,
                title = copy.bookstore,
                lang = lang,
                siteLabel = siteLabel,
                cats = cats,
                selected = cat,
                showGrid = !asList && !novel,
                menuOpen = storeMenu,
                onMenu = { storeMenu = it },
                onToggleCols = onToggleCols,
                onPickSource = onPickSource,
                onWeb = site?.let { s -> { onWeb(s.url) } },
                onSearch = onSearch,
                onCat = { cat = it },
            )
        }
    }
}

/** 书城 header: floating buttons, persistent search pill, current source and its categories. */
@Composable
internal fun StoreHeaderBar(
    backdrop: CouiBackdrop?,
    title: String,
    lang: String,
    siteLabel: String,
    cats: List<String>,
    selected: String,
    showGrid: Boolean,
    menuOpen: Boolean,
    onMenu: (Boolean) -> Unit,
    onToggleCols: () -> Unit,
    onPickSource: () -> Unit,
    onWeb: (() -> Unit)?,
    onSearch: () -> Unit,
    onCat: (String) -> Unit,
) {
    FloatingTabHeader(
        backdrop = backdrop,
        title = title,
        actions = {
            IconButton(onClick = onSearch) {
                Icon(CouiIcons.Outlined.Search, contentDescription = if (lang == "en") "Search" else "搜索", tint = AppTheme.colorScheme.onSurface, modifier = Modifier.size(24.dp))
            }
            ToolbarGap()
            if (showGrid) {
                IconButton(onClick = onToggleCols) {
                    Icon(CouiIcons.Outlined.LayoutSpliced, contentDescription = "网格", tint = AppTheme.colorScheme.onSurface, modifier = Modifier.size(24.dp))
                }
                ToolbarGap()
            }
            CornerMenu(
                expanded = menuOpen,
                onExpandedChange = onMenu,
                actions = listOfNotNull(
                    MenuAction(if (lang == "en") "Switch source" else if (lang == "zh-TW") "切換書源" else "切换书源", ShuIcons.Swap) { onPickSource() },
                    onWeb?.let { open -> MenuAction(if (lang == "en") "Open in browser" else if (lang == "zh-TW") "在瀏覽器開啟" else "在浏览器打开", CouiIcons.Outlined.CloudLink) { open() } },
                ),
            )
        },
        below = {
            val label: @Composable () -> Unit = {
                Text(
                    siteLabel,
                    color = AppTheme.colorScheme.primary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.widthIn(max = 148.dp).expandSource(8.dp).couiClickable(onClick = onPickSource).padding(horizontal = 8.dp, vertical = 6.dp),
                )
            }
            // 书源名放进分类标签行的前置位（ChipTabRow 的 leadingAction），两者同处一行、互不覆盖。
            if (cats.isNotEmpty()) CouiTabs(
                items = cats.map { it to Sites.catLabel(lang, it) },
                selected = if (selected in cats) selected else cats.first(),
                onSelect = onCat,
                modifier = Modifier.padding(bottom = 2.dp),
                leading = label,
            ) else Box(Modifier.fillMaxWidth().heightIn(min = 36.dp).padding(start = 8.dp, bottom = 6.dp), contentAlignment = Alignment.CenterStart) { label() }
        },
    )
}

/**
 * 切换书源. A full page with its own Scaffold so the COUI top bar always has a backdrop.
 * (The old picker drew SubTopBar inside the tab content, outside any Scaffold topBar slot:
 * COUI TopAppBar then hit checkNotNull(LocalCouiBackdrop) and crashed the app.)
 */
@Composable
internal fun SourcePickPane(
    lang: String,
    selected: String,
    onPick: (String) -> Unit,
    onBack: () -> Unit,
    adultEnabled: Boolean = false,
    onAdultToggle: (Boolean) -> Unit = {},
) {
    val title = if (lang == "en") "Switch source" else if (lang == "zh-TW") "切換書源" else "切换书源"
    Scaffold(topBar = { SubTopBar(title, onBack, BarTitle.End) }) { pad ->
        LazyColumn(overscrollEffect = rememberCouiOverscrollEffect(), contentPadding = pad, modifier = Modifier.fillMaxSize()) {
            item {
                Group(title = if (lang == "en") "Manga" else if (lang == "zh-TW") "漫畫" else "漫画") {
                    RadioButtonPreference(
                        title = Sites.copySite.name,
                        selected = selected == Sites.COPY,
                        onClick = { onPick(Sites.COPY) },
                    )
                }
            }
            item {
                Group(title = if (lang == "en") "Adult (18+)" else if (lang == "zh-TW") "成人內容（18+）" else "成人内容（18+）") {
                    SwitchPreference(
                        checked = adultEnabled,
                        onCheckedChange = onAdultToggle,
                        title = if (lang == "en") "Adult sources" else if (lang == "zh-TW") "成人書源" else "成人书源",
                        summary = if (lang == "en") "Off by default. When on, JM and IKAN can be picked below."
                            else if (lang == "zh-TW") "預設關閉；開啟後才能在下方切換禁漫天堂、愛看韓漫。"
                            else "默认关闭；开启后才能在下方切换禁漫天堂、爱看韩漫。",
                    )
                    if (adultEnabled) {
                        RadioButtonPreference(
                            title = Sites.jmSite.name,
                            summary = if (lang == "en") "Adult" else "成人",
                            selected = selected == Sites.JM,
                            onClick = { onPick(Sites.JM) },
                        )
                        RadioButtonPreference(
                            title = Sites.ikanSite.name,
                            summary = if (lang == "en") "Adult" else "成人",
                            selected = selected == Sites.IKAN,
                            onClick = { onPick(Sites.IKAN) },
                        )
                    }
                }
            }
            item {
                Group(title = if (lang == "en") "Novels" else if (lang == "zh-TW") "小說" else "小说") {
                    RadioButtonPreference(
                        title = if (lang == "en") "Novels" else if (lang == "zh-TW") "小說" else "小说",
                        summary = if (lang == "en") "No novel source yet" else if (lang == "zh-TW") "暫無小說書源，後續再接入" else "暂无小说书源，后续再接入",
                        selected = selected == Sites.NOVEL,
                        onClick = { onPick(Sites.NOVEL) },
                    )
                }
            }
            item { Spacer(Modifier.height(28.dp)) }
        }
    }
}

private fun normTag(s: String): String = s.trim().lowercase()
    .replace("韓", "韩")
    .replace("單", "单")
    .replace("連", "连")
    .replace("結", "结")
    .replace("載", "载")

private fun tagEq(a: String, b: String) = normTag(a) == normTag(b)

internal fun mergeListed(prev: CrawledWork, item: CrawledWork, category: String): CrawledWork {
    val tags = LinkedHashSet<String>()
    prev.tags.forEach { if (it.isNotBlank()) tags.add(it) }
    item.tags.forEach { if (it.isNotBlank()) tags.add(it) }
    val listed = LinkedHashSet<String>()
    prev.listed.forEach { if (it.isNotBlank()) listed.add(it) }
    item.listed.forEach { if (it.isNotBlank()) listed.add(it) }
    val rec = category == "推荐" || category == "推薦" ||
        prev.cat == "推荐" || prev.cat == "推薦" ||
        item.cat == "推荐" || item.cat == "推薦"
    val cat = when {
        rec -> "推荐"
        category == "全部" && prev.cat.isNotBlank() && prev.cat != "全部" -> prev.cat
        item.cat.isNotBlank() -> item.cat
        else -> prev.cat
    }
    return prev.copy(
        title = realTitle(item.title, prev.title),
        // Keep a cover already shown in the store; loading more must not swap it.
        cover = prev.cover.ifBlank { item.cover },
        href = item.href.ifBlank { prev.href },
        author = item.author.ifBlank { prev.author },
        genres = if (item.genres.isNotBlank() && item.genres != "其他") item.genres else prev.genres,
        cat = cat,
        tags = tags.toList(),
        listed = listed.toList(),
        description = item.description.ifBlank { prev.description },
        described = prev.described || item.described,
    )
}

private fun serialMark(w: CrawledWork): String {
    val blob = w.tags.joinToString(" ") + " " + w.genres
    return when {
        blob.contains("完结") || blob.contains("完結") -> "完结"
        blob.contains("连载") || blob.contains("連載") -> "连载"
        else -> ""
    }
}

/** Stable serial key -> UI label for the active language. */
private fun serialLabelOf(lang: String, key: String): String = when (key) {
    "完结" -> Sites.catLabel(lang, "完结")
    "连载" -> Sites.catLabel(lang, "连载")
    "连载中" -> when (lang) {
        "en" -> "Ongoing"
        "zh-TW" -> "連載中"
        else -> "连载中"
    }
    else -> key
}

@Composable
private fun DiscoverListRow(w: CrawledWork, lang: String, onOpen: () -> Unit) {
    val serial = serialLabelOf(lang, serialMark(w))
    val genre = w.genres.takeIf { it.isNotBlank() && it != "其他" }.orEmpty()
    val meta = listOf(serial, genre).filter { it.isNotBlank() }.distinct().joinToString(" · ")
    Card(
        Modifier.padding(horizontal = 8.dp, vertical = 4.dp).fillMaxWidth(),
        onClick = onOpen,
    ) {
        Row(Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.width(64.dp).height(86.dp).clip(RoundedCornerShape(8.dp)).background(AppTheme.colorScheme.onSurface.copy(alpha = 0.06f))) {
                SmartCover(w.cover, Modifier.fillMaxSize(), plate = true, fallbackTitle = w.title)
            }
            Column(Modifier.padding(start = 12.dp).weight(1f)) {
                Text(
                    w.title,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    fontWeight = FontWeight.Medium,
                )
                if (w.author.isNotBlank()) {
                    Text(
                        w.author,
                        fontSize = 12.sp,
                        color = AppTheme.colorScheme.onSurfaceVariantSummary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (meta.isNotBlank()) {
                    Text(
                        meta,
                        fontSize = 12.sp,
                        color = AppTheme.colorScheme.onSurfaceVariantSummary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun NovelCoverPlate(title: String, modifier: Modifier = Modifier) {
    Box(modifier.background(AppTheme.colorScheme.surface),contentAlignment=Alignment.BottomStart) {
        Text(
            title,
            modifier=Modifier.fillMaxWidth().background(Color(0xCC000000)).padding(8.dp),
            color=Color.White,
            fontSize=13.sp,
            maxLines=1,
            overflow=TextOverflow.Ellipsis,
        )
    }
}

@Composable
internal fun StoreCover(title: String, cover: String) {
    val shape = CouiShape(16.dp, 3f)
    Column(Modifier.fillMaxWidth()) {
        Box(
            Modifier
                .fillMaxWidth()
                .aspectRatio(3f / 4f)
                .clip(shape)
                .background(CouiTheme.colorScheme.onSurface.copy(alpha = 0.05f))
                .border(0.5.dp, CouiTheme.colorScheme.outlineVariant, shape),
        ) {
            SmartCover(cover, Modifier.matchParentSize(), plate = true)
        }
        CouiText(
            text = title,
            kind = CouiTextKind.PreferenceValue,
            color = CouiTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Start,
            modifier = Modifier.fillMaxWidth().padding(start = 2.dp, end = 2.dp, top = 6.dp),
        )
    }
}

@Composable
private fun SearchPane(
    copy: Copy,
    query: String,
    onQuery: (String) -> Unit,
    crawled: List<CrawledWork>,
    webSites: List<WebSite>,
    onBack: () -> Unit,
    onOpen: (String) -> Unit,
    onHits: (List<CrawledWork>) -> Unit = {},
) {
    val sites = webSites.filter { it.enabled }
    val q = query.trim()
    var live by remember { mutableStateOf<List<CrawledWork>>(emptyList()) }
    var searching by remember { mutableStateOf(false) }
    var retrySearch by remember { mutableIntStateOf(0) }
    val listState = rememberLazyListState()
    val screenLive = LocalScreenLive.current
    val queryNow = rememberUpdatedState(query)
    LaunchedEffect(q, sites.map { it.id }, screenLive, retrySearch) {
        if (!screenLive) return@LaunchedEffect
        if (q.length < 1 || sites.isEmpty()) {
            live = emptyList()
            searching = false
            return@LaunchedEffect
        }
        searching = true
        delay(350)
        val result = kotlinx.coroutines.runInterruptible(Dispatchers.IO) {
            runCatching { Crawler.search(q, sites) }.getOrElse {
                AppLog.add("search", it.message ?: "search fail")
                emptyList()
            }
        }
        if (queryNow.value.trim() == q) {
            live = result
            searching = false
        }
    }
    LaunchedEffect(live) {
        if (!screenLive) return@LaunchedEffect
        if (live.isNotEmpty()) onHits(live)
    }
    val remote = remember(q, live, crawled, sites.map { it.id }) {
        if (q.isEmpty() || sites.isEmpty()) emptyList()
        else {
            val siteIds = sites.map { it.id }.toSet()
            val local = crawled.filter { it.siteId in siteIds && keywordHit(it.title, q) }
            val merged = LinkedHashMap<String, CrawledWork>()
            for (item in local + live.filter { it.siteId in siteIds || it.siteId.isBlank() }) {
                val prev = merged[item.id]
                merged[item.id] = when {
                    prev == null -> item
                    prev.cover.isBlank() && item.cover.isNotBlank() -> prev.copy(cover = item.cover, author = prev.author.ifBlank { item.author })
                    else -> prev
                }
            }
            merged.values.toList()
        }
    }
    SearchPage(
        query = query,
        onQuery = onQuery,
        hint = if (copy.search == "Search") "Search titles or keywords" else "搜索书名或关键词",
        cancel = copy.cancel,
        onCancel = onBack,
    ) { pad ->
    Column(Modifier.fillMaxSize().padding(pad)) {
        when {
                q.isEmpty() -> Unit
                searching && remote.isEmpty() -> EmptyState(null, copy.loading, Modifier.fillMaxWidth().weight(1f), loading = true)
                remote.isEmpty() -> EmptyState("(´・ω・`)", copy.emptyCat, Modifier.fillMaxWidth().weight(1f))
                else -> {
                    if (searching) CouiLinearProgress(null, Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp))
                    SmallTitle("${copy.search} · ${remote.size}")
                    LazyColumn(overscrollEffect = rememberCouiOverscrollEffect(), state = listState, modifier = Modifier.fillMaxWidth().weight(1f)) {
                        items(remote.chunked(2)) { row ->
                            Row(
                                Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                row.forEach { m ->
                                    Column(Modifier.weight(1f).expandSource(8.dp).couiClickable { onOpen(m.id) }) {
                                        SmartCover(
                                            m.cover,
                                            Modifier.fillMaxWidth().aspectRatio(3f / 4f).clip(RoundedCornerShape(8.dp)),
                                            fallbackTitle = m.title,
                                        )
                                        Text(
                                            realTitle(m.title),
                                            modifier = Modifier.padding(top = 6.dp, start = 2.dp, end = 2.dp),
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                            fontSize = 13.sp,
                                        )
                                    }
                                }
                                if (row.size == 1) Spacer(Modifier.weight(1f))
                            }
                        }
                        item { Spacer(Modifier.height(24.dp)) }
                    }
                }
            }
        }
    }
    }

@Composable
private fun MineStat(value: String, label: String, ink: Color = Color.Unspecified, onClick: (() -> Unit)? = null) {
    val num = if (ink == Color.Unspecified) AppTheme.colorScheme.onSurface else ink
    val sub = if (ink == Color.Unspecified) AppTheme.colorScheme.onSurfaceVariantSummary else ink.copy(alpha = 0.72f)
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = if (onClick == null) Modifier else Modifier.expandSource(12.dp).couiClickable(onClick = onClick),
    ) {
        Text(value, fontSize = 22.sp, fontWeight = FontWeight.Medium, color = num)
        Text(label, fontSize = 12.sp, color = sub)
    }
}

@Composable
internal fun MinePane(
    padding: PaddingValues,
    copy: Copy,
    lang: String,
    lib: Int,
    fav: Int,
    hist: Int,
    langLabel: String,
    onTheme: () -> Unit,
    onReading: () -> Unit,
    readingLabel: String,
    readingSum: String,
    onLanguage: () -> Unit,
    onFolders: () -> Unit,
    onShelf: () -> Unit,
    onHistory: () -> Unit,
    onIntro: () -> Unit,
    onFeedback: () -> Unit,
    onStorage: () -> Unit,
    onBackup: () -> Unit,
    onMore: () -> Unit,
    listState: LazyListState,
    banner: String,
) {
    var q by remember { mutableStateOf("") }
    var searching by remember { mutableStateOf(false) }
    BackHandler(enabled = searching) { searching = false; q = "" }
    val mineBackdrop = rememberCouiBackdrop()
    val hint = if (lang == "en") "Search settings" else if (lang == "zh-TW") "搜尋功能項" else "搜索功能项"
    data class MineRow(val title: String, val summary: String, val onClick: () -> Unit)
    val groups = listOf(
        listOf(
            MineRow(
                when (lang) { "en" -> "More settings"; "zh-TW" -> "更多設定"; else -> "更多设置" },
                when (lang) { "en" -> "Back, incognito and privacy"; "zh-TW" -> "返回、隱身與隱私"; else -> "返回、隐身与隐私" },
                onMore,
            ),
        ),
        listOf(
            MineRow(copy.themeSettings, copy.themeSettingsSum, onTheme),
            MineRow(readingLabel, readingSum, onReading),
            MineRow(copy.language, langLabel, onLanguage),
            MineRow(when (lang) { "en" -> "Favorites"; "zh-TW" -> "收藏"; else -> "收藏" }, "", onFolders),
        ),
        listOf(
            MineRow(copy.backup, copy.backupSum, onBackup),
            MineRow(
                when (lang) { "en" -> "Storage"; "zh-TW" -> "儲存空間"; else -> "存储空间" },
                when (lang) { "en" -> "Cache, downloads and folders"; "zh-TW" -> "緩存、下載與目錄"; else -> "缓存、下载与目录" },
                onStorage,
            ),
        ),
        listOf(
            MineRow(copy.intro, "", onIntro),
            MineRow(copy.feedback, copy.feedbackSum, onFeedback),
        ),
    )
    val query = q.trim()
    val shown = if (query.isBlank()) groups else groups.map { rows ->
        rows.filter { it.title.contains(query, ignoreCase = true) || it.summary.contains(query, ignoreCase = true) }
    }.filter { it.isNotEmpty() }
    var headPx by remember { mutableIntStateOf(0) }
    val density = LocalDensity.current
    val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val headDp = if (headPx == 0) statusTop + 60.dp else with(density) { headPx.toDp() }
    val bottom = padding.calculateBottomPadding()
    Box(Modifier.fillMaxSize()) {
        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(top = headDp, bottom = bottom + 24.dp),
            modifier = Modifier.fillMaxSize().then(if (useFloatingChrome) Modifier.couiBackdrop(mineBackdrop) else Modifier).background(AppTheme.colorScheme.surface),
            overscrollEffect = rememberCouiOverscrollEffect(),
        ) {
                if (query.isBlank()) {
                    item {
                        val ink = Color(0xFF1C1C1E)
                        Card(
                            Modifier.padding(horizontal = 12.dp, vertical = 10.dp).fillMaxWidth(),
                        ) {
                            Box(Modifier.fillMaxWidth().height(196.dp).clip(RoundedCornerShape(18.dp))) {
                                if (banner.isNotBlank() && File(banner).exists()) {
                                    SmartCover(banner, Modifier.fillMaxSize())
                                } else {
                                    Image(
                                        painter = painterResource(R.drawable.mine_snow),
                                        contentDescription = null,
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop,
                                    )
                                }
                                Column(
                                    Modifier.align(Alignment.Center).offset(y = (-16).dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    Text("书漫屿", fontSize = 28.sp, fontWeight = FontWeight.Medium, color = ink)
                                    Text("ShuManYu", fontSize = 14.sp, color = ink.copy(alpha = 0.75f))
                                }
                                Row(
                                    Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(bottom = 14.dp),
                                    horizontalArrangement = Arrangement.SpaceEvenly,
                                ) {
                                    MineStat("$lib", copy.shelf, ink, onShelf)
                                    MineStat("$fav", copy.favOnly, ink, onFolders)
                                    MineStat("$hist", copy.history, ink, onHistory)
                                }
                            }
                        }
                    }
                }
                shown.forEach { rows ->
                    item {
                        Group {
                            rows.forEach { row ->
                                if (row.summary.isBlank()) ArrowPreference(row.title, onClick = row.onClick)
                                else ArrowPreference(row.title, summary = row.summary, onClick = row.onClick)
                            }
                        }
                    }
                }
            }
        val head: @Composable () -> Unit = {
            Column(Modifier.fillMaxWidth().onSizeChanged { headPx = it.height }) {
                Spacer(Modifier.height(statusTop))
                CouiSearchField(
                    query = q,
                    onQuery = { q = it },
                    hint = hint,
                    expanded = searching,
                    onExpandedChange = { searching = it; if (!it) q = "" },
                    cancel = copy.cancel,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                )
            }
        }
        if (useFloatingChrome) TopAppBarSurface(modifier = Modifier.align(Alignment.TopCenter).fillMaxWidth(), backdrop = mineBackdrop) { head() }
        else Box(Modifier.align(Alignment.TopCenter).fillMaxWidth().background(AppTheme.colorScheme.surface)) { head() }
    }
}

@Composable
private fun RemotePane(
    id: String,
    copy: Copy,
    crawled: MutableList<CrawledWork>,
    webSites: List<WebSite>,
    inLib: Boolean,
    online: Boolean,
    resume: Progress?,
    readKeys: Set<String>,
    onBack: () -> Unit,
    onLib: () -> Unit,
    onReadChapter: (String, Int) -> Unit,
    onWeb: (String, String) -> Unit,
    foldersOn: Boolean,
    isFavorite: Boolean,
    onFolder: () -> Unit,
) {
    val listed = crawled.find { it.id == id }
    val diskWork = LocalStore.loadWork(id)?.work
    val title0 = realTitle(listed?.title, diskWork?.title)
    val mergedDesc = listed?.description?.takeIf { it.isNotBlank() } ?: diskWork?.description.orEmpty()
    val work0 = (listed ?: diskWork)?.copy(
        title = title0.ifBlank { listed?.title ?: diskWork?.title ?: id },
        description = mergedDesc,
        described = (diskWork?.described == true) || mergedDesc.isNotBlank(),
    )
    var work by remember(id) { mutableStateOf(work0) }
    var chapters by remember { mutableStateOf(repairChapters(LocalStore.loadWork(id)?.chapters ?: emptyList())) }
    var tags by remember { mutableStateOf(seedTags(work0)) }
    var loading by remember { mutableStateOf(false) }
    var pulling by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("") }
    var dlText by remember(id) { mutableStateOf("") }
    val context = LocalContext.current
    val lang = resolveLang(Prefs(context).lang, LocalConfiguration.current)
    fun persist(w: CrawledWork, list: List<CachedChapter>) {
        val fixed = repairChapters(list)
        LocalStore.saveWork(CachedWork(w, fixed, System.currentTimeMillis()))
        chapters = fixed
        work = w
        val i = crawled.indexOfFirst { it.id == w.id }
        if (i >= 0) crawled[i] = w else crawled.add(w)
    }
    fun applyStore(fromPull: Boolean, bump: ChapterBump?) {
        val cached = LocalStore.loadWork(id)
        if (cached != null) {
            val better = realTitle(cached.work.title, listed?.title, work?.title)
            val w = cached.work.copy(title = better.ifBlank { cached.work.title })
            persist(w, cached.chapters)
            if (w.tags.isNotEmpty()) tags = w.tags
        }
        if (!fromPull) {
            status = if (cached == null) copy.emptyCat else ""
            return
        }
        if (bump != null && bump.added > 0) {
            status = copy.newChapters
        } else {
            status = copy.noNewChapters
        }
    }
    val screenLive = LocalScreenLive.current
    LaunchedEffect(id, online) {
        val disk = LocalStore.loadWork(id)
        if (disk != null) {
            val fixedChapters = repairChapters(disk.chapters)
            chapters = fixedChapters
            if (fixedChapters.size != disk.chapters.size || fixedChapters.zip(disk.chapters).any { (a, b) -> a.id != b.id }) {
                LocalStore.saveWork(disk.copy(chapters = fixedChapters))
            }
            val better = realTitle(listed?.title, work?.title, disk.work.title)
            val fixed = disk.work.copy(title = better.ifBlank { disk.work.title })
            if (fixed.title != disk.work.title) persist(fixed, disk.chapters) else {
                work = fixed
                if (fixed.tags.isNotEmpty()) tags = fixed.tags
            }
        }
        if (!screenLive) return@LaunchedEffect
        val href = work?.href ?: listed?.href ?: return@LaunchedEffect
        if (!online) {
            if (chapters.isEmpty()) status = copy.offline
            return@LaunchedEffect
        }
        val titleOk = !isIdTitle(work?.title)
        val descOk = !work?.description.isNullOrBlank() || disk?.work?.described == true
        if (disk != null && disk.chapters.isNotEmpty() && disk.work.tags.isNotEmpty() && titleOk && descOk) {
            status = ""
            return@LaunchedEffect
        }
        loading = true
        status = copy.loading
        val seed = listed ?: work
        Thread {
            Updates.refresh(id, href, seed)
            Handler(Looper.getMainLooper()).post {
                loading = false
                applyStore(fromPull = false, bump = null)
            }
        }.start()
    }
    val site = webSites.find { it.id == work?.siteId }
    val serialLabel = serialLabelOf(
        lang,
        when {
            tags.any { it.contains("完") } || work?.cat == "完结" || work?.cat == "完結" -> "完结"
            tags.any { it.contains("连") || it.contains("連") } || work?.cat == "连载" || work?.cat == "連載" -> "连载中"
            else -> ""
        },
    )
    val sourceLabel = site?.let { Sites.displayName(it) } ?: "在线源"
    val metaLine = if (serialLabel.isBlank()) sourceLabel else "○  $serialLabel · $sourceLabel"
    val extraTags = tags.filter { t ->
        val x = t.trim()
        x != "连载" && x != "連載" && x != "完结" && x != "完結" && x != "连载中"
    }
    var descOpen by remember(id) { mutableStateOf(false) }
    var coverOpen by remember(id) { mutableStateOf(false) }
    val synopsis = work?.description.orEmpty()
    BackHandler(enabled = coverOpen) { coverOpen = false }
    Box(Modifier.fillMaxSize()) {
    Scaffold(
        topBar = {
            SmallTopAppBar(
                title = "",
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(CouiIcons.Outlined.Back, contentDescription = "返回") }
                },
                actions = {
                    IconButton(onClick = {
                        val w = work
                        if (w == null || chapters.isEmpty()) {
                            CouiToast.show(if (chapters.isEmpty()) "还没有目录" else "还在加载")
                        } else if (Downloader.running) {
                            CouiToast.show("正在下载")
                        } else {
                            CouiToast.show("开始下载")
                            Downloader.start(
                                context = context,
                                id = w.id,
                                title = w.title.ifBlank { title0 },
                                chapters = chapters,
                                onStep = { done, total -> dlText = "下载 $done/$total" },
                                onDone = { err ->
                                    dlText = if (err == null) "已下载" else err
                                    CouiToast.show(if (err == null) "下载完成" else err)
                                },
                            )
                        }
                    }) {
                        Icon(ShuIcons.Download, contentDescription = "下载")
                    }
                    val url = site?.url.orEmpty()
                    if (url.isNotBlank()) {
                        IconButton(onClick = { onWeb(url, site?.let { Sites.displayName(it) } ?: url) }) {
                            Icon(ShuIcons.Globe, contentDescription = "网站")
                        }
                    }
                },
            )
        },
    ) { padding ->
        PullRefreshBox(
            refreshing = pulling,
            onRefresh = {
                val href = work?.href
                if (!online) {
                    CouiToast.show(copy.offline)
                } else if (!href.isNullOrBlank()) {
                    run {
                    pulling = true
                    CouiToast.hold("更新中...")
                    Notify.live(context, 0, 1, work?.title.orEmpty())
                    Thread {
                        val bump = Updates.refresh(id, href, listed ?: work)
                        Handler(Looper.getMainLooper()).post {
                            pulling = false
                            applyStore(fromPull = true, bump = bump)
                            Notify.liveClear(context)
                            if (bump != null && bump.added > 0) {
                                CouiToast.show("有章节更新快去通知栏看看是哪一本！")
                                Notify.chapter(context, bump.title, bump.index, bump.chapterTitle)
                            } else {
                                CouiToast.show("没有章节更新诶😩")
                            }
                        }
                    }.start()
                    }
                }
            },
            modifier = Modifier.fillMaxSize().padding(padding),
        ) {
        val chapterList = rememberLazyListState()
        LazyColumn(overscrollEffect = rememberCouiOverscrollEffect(), state = chapterList, modifier = Modifier.fillMaxSize()) {
            item {
                Column(Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        SmartCover(
                            work?.cover.orEmpty(),
                            Modifier
                                .width(118.dp)
                                .height(168.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .couiClickable(enabled = !work?.cover.isNullOrBlank()) { coverOpen = true },
                            fallbackTitle = work?.title?.takeIf { !isIdTitle(it) } ?: title0,
                        )
                        Column(Modifier.weight(1f).padding(top = 4.dp)) {
                            Text(work?.title?.takeIf { !isIdTitle(it) } ?: title0.ifBlank { work?.title ?: id }, style = AppTheme.textStyles.title2, maxLines = 3)
                            Spacer(Modifier.height(6.dp))
                            if (!work?.author.isNullOrBlank()) {
                                Text(work?.author.orEmpty(), fontSize = 14.sp, color = AppTheme.colorScheme.onSurfaceVariantSummary)
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                metaLine,
                                fontSize = 13.sp,
                                color = AppTheme.colorScheme.onSurfaceVariantSummary,
                            )
                            if (status.isNotBlank()) {
                                Spacer(Modifier.height(8.dp))
                                Text(status, color = AppTheme.colorScheme.primary, fontSize = 13.sp)
                            }
                            if (dlText.isNotBlank()) {
                                Spacer(Modifier.height(8.dp))
                                Text(dlText, color = AppTheme.colorScheme.primary, fontSize = 13.sp)
                            }
                        }
                    }
                    if (extraTags.isNotEmpty()) {
                        Spacer(Modifier.height(12.dp))
                        TagRow(extraTags)
                    }
                    if (synopsis.isNotBlank()) {
                        Spacer(Modifier.height(12.dp))
                        Text(
                            synopsis,
                            fontSize = 14.sp,
                            lineHeight = 22.sp,
                            color = AppTheme.colorScheme.onSurfaceVariantSummary,
                            maxLines = if (descOpen) Int.MAX_VALUE else 4,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.fillMaxWidth().couiClickable { descOpen = !descOpen },
                        )
                        Text(
                            if (descOpen) "∧" else "∨",
                            modifier = Modifier.fillMaxWidth().couiClickable { descOpen = !descOpen },
                            textAlign = TextAlign.Center,
                            color = AppTheme.colorScheme.onSurfaceVariantSummary,
                            fontSize = 16.sp,
                        )
                    }
                    Spacer(Modifier.height(16.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        CouiButton(if (inLib) copy.inShelf else copy.addShelf, onLib, Modifier.weight(1f))
                        if (foldersOn) {
                            val novel = work?.let { Sites.isNovelSite(it.siteId) } == true
                            CouiButton(
                                if(copy.addShelf=="Add to shelf") { if(isFavorite) "Saved" else if(novel) "Save novel" else "Save comic" } else if(isFavorite) { if(novel) "已收藏小说" else "已收藏漫画" } else { if(novel) "收藏小说" else "收藏漫画" },
                                onFolder,
                                Modifier.weight(1f),
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    CouiButton(
                        copy.startRead,
                        onClick = {
                            val savedId = resume?.chapterId
                            val target = chapters.find { it.id == savedId } ?: chapters.firstOrNull()
                            if (target != null) {
                                val page = if (target.id == savedId) (resume?.page ?: 0) else 0
                                onReadChapter(target.id, page)
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        kind = CouiButtonKind.Primary,
                        enabled = chapters.isNotEmpty(),
                    )
                }
            }
            if (chapters.isNotEmpty()) {
                val ordered = chapters.sortedBy { it.index }
                item { SmallTitle("${copy.catalogTitle} · ${ordered.size}") }
                items(ordered, key = { it.href.ifBlank { it.id } }) { c ->
                    val savedPage = resume?.takeIf { it.chapterId == c.id && it.page >= 0 }?.page
                    val seen = "$id:${c.id}" in readKeys || resume?.chapterId == c.id
                    val chapterId = c.id
                    val openPage = savedPage ?: 0
                    Card(
                        modifier = Modifier
                            .padding(horizontal = 12.dp, vertical = 2.dp)
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp)),
                    ) {
                        Row(
                            Modifier.fillMaxWidth().heightIn(min = 52.dp).padding(start = 16.dp, end = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                Modifier
                                    .weight(1f)
                                    .couiClickable(enabled = !chapterList.isScrollInProgress) {
                                        onReadChapter(chapterId, openPage)
                                    }
                                    .padding(vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    c.title,
                                    modifier = Modifier.weight(1f),
                                    fontSize = 16.sp,
                                    color = if (seen) Color(0xFF9A9A9E) else AppTheme.colorScheme.onSurface,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                if (savedPage != null) {
                                    Text(
                                        "第${savedPage + 1}页",
                                        modifier = Modifier.padding(start = 8.dp),
                                        fontSize = 13.sp,
                                        color = AppTheme.colorScheme.onSurfaceVariantSummary,
                                        maxLines = 1,
                                    )
                                }
                            }
                            Box(
                                Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .couiClickable(enabled = !chapterList.isScrollInProgress) {
                                        val w = work ?: return@couiClickable
                                        if (Downloader.running) {
                                            CouiToast.show("正在下载")
                                            return@couiClickable
                                        }
                                        CouiToast.show("开始下载")
                                        Downloader.start(
                                            context = context,
                                            id = w.id,
                                            title = w.title.ifBlank { title0 },
                                            chapters = listOf(c),
                                            onStep = { _, _ -> },
                                            onDone = { err ->
                                                CouiToast.show(if (err == null) "下载完成" else err)
                                            },
                                        )
                                    },
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(ShuIcons.Download, contentDescription = "下载", modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                }
            } else if (loading) {
                item { Text(copy.loading, Modifier.padding(16.dp), color = AppTheme.colorScheme.onSurfaceVariantSummary) }
            }
            item { Spacer(Modifier.height(24.dp)) }
        }
        }
    }
    if (coverOpen) {
        Box(
            Modifier
                .fillMaxSize()
                .background(Color.Black)
                // 全屏背景点按关闭：不需要按压反馈。
                .clickable(interactionSource = null, indication = null) { coverOpen = false },
            contentAlignment = Alignment.Center,
        ) {
            SmartCover(
                work?.cover.orEmpty(),
                Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit,
            )
        }
    }
    }
}

private fun seedTags(work: CrawledWork?): List<String> {
    if (work == null) return emptyList()
    if (work.tags.isNotEmpty()) return work.tags
    val cat = work.cat
    if (cat == "连载" || cat == "連載") return listOf("连载")
    if (cat == "完结" || cat == "完結") return listOf("完结")
    return emptyList()
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TagRow(tags: List<String>) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        tags.take(12).forEach { tag ->
            Box(
                Modifier
                    .clip(RoundedCornerShape(50))
                    .background(AppTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                    .padding(horizontal = 12.dp, vertical = 6.dp),
            ) {
                Text(tag, fontSize = 13.sp)
            }
        }
    }
}

private fun isNovelWork(workId: String, crawled: List<CrawledWork>): Boolean {
    val siteId = crawled.find { it.id == workId }?.siteId ?: LocalStore.loadWork(workId)?.work?.siteId ?: return false
    return Sites.isNovelSite(siteId)
}

@Composable
private fun ReadDispatch(
    workId: String,
    chapterId: String,
    startPage: Int,
    crawled: List<CrawledWork>,
    copy: Copy,
    prefs: Prefs,
    bookmarked: Boolean,
    onBookmark: () -> Unit,
    onClose: () -> Unit,
    onChapter: (String) -> Unit,
    onProgress: (String, Int) -> Unit,
    onCoverSaved: (String) -> Unit,
    onFolder: () -> Unit,
) {
    val novel = remember(workId) { isNovelWork(workId, crawled) }
    if (novel) {
        NovelReaderPane(
            workId = workId,
            chapterId = chapterId,
            startPage = startPage,
            copy = copy,
            prefs = prefs,
            onClose = onClose,
            onChapter = onChapter,
            onProgress = onProgress,
            onFolder = onFolder,
        )
    } else {
        RemoteReaderPane(
            workId = workId,
            chapterId = chapterId,
            startPage = startPage,
            copy = copy,
            prefs = prefs,
            bookmarked = bookmarked,
            onBookmark = onBookmark,
            onClose = onClose,
            onChapter = onChapter,
            onProgress = onProgress,
            onCoverSaved = onCoverSaved,
        )
    }
}

@Composable
private fun NovelReaderPane(
    workId: String,
    chapterId: String,
    startPage: Int,
    copy: Copy,
    prefs: Prefs,
    onClose: () -> Unit,
    onChapter: (String) -> Unit,
    onProgress: (String, Int) -> Unit,
    onFolder: () -> Unit,
) {
    val context = LocalContext.current
    val cached = remember(workId) { LocalStore.loadWork(workId) }
    val chapters = remember(workId) { cached?.chapters.orEmpty().sortedBy { it.index } }
    val chapter = chapters.find { it.id == chapterId } ?: chapters.firstOrNull()
    var text by remember(chapterId) { mutableStateOf("") }
    var loading by remember(chapterId) { mutableStateOf(true) }
    var err by remember(chapterId) { mutableStateOf("") }
    var fontSp by remember { mutableIntStateOf(prefs.novelFont) }
    var night by remember { mutableStateOf(prefs.novelNight) }
    var turn by remember { mutableStateOf(prefs.novelTurn) }
    var gap by remember { mutableFloatStateOf(prefs.novelGap) }
    var eye by remember { mutableStateOf(prefs.novelEye) }
    var tone by remember { mutableStateOf(prefs.novelTone) }
    var chrome by remember { mutableStateOf(false) }
    var catalog by remember { mutableStateOf(false) }
    var settings by remember { mutableStateOf(false) }
    var bright by remember { mutableFloatStateOf(1f) }
    val scroll = remember(workId, chapterId) { ScrollState(0) }
    var retry by remember(workId,chapterId) { mutableIntStateOf(0) }
    var restored by remember(chapterId) { mutableStateOf(false) }
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    var box by remember { mutableStateOf(IntSize.Zero) }
    val dark = night || tone == "ink" || tone == "black" || tone == "night"
    val bg = when {
        night || tone == "night" -> Color(0xFF1C1C1C)
        tone == "black" || tone == "ink" -> Color(0xFF111111)
        tone == "white" -> Color(0xFFF7F7F7)
        tone == "green" -> Color(0xFFDCE8D4)
        tone == "blue" -> Color(0xFFD5E3F0)
        else -> Color(0xFFEFE6C8)
    }
    val fg = if (dark) Color(0xFFD8D8D8) else Color(0xFF1A1A1A)
    val muted = fg.copy(alpha = 0.55f)
    val bar = if (dark) Color(0xFF242424) else Color(0xFFF6F1E4)
    val accent = Color(0xFFE67A2E)
    LaunchedEffect(workId,chapterId,retry) {
        val href = chapter?.href
        if (href.isNullOrBlank()) {
            loading = false
            err = copy.emptyCat
            return@LaunchedEffect
        }
        loading = true
        err = ""
        restored = false
        val (body, e) = kotlinx.coroutines.runInterruptible(Dispatchers.IO) { Crawler.fetchNovel(href) }
        text = body
        loading = false
        if (body.isBlank()) err = e ?: "未解析到正文"
    }
    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val readingTitle = normalizedNovelChapterTitle(chapter?.title.orEmpty(),chapter?.index ?: 0,text)
    val bodyTop = topInset + 56.dp
    val paginationBottom = bottomInset + 28.dp
    val bodyBottom = bottomInset + if(chrome)124.dp else 28.dp
    val headingStyle=TextStyle(color=fg,fontSize=(fontSp+4).sp,fontWeight=FontWeight.Bold,lineHeight=((fontSp+4)*gap).sp)
    val reading = remember(text, readingTitle) {
        val peeled = novelReadingBody(text, readingTitle)
        peeled.ifBlank { text }
    }
    val style = TextStyle(
        color = fg,
        fontSize = fontSp.sp,
        lineHeight = (fontSp * gap).sp,
    )
    val leaves = remember(reading, readingTitle, fontSp, gap, box, turn, night, tone, bodyTop, paginationBottom) {
        if (reading.isBlank() || turn == "vertical" || box.width < 8 || box.height < 8) {
            emptyList()
        } else {
            val side = with(density) { 22.dp.roundToPx() }
            val top = with(density) { bodyTop.roundToPx() }
            val bot = with(density) { paginationBottom.roundToPx() }
            val titleHeight=measurer.measure(AnnotatedString(readingTitle),style=headingStyle,constraints=Constraints(maxWidth=(box.width-side*2).coerceAtLeast(1)),maxLines=3).size.height + with(density) { 16.dp.roundToPx() }
            paginateNovel(
                measurer,
                reading,
                style,
                (box.width - side * 2).coerceAtLeast(1),
                (box.height - top - bot).coerceAtLeast(1),
                firstHeight=(box.height-top-bot-titleHeight).coerceAtLeast(1),
            )
        }
    }
    val pageCount = leaves.size.coerceAtLeast(1)
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { pageCount })
    LaunchedEffect(leaves.size, chapterId, text, turn, scroll.maxValue) {
        if (text.isBlank() || restored) return@LaunchedEffect
        if (turn == "vertical") {
            if(startPage>0 && scroll.maxValue==0) kotlinx.coroutines.withTimeoutOrNull(1200) { snapshotFlow { scroll.maxValue }.first { it>0 } }
            if (scroll.maxValue > 0 && startPage > 0) {
                scroll.scrollTo((scroll.maxValue.toLong() * startPage.coerceAtMost(1000) / 1000).toInt().coerceIn(0, scroll.maxValue))
            }
            restored = true
            return@LaunchedEffect
        }
        if (leaves.isEmpty()) return@LaunchedEffect
        val at = novelRestorePage(startPage, leaves.size)
        if (at != pagerState.currentPage) runCatching { pagerState.scrollToPage(at) }
        restored = true
    }
    LaunchedEffect(chapterId, text, pagerState.currentPage, scroll.value, scroll.maxValue, turn, restored, loading) {
        if (text.isBlank() || loading || !restored) return@LaunchedEffect
        val chapterKey = chapter?.id ?: chapterId
        if (turn == "vertical") {
            if (scroll.maxValue <= 0) return@LaunchedEffect
            onProgress(chapterKey, (scroll.value * 1000L / scroll.maxValue).toInt().coerceIn(0, 1000))
        } else if (leaves.isNotEmpty()) {
            onProgress(chapterKey, pagerState.currentPage.coerceIn(0, leaves.lastIndex))
        }
    }
    val index = chapters.indexOfFirst { it.id == chapter?.id }
    val clock = remember { mutableStateOf("") }
    LaunchedEffect(chrome) {
        while (true) {
            val cal = java.util.Calendar.getInstance()
            clock.value = "%02d:%02d".format(cal.get(java.util.Calendar.HOUR_OF_DAY), cal.get(java.util.Calendar.MINUTE))
            delay(20_000)
        }
    }
    val scope = rememberCoroutineScope()
    fun setReaderChrome(show:Boolean) {
        chrome=show
    }
    BackHandler {
        when {
            catalog -> catalog = false
            settings -> settings = false
            chrome -> setReaderChrome(false)
            else -> onClose()
        }
    }

    fun turnPage(delta: Int) {
        if (turn == "vertical") {
            setReaderChrome(!chrome)
            return
        }
        val next = pagerState.currentPage + delta
        if (next < 0) {
            chapters.getOrNull(index - 1)?.let { onChapter(it.id) }
            return
        }
        if (leaves.isNotEmpty() && next > leaves.lastIndex) {
            chapters.getOrNull(index + 1)?.let { onChapter(it.id) }
            return
        }
        scope.launch {
            runCatching {
                if (turn == "none") pagerState.scrollToPage(next) else pagerState.animateScrollToPage(next)
            }
        }
    }
    fun saveChapter() {
        val body = text
        val ch = chapter ?: return
        if (body.isBlank()) return
        val dir = java.io.File(context.getExternalFilesDir(null) ?: context.filesDir, "novels/$workId")
        dir.mkdirs()
        val safe = ch.title.replace(Regex("""[\\/:*?"<>|]"""), " ").trim().take(40).ifBlank { ch.id }
        java.io.File(dir, "${ch.index}-$safe.txt").writeText(ch.title + "\n\n" + body)
        CouiToast.show("本章已下载")
    }
    val novelBackdrop = rememberCouiBackdrop()
    Box(
        Modifier
            .fillMaxSize()
            .background(bg)
            .onSizeChanged { box = it },
    ) {
        val dim = (1f - bright).coerceIn(0f, 0.65f)
        Box(Modifier.fillMaxSize().then(if (chrome && useFloatingChrome) Modifier.couiBackdrop(novelBackdrop) else Modifier)) {
        when {
            loading -> CouiCircularProgress(Modifier.align(Alignment.Center).size(32.dp))
            text.isBlank() -> Column(Modifier.align(Alignment.Center).padding(24.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(12.dp)) {
                Text(err.ifBlank { "未解析到正文" },color=muted,fontSize=15.sp,textAlign=TextAlign.Center)
                Row(horizontalArrangement=Arrangement.spacedBy(12.dp)) {
                    CouiButton("重试", { retry++ }, kind = CouiButtonKind.Primary, compact = true)
                    CouiButton("返回目录", onClose, compact = true)
                }
            }
            turn == "vertical" -> Column(
                Modifier
                    .fillMaxSize()
                    .padding(top=bodyTop,bottom=bodyBottom)
                    .couiVerticalScroll(scroll)
                    .padding(horizontal = 22.dp)
                    // 正文区域点按切换菜单：不需要按压反馈。
                    .clickable(interactionSource = null, indication = null) { setReaderChrome(!chrome) },
            ) {
                Text(readingTitle,style=headingStyle,maxLines=3,overflow=TextOverflow.Ellipsis)
                Spacer(Modifier.height(16.dp))
                Text(reading, color = fg, fontSize = fontSp.sp, lineHeight = (fontSp * gap).sp)
            }
            else -> HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize(),
                beyondViewportPageCount = 1,
                userScrollEnabled = turn != "none" && !chrome,
            ) { page ->
                Box(
                    Modifier
                        .fillMaxSize()
                        .pointerInput(page, turn, chrome) {
                            detectTapGestures { pos ->
                                if (chrome || catalog || settings) {
                                    setReaderChrome(false)
                                    catalog = false
                                    settings = false
                                    return@detectTapGestures
                                }
                                val x = pos.x / size.width
                                when {
                                    x < 0.28f -> turnPage(-1)
                                    x > 0.72f -> turnPage(1)
                                    else -> setReaderChrome(true)
                                }
                            }
                        }
                        .padding(horizontal = 22.dp)
                        .padding(top=bodyTop,bottom=bodyBottom),
                ) {
                    Column(Modifier.layout { measurable,constraints ->
                        // Toolbars must not redivide the chapter or remove the end
                        // of the current page. Fit the same full page into the gap.
                        val normalHeight=(box.height-with(density) { (bodyTop+paginationBottom).roundToPx() }).coerceAtLeast(1)
                        val scale=if(chrome)(constraints.maxHeight.toFloat()/normalHeight).coerceIn(0.1f,1f) else 1f
                        val placeable=measurable.measure(constraints.copy(minWidth=constraints.maxWidth,minHeight=normalHeight,maxHeight=normalHeight))
                        layout(constraints.maxWidth,constraints.maxHeight) {
                            placeable.placeWithLayer(0,0) {
                                scaleX=scale
                                scaleY=scale
                                transformOrigin=androidx.compose.ui.graphics.TransformOrigin(0.5f,0f)
                            }
                        }
                    }) {
                    if(page==0) {
                        Text(readingTitle,style=headingStyle,maxLines=3,overflow=TextOverflow.Ellipsis)
                        Spacer(Modifier.height(16.dp))
                    }
                    Text(
                        leaves.getOrNull(page).orEmpty(),
                        color = fg,
                        fontSize = fontSp.sp,
                        lineHeight = (fontSp * gap).sp,
                    )
                    }
                }
            }
        }
        if (eye && !dark) {
            Box(Modifier.fillMaxSize().background(Color(0x18C47A1A)))
        }
        if (dim > 0.01f) {
            Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = dim)))
        }
        }
        if(!chrome) {
            Row(Modifier.align(Alignment.TopStart).fillMaxWidth().statusBarsPadding().height(48.dp).padding(horizontal=4.dp),verticalAlignment=Alignment.CenterVertically) {
                IconButton(onClick=onClose) { Icon(CouiIcons.Outlined.Back,contentDescription="返回",tint=muted) }
                Text(cached?.work?.title.orEmpty(),color=muted,fontSize=13.sp,maxLines=1,overflow=TextOverflow.Ellipsis,modifier=Modifier.weight(1f).padding(end=16.dp))
            }
        }
        if (!chrome && text.isNotBlank()) {
            Row(
                Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                val here = if (turn == "vertical") {
                    val pct = if (scroll.maxValue <= 0) 0 else (scroll.value * 100 / scroll.maxValue)
                    "$pct%"
                } else {
                    "${pagerState.currentPage + 1}/${leaves.size.coerceAtLeast(1)}"
                }
                Text(here, color = muted, fontSize = 12.sp)
                Text(clock.value, color = muted, fontSize = 12.sp)
            }
        }
        val nb = if (useFloatingChrome) novelBackdrop else null
        if (chrome) {
            ReaderTopBar(
                backdrop = nb,
                title = chapter?.title ?: cached?.work?.title.orEmpty(),
                onBack = onClose,
                modifier = Modifier.align(Alignment.TopCenter),
            ) {
                ToolbarTextButton(if (cached?.work?.let { Sites.isNovelSite(it.siteId) } == true) "收藏小说" else "收藏漫画") { onFolder() }
                ToolbarGap()
                IconButton(onClick = { saveChapter() }) { Icon(ShuIcons.Download, contentDescription = "下载", tint = CouiTheme.colorScheme.onSurface) }
            }
            ReaderBottomPanel(nb, Modifier.align(Alignment.BottomCenter)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    val prevOn = index > 0
                    val nextOn = index >= 0 && index < chapters.lastIndex
                    CouiRoundIcon(ShuIcons.SkipPrev, "上一章", { chapters.getOrNull(index - 1)?.let { onChapter(it.id) } }, enabled = prevOn)
                    val cur = if (turn == "vertical") {
                        if (scroll.maxValue <= 0) 0 else ((scroll.value.toFloat() / scroll.maxValue) * 100).toInt()
                    } else pagerState.currentPage
                    val total = if (turn == "vertical") 100 else leaves.size.coerceAtLeast(1)
                    PageSlider(
                        index = cur.coerceAtLeast(0),
                        count = total.coerceAtLeast(1),
                        onSeek = { target ->
                            if (turn == "vertical") {
                                scope.launch {
                                    val y = (scroll.maxValue * (target / 100f)).toInt()
                                    scroll.scrollTo(y.coerceIn(0, scroll.maxValue))
                                }
                            } else {
                                scope.launch { runCatching { pagerState.scrollToPage(target.coerceIn(0, leaves.lastIndex.coerceAtLeast(0))) } }
                            }
                        },
                        modifier = Modifier.weight(1f).padding(horizontal = 4.dp),
                    )
                    CouiRoundIcon(ShuIcons.SkipNext, "下一章", { chapters.getOrNull(index + 1)?.let { onChapter(it.id) } }, enabled = nextOn)
                }
                Row(Modifier.fillMaxWidth().padding(top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    ReaderToolCell { ReaderTool(ShuIcons.Rows, "目录", { catalog = true }) }
                    ReaderToolCell {
                        ReaderTool(CouiIcons.Outlined.DarkLight, if (night) "日间" else "夜间", {
                            night = !night
                            prefs.novelNight = night
                        })
                    }
                    ReaderToolCell { ReaderTool(CouiIcons.Outlined.Setting, "设置", { settings = true }) }
                }
            }
        }
        if (catalog) {
            Dialog(
                onDismissRequest = { catalog = false },
                title = cached?.work?.title ?: chapter?.title.orEmpty(),
                message = "目录 · ${chapters.size}",
                confirmAction = CouiDialogAction(text = "关闭", onClick = { catalog = false }),
                placement = CouiDialogPlacement.Bottom,
            ) {
                val listState = rememberLazyListState(initialFirstVisibleItemIndex = chapters.indexOfFirst { it.id == chapter?.id }.coerceAtLeast(0))
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxWidth().heightIn(max = 420.dp).padding(horizontal = 8.dp),
                    contentPadding = PaddingValues(vertical = 8.dp),
                    overscrollEffect = rememberCouiOverscrollEffect(),
                ) {
                    items(chapters, key = { it.id }) { ch ->
                        val on = ch.id == chapter?.id
                        Item(modifier = Modifier.sheetRow(), onClick = {
                            catalog = false
                            if (ch.id != chapter?.id) onChapter(ch.id)
                        }) {
                            CouiText(text = ch.title, kind = CouiTextKind.PreferenceTitle, color = if (on) CouiTheme.colorScheme.accent else CouiTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Start)
                        }
                    }
                }
            }
        }
        if (settings) {
            Dialog(
                onDismissRequest = { settings = false },
                confirmAction = CouiDialogAction(text = "完成", onClick = { settings = false }),
                placement = CouiDialogPlacement.Bottom,
            ) {
                Column(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp)) {
                    SliderPreference(bright, { bright = it }, 0.35f..1f, icon = ShuIcons.Brightness, valueText = "${(bright * 100).roundToInt()}%")
                    SwitchPreference(eye, { eye = it; prefs.novelEye = it }, "护眼")
                    Item(trailing = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CouiButton("A-", {
                                fontSp = (fontSp - 1).coerceAtLeast(16)
                                prefs.novelFont = fontSp
                                restored = true
                            }, compact = true)
                            CouiText(text = "$fontSp", kind = CouiTextKind.PreferenceValue, modifier = Modifier.widthIn(min = 40.dp))
                            CouiButton("A+", {
                                fontSp = (fontSp + 1).coerceAtMost(32)
                                prefs.novelFont = fontSp
                                restored = true
                            }, compact = true)
                        }
                    }) { CouiText(text = "字号", kind = CouiTextKind.PreferenceTitle, textAlign = TextAlign.Start) }
                    SmallTitle("颜色")
                    Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        listOf(
                            "white" to Color(0xFFF7F7F7),
                            "paper" to Color(0xFFEFE6C8),
                            "green" to Color(0xFFDCE8D4),
                            "blue" to Color(0xFFD5E3F0),
                            "ink" to Color(0xFF2A2A2A),
                            "black" to Color(0xFF111111),
                            "night" to Color(0xFF1C1C1C),
                        ).forEach { (id, color) ->
                            val picked = if (night) id == "night" else tone == id
                            Box(
                                Modifier
                                    .size(32.dp)
                                    .couiPress()
                                    .clip(CircleShape)
                                    .background(color)
                                    .then(if (picked) Modifier.borderTone(CouiTheme.colorScheme.accent) else Modifier.borderTone(CouiTheme.colorScheme.outlineVariant, 1f))
                                    .couiClickable {
                                        tone = id
                                        night = id == "night" || id == "ink" || id == "black"
                                        prefs.novelTone = id
                                        prefs.novelNight = night
                                    },
                            )
                        }
                    }
                    SmallTitle("翻页")
                    CouiTabs(
                        items = listOf("cover" to "覆盖", "slide" to "平移", "vertical" to "上下", "none" to "无动画"),
                        selected = turn,
                        onSelect = {
                            turn = it
                            prefs.novelTurn = it
                            restored = true
                        },
                        background = CouiTheme.colorScheme.menuSurface,
                    )
                    SliderPreference(gap, { gap = it; prefs.novelGap = it }, 1.45f..2.3f, label = "间距", valueText = String.format(java.util.Locale.ROOT, "%.2f", gap))
                }
            }
        }
    }
}

private fun Modifier.borderTone(color: Color, width: Float = 2f): Modifier = this.then(
    Modifier.drawBehind {
        drawCircle(color = color, radius = size.minDimension / 2f - width.dp.toPx() / 2f, style = Stroke(width = width.dp.toPx()))
    },
)

@Composable
private fun FeedbackPane(copy: Copy, sites: List<WebSite>, onBack: () -> Unit) {
    val context = LocalContext.current
    val saved = "日志已保存"
    val fail = "无法写入日志"
    val scope = rememberCoroutineScope()
    val createLauncher = rememberLauncherForActivityResult(CreateZipDoc()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        AppLog.add("feedback", "export")
        val app = context.applicationContext
        val list = sites.toList()
        // 收集日志要跑 logcat 并等它结束，压缩写入 SAF 也是磁盘 IO：都放到 IO 线程，失败只提示不崩。
        scope.launch {
            val ok = withContext(Dispatchers.IO) {
                runCatching {
                    val text = AppLog.dump(app, list)
                    writeZip(app, uri, "log.txt", text.toByteArray(Charsets.UTF_8))
                }.getOrDefault(false)
            }
            CouiToast.show(if (ok) saved else fail)
        }
    }
    Scaffold(topBar = { SubTopBar(copy.feedback, onBack, BarTitle.End) }) { padding ->
        LazyColumn(overscrollEffect = rememberCouiOverscrollEffect(), contentPadding = padding, modifier = Modifier.fillMaxSize()) {
            item {
                Group {
                    ArrowPreference(
                        title = copy.feedbackSum,
                        summary = "提取后保存为 zip",
                        onClick = {
                            val name = "shumanyu-log-" + java.text.SimpleDateFormat("yyyy-MM-dd_HH-mm", java.util.Locale.US)
                                .format(java.util.Date()) + ".zip"
                            createLauncher.launch(name)
                        },
                    )
                }
            }
        }
    }
}

private class CreateZipDoc : ActivityResultContracts.CreateDocument("application/zip") {
    override fun createIntent(context: Context, input: String): Intent =
        super.createIntent(context, input).addFlags(
            Intent.FLAG_GRANT_READ_URI_PERMISSION or
                Intent.FLAG_GRANT_WRITE_URI_PERMISSION or
                Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION,
        )
}

private fun writeZip(context: Context, uri: Uri, entry: String, bytes: ByteArray): Boolean {
    val payload = if (bytes.isEmpty()) "书漫屿\n(empty)\n".toByteArray(Charsets.UTF_8) else bytes
    val tmp = java.io.File(context.cacheDir, "pack-${System.currentTimeMillis()}.zip")
    return runCatching {
        java.util.zip.ZipOutputStream(java.io.BufferedOutputStream(java.io.FileOutputStream(tmp))).use { zip ->
            zip.putNextEntry(ZipEntry(entry))
            zip.write(payload)
            zip.closeEntry()
            zip.flush()
        }
        if (tmp.length() < 22L) return false
        val out = context.contentResolver.openOutputStream(uri, "wt") ?: return false
        out.use { stream -> tmp.inputStream().use { it.copyTo(stream) } }
        runCatching {
            context.contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION,
            )
        }
        true
    }.getOrDefault(false).also { tmp.delete() }
}

private fun readBackupJson(context: Context, uri: Uri): String? {
    val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() } ?: return null
    val text = if (bytes.size >= 2 && bytes[0] == 0x50.toByte() && bytes[1] == 0x4B.toByte()) {
        ZipInputStream(java.io.ByteArrayInputStream(bytes)).use { zip ->
            var found: String? = null
            while (true) {
                val entry = zip.nextEntry ?: break
                if (!entry.isDirectory && entry.name.endsWith(".json")) {
                    found = zip.readBytes().toString(Charsets.UTF_8)
                    break
                }
            }
            found
        }
    } else {
        bytes.toString(Charsets.UTF_8)
    }
    return text?.trim()?.removePrefix("\uFEFF")?.takeIf { it.startsWith("{") }
}

@Composable
private fun BackupPane(
    copy: Copy,
    prefs: Prefs,
    library: List<String>,
    favorites: List<String>,
    onBack: () -> Unit,
    onImported: (BackupData) -> Unit,
) {
    val context = LocalContext.current
    val lang = resolveLang(prefs.lang, LocalConfiguration.current)
    val more = moreOf(lang)
    val saved = when (lang) { "en" -> "Backup saved"; "zh-TW" -> "備份已建立"; else -> "备份已创建" }
    val restored = when (lang) { "en" -> "Backup restored"; "zh-TW" -> "備份已還原"; else -> "备份已恢复" }
    val bad = when (lang) { "en" -> "Could not read backup"; "zh-TW" -> "無法讀取備份"; else -> "无法读取备份" }
    val failWrite = when (lang) { "en" -> "Could not write backup"; "zh-TW" -> "無法寫入備份"; else -> "无法写入备份" }
    val scope = rememberCoroutineScope()
    val createLauncher = rememberLauncherForActivityResult(CreateZipDoc()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        // 读偏好在主线程，压缩与写入 SAF 文件放到 IO 线程，失败只提示不崩。
        val json = runCatching { prefs.exportJson(library, favorites) }.getOrNull()
        val app = context.applicationContext
        scope.launch {
            val ok = json != null && withContext(Dispatchers.IO) {
                runCatching { writeZip(app, uri, "backup.json", json.toByteArray(Charsets.UTF_8)) }.getOrDefault(false)
            }
            if (ok) {
                prefs.lastBackupAt = System.currentTimeMillis()
                prefs.backupUri = uri.toString()
            }
            CouiToast.show(if (ok) saved else failWrite)
        }
    }
    val openLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        val raw = runCatching { readBackupJson(context, uri) }.getOrNull()
        val data = raw?.let { prefs.importJson(it) }
        if (data != null) {
            onImported(data)
            CouiToast.show(restored)
        } else {
            CouiToast.show(bad)
        }
    }
    Box(Modifier.fillMaxSize()) {
        Scaffold(topBar = { SubTopBar(copy.backup, onBack, BarTitle.End) }) { padding ->
            LazyColumn(overscrollEffect = rememberCouiOverscrollEffect(), contentPadding = padding, modifier = Modifier.fillMaxSize()) {
                item {
                    Group {
                        ArrowPreference(more.createBackup, summary = more.createBackupSum, onClick = {
                            val name = java.text.SimpleDateFormat("yyyy-MM-dd_HH-mm", java.util.Locale.US)
                                .format(java.util.Date()) + ".zip"
                            createLauncher.launch(name)
                        })
                        ArrowPreference(more.restoreData, summary = more.restoreDataSum, onClick = {
                            openLauncher.launch(arrayOf("application/zip", "application/json", "application/octet-stream", "*/*"))
                        })
                    }
                }
                item { Spacer(Modifier.height(28.dp)) }
            }
        }
    }
}

@Composable
internal fun ThemePane(
    copy: Copy,
    lang: String,
    colorMode: ColorSchemeMode,
    onMode: (ColorSchemeMode) -> Unit,
    onBanner: () -> Unit,
    onBack: () -> Unit,
) {
    Scaffold(topBar = { SubTopBar(copy.themeSettings, onBack, BarTitle.End) }) { padding ->
        LazyColumn(overscrollEffect = rememberCouiOverscrollEffect(), contentPadding = padding) {
            item {
                Group(title = copy.appearance) {
                    RadioButtonPreference(
                        title = copy.followSystem,
                        selected = colorMode == ColorSchemeMode.System,
                        onClick = { onMode(ColorSchemeMode.System) },
                    )
                    RadioButtonPreference(
                        title = copy.light,
                        selected = colorMode == ColorSchemeMode.Light,
                        onClick = { onMode(ColorSchemeMode.Light) },
                    )
                    RadioButtonPreference(
                        title = copy.dark,
                        selected = colorMode == ColorSchemeMode.Dark,
                        onClick = { onMode(ColorSchemeMode.Dark) },
                    )
                }
            }
            item { Spacer(Modifier.height(12.dp)) }
            item {
                Group {
                    ArrowPreference(
                        title = if (lang == "en") "Header background" else if (lang == "zh-TW") "背景欄" else "背景栏",
                        summary = if (lang == "en") "Change the top background bar" else if (lang == "zh-TW") "修改頂部背景欄" else "修改顶部背景栏",
                        onClick = onBanner,
                    )
                }
            }
            item { Spacer(Modifier.height(28.dp)) }
        }
    }
}

@Composable
internal fun IntroPane(
    copy: Copy,
    onBack: () -> Unit,
    onNotes: () -> Unit,
) {
    val context = LocalContext.current
    val link = "https://t.me/shumanyu1"
    val body = copy.introBody
    val cut = body.indexOf(link)
    Scaffold(topBar = { SubTopBar(copy.intro, onBack, BarTitle.End) }) { padding ->
        LazyColumn(overscrollEffect = rememberCouiOverscrollEffect(), contentPadding = padding) {
            item {
                Group {
                    Column(Modifier.padding(16.dp)) {
                        Text("书漫屿", style = AppTheme.textStyles.title2)
                        Text("ShuManYu ${installedVersion(context)}", color = AppTheme.colorScheme.onSurfaceVariantSummary)
                        Spacer(Modifier.height(10.dp))
                        if (cut >= 0) {
                            Text(body.substring(0, cut), fontSize = 14.sp, color = AppTheme.colorScheme.onSurfaceSecondary)
                            Text(
                                link,
                                fontSize = 14.sp,
                                color = AppTheme.colorScheme.primary,
                                modifier = Modifier.couiClickable {
                                    runCatching {
                                        context.startActivity(
                                            Intent(Intent.ACTION_VIEW, Uri.parse(link)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                                        )
                                    }
                                },
                            )
                        } else {
                            Text(body, fontSize = 14.sp, color = AppTheme.colorScheme.onSurfaceSecondary)
                        }
                        Spacer(Modifier.height(12.dp))
                        Text("项目地址",fontSize=14.sp,color=AppTheme.colorScheme.onSurfaceSecondary)
                        Text(
                            "https://github.com/${GitHubUpdates.REPOSITORY}",
                            fontSize=14.sp,
                            color=AppTheme.colorScheme.primary,
                            modifier=Modifier.couiClickable {
                                runCatching { context.startActivity(Intent(Intent.ACTION_VIEW,Uri.parse("https://github.com/${GitHubUpdates.REPOSITORY}")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
                            },
                        )
                    }
                }
            }
            item {
                Group(title = "软件功能") {
                    ArrowPreference(
                        title = "更新日志",
                        summary = installedVersion(context),
                        onClick = onNotes,
                    )
                }
            }
            item { Spacer(Modifier.height(28.dp)) }
        }
    }
}

private fun installedVersion(context:Context):String = runCatching {
    context.packageManager.getPackageInfo(context.packageName,0).versionName.orEmpty()
}.getOrDefault("0.1.0")

@Composable
private fun NotesPane(lang: String, onBack: () -> Unit) {
    val context=LocalContext.current
    val title=if(lang=="en")"What's new" else "更新日志"
    val releases = listOf(
        "0.1.0" to listOf(
            "修复" to listOf(
                "修复禁漫天堂无法连接。",
                "修复禁漫与爱看韩漫缺少连载、完结分类，并使标签跟随所选语言。",
                "修复阅读时提示未解析到图片。",
                "修复书城列表滑到底无法继续加载。",
            ),
            "优化" to listOf(
                "底栏加宽，更贴近屏幕边缘。",
                "漫画阅读页面重做：竖向滚动与左右翻页两种模式，顶栏、底栏与进度滑杆重新排布，点按屏幕中间显隐工具栏。",
                "阅读图片加载增加占位与失败重试，并预加载后续页面。",
                "阅读设置精简，只保留阅读模式、旋转、背景、页码、全屏与常亮等常用项。",
                "优化封面加载逻辑",
            ),
        ),
    )
    Scaffold(topBar={SubTopBar(title,onBack,BarTitle.End)}) { padding ->
        LazyColumn(overscrollEffect = rememberCouiOverscrollEffect(), contentPadding=padding) {
            item {
                Group {
                    Column(Modifier.padding(16.dp),verticalArrangement=Arrangement.spacedBy(12.dp)) {
                        Text("当前版本 ${installedVersion(context)}",color=AppTheme.colorScheme.onSurfaceVariantSummary)
                        releases.forEach { (version, groups) ->
                            Text("版本 $version", style = AppTheme.textStyles.title1)
                            groups.forEach { (head, items) ->
                                Text(head, style = AppTheme.textStyles.title2)
                                items.forEach { text -> Text("· $text", fontSize = 14.sp, lineHeight = 22.sp) }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LanguagePane(copy: Copy, lang: String, onLang: (String) -> Unit, onBack: () -> Unit) {
    Scaffold(topBar = { SubTopBar(copy.language, onBack, BarTitle.End) }) { padding ->
        LazyColumn(overscrollEffect = rememberCouiOverscrollEffect(), contentPadding = padding) {
            item {
                Group {
                    RadioButtonPreference(copy.followSystem, selected = lang == "system", onClick = { onLang("system") })
                    RadioButtonPreference(copy.zhCN, selected = lang == "zh-CN", onClick = { onLang("zh-CN") })
                    RadioButtonPreference(copy.zhTW, selected = lang == "zh-TW", onClick = { onLang("zh-TW") })
                    RadioButtonPreference(copy.en, selected = lang == "en", onClick = { onLang("en") })
                }
            }
        }
    }
}

@Composable
private fun PageImage(
    src: String,
    webtoon: Boolean = true,
    colorFilter: ColorFilter? = null,
    tint: Color = Color.Transparent,
    tintBlend: BlendMode = BlendMode.SrcOver,
    nonce: Int = 0,
    fit: Boolean = false,
    align: Alignment = Alignment.TopCenter,
) {
    var bmp by remember(src, nonce) { mutableStateOf(if (nonce == 0) Crawler.peekPage(src) else null) }
    var fail by remember(src, nonce) { mutableStateOf(false) }
    LaunchedEffect(src, nonce) {
        val cached = bmp
        if (nonce == 0 && cached != null && !cached.isRecycled) return@LaunchedEffect
        val decoded = withContext(Dispatchers.IO) { Crawler.downloadBitmap(src, force = nonce > 0) }
        bmp = decoded
        fail = decoded == null
    }
    val display = bmp
    val shot = remember(display) { display?.asImageBitmap() }
    when {
        shot != null -> {
            val b = display!!
            val ratio = (b.width.toFloat() / b.height.toFloat().coerceAtLeast(1f)).coerceIn(0.00001f, 100000f)
            val layer = Modifier
            val wash = if (tint.alpha > 0.004f) {
                Modifier.drawWithContent {
                    drawContent()
                    drawRect(tint, blendMode = tintBlend)
                }
            } else {
                Modifier
            }
            if (webtoon) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .aspectRatio(ratio)
                        .then(layer)
                        .then(wash),
                ) {
                    Image(
                        bitmap = shot,
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = if (fit) ContentScale.Fit else ContentScale.FillWidth,
                        alignment = align,
                        colorFilter = colorFilter,
                    )
                }
            } else if (fit) {
                BoxWithConstraints(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    val vw = maxWidth.value.coerceAtLeast(1f)
                    val vh = maxHeight.value.coerceAtLeast(1f)
                    val fitW = if (ratio > vw / vh) vw else vh * ratio
                    val fitH = fitW / ratio
                    Box(
                        Modifier
                            .width(fitW.dp)
                            .height(fitH.dp)
                            .then(layer)
                            .then(wash),
                    ) {
                        Image(
                            bitmap = shot,
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Fit,
                            colorFilter = colorFilter,
                        )
                    }
                }
            } else {
                Box(Modifier.fillMaxSize().then(layer).then(wash)) {
                    Image(
                        bitmap = shot,
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop,
                        alignment = align,
                        colorFilter = colorFilter,
                    )
                }
            }
        }
        fail -> Unit
        else -> Box(
            Modifier
                .fillMaxWidth()
                .height(if (webtoon) 28.dp else 120.dp)
                .background(Color.Transparent),
        )
    }
}

private val coverRam = object : android.util.LruCache<String, android.graphics.Bitmap>(16 * 1024) {
    override fun sizeOf(key: String, value: android.graphics.Bitmap): Int = (value.byteCount / 1024).coerceAtLeast(1)
}

private fun shrinkCover(src: android.graphics.Bitmap, maxPx: Int): android.graphics.Bitmap {
    val max = maxOf(src.width, src.height)
    if (max <= maxPx) return src
    val s = maxPx.toFloat() / max
    val w = (src.width * s).toInt().coerceAtLeast(1)
    val h = (src.height * s).toInt().coerceAtLeast(1)
    val out = android.graphics.Bitmap.createScaledBitmap(src, w, h, true)
    if (out !== src) src.recycle()
    return out
}

private fun sampleSize(width: Int, height: Int, maxPx: Int): Int {
    var sample = 1
    while (width / sample > maxPx * 2 || height / sample > maxPx * 2) {
        val next = sample * 2
        if (width / next < 48 || height / next < 48) break
        sample = next
    }
    return sample
}

private fun decodeCoverFile(path: String, maxPx: Int = 640): android.graphics.Bitmap? {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeFile(path, bounds)
    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
    val opts = BitmapFactory.Options().apply { inSampleSize = sampleSize(bounds.outWidth, bounds.outHeight, maxPx) }
    val raw = BitmapFactory.decodeFile(path, opts) ?: return null
    return shrinkCover(raw, maxPx)
}

@Composable
private fun SmartCover(
    src: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    plate: Boolean = false,
    onReady: (() -> Unit)? = null,
    fallbackTitle: String = "",
) {
    val context = LocalContext.current
    var bmp by remember(src) { mutableStateOf(coverRam.get(src) ?: Crawler.peekCover(src)) }
    var failed by remember(src) { mutableStateOf(false) }
    var retryImage by remember(src) { mutableIntStateOf(0) }
    LaunchedEffect(src,retryImage) {
        failed=false
        val hit = coverRam.get(src) ?: Crawler.peekCover(src)
        if (hit != null) {
            bmp = hit
            return@LaunchedEffect
        }
        val decoded = withContext(Dispatchers.IO) {
            val remote = when {
                src.startsWith("http://") || src.startsWith("https://") -> src
                src.startsWith("//") -> "https:$src"
                else -> ""
            }
            val path = when {
                remote.isNotEmpty() -> ""
                src.startsWith("file:") -> src.removePrefix("file://")
                src.startsWith("/") -> src
                else -> ""
            }
            when {
                remote.isNotEmpty() -> if(retryImage>0)Crawler.downloadBitmap(remote,force=true) else Crawler.awaitCover(remote)
                path.isNotEmpty() -> decodeCoverFile(path, 480)
                else -> null
            }
        }
        if (decoded != null) {
            coverRam.put(src, decoded)
            bmp = decoded
        } else failed=true
    }
    val shot = remember(bmp) { bmp?.asImageBitmap() }
    if (shot != null) {
        Image(bitmap = shot, contentDescription = null, modifier = modifier, contentScale = contentScale)
        if (onReady != null) SideEffect { onReady() }
    } else if (fallbackTitle.isNotBlank()) {
        NovelCoverPlate(fallbackTitle, modifier)
    } else if (!plate) {
        Box(modifier.background(AppTheme.colorScheme.surface).couiClickable(enabled = failed && src.isNotBlank(), shape = null) { retryImage++ },contentAlignment=Alignment.Center) {
            if(failed)Column(horizontalAlignment=Alignment.CenterHorizontally) {
                Text(if(src.isBlank())"暂无封面" else "封面暂不可用",fontSize=11.sp,color=AppTheme.colorScheme.onSurfaceVariantSummary)
                if(src.isNotBlank())Text("点击重试",fontSize=10.sp,color=AppTheme.colorScheme.onSurfaceVariantSummary)
            }
        }
    }
}

internal fun resolveLang(pref: String, config: Configuration): String {
    if (pref != "system") return pref
    val locale = config.locales[0]
    val hant = locale.script == "Hant" || locale.country == "TW" || locale.country == "HK" || locale.country == "MO"
    return when {
        locale.language == "zh" && hant -> "zh-TW"
        locale.language == "zh" -> "zh-CN"
        locale.language.startsWith("en") -> "en"
        else -> "zh-CN"
    }
}

private fun applyCoverMode(context: Context, prefs: Prefs, crawled: MutableList<CrawledWork>, on: Boolean) {
    prefs.coverEntries().forEach { (id, path, orig) ->
        val next = if (on && path.isNotBlank() && java.io.File(path).exists()) path else orig
        if (next.isBlank()) return@forEach
        val i = crawled.indexOfFirst { it.id == id }
        if (i >= 0 && crawled[i].cover != next) {
            val site = crawled[i].siteId
            crawled[i] = crawled[i].copy(cover = next)
            LocalStore.saveListing(site, crawled.filter { it.siteId == site })
        }
        val disk = LocalStore.loadWork(id)
        if (disk != null && disk.work.cover != next) {
            LocalStore.saveWork(disk.copy(work = disk.work.copy(cover = next)))
        }
    }
}

private fun coverOf(id: String, crawled: List<CrawledWork>): String {
    val listed = crawled.find { it.id == id }?.cover.orEmpty()
    val disk = LocalStore.loadWork(id)?.work?.cover.orEmpty()
    val local = listOf(listed, disk).firstOrNull { it.startsWith("/") || it.startsWith("file:") }
    if (!local.isNullOrBlank()) return local
    return listed.ifBlank { disk }
}

@Composable
private fun FoldersPane(
    lang: String,
    folders: List<BookFolder>,
    crawled: List<CrawledWork>,
    favoriteIds: List<String>,
    webSites: List<WebSite>,
    onFavoriteRemove: (String) -> Unit,
    onAssign: (String) -> Unit,
    onBack: () -> Unit,
    onOpen: (String) -> Unit,
    onCover: (String) -> Unit,
    onDelete: (String) -> Unit,
    onCreate: (String) -> Unit,
) {
    var drop by remember { mutableStateOf<String?>(null) }
    var creating by remember { mutableStateOf(false) }
    var draft by remember { mutableStateOf("") }
    val title = if (lang == "en") "Favorites" else "收藏"
    val ids = favoriteIds.distinct()
    val works = ids.mapNotNull { id -> (crawled.find { it.id == id } ?: LocalStore.loadWork(id)?.work)?.let { id to it } }.toMap()
    val tags = works.values.flatMap { favoriteTags(it) }.distinct().sorted()
    var selectedTab by remember { mutableStateOf("__all") }
    var editingBook by remember { mutableStateOf<String?>(null) }
    val novelIds=works.values.filter { work ->
        Sites.isNovelSite(work.siteId)
    }.map { it.id }.toSet()
    val tabs = if(ids.isEmpty()) emptyList() else buildList {
        if(folders.isNotEmpty())add("__folders" to "收藏夹")
        add("__all" to if(lang=="en")"All" else "全部")
        if(novelIds.isNotEmpty())add("__novels" to if(lang=="en")"Novels" else if(lang=="zh-TW")"小說" else "小说")
        if(works.keys.any { it !in novelIds })add("__comics" to if(lang=="en")"Manga" else if(lang=="zh-TW")"漫畫" else "漫画")
        addAll(tags.map { it to it })
    }
    LaunchedEffect(tabs,folders.isNotEmpty()) {
        if(tabs.none { it.first==selectedTab })selectedTab=if(ids.isEmpty() && folders.isNotEmpty())"__folders" else "__all"
    }
    val shown = ids.filter { id -> when(selectedTab) {
        "__all" -> true
        "__novels" -> id in novelIds
        "__comics" -> id !in novelIds
        else -> works[id]?.let { selectedTab in favoriteTags(it) }==true
    } }
    val createTitle = if (lang == "en") "New collection" else if (lang == "zh-TW") "建立收藏夾" else "创建收藏夹"
    val nameLabel = if (lang == "en") "Name" else if (lang == "zh-TW") "名稱" else "名称"
    val createWord = if (lang == "en") "Create" else if (lang == "zh-TW") "建立" else "创建"
    Scaffold(
        topBar = {
            SubTopBar(
                title = title,
                onBack = onBack,
                align = BarTitle.Center,
                actions = {
                    IconButton(onClick = {
                        draft = ""
                        creating = true
                    }) { Icon(CouiIcons.Outlined.Add, contentDescription = createTitle) }
                },
            )
        },
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            if(tabs.isNotEmpty())Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal=12.dp),horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                tabs.forEach { (key,label) ->
                    Text(label,modifier=Modifier.clip(RoundedCornerShape(18.dp)).background(if(selectedTab==key)AppTheme.colorScheme.primary.copy(alpha=0.13f) else Color.Transparent).couiClickable { selectedTab=key }.padding(horizontal=14.dp,vertical=12.dp),color=if(selectedTab==key)AppTheme.colorScheme.primary else AppTheme.colorScheme.onSurface,fontWeight=if(selectedTab==key)FontWeight.Bold else FontWeight.Normal)
                }
            }
            if(selectedTab=="__folders") {
            LazyColumn(overscrollEffect = rememberCouiOverscrollEffect(), contentPadding = PaddingValues(bottom=24.dp), modifier = Modifier.fillMaxSize()) {
                items(folders, key = { it.id }) { folder ->
                    Card(Modifier.padding(horizontal = 12.dp, vertical = 6.dp).fillMaxWidth()) {
                        Column(
                            Modifier
                                .fillMaxWidth()
                                .couiClickable(
                                    onClick = { onOpen(folder.id) },
                                    onLongClick = { drop = folder.id },
                                )
                                .padding(start = 14.dp, end = 14.dp, top = 14.dp, bottom = 12.dp),
                        ) {
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    folder.name,
                                    modifier = Modifier.weight(1f),
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    "${folder.books.size}",
                                    fontSize = 34.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = AppTheme.colorScheme.onSurface,
                                )
                            }
                            if (folder.books.isNotEmpty()) {
                                Spacer(Modifier.height(12.dp))
                                Row(
                                    Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                                ) {
                                    val shown = folder.books.take(4)
                                    shown.forEach { id ->
                                        SmartCover(
                                            coverOf(id, crawled),
                                            Modifier
                                                .weight(1f)
                                                .aspectRatio(0.78f)
                                                .clip(RoundedCornerShape(4.dp))
                                                .couiClickable { onCover(id) },
                                        )
                                    }
                                    repeat(4 - shown.size) {
                                        Spacer(Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                }
                item { Spacer(Modifier.height(24.dp)) }
            }
            } else if(shown.isEmpty()) {
                EmptyState("(´・ω・`)",if(lang=="en")"No favorites yet" else "暂无收藏",Modifier.fillMaxSize())
            } else {
                LazyColumn(Modifier.fillMaxSize(), overscrollEffect = rememberCouiOverscrollEffect(), contentPadding=PaddingValues(bottom=24.dp)) {
                    items(shown,key={it}) { id ->
                        val work=works[id]
                        Card(Modifier.padding(horizontal=12.dp,vertical=5.dp).fillMaxWidth()) {
                            Row(Modifier.fillMaxWidth().couiClickable(onClick={onCover(id)},onLongClick={editingBook=id}).padding(10.dp),verticalAlignment=Alignment.CenterVertically) {
                                SmartCover(coverOf(id,crawled),Modifier.width(58.dp).height(78.dp).clip(RoundedCornerShape(6.dp)))
                                Column(Modifier.weight(1f).padding(horizontal=12.dp),verticalArrangement=Arrangement.spacedBy(6.dp)) {
                                    Text(work?.title ?: id,maxLines=2,overflow=TextOverflow.Ellipsis)
                                    Text(work?.let { favoriteTags(it).joinToString(" · ") }.orEmpty(),fontSize=12.sp,color=AppTheme.colorScheme.onSurfaceVariantSummary,maxLines=1,overflow=TextOverflow.Ellipsis)
                                }
                                IconButton(onClick={editingBook=id}) { Text("⋯") }
                            }
                        }
                    }
                }
            }
        }
    }
    editingBook?.let { id ->
        Dialog(
            onDismissRequest = { editingBook = null },
            confirmAction = CouiDialogAction(text = if (lang == "en") "Cancel" else "取消", onClick = { editingBook = null }),
            placement = CouiDialogPlacement.Bottom,
        ) {
            Column(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp)) {
                ArrowPreference(if (lang == "en") "Add to collection" else "加入收藏夹", onClick = { editingBook = null; onAssign(id) })
                ArrowPreference(if (lang == "en") "Remove from favorites" else "取消收藏", onClick = { editingBook = null; onFavoriteRemove(id) })
            }
        }
    }

    if (creating) {
        CouiNameDialog(
            title = createTitle,
            initial = "",
            placeholder = nameLabel,
            confirm = createWord,
            cancel = if (lang == "en") "Cancel" else "取消",
            onConfirm = { onCreate(it); creating = false },
            onDismiss = { creating = false },
        )
    }
    val id = drop
    if (id != null) {
        ConfirmSheet(
            title = if (lang == "en") "Delete folder?" else if (lang == "zh-TW") "刪除收藏夾？" else "删除收藏夹？",
            message = if (lang == "en") "Saved titles stay in Favorites." else "只删除收藏夹，作品仍保留在收藏中。",
            confirm = if (lang == "en") "Delete" else "删除",
            cancel = if (lang == "en") "Cancel" else "取消",
            onConfirm = {
                onDelete(id)
                drop = null
            },
            onDismiss = { drop = null },
        )
    }
}


@Composable
private fun FontPane(
    lang: String,
    gear: String,
    onGear: (String) -> Unit,
    onBack: () -> Unit,
) {
    val title = if (lang == "en") "Adjust type" else if (lang == "zh-TW") "調整字體" else "调整字体"
    Scaffold(topBar = { SubTopBar(title, onBack, BarTitle.End) }) { padding ->
        LazyColumn(overscrollEffect = rememberCouiOverscrollEffect(), contentPadding = padding, modifier = Modifier.fillMaxSize()) {
            item {
                Group {
                    Column(Modifier.padding(16.dp)) {
                        Text(if (lang == "en") "Sample" else "示范", fontSize = 13.sp, color = AppTheme.colorScheme.onSurfaceVariantSummary)
                        Spacer(Modifier.height(8.dp))
                        Text("书漫屿", fontSize = 28.sp, fontWeight = FontWeight.Medium)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            if (lang == "en") "The quick brown fox reads a quiet comic on the island." else "这一段用来预览当前字号，小、中、大三档。",
                            fontSize = 15.sp,
                            lineHeight = 22.sp,
                        )
                    }
                }
            }
            item {
                Group {
                    RadioButtonPreference(if (lang == "en") "Follow system" else if (lang == "zh-TW") "跟隨系統" else "跟随系统", selected = gear == "system", onClick = { onGear("system") })
                    RadioButtonPreference(if (lang == "en") "Small" else "小", selected = gear == "s", onClick = { onGear("s") })
                    RadioButtonPreference(if (lang == "en") "Medium" else "中", selected = gear == "m", onClick = { onGear("m") })
                    RadioButtonPreference(if (lang == "en") "Large" else "大", selected = gear == "l", onClick = { onGear("l") })
                }
            }
            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}

