package com.shumanyu.app

import org.json.JSONObject
import java.io.ByteArrayInputStream
import java.net.HttpURLConnection
import java.net.URI
import java.net.URL
import javax.xml.parsers.DocumentBuilderFactory
import org.w3c.dom.Element
import org.xml.sax.ErrorHandler
import org.xml.sax.SAXParseException

internal data class GitHubRelease(val version:String,val code:Long?,val notes:String,val page:String)

internal object GitHubUpdates {
    const val REPOSITORY="xovikjie/shumanyu"
    const val RELEASES="https://github.com/$REPOSITORY/releases"
    private const val API="https://api.github.com/repos/$REPOSITORY/releases/latest"

    private var feedEtag:String?=null
    private var feedRevision:String?=null

    @Synchronized fun releaseRevision():String {
        val connection=URL("https://github.com/$REPOSITORY/releases.atom").openConnection() as HttpURLConnection
        connection.connectTimeout=8_000
        connection.readTimeout=8_000
        connection.useCaches=false
        connection.setRequestProperty("User-Agent","ShuManYu-Android")
        connection.setRequestProperty("Accept","application/atom+xml")
        connection.setRequestProperty("Cache-Control","no-cache")
        feedEtag?.let { connection.setRequestProperty("If-None-Match",it) }
        try {
            if(connection.responseCode==304)return checkNotNull(feedRevision)
            check(connection.responseCode==200) { "Release feed HTTP ${connection.responseCode}" }
            val xml=connection.inputStream.use { String(it.readBytesLimited(1_000_000),Charsets.UTF_8) }
            val revision=checkNotNull(parseReleaseRevision(xml)) { "Invalid release feed" }
            feedRevision=revision
            feedEtag=connection.getHeaderField("ETag")
            return revision
        }finally { connection.disconnect() }
    }

