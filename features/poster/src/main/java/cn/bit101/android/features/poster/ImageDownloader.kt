package cn.bit101.android.features.poster

import android.content.ContentValues
import android.content.Context
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import cn.bit101.android.features.common.MainController
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException

/**
 * 把图片下载到系统相册（MediaStore）。
 *
 * 早期实现的问题（本次收口）：
 * - 共享一个 `ContentValues` 实例并跨线程写（并发保存两张图会互相覆盖字段/文件名）；
 * - `CoroutineScope(Dispatchers.IO)` 每次调用新建且不绑定生命周期（无 SupervisorJob，不可取消）；
 * - `newCall(request).execute()` 的 `Response` 未关闭/未检查 HTTP 码（失败时漏连接、还把错误页当图片写进相册）；
 * - 下载失败时已插入的 MediaStore 空条目不会清理；
 * - `async{}.await()` 纯多余；
 * - URL 无扩展名时把整个 URL 当扩展名拼进文件名。
 */
class ImageDownloader {

    private val client = OkHttpClient.Builder().build()

    /** 进程内复用同一作用域：结构化父 Job + 独立失败隔离（单张失败不拖垮后续下载）。 */
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    fun downloadAndAddImage(
        url: String,
        ctx: Context,
        mainController: MainController,
        callback: () -> Unit,
    ) {
        scope.launch {
            val ok = runCatching { saveImage(url, ctx.applicationContext) }.isSuccess
            withContext(Dispatchers.Main) {
                if (ok) {
                    mainController.snackbar("图片已保存到相册!")
                    callback()
                } else {
                    mainController.snackbar("图片保存失败Orz")
                }
            }
        }
    }

    private fun saveImage(url: String, ctx: Context) {
        val extension = extensionOf(url)
        val displayName = "BIT101_IMG_${System.currentTimeMillis()}.$extension"
        val mimeType = when (extension) {
            "png" -> "image/png"
            "gif" -> "image/gif"
            "webp" -> "image/webp"
            else -> "image/jpeg"
        }

        val resolver = ctx.contentResolver
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.MIME_TYPE, mimeType)
            put(MediaStore.Images.Media.DISPLAY_NAME, displayName)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/BIT101/")
                put(MediaStore.Images.Media.IS_PENDING, 1)
            }
        }
        val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
            ?: throw IOException("Failed to create MediaStore entry")

        try {
            val request = Request.Builder().url(url).build()
            resolver.openOutputStream(uri)?.use { outputStream ->
                client.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) throw IOException("HTTP ${response.code}")
                    response.body.byteStream().use { inputStream ->
                        inputStream.copyTo(outputStream)
                    }
                }
            } ?: throw IOException("openOutputStream returned null")

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val publish = ContentValues().apply { put(MediaStore.Images.Media.IS_PENDING, 0) }
                resolver.update(uri, publish, null, null)
            }
        } catch (e: Exception) {
            // 失败时删掉半成品，别在相册里留空条目/残图。
            runCatching { resolver.delete(uri, null, null) }
            throw e
        }
    }

    /** 取 URL 路径最后一段的扩展名，只认常见图片格式；无扩展名时回落 jpg。 */
    private fun extensionOf(url: String): String {
        val path = url.substringBefore('#').substringBefore('?').substringAfterLast('/')
        val ext = path.substringAfterLast('.', "").lowercase()
        return if (ext in setOf("jpg", "jpeg", "png", "gif", "webp")) ext else "jpg"
    }
}
