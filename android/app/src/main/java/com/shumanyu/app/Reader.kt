package com.shumanyu.app

import android.app.Activity
import android.content.pm.ActivityInfo
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.itos.coui.dialog.CouiDialogAction
import com.itos.coui.dialog.CouiDialogPlacement
import com.itos.coui.icons.CouiIcons
import com.itos.coui.scroll.rememberCouiOverscrollEffect
import com.itos.coui.text.CouiTextKind
import com.itos.coui.text.Text as CouiText
import com.itos.coui.theme.CouiTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * 漫画阅读页（重做版）。
 *
 * 两种模式：竖向滚动（webtoon，默认）与左右翻页（ltr / rtl）。
 * 旧模式值（ttb、*-slide 等）统一归一到这三种。
 * 工具栏点按屏幕中间显隐；翻页模式点按左右两侧翻页。
 */

private fun normalizeMode(mode: String): String = when {
    mode == "ltr" || mode == "ltr-slide" -> "ltr"
    mode == "rtl" || mode == "rtl-slide" -> "rtl"
    else -> "webtoon"
}

@Composable
internal fun RemoteReaderPane(
    workId: String,
    chapterId: String,
    startPage: Int,
    copy: Copy,
    prefs: Prefs,
    bookmarked: Boolean,
    onBookmark: () -> Unit,
    onClose: () -> Unit,
    onChapter: (String) -> Unit,
    onProgress: (String, Int) -> Unit,
    onCoverSaved: (String) -> Unit,
) {
    val lang = resolveLang(prefs.lang, LocalConfiguration.current)
    val more = remember(lang) { moreOf(lang) }
    var reading by remember { mutableStateOf(prefs.reading()) }
    val r = reading
    val mode = normalizeMode(r.readMode)
    val webtoon = mode == "webtoon"
    val rtl = mode == "rtl"
    val context = LocalContext.current
    val view = LocalView.current
    val activity = context as? Activity
    val scope = rememberCoroutineScope()

    val cached = remember(workId) { LocalStore.loadWork(workId) }
    val chapters = remember(workId) { repairChapters(cached?.chapters.orEmpty()).sortedBy { it.index } }
    val chapterIdx = chapters.indexOfFirst { it.id == chapterId }
    val chapter = chapters.getOrNull(chapterIdx) ?: chapters.firstOrNull()
    val prevChapter = if (chapterIdx > 0) chapters[chapterIdx - 1] else null
    val nextChapter = if (chapterIdx >= 0) chapters.getOrNull(chapterIdx + 1) else null

    var pages by remember(chapterId) { mutableStateOf(chapter?.pages ?: emptyList()) }
    var loading by remember(chapterId) { mutableStateOf(pages.isEmpty()) }
    var err by remember(chapterId) { mutableStateOf("") }
    var reloadNonce by remember(chapterId) { mutableIntStateOf(0) }
    var index by remember(chapterId) { mutableIntStateOf(startPage.coerceAtLeast(0)) }
    var chrome by remember { mutableStateOf(!r.fullscreen) }
    var settings by remember { mutableStateOf(false) }
    var catalog by remember { mutableStateOf(false) }

    val bg = when (r.bgColor) {
        "white" -> Color.White
        "gray" -> Color(0xFF222222)
        else -> Color.Black
    }
    val fg = if (r.bgColor == "white") Color.Black else Color.White

    fun patch(next: ReadingPrefs) {
        reading = next
        prefs.setReading(next)
    }

    BackHandler(enabled = settings || catalog) {
        if (settings) settings = false else catalog = false
    }

    // 全屏 / 常亮 / 方向
    DisposableEffect(r.fullscreen, chrome) {
        val window = activity?.window
        if (window != null) {
            val controller = WindowCompat.getInsetsController(window, view)
            if (r.fullscreen && !chrome) {
                controller.hide(WindowInsetsCompat.Type.systemBars())
                controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            } else {
                controller.show(WindowInsetsCompat.Type.systemBars())
            }
        }
        onDispose {
            activity?.window?.let { WindowCompat.getInsetsController(it, view).show(WindowInsetsCompat.Type.systemBars()) }
        }
    }
    DisposableEffect(r.keepScreenOn) {
        val window = activity?.window
        if (r.keepScreenOn) window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        else window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        onDispose { window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) }
    }
    DisposableEffect(r.rotation) {
        activity?.requestedOrientation = when (r.rotation) {
            "auto" -> ActivityInfo.SCREEN_ORIENTATION_FULL_USER
            "landscape", "lock-landscape" -> ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
            else -> ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        }
        onDispose { activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT }
    }

    // 拉取本章图片列表
    LaunchedEffect(chapterId, reloadNonce) {
        if (pages.isNotEmpty() && reloadNonce == 0) {
            loading = false
            return@LaunchedEffect
        }
        val href = chapter?.href
        if (href.isNullOrBlank()) {
            loading = false
            if (pages.isEmpty()) err = copy.emptyCat
            return@LaunchedEffect
        }
        loading = pages.isEmpty()
        err = ""
        val (fresh, e) = withContext(Dispatchers.IO) { Crawler.fetchPages(href) }
        loading = false
        if (fresh.isNotEmpty()) {
            pages = fresh
            if (cached != null && chapter != null) {
                LocalStore.saveWork(
                    cached.copy(chapters = cached.chapters.map { if (it.id == chapter.id) it.copy(pages = fresh) else it }),
                )
            }
        } else if (pages.isEmpty()) {
            err = e ?: copy.emptyCat
        }
    }

    // 预加载当前页之后几页
    LaunchedEffect(pages, index) {
        if (pages.isEmpty()) return@LaunchedEffect
        for (i in index + 1..minOf(index + 3, pages.lastIndex)) {
            Crawler.prefetchPage(pages[i])
        }
    }

    val listState = rememberLazyListState()
    val pagerState = rememberPagerState(initialPage = startPage.coerceAtLeast(0)) { pages.size.coerceAtLeast(1) }
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { runCatching { focus.requestFocus() } }

    // 初始定位（竖向滚动）
    var seeded by remember(chapterId) { mutableStateOf(false) }
    LaunchedEffect(pages, webtoon) {
        if (!webtoon || pages.isEmpty() || seeded) return@LaunchedEffect
        seeded = true
        val p = startPage.coerceIn(0, pages.lastIndex)
        index = p
        if (p > 0) runCatching { listState.scrollToItem(p) }
    }

    // 进度上报
    LaunchedEffect(listState, webtoon, chapterId) {
        if (!webtoon) return@LaunchedEffect
        snapshotFlow { listState.firstVisibleItemIndex }.collect { i ->
            if (pages.isNotEmpty() && i in pages.indices) {
                index = i
                onProgress(chapterId, i)
            }
        }
    }
    LaunchedEffect(pagerState, webtoon, chapterId) {
        if (webtoon) return@LaunchedEffect
        snapshotFlow { pagerState.currentPage }.collect { i ->
            if (pages.isNotEmpty() && i in pages.indices) {
                index = i
                onProgress(chapterId, i)
            }
        }
    }

    fun seek(page: Int) {
        if (pages.isEmpty()) return
        val p = page.coerceIn(0, pages.lastIndex)
        index = p
        scope.launch {
            if (webtoon) listState.animateScrollToItem(p) else pagerState.animateScrollToPage(p)
        }
    }

    fun step(delta: Int) {
        if (pages.isEmpty()) return
        val target = index + delta
        when {
            target < 0 -> prevChapter?.let { onChapter(it.id) }
            target > pages.lastIndex -> nextChapter?.let { onChapter(it.id) }
            else -> seek(target)
        }
    }

    fun onTap(fracX: Float) {
        when {
            fracX in 0.32f..0.68f -> chrome = !chrome
            !r.tapTurn -> chrome = !chrome
            webtoon -> chrome = !chrome
            fracX < 0.32f -> step(if (rtl) 1 else -1)
            else -> step(if (rtl) -1 else 1)
        }
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(bg)
            .focusRequester(focus)
            .focusable()
            .onPreviewKeyEvent { e ->
                if (!r.volumeTurn || e.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                when (e.key) {
                    Key.VolumeUp, Key.DirectionUp, Key.PageUp -> { step(if (rtl) 1 else -1); true }
                    Key.VolumeDown, Key.DirectionDown, Key.PageDown -> { step(if (rtl) -1 else 1); true }
                    else -> false
                }
            }
            .readerTapObserve { fracX -> onTap(fracX) },
    ) {
        when {
            loading && pages.isEmpty() -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CouiCircularProgress(Modifier.size(32.dp))
            }
            pages.isEmpty() -> Column(
                Modifier.fillMaxSize().padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text(err.ifBlank { copy.emptyCat }, color = fg.copy(alpha = 0.7f), textAlign = TextAlign.Center)
                Spacer(Modifier.height(16.dp))
                Text(
                    if (lang == "en") "Retry" else if (lang == "zh-TW") "重試" else "重试",
                    color = fg,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(fg.copy(alpha = 0.15f))
                        .clickable(interactionSource = null, indication = null) { reloadNonce++ }
                        .padding(horizontal = 20.dp, vertical = 8.dp),
                )
            }
            webtoon -> LazyColumn(
                overscrollEffect = rememberCouiOverscrollEffect(),
                state = listState,
                modifier = Modifier.fillMaxSize(),
            ) {
                items(count = pages.size, key = { it }) { i ->
                    ReaderPageImage(pages[i], webtoon = true, fg = fg, lang = lang)
                }
                item(key = "end") {
                    Column(
                        Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            if (lang == "en") "End of chapter" else if (lang == "zh-TW") "本章結束" else "本章结束",
                            color = fg.copy(alpha = 0.45f),
                            fontSize = 12.sp,
                        )
                        if (nextChapter != null) {
                            Spacer(Modifier.height(10.dp))
                            Text(
                                nextChapter.title,
                                color = fg,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Medium,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(fg.copy(alpha = 0.12f))
                                    .clickable(interactionSource = null, indication = null) { onChapter(nextChapter.id) }
                                    .padding(horizontal = 20.dp, vertical = 10.dp),
                            )
                        }
                    }
                }
            }
            else -> HorizontalPager(
                state = pagerState,
                reverseLayout = rtl,
                beyondViewportPageCount = 1,
                modifier = Modifier.fillMaxSize(),
            ) { page ->
                val src = pages.getOrNull(page)
                if (src != null) ReaderPageImage(src, webtoon = false, fg = fg, lang = lang)
            }
        }

        // 页码（工具栏隐藏时）
        if (!chrome && r.showPageNum && pages.isNotEmpty()) {
            Text(
                "${(index + 1).coerceAtMost(pages.size)} / ${pages.size}",
                color = Color.White,
                fontSize = 12.sp,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 18.dp)
                    .background(Color.Black.copy(alpha = 0.45f), RoundedCornerShape(50))
                    .padding(horizontal = 10.dp, vertical = 4.dp),
            )
        }

        // 顶栏
        AnimatedVisibility(
            visible = chrome,
            enter = fadeIn() + slideInVertically { -it },
            exit = fadeOut() + slideOutVertically { -it },
            modifier = Modifier.align(Alignment.TopCenter),
        ) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .background(bg.copy(alpha = 0.92f))
                    .statusBarsPadding()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onClose) {
                    Icon(CouiIcons.Outlined.Back, contentDescription = "返回", tint = fg)
                }
                Column(Modifier.weight(1f)) {
                    Text(
                        cached?.work?.title ?: copy.bookstore,
                        color = fg,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (!chapter?.title.isNullOrBlank()) {
                        Text(
                            chapter!!.title,
                            color = fg.copy(alpha = 0.6f),
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                IconButton(onClick = onBookmark) {
                    Icon(
                        if (bookmarked) CouiIcons.Filled.BookOpen else ShuIcons.BookOpenOutlined,
                        contentDescription = copy.addShelf,
                        tint = fg,
                    )
                }
            }
        }

        // 底栏
        AnimatedVisibility(
            visible = chrome,
            enter = fadeIn() + slideInVertically { it },
            exit = fadeOut() + slideOutVertically { it },
            modifier = Modifier.align(Alignment.BottomCenter),
        ) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .background(bg.copy(alpha = 0.92f))
                    .navigationBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
            ) {
                if (pages.isNotEmpty()) {
                    PageSlider(index, pages.size, onSeek = { seek(it) }, modifier = Modifier.fillMaxWidth())
                }
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    ReaderToolCell {
                        ReaderTool(ShuIcons.SkipPrev, if (lang == "en") "Prev" else "上一章", { prevChapter?.let { onChapter(it.id) } }, enabled = prevChapter != null, tint = fg)
                    }
                    ReaderToolCell {
                        ReaderTool(ShuIcons.Rows, copy.catalogTitle, { catalog = true }, tint = fg)
                    }
                    ReaderToolCell {
                        ReaderTool(ShuIcons.ReadMode, if (lang == "en") "Mode" else "阅读模式", {
                            patch(r.copy(readMode = when (mode) {
                                "webtoon" -> "ltr"
                                "ltr" -> "rtl"
                                else -> "webtoon"
                            }))
                        }, tint = fg)
                    }
                    ReaderToolCell {
                        ReaderTool(CouiIcons.Outlined.Setting, if (lang == "en") "Settings" else "设置", { settings = true }, tint = fg)
                    }
                    ReaderToolCell {
                        ReaderTool(ShuIcons.SkipNext, if (lang == "en") "Next" else "下一章", { nextChapter?.let { onChapter(it.id) } }, enabled = nextChapter != null, tint = fg)
                    }
                }
            }
        }

        if (settings) {
            ReaderSettingsSheet(
                lang = lang,
                more = more,
                reading = r,
                onChange = { patch(it) },
                onDismiss = { settings = false },
            )
        }
        if (catalog) {
            ChapterCatalogSheet(
                lang = lang,
                title = copy.catalogTitle,
                chapters = chapters,
                currentId = chapterId,
                onPick = { id ->
                    catalog = false
                    if (id != chapterId) onChapter(id)
                },
                onDismiss = { catalog = false },
            )
        }
    }
}

