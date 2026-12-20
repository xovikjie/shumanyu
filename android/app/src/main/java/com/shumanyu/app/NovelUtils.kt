package com.shumanyu.app

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Constraints

/**
 * Pure novel-reader helpers, moved out of App.kt (7261 lines) unchanged
 * apart from `private` -> `internal` so App.kt can still call them.
 * Covered by NovelReaderLayoutTest (normalizedNovelChapterTitle, favoriteTags).
 * No behaviour change.
 */
internal fun novelReadingBody(raw: String, title: String): String {
    val trimmed = raw.trim()
    if (trimmed.isEmpty()) return trimmed
    val parts = trimmed.split('\n')
    val first = parts.first().trim().trimStart('\u3000', ' ')
    if (first.length > 64) return trimmed
    val compact = { s: String ->
        s.replace(Regex("[\\s\\u3000]"), "")
            .replace(Regex("[（(]第?\\d+\\s*/\\s*\\d+页[）)]"), "")
            .replace(Regex("[（(]\\d+\\s*/\\s*\\d+[）)]"), "")
    }
    val head = compact(first)
    val want = compact(title)
    val titled = want.isNotBlank() && head == want || (want.length >= 4 && head.isNotBlank() && (head.startsWith(want) || head.endsWith(want)))
    if (!titled) return trimmed
    return parts.drop(1).joinToString("\n").trim()
}

internal fun novelRestorePage(start: Int, pages: Int): Int {
    if (pages <= 1 || start <= 0) return 0
    if (start < pages) return start
    return ((start / 1000f) * (pages - 1)).toInt().coerceIn(0, pages - 1)
}

internal fun paginateNovel(
    measurer: androidx.compose.ui.text.TextMeasurer,
    text: String,
    style: TextStyle,
    width: Int,
    height: Int,
    firstHeight: Int = height,
): List<String> {
    if (text.isBlank() || width <= 0 || height <= 0) return listOf(text)
    val pages = ArrayList<String>()
    var rest = text.trim()
    var guard = 0
    while (rest.isNotEmpty() && guard++ < 800) {
        var lo = 1
        var hi = rest.length
        var fit = 1
        while (lo <= hi) {
            val mid = (lo + hi) ushr 1
            val h = measurer.measure(
                AnnotatedString(rest.substring(0, mid)),
                style = style,
                constraints = Constraints(maxWidth = width),
            ).size.height
            if (h <= if(pages.isEmpty())firstHeight else height) {
                fit = mid
                lo = mid + 1
            } else {
                hi = mid - 1
            }
        }
        if (fit < rest.length) {
            val slice = rest.substring(0, fit)
            val nl = slice.lastIndexOf('\n')
            if (nl >= fit * 0.55) fit = nl + 1
        }
        fit = fit.coerceIn(1, rest.length)
        pages.add(rest.substring(0, fit).trimEnd())
        rest = rest.substring(fit).trimStart('\n')
    }
    return pages.ifEmpty { listOf(text) }
}

internal fun favoriteTags(work: CrawledWork): List<String> =
    (work.tags + work.genres.split(Regex("""[,，、/|\s]+""")))
        .map { it.trim() }.filter { it.isNotBlank() && it !in setOf("推荐","推薦","全部","搜索","其他","小说","漫画") && !it.startsWith("__") }.distinct()

internal fun normalizedNovelChapterTitle(title:String,index:Int,body:String=""):String {
    val clean=title.trim().replace(Regex("""^\d+\s+(?=第)"""),"")
    val heading=if(clean.isBlank() || clean.all { it.isDigit() }) "第${clean.toIntOrNull() ?: (index+1)}章" else clean
    val first=body.trim().lineSequence().firstOrNull().orEmpty().trim().trimStart('　')
    val generic=Regex("""^第[零〇一二三四五六七八九十百千万两\d\s]+[章节回]$""")
    return if(generic.matches(heading) && first.length in 3..70 && first.startsWith(heading))first else heading
}
