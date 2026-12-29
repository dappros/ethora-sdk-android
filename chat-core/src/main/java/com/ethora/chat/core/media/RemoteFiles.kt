package com.ethora.chat.core.media

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import com.ethora.chat.core.networking.SecureFileUrl
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest

/** Chat files on their way to the device: kept copies of videos and PDFs, and saving to Downloads. */
object RemoteFiles {
    private const val CACHE_DIR = "ethora-files"
    private const val CONNECT_TIMEOUT_MS = 15_000
    private const val READ_TIMEOUT_MS = 60_000

    /** Name of the kept copy: the file token in the query changes, the file does not. */
    internal fun cacheKey(url: String): String =
        MessageDigest.getInstance("SHA-256")
            .digest(url.substringBefore('#').substringBefore('?').toByteArray())
            .take(16).joinToString("") { "%02x".format(it) }

    /** The local file behind a `file://` or absolute path, null for a remote URL. */
    fun localFile(url: String): File? = when {
        url.startsWith("file://") -> File(Uri.parse(url).path ?: url.removePrefix("file://"))
        url.startsWith("/") -> File(url)
        else -> null
    }

    private fun cacheFile(context: Context, url: String): File =
        File(File(context.cacheDir, CACHE_DIR), cacheKey(url))

    fun findCached(context: Context, url: String): File? =
        localFile(url) ?: cacheFile(context, url).takeIf { it.length() > 0 }

    /** The file on disk, downloaded once. [onProgress] gets 0..1, and stays at 0 when the size is unknown. */
    suspend fun fetch(context: Context, url: String, onProgress: (Float) -> Unit = {}): File =
        withContext(Dispatchers.IO) {
            findCached(context, url)?.let { return@withContext it }
            val target = cacheFile(context, url)
            target.parentFile?.mkdirs()
            val part = File.createTempFile("part", null, target.parentFile)
            try {
                part.outputStream().use { download(url, it, onProgress) }
                if (!part.renameTo(target)) throw IOException("cannot keep the downloaded file")
                target
            } finally {
                part.delete()
            }
        }

    /** Streams [url] into [out] with the viewer's file token. Throws on any HTTP error. */
    internal suspend fun download(url: String, out: OutputStream, onProgress: (Float) -> Unit = {}) {
        val connection = URL(SecureFileUrl.withFileToken(url)).openConnection() as HttpURLConnection
        connection.connectTimeout = CONNECT_TIMEOUT_MS
        connection.readTimeout = READ_TIMEOUT_MS
        try {
            if (connection.responseCode !in 200..299) throw IOException("HTTP ${connection.responseCode}")
            val total = connection.contentLengthLong
            connection.inputStream.use { copy(it, out, total, onProgress) }
        } finally {
            connection.disconnect()
        }
    }

    private suspend fun copy(input: InputStream, out: OutputStream, total: Long, onProgress: (Float) -> Unit) {
        val buffer = ByteArray(64 * 1024)
        var done = 0L
        while (true) {
            currentCoroutineContext().ensureActive()
            val read = input.read(buffer)
            if (read < 0) break
            out.write(buffer, 0, read)
            done += read
            if (total > 0) onProgress((done.toFloat() / total).coerceIn(0f, 1f))
        }
    }

    /**
     * Saves a chat file to the phone's Downloads under [name]; a second file of the same name gets
     * " (1)". Throws when it cannot be written.
     */
    suspend fun saveToDownloads(context: Context, url: String, name: String, mimetype: String?) =
        withContext(Dispatchers.IO) {
            val safeName = FileKind.safeFileName(name)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val resolver = context.contentResolver
                val values = ContentValues().apply {
                    put(MediaStore.Downloads.DISPLAY_NAME, safeName)
                    if (!mimetype.isNullOrBlank()) put(MediaStore.Downloads.MIME_TYPE, mimetype)
                    put(MediaStore.Downloads.IS_PENDING, 1)
                }
                val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                    ?: throw IOException("Downloads is not available")
                try {
                    (resolver.openOutputStream(uri) ?: throw IOException("cannot write to Downloads"))
                        .use { writeTo(it, context, url) }
                    resolver.update(uri, ContentValues().apply { put(MediaStore.Downloads.IS_PENDING, 0) }, null, null)
                } catch (e: Exception) {
                    resolver.delete(uri, null, null)
                    throw e
                }
            } else {
                @Suppress("DEPRECATION")
                val folder = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
                folder.mkdirs()
                val target = uniqueFile(folder, safeName)
                try {
                    target.outputStream().use { writeTo(it, context, url) }
                } catch (e: Exception) {
                    target.delete()
                    throw e
                }
            }
        }

    private suspend fun writeTo(out: OutputStream, context: Context, url: String) {
        val kept = findCached(context, url)
        if (kept != null) kept.inputStream().use { it.copyTo(out) } else download(url, out)
    }

    /** `report.pdf`, then `report (1).pdf`, `report (2).pdf`, ... */
    internal fun uniqueFile(folder: File, name: String): File {
        val base = name.substringBeforeLast('.', name)
        val extension = name.removePrefix(base)
        return generateSequence(0) { it + 1 }
            .map { File(folder, if (it == 0) name else "$base ($it)$extension") }
            .first { !it.exists() }
    }

    fun clear(context: Context) {
        File(context.cacheDir, CACHE_DIR).deleteRecursively()
    }

    /** One download per key at a time; later callers wait for the first. */
    internal class Once<T> {
        private val running = HashMap<String, CompletableDeferred<T>>()

        suspend fun run(key: String, block: suspend () -> T): T {
            val (task, mine) = synchronized(running) {
                running[key]?.let { it to false }
                    ?: (CompletableDeferred<T>().also { running[key] = it } to true)
            }
            if (!mine) return task.await()
            try {
                return block().also { task.complete(it) }
            } catch (e: Throwable) {
                task.completeExceptionally(e)
                throw e
            } finally {
                synchronized(running) { running.remove(key) }
            }
        }
    }
}

/** Progress (0..1) of the uploads now running, by the path of the picked file. */
object UploadProgress {
    private val _progress = MutableStateFlow<Map<String, Float>>(emptyMap())
    val progress: StateFlow<Map<String, Float>> = _progress.asStateFlow()

    fun set(path: String, fraction: Float) = _progress.update { it + (path to fraction.coerceIn(0f, 1f)) }

    fun clear(path: String) = _progress.update { it - path }
}