/** 只观察点按（不消费事件），不影响滚动/翻页手势。 */
private fun Modifier.readerTapObserve(onTap: (Float) -> Unit): Modifier = pointerInput(onTap) {
    awaitEachGesture {
        val down = awaitFirstDown(pass = PointerEventPass.Initial, requireUnconsumed = false)
        val start = down.position
        val startTime = down.uptimeMillis
        var moved = false
        while (true) {
            val event = awaitPointerEvent(PointerEventPass.Initial)
            val change = event.changes.firstOrNull { it.id == down.id } ?: break
            if (abs(change.position.x - start.x) > viewConfiguration.touchSlop ||
                abs(change.position.y - start.y) > viewConfiguration.touchSlop
            ) {
                moved = true
            }
            if (!change.pressed) {
                if (!moved && change.uptimeMillis - startTime < 350) {
                    onTap(start.x / size.width.coerceAtLeast(1))
                }
                break
            }
        }
    }
}

/** 单页图片：占位、失败重试。 */
@Composable
private fun ReaderPageImage(src: String, webtoon: Boolean, fg: Color, lang: String) {
    var nonce by remember(src) { mutableIntStateOf(0) }
    var bmp by remember(src, nonce) { mutableStateOf(if (nonce == 0) Crawler.peekPage(src) else null) }
    var fail by remember(src, nonce) { mutableStateOf(false) }
    LaunchedEffect(src, nonce) {
        val cachedBmp = bmp
        if (nonce == 0 && cachedBmp != null && !cachedBmp.isRecycled) return@LaunchedEffect
        val decoded = withContext(Dispatchers.IO) { Crawler.downloadBitmap(src, force = nonce > 0) }
        bmp = decoded
        fail = decoded == null
    }
    val display = bmp
    val shot = remember(display) { display?.asImageBitmap() }
    when {
        shot != null -> {
            val b = display!!
            val ratio = (b.width.toFloat() / b.height.toFloat().coerceAtLeast(1f)).coerceIn(0.01f, 100f)
            if (webtoon) {
                Box(Modifier.fillMaxWidth().aspectRatio(ratio)) {
                    Image(
                        bitmap = shot,
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.FillWidth,
                        alignment = Alignment.TopCenter,
                    )
                }
            } else {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Image(
                        bitmap = shot,
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Fit,
                    )
                }
            }
        }
        fail -> Box(
            Modifier.fillMaxWidth().height(if (webtoon) 180.dp else 320.dp),
            contentAlignment = Alignment.Center,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    if (lang == "en") "Failed to load" else if (lang == "zh-TW") "圖片載入失敗" else "图片加载失败",
                    color = fg.copy(alpha = 0.6f),
                    fontSize = 13.sp,
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    if (lang == "en") "Retry" else if (lang == "zh-TW") "重試" else "重试",
                    color = fg,
                    fontSize = 13.sp,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(fg.copy(alpha = 0.15f))
                        .clickable(interactionSource = null, indication = null) { nonce++ }
                        .padding(horizontal = 18.dp, vertical = 7.dp),
                )
            }
        }
        else -> Box(
            Modifier.fillMaxWidth().height(if (webtoon) 240.dp else 320.dp),
            contentAlignment = Alignment.Center,
        ) {
            CouiCircularProgress(Modifier.size(26.dp))
        }
    }
}

