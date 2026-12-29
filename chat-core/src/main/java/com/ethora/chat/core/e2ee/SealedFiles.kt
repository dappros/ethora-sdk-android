package com.ethora.chat.core.e2ee

import android.content.Context
import com.ethora.chat.core.media.FileKind
import com.ethora.chat.core.media.RemoteFiles
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.IOException

/** A sealed attachment after decryption, kept in the app's private cache. */
data class OpenedSealedFile(val path: String, val name: String, val mimetype: String, val size: Long)

/** Opens attachments of encrypted rooms. Port of RN `e2ee/sealedFiles.ts`. */
object SealedFiles {
    private const val DIR = "ethora-sealed"
    private const val NOTE = "meta.json"
    private const val MAX_OPEN_BYTES = 50L * 1024 * 1024

    private val gson = Gson()
    private val opening = RemoteFiles.Once<OpenedSealedFile>()

    private fun folderFor(context: Context, location: String) =
        File(File(context.cacheDir, DIR), RemoteFiles.cacheKey(location))

    /** The copy opened earlier, or null. */
    suspend fun find(context: Context, location: String): OpenedSealedFile? = withContext(Dispatchers.IO) {
        val note = File(folderFor(context, location), NOTE)
        if (!note.exists()) return@withContext null
        runCatching { gson.fromJson(note.readText(), OpenedSealedFile::class.java) }.getOrNull()
            ?.takeIf { File(it.path).exists() }
    }

    /** Downloads and decrypts. Throws when the file cannot be fetched or the key does not fit. */
    suspend fun open(
        context: Context,
        location: String,
        keyMaterial: String,
        onProgress: (Float) -> Unit = {}
    ): OpenedSealedFile = opening.run(location) {
        find(context, location) ?: withContext(Dispatchers.IO) {
            val ciphertext = LimitedBuffer(MAX_OPEN_BYTES)
            RemoteFiles.download(location, ciphertext, onProgress)
            val opened = OmemoFileEnvelope.open(ciphertext.toByteArray(), keyMaterial)
            val folder = folderFor(context, location).apply { mkdirs() }
            // The name was written by the sender: never let it leave the folder.
            val shown = FileKind.displayName(opened.meta.originalname, null, null, opened.meta.mimetype)
            val name = FileKind.safeFileName(shown).trimStart('.').ifEmpty { "file" }.takeIf { it != NOTE } ?: "file.json"
            val target = File(folder, name)
            target.writeBytes(opened.bytes)
            OpenedSealedFile(target.path, shown, opened.meta.mimetype, opened.bytes.size.toLong())
                .also { File(folder, NOTE).writeText(gson.toJson(it)) }
        }
    }

    @Volatile
    private var root: File? = null

    /** Remembers where the copies are, so [clear] works without a screen. */
    fun init(context: Context) {
        root = File(context.cacheDir, DIR)
    }

    /** Forgets every decrypted copy (sign-out, another account). */
    fun clear() {
        root?.deleteRecursively()
    }

    private class LimitedBuffer(private val limit: Long) : ByteArrayOutputStream() {
        override fun write(b: ByteArray, off: Int, len: Int) {
            if (count.toLong() + len > limit) throw IOException("sealed_attachment_too_large")
            super.write(b, off, len)
        }
    }
}