    internal fun parseReleaseRevision(xml:String):String? {
        // Was org.jsoup.Jsoup (XML parser) - the only jsoup use in the app.
        // Replaced with the JDK DocumentBuilder so the jsoup dependency can go
        // (see app/build.gradle.kts). Same contract as before: SHA-256 over the
        // first 10 entries' (id, updated, alternate-link, content), same
        // github.com/$REPOSITORY/releases/tag/ allow-list, null on bad feeds.
        // XXE hardening: DTDs / external entities are disabled.
        val doc = runCatching {
            val factory = DocumentBuilderFactory.newInstance()
            runCatching { factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true) }
            runCatching { factory.setFeature("http://xml.org/sax/features/external-general-entities", false) }
            runCatching { factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false) }
            runCatching { factory.setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false) }
            factory.isXIncludeAware = false
            factory.isExpandEntityReferences = false
            val builder = factory.newDocumentBuilder()
            // Silence the parser's default stderr "[Fatal Error]" prints for
            // malformed feeds; parse() already returns null for them.
            builder.setErrorHandler(object : ErrorHandler {
                override fun warning(e: SAXParseException) {}
                override fun error(e: SAXParseException) {}
                override fun fatalError(e: SAXParseException) {}
            })
            builder.parse(ByteArrayInputStream(xml.toByteArray(Charsets.UTF_8)))
        }.getOrNull() ?: return null
        val root = doc.documentElement ?: return null
        if (root.tagName != "feed") return null
        val entries = doc.getElementsByTagName("entry")
        fun childText(entry: Element, tag: String): String {
            val nodes = entry.getElementsByTagName(tag)
            return if (nodes.length == 0) "" else (nodes.item(0)?.textContent ?: "")
        }
        fun alternateLink(entry: Element): String {
            val links = entry.getElementsByTagName("link")
            for (i in 0 until links.length) {
                val el = links.item(i) as? Element ?: continue
                if (el.getAttribute("rel") == "alternate") return el.getAttribute("href")
            }
            return ""
        }
        val parts = (0 until minOf(entries.length, 10)).mapNotNull { i ->
            val entry = entries.item(i) as? Element ?: return@mapNotNull null
            val link = alternateLink(entry)
            val uri = runCatching { URI(link) }.getOrNull() ?: return@mapNotNull null
            if (uri.scheme != "https" || uri.host != "github.com" || uri.userInfo != null || uri.port != -1 || !uri.path.orEmpty().startsWith("/$REPOSITORY/releases/tag/")) return@mapNotNull null
            listOf(childText(entry, "id"), childText(entry, "updated"), link, childText(entry, "content")).joinToString("\n")
        }
        if (entries.length > 0 && parts.isEmpty()) return null
        return java.security.MessageDigest.getInstance("SHA-256").digest(parts.joinToString("\n").toByteArray(Charsets.UTF_8)).joinToString("") { "%02x".format(it) }
    }

    fun latest():GitHubRelease? {
        val connection=URL(API).openConnection() as HttpURLConnection
        connection.useCaches=false
        connection.setRequestProperty("Cache-Control","no-cache")
        connection.connectTimeout=10_000
        connection.readTimeout=10_000
        connection.setRequestProperty("Accept","application/vnd.github+json")
        connection.setRequestProperty("X-GitHub-Api-Version","2022-11-28")
        connection.setRequestProperty("User-Agent","ShuManYu-Android")
        try {
            if(connection.responseCode==404)return null
            check(connection.responseCode==200){"暂时无法连接 GitHub，请稍后重试"}
            val bytes=connection.inputStream.use { it.readBytesLimited(1_000_000) }
            return parse(String(bytes,Charsets.UTF_8))
        }finally { connection.disconnect() }
    }
    private fun java.io.InputStream.readBytesLimited(limit:Int):ByteArray {
        val output=java.io.ByteArrayOutputStream()
        val buffer=ByteArray(8192)
        while(true){val count=read(buffer);if(count<0)break;check(output.size()+count<=limit){"更新信息过大"};output.write(buffer,0,count)}
        return output.toByteArray()
    }
    fun parse(json:String):GitHubRelease? {
        val item=JSONObject(json)
        if(item.optBoolean("draft") || item.optBoolean("prerelease"))return null
        val page=item.optString("html_url")
        val uri=runCatching { URI(page) }.getOrNull() ?: return null
        if(uri.scheme!="https" || uri.host!="github.com" || uri.userInfo!=null || uri.port!=-1 ||
            !uri.path.orEmpty().startsWith("/$REPOSITORY/releases/tag/"))return null
        val assets=item.optJSONArray("assets") ?: return null
        val hasApk=(0 until assets.length()).any { index->
            val asset=assets.getJSONObject(index)
            asset.optString("name").endsWith(".apk",true) && asset.optLong("size")>0 &&
                asset.optString("browser_download_url").startsWith("https://github.com/$REPOSITORY/releases/download/")
        }
        if(!hasApk)return null
        val tag=item.optString("tag_name").removePrefix("v").removePrefix("V")
        if(!Regex("\\d+(?:\\.\\d+){1,3}").matches(tag))return null
        val body=item.optString("body")
        val code=Regex("<!--\\s*shumanyu-version-code:\\s*(\\d+)\\s*-->").find(body)?.groupValues?.get(1)?.toLongOrNull()
        val notes=Regex("<!--[\\s\\S]*?-->").replace(body,"").trim().take(2000)
        return GitHubRelease(tag,code,notes,page)
    }
    fun isNewer(release:GitHubRelease,currentCode:Long,currentVersion:String):Boolean {
        release.code?.let { return it>currentCode }
        val local=currentVersion.removePrefix("v").removePrefix("V").split('.').map { it.toIntOrNull() ?: return false }
        val remote=release.version.split('.').map { it.toIntOrNull() ?: return false }
        for(i in 0 until maxOf(local.size,remote.size)) {
            val comparison=remote.getOrElse(i){0}.compareTo(local.getOrElse(i){0})
            if(comparison!=0)return comparison>0
        }
        return false
    }
}
