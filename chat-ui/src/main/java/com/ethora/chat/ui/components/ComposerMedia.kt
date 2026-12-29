package com.ethora.chat.ui.components

import android.Manifest
import android.content.ContentUris
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.provider.OpenableColumns
import android.provider.Settings
import android.util.Log
import android.webkit.MimeTypeMap
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.ethora.chat.core.store.PendingMediaSendQueue
import java.io.File

/** Shares camera output files with the camera app. A subclass, so it never clashes with the host's provider. */
class EthoraFileProvider : FileProvider()

/** A picture from the device library, for the strip in the attach sheet. */
internal data class RecentPhoto(val id: Long, val uri: Uri)

internal object ComposerMedia {
    private const val TAG = "ComposerMedia"
    private const val RECENTS_COUNT = 12

    /**
     * Library permission for the recents strip. Only when the host app declares it: Google Play
     * restricts photo permissions, so the SDK does not add them to every app. Without it the
     * sheet shows the camera tile and "View Library", which need no permission.
     */
    fun libraryPermission(context: Context): String? {
        val wanted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.READ_MEDIA_IMAGES
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }
        return wanted.takeIf { isDeclared(context, it) }
    }

    fun canReadLibrary(context: Context): Boolean {
        val permission = libraryPermission(context) ?: return false
        if (isGranted(context, permission)) return true
        // "Select photos" on Android 14+: the chosen pictures are readable.
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE &&
            isGranted(context, Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED)
    }

    fun isGranted(context: Context, permission: String): Boolean =
        ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED

    fun isDeclared(context: Context, permission: String): Boolean = runCatching {
        context.packageManager
            .getPackageInfo(context.packageName, PackageManager.GET_PERMISSIONS)
            .requestedPermissions?.contains(permission) == true
    }.getOrDefault(false)

    fun appSettingsIntent(context: Context): Intent =
        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", context.packageName, null))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

    /** Newest pictures first. Call off the main thread. */
    fun loadRecentPhotos(context: Context): List<RecentPhoto> {
        if (!canReadLibrary(context)) return emptyList()
        return runCatching {
            val collection = MediaStore.Images.Media.EXTERNAL_CONTENT_URI
            context.contentResolver.query(
                collection,
                arrayOf(MediaStore.Images.Media._ID),
                null,
                null,
                "${MediaStore.Images.Media.DATE_ADDED} DESC"
            )?.use { cursor ->
                buildList {
                    while (size < RECENTS_COUNT && cursor.moveToNext()) {
                        val id = cursor.getLong(0)
                        add(RecentPhoto(id, ContentUris.withAppendedId(collection, id)))
                    }
                }
            }.orEmpty()
        }.onFailure { Log.w(TAG, "Could not read recent media", it) }.getOrDefault(emptyList())
    }

    /** An empty file the camera app writes a full-size photo to. */
    fun newCameraFile(context: Context): File =
        uniqueFile(uploadsDir(context), "camera_${System.currentTimeMillis()}.jpg").apply { createNewFile() }

    fun shareableUri(context: Context, file: File): Uri =
        FileProvider.getUriForFile(context, "${context.packageName}.ethora.files", file)

    /** Copies [uri] into the upload queue's folder. Call off the main thread. Null when unreadable. */
    fun importUri(context: Context, uri: Uri): Pair<File, String>? = runCatching {
        val mimeType = context.contentResolver.getType(uri) ?: "application/octet-stream"
        val displayName = displayName(context, uri)
            ?: "upload_${System.currentTimeMillis()}${extensionForMime(mimeType)}"
        val file = uniqueFile(uploadsDir(context), PendingMediaSendQueue.sanitizeFileName(displayName))
        val input = context.contentResolver.openInputStream(uri) ?: error("Unable to open selected file")
        input.use { from -> file.outputStream().use { from.copyTo(it) } }
        file to mimeType
    }.onFailure { Log.e(TAG, "Error reading selected media", it) }.getOrNull()

    /** First frame of a local video, scaled down for the tray. Call off the main thread. */
    fun videoFrame(file: File): Bitmap? = runCatching {
        val retriever = MediaMetadataRetriever()
        try {
            retriever.setDataSource(file.absolutePath)
            retriever.getFrameAtTime(0)
        } finally {
            retriever.release()
        }
    }.getOrNull()

    fun formatLimit(bytes: Long): String = when {
        bytes >= 1024 * 1024 -> String.format(java.util.Locale.US, "%.1f MB", bytes / (1024.0 * 1024.0))
        bytes >= 1024 -> "${bytes / 1024} KB"
        else -> "$bytes B"
    }

    fun uploadsDir(context: Context): File = PendingMediaSendQueue.pendingUploadsDir(context).apply { mkdirs() }

    fun uniqueFile(directory: File, fileName: String): File {
        val dot = fileName.lastIndexOf('.')
        val base = if (dot > 0) fileName.substring(0, dot) else fileName
        val extension = if (dot > 0) fileName.substring(dot) else ""
        return generateSequence(0) { it + 1 }
            .map { File(directory, if (it == 0) fileName else "${base}_$it$extension") }
            .first { !it.exists() }
    }

    private fun displayName(context: Context, uri: Uri): String? = runCatching {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) cursor.getString(0) else null
        }
    }.getOrNull()

    private fun extensionForMime(mimeType: String): String =
        MimeTypeMap.getSingleton().getExtensionFromMimeType(mimeType)?.takeIf { it.isNotBlank() }?.let { ".$it" } ?: ""
}
