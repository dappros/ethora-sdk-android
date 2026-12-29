package com.ethora.chat.ui.components

import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.ethora.chat.core.media.RemoteFiles
import com.ethora.chat.ui.i18n.rememberChatTranslator
import com.ethora.chat.ui.styling.chatPalette
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

private const val PAGE_WIDTH_PX = 1400

/** An open PDF. Pages are drawn one at a time, only when they come on screen. */
private class PdfDocument(file: File) {
    private val renderer = PdfRenderer(ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY))
    private var closed = false
    val ratios: List<Float> = List(renderer.pageCount) { index ->
        renderer.openPage(index).use { it.width.toFloat() / it.height.coerceAtLeast(1) }
    }

    @Synchronized
    fun render(index: Int): Bitmap? {
        if (closed) return null
        return renderer.openPage(index).use { page ->
            Bitmap.createBitmap(PAGE_WIDTH_PX, (PAGE_WIDTH_PX / ratios[index]).toInt().coerceAtLeast(1), Bitmap.Config.ARGB_8888).also {
                it.eraseColor(android.graphics.Color.WHITE)
                page.render(it, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
            }
        }
    }

    @Synchronized
    fun close() {
        closed = true
        renderer.close()
    }
}

/** The pages of a PDF in a column. [onError] is called when it cannot be loaded or read. */
@Composable
fun PDFViewer(
    pdfUrl: String,
    onLoadingChange: ((Boolean) -> Unit)? = null,
    onError: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val palette = chatPalette()
    val t = rememberChatTranslator()
    var document by remember(pdfUrl) { mutableStateOf<PdfDocument?>(null) }
    var failed by remember(pdfUrl) { mutableStateOf(false) }

    LaunchedEffect(pdfUrl) {
        onLoadingChange?.invoke(true)
        try {
            document = withContext(Dispatchers.IO) { PdfDocument(RemoteFiles.fetch(context, pdfUrl)) }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            android.util.Log.e("PDFViewer", "Failed to render PDF", e)
            failed = true
            onError?.invoke()
        } finally {
            onLoadingChange?.invoke(false)
        }
    }
    DisposableEffect(document) { onDispose { document?.close() } }

    val pdf = document
    if (pdf == null) {
        Box(modifier.fillMaxSize(), Alignment.Center) {
            if (failed) Text(t("preview.pdfFailed").trimEnd(':'), color = palette.danger) else CircularProgressIndicator(color = palette.primary)
        }
        return
    }
    LazyColumn(modifier.fillMaxSize(), contentPadding = PaddingValues(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items(pdf.ratios.size) { index ->
            val page by produceState<Bitmap?>(null, pdf, index) { value = withContext(Dispatchers.IO) { pdf.render(index) } }
            Box(Modifier.fillMaxWidth().aspectRatio(pdf.ratios[index]).background(Color.White)) {
                page?.let {
                    Image(it.asImageBitmap(), "${index + 1}", Modifier.fillMaxSize(), contentScale = ContentScale.FillWidth)
                }
            }
        }
    }
}