/** 阅读设置（精简版）：只保留真正生效的核心项。 */
@Composable
internal fun ReaderSettingsSheet(
    lang: String,
    more: More,
    reading: ReadingPrefs,
    onChange: (ReadingPrefs) -> Unit,
    onDismiss: () -> Unit,
) {
    fun t(cn: String, tw: String, en: String) = when (lang) {
        "en" -> en
        "zh-TW" -> tw
        else -> cn
    }
    var pick by remember { mutableStateOf<String?>(null) }
    BackHandler(enabled = pick != null) { pick = null }
    val modes = listOf(
        "webtoon" to more.webtoonMode,
        "ltr" to more.ltr,
        "rtl" to more.rtl,
    )
    val rots = listOf(
        "auto" to more.rotAuto,
        "portrait" to t("竖屏", "豎屏", "Portrait"),
        "landscape" to t("横屏", "橫屏", "Landscape"),
    )
    val bgs = listOf("black" to more.bgBlack, "gray" to more.bgGray, "white" to more.bgWhite)
    fun labelOf(id: String, opts: List<Pair<String, String>>) = opts.find { it.first == id }?.second ?: opts.first().second
    Dialog(
        onDismissRequest = { if (pick != null) pick = null else onDismiss() },
        confirmAction = CouiDialogAction(
            text = if (pick != null) t("返回", "返回", "Back") else t("完成", "完成", "Done"),
            onClick = { if (pick != null) pick = null else onDismiss() },
        ),
        placement = CouiDialogPlacement.Bottom,
    ) {
        val currentPick = pick
        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
        ) {
            if (currentPick != null) {
                val spec = when (currentPick) {
                    "mode" -> Triple(t("阅读模式", "閱讀模式", "Reading mode"), modes, normalizeMode(reading.readMode))
                    "rot" -> Triple(more.rotation, rots, reading.rotation)
                    else -> Triple(more.bgColor, bgs, reading.bgColor)
                }
                SmallTitle(spec.first)
                spec.second.forEach { (id, label) ->
                    RadioButtonPreference(label, spec.third == id, {
                        when (currentPick) {
                            "mode" -> onChange(reading.copy(readMode = id))
                            "rot" -> onChange(reading.copy(rotation = id))
                            else -> onChange(reading.copy(bgColor = id))
                        }
                        pick = null
                    })
                }
            } else {
                ArrowPreference(t("阅读模式", "閱讀模式", "Reading mode"), summary = labelOf(normalizeMode(reading.readMode), modes), onClick = { pick = "mode" })
                ArrowPreference(more.rotation, summary = labelOf(reading.rotation, rots), onClick = { pick = "rot" })
                ArrowPreference(more.bgColor, summary = labelOf(reading.bgColor, bgs), onClick = { pick = "bg" })
                SwitchPreference(reading.showPageNum, { onChange(reading.copy(showPageNum = it)) }, more.showPageNum)
                SwitchPreference(reading.fullscreen, { onChange(reading.copy(fullscreen = it)) }, more.fullscreen)
                SwitchPreference(reading.keepScreenOn, { onChange(reading.copy(keepScreenOn = it)) }, more.keepScreenOn)
                SwitchPreference(reading.tapTurn, { onChange(reading.copy(tapTurn = it)) }, more.tapTurn)
                SwitchPreference(reading.volumeTurn, { onChange(reading.copy(volumeTurn = it)) }, more.volumeTurn)
            }
        }
    }
}

