package com.ethora.chat.ui.components

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import com.ethora.chat.ui.i18n.rememberChatTranslator
import com.ethora.chat.ui.styling.ChatIcons
import com.ethora.chat.ui.styling.chatPalette
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val THUMB = 88.dp

/**
 * What the paperclip opens. Same layout as RN `AttachSheet`: "Photos & Videos" with a camera tile
 * and the newest pictures, "View Library", and "Upload a File" below. The picked action runs once
 * the sheet has slid away.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AttachSheet(
    onClose: () -> Unit,
    onCamera: () -> Unit,
    onGallery: () -> Unit,
    onDocument: () -> Unit,
    onPickRecent: (Uri) -> Unit
) {
    val context = LocalContext.current
    val palette = chatPalette()
    val t = rememberChatTranslator()
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var recents by remember { mutableStateOf<List<RecentPhoto>?>(null) }

    LaunchedEffect(Unit) {
        recents = withContext(Dispatchers.IO) { ComposerMedia.loadRecentPhotos(context) }
    }

    fun closeThen(action: () -> Unit) {
        scope.launch { sheetState.hide() }.invokeOnCompletion {
            onClose()
            action()
        }
    }

    // Light keeps RN's own greys, which are not palette entries.
    val text = if (palette.dark) palette.text else Color(0xFF1C1C1E)
    val muted = if (palette.dark) palette.textSecondary else Color(0xFF8A8A8E)
    val hairline = if (palette.dark) palette.divider else Color(0xFFEFEFF2)
    val tileShape = RoundedCornerShape(16.dp)

    ChatBottomSheet(onDismiss = onClose, sheetState = sheetState) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, bottom = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(t("attach.photosAndVideos"), color = text, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            Text(
                text = t("attach.viewLibrary"),
                color = palette.icon,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier
                    .testTag(AttachSheetTestTags.LIBRARY)
                    .clip(RoundedCornerShape(6.dp))
                    .clickable(role = Role.Button) { closeThen(onGallery) }
                    .padding(vertical = 4.dp)
            )
        }
        LazyRow(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item(key = "camera") {
                Box(
                    modifier = Modifier
                        .testTag(AttachSheetTestTags.CAMERA)
                        .size(THUMB)
                        .clip(tileShape)
                        .background(if (palette.dark) palette.surfaceSecondary else Color(0xFFFAFAFC))
                        .border(1.dp, if (palette.dark) palette.border else Color(0xFFE4E4E9), tileShape)
                        .clickable(role = Role.Button) { closeThen(onCamera) },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(ChatIcons.Camera, t("attach.takePhoto"), Modifier.size(26.dp), tint = muted)
                }
            }
            if (recents == null) {
                item(key = "loading") {
                    Box(Modifier.size(THUMB), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(Modifier.size(20.dp), color = muted, strokeWidth = 2.dp)
                    }
                }
            }
            items(recents.orEmpty(), key = { it.id }) { photo ->
                AsyncImage(
                    model = remember(photo.uri) {
                        ImageRequest.Builder(context).data(photo.uri).size(THUMB_DECODE_PX).build()
                    },
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .testTag(AttachSheetTestTags.RECENT)
                        .size(THUMB)
                        .clip(tileShape)
                        .background(hairline)
                        .clickable(role = Role.Button) { closeThen { onPickRecent(photo.uri) } }
                )
            }
        }
        HorizontalDivider(thickness = Dp.Hairline, color = hairline)
        Row(
            modifier = Modifier
                .testTag(AttachSheetTestTags.DOCUMENT)
                .fillMaxWidth()
                .clickable(role = Role.Button) { closeThen(onDocument) }
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(Modifier.width(28.dp), contentAlignment = Alignment.Center) {
                Icon(ChatIcons.Document, null, Modifier.size(20.dp), tint = text)
            }
            Spacer(Modifier.width(12.dp))
            Text(t("attach.uploadFile"), color = text, fontSize = 16.sp, fontWeight = FontWeight.Medium)
        }
        Spacer(Modifier.height(20.dp))
    }
}

private const val THUMB_DECODE_PX = 320

/** Stable tags for UI tests, same rationale as [ChatInputTestTags]. */
object AttachSheetTestTags {
    const val CAMERA = "attach_row_camera"
    const val LIBRARY = "attach_view_library"
    const val DOCUMENT = "attach_row_document"
    const val RECENT = "attach_recent"
}
