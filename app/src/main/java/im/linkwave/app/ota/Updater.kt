package im.linkwave.app.ota

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import im.linkwave.app.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

/**
 * GitHub Releases 驱动的 OTA。
 *
 * 流程：GET /repos/{owner}/{repo}/releases/latest → 读 tag_name(v1.2.3) 与 asset(*.apk)
 *      → 与 BuildConfig.VERSION_NAME 比较 → 下载到 cacheDir/updates/ → FileProvider 拉起系统安装器
 *
 * 仓库地址来自 BuildConfig（local.properties / CI 环境变量注入），不写死在源码里。
 */
data class ReleaseInfo(
    val version: String,
    val notes: String,
    val apkUrl: String,
    val sizeBytes: Long,
    val htmlUrl: String,
)

object Updater {

    private const val API = "https://api.github.com"

    fun repoSlug(): String = "${BuildConfig.OTA_OWNER}/${BuildConfig.OTA_REPO}"

    suspend fun checkLatest(): ReleaseInfo? = withContext(Dispatchers.IO) {
        val url = URL("$API/repos/${repoSlug()}/releases/latest")
        val conn = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            setRequestProperty("Accept", "application/vnd.github+json")
            setRequestProperty("User-Agent", "Linkwave-Android/${BuildConfig.VERSION_NAME}")
            connectTimeout = 12_000
            readTimeout = 12_000
        }
        try {
            if (conn.responseCode != 200) return@withContext null
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            val json = JSONObject(body)
            val tag = json.optString("tag_name").removePrefix("v")
            val assets = json.optJSONArray("assets")
            var apkUrl: String? = null
            var size = 0L
            for (i in 0 until (assets?.length() ?: 0)) {
                val a = assets!!.getJSONObject(i)
                val name = a.optString("name")
                if (name.endsWith(".apk", ignoreCase = true)) {
                    apkUrl = a.optString("browser_download_url")
                    size = a.optLong("size")
                    break
                }
            }
            if (apkUrl == null) return@withContext null
            ReleaseInfo(
                version = tag,
                notes = json.optString("body", ""),
                apkUrl = apkUrl,
                sizeBytes = size,
                htmlUrl = json.optString("html_url", ""),
            )
        } catch (e: Exception) {
            null
        } finally {
            conn.disconnect()
        }
    }

    /** 语义化版本比较：返回 true 表示远端更新 */
    fun isNewer(remote: String, local: String = BuildConfig.VERSION_NAME): Boolean {
        fun parts(v: String) = v.substringBefore('-').split('.').map { it.toIntOrNull() ?: 0 }
        val a = parts(remote)
        val b = parts(local)
        for (i in 0 until maxOf(a.size, b.size)) {
            val x = a.getOrElse(i) { 0 }
            val y = b.getOrElse(i) { 0 }
            if (x != y) return x > y
        }
        return false
    }

    suspend fun download(context: Context, info: ReleaseInfo, onProgress: (Int) -> Unit = {}): File =
        withContext(Dispatchers.IO) {
            val dir = File(context.cacheDir, "updates").apply { mkdirs() }
            info.apkUrl.substringAfterLast('/').let { if (it.isNotEmpty()) File(dir, it) else File(dir, "linkwave-${info.version}.apk") }
            val out = File(dir, "linkwave-${info.version}.apk")
            if (out.exists() && (info.sizeBytes == 0L || out.length() == info.sizeBytes)) return@withContext out

            val conn = (URL(info.apkUrl).openConnection() as HttpURLConnection).apply {
                instanceFollowRedirects = true
                setRequestProperty("User-Agent", "Linkwave-Android")
                connectTimeout = 15_000
                readTimeout = 30_000
            }
            conn.inputStream.use { input ->
                out.outputStream().use { output ->
                    val total = if (info.sizeBytes > 0) info.sizeBytes else conn.contentLengthLong
                    val buf = ByteArray(64 * 1024)
                    var read: Long = 0
                    while (true) {
                        val n = input.read(buf)
                        if (n <= 0) break
                        output.write(buf, 0, n)
                        read += n
                        if (total > 0) onProgress(((read * 100) / total).toInt())
                    }
                }
            }
            conn.disconnect()
            out
        }

    /** 拉起系统安装器；Android 8+ 需引导用户开启「安装未知应用」权限 */
    fun install(context: Context, apk: File) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
            !context.packageManager.canRequestPackageInstalls()
        ) {
            val settings = Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES)
                .setData(Uri.parse("package:${context.packageName}"))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(settings)
            return
        }
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", apk)
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
        (context as? Activity)?.finish()
    }
}
