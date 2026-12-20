package com.shumanyu.app

/**
 * Legacy novel-work ids (from the removed biquge source). Kept only so Prefs can
 * keep filtering them out of library/history/favorites on old installs.
 * The old in-memory catalogue (Manga/Chapter/Page + `catalog` + `percent()`)
 * was removed: `catalog` was always `emptyList()`, so every `catalog.find`
 * returned null and every call site already fell back to the crawled/disk data.
 */
val NOVEL_IDS = setOf("xingyuan", "qingshi", "wuyin", "shenlan", "xiati", "weiming", "baiwu", "guidao")