@Composable
private fun ChapterCatalogSheet(
    lang: String,
    title: String,
    chapters: List<CachedChapter>,
    currentId: String,
    onPick: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    Dialog(
        onDismissRequest = onDismiss,
        confirmAction = CouiDialogAction(
            text = if (lang == "en") "Done" else "完成",
            onClick = onDismiss,
        ),
        placement = CouiDialogPlacement.Bottom,
    ) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp)) {
            SmallTitle(title)
            LazyColumn(
                overscrollEffect = rememberCouiOverscrollEffect(),
                modifier = Modifier.fillMaxWidth().height(420.dp),
            ) {
                items(count = chapters.size, key = { chapters[it].id }) { i ->
                    val ch = chapters[i]
                    val current = ch.id == currentId
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clickable(interactionSource = null, indication = null) { onPick(ch.id) }
                            .padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            ch.title.ifBlank { "${i + 1}" },
                            color = if (current) CouiTheme.colorScheme.accent else CouiTheme.colorScheme.onSurface,
                            fontWeight = if (current) FontWeight.Medium else FontWeight.Normal,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        if (current) {
                            Text(
                                if (lang == "en") "Reading" else "阅读中",
                                color = CouiTheme.colorScheme.accent,
                                fontSize = 12.sp,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun RowScope.ReaderToolCell(content: @Composable () -> Unit) {
    Box(Modifier.weight(1f), contentAlignment = Alignment.Center) { content() }
}

/** 页码进度：COUI 官方 Slider（离散步进），两端为当前页/总页数。 */
@Composable
internal fun PageSlider(index: Int, count: Int, onSeek: (Int) -> Unit, modifier: Modifier = Modifier) {
    val last = (count - 1).coerceAtLeast(1)
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        CouiText(text = "${(index + 1).coerceIn(1, count.coerceAtLeast(1))}", kind = CouiTextKind.Description, color = CouiTheme.colorScheme.onSurfaceVariant, modifier = Modifier.widthIn(min = 28.dp), textAlign = TextAlign.Center)
        com.itos.coui.slider.Slider(
            modifier = Modifier.weight(1f),
            value = index.coerceIn(0, last).toFloat(),
            onValueChange = { onSeek(it.roundToInt().coerceIn(0, last)) },
            valueRange = 0f..last.toFloat(),
            enabled = count > 1,
        )
        CouiText(text = "${count.coerceAtLeast(1)}", kind = CouiTextKind.Description, color = CouiTheme.colorScheme.onSurfaceVariant, modifier = Modifier.widthIn(min = 28.dp), textAlign = TextAlign.Center)
    }
}
