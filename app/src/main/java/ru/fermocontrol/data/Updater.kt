package ru.fermocontrol.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

data class UpdateInfo(val tag: String, val apkUrl: String, val size: Long)

object Updater {
    private const val OWNER = "OWNER"   // заменить
    private const val REPO = "REPO"     // заменить

    /** null, если релизов или APK в релизе нет. */
    suspend fun latest(): UpdateInfo? = withContext(Dispatchers.IO) {
        val conn = open("https://api.github.com/repos/$OWNER/$REPO/releases/latest")
        try {
            if (conn.responseCode == 404) return@withContext null
            check(conn.responseCode == 200) { "GitHub ответил кодом ${conn.responseCode}" }
            val json = JSONObject(conn.inputStream.bufferedReader().use { it.readText() })
            val assets = json.getJSONArray("assets")
            for (i in 0 until assets.length()) {
                val a = assets.getJSONObject(i)
                if (a.getString("name").endsWith(".apk", ignoreCase = true)) {
                    return@withContext UpdateInfo(
                        tag = json.getString("tag_name"),
                        apkUrl = a.getString("browser_download_url"),
                        size = a.optLong("size", -1L),
                    )
                }
            }
            null
        } finally {
            conn.disconnect()
        }
    }

    suspend fun download(context: Context, info: UpdateInfo): File = withContext(Dispatchers.IO) {
        val dir = File(context.cacheDir, "updates").apply { mkdirs() }
        dir.listFiles()?.forEach { it.delete() }
        val tmp = File(dir, "update.part")
        val target = File(dir, "update.apk")

        val conn = open(info.apkUrl)   // редирект на CDN HttpURLConnection проходит сам
        try {
            check(conn.responseCode == 200) { "Загрузка не удалась: код ${conn.responseCode}" }
            conn.inputStream.use { input -> tmp.outputStream().use { input.copyTo(it) } }
        } catch (e: Exception) {
            tmp.delete()
            throw e
        } finally {
            conn.disconnect()
        }
        if (info.size > 0) {
            check(tmp.length() == info.size) { "Файл скачан не полностью" }
        }
        check(tmp.renameTo(target)) { "Не удалось сохранить файл" }
        target
    }

    /** Сравнивает "v1.0.1" и "1.1" по числам; пропущенные части считаются нулями. */
    fun isNewer(remote: String, local: String): Boolean {
        fun parts(s: String) = s.trim().removePrefix("v").removePrefix("V")
            .split('.', '-').map { it.takeWhile(Char::isDigit).toIntOrNull() ?: 0 }
        val r = parts(remote)
        val l = parts(local)
        for (i in 0 until maxOf(r.size, l.size)) {
            val a = r.getOrElse(i) { 0 }
            val b = l.getOrElse(i) { 0 }
            if (a != b) return a > b
        }
        return false
    }

    private fun open(url: String) = (URL(url).openConnection() as HttpURLConnection).apply {
        connectTimeout = 15_000
        readTimeout = 30_000
        setRequestProperty("Accept", "application/vnd.github+json")
        setRequestProperty("User-Agent", "Fermocontrol-Android")
    }
}