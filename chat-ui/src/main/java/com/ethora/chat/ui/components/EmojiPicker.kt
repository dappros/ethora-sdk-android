package com.ethora.chat.ui.components

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ethora.chat.core.reactions.EmojiData
import com.ethora.chat.core.reactions.ReactionEmojis
import com.ethora.chat.ui.i18n.rememberChatTranslator
import com.ethora.chat.ui.styling.chatPalette
import kotlinx.coroutines.launch

private const val QUICK_REACTIONS_MAX = 8
private const val RECENTS_MAX = 14
private const val SEARCH_LIMIT = 140
private const val COLUMNS = 7
private const val RECENTS_ID = "frequent"

/** Last picked emojis, newest first, kept on the device. */
internal object RecentEmojis {
    private const val PREFS = "ethora_chat_emoji"
    private const val KEY = "recent"

    private fun prefs(context: Context) = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun load(context: Context): List<String> =
        prefs(context).getString(KEY, null).orEmpty().split(',').filter(ReactionEmojis::hasGlyph)

    fun add(context: Context, id: String) {
        val next = (listOf(id) + load(context)).distinct().take(RECENTS_MAX)
        prefs(context).edit().putString(KEY, next.joinToString(",")).apply()
    }
}

/** The pill of quick reactions over a long-pressed message, with "+" for the full picker. */
@Composable
internal fun QuickReactionBar(
    quickReactions: List<String>,
    mine: Set<String>,
    onReact: (String) -> Unit,
    onOpenPicker: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    val palette = chatPalette()
    Row(
        modifier = modifier
            .shadow(6.dp, RoundedCornerShape(28.dp))
            .background(palette.surface, RoundedCornerShape(28.dp))
            .padding(horizontal = 6.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        quickReactions.take(QUICK_REACTIONS_MAX).forEach { shortcode ->
            Box(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(if (shortcode in mine) palette.surfaceHighlight else Color.Transparent)
                    .clickable(onClickLabel = shortcode) { onReact(shortcode) },
                contentAlignment = Alignment.Center
            ) {
                Text(ReactionEmojis.glyphFor(shortcode), fontSize = 26.sp, maxLines = 1)
            }
        }
        if (onOpenPicker != null) {
            Box(
                modifier = Modifier
                    .padding(start = 2.dp)
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(palette.surfaceSecondary)
                    .clickable(onClick = onOpenPicker)
                    .semantics { contentDescription = "More reactions" },
                contentAlignment = Alignment.Center
            ) {
                Text("+", fontSize = 22.sp, color = palette.textSecondary)
            }
        }
    }
}

private val CATEGORY_ICONS = mapOf(
    RECENTS_ID to "🕒", "people" to "😀", "nature" to "🐻", "foods" to "🍔", "activity" to "⚽",
    "places" to "🚗", "objects" to "💡", "symbols" to "#️⃣", "flags" to "🏁"
)

/** The full emoji picker: search, categories and recent picks. A tap reports the shortcode. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun EmojiPickerSheet(mine: Set<String>, onPick: (String) -> Unit, onDismiss: () -> Unit) {
    val palette = chatPalette()
    val t = rememberChatTranslator()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var query by remember { mutableStateOf("") }
    val sections = remember {
        val recents = RecentEmojis.load(context).mapNotNull(EmojiData::find)
        buildList {
            if (recents.isNotEmpty()) add(Triple(RECENTS_ID, "Frequently used", recents))
            EmojiData.CATEGORIES.forEach { add(Triple(it.id, it.name, it.emojis)) }
        }
    }
    // Index of each section's header in the grid (a header is one item).
    val headerIndexes = remember(sections) { sections.runningFold(0) { at, section -> at + 1 + section.third.size }.dropLast(1) }
    val found = remember(query) { if (query.isBlank()) emptyList() else EmojiData.search(query, SEARCH_LIMIT) }
    val grid = rememberLazyGridState()
    val current by remember(headerIndexes) {
        derivedStateOf { headerIndexes.indexOfLast { it <= grid.firstVisibleItemIndex }.coerceAtLeast(0) }
    }
    val pick = { id: String ->
        RecentEmojis.add(context, id)
        onPick(id)
    }

    ChatBottomSheet(
        onDismiss = onDismiss,
        topRadius = 20.dp,
        scrim = Color.Black.copy(alpha = 0.45f),
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(Modifier.fillMaxWidth().fillMaxHeight(0.62f).imePadding().padding(horizontal = 12.dp)) {
            BasicTextField(
                value = query,
                onValueChange = { query = it },
                singleLine = true,
                textStyle = TextStyle(color = palette.text, fontSize = 16.sp),
                cursorBrush = SolidColor(palette.primary),
                modifier = Modifier
                    .padding(bottom = 8.dp)
                    .fillMaxWidth()
                    .height(40.dp)
                    .background(palette.surfaceSecondary, RoundedCornerShape(14.dp)),
                decorationBox = { field ->
                    Box(Modifier.padding(horizontal = 14.dp), contentAlignment = Alignment.CenterStart) {
                        if (query.isEmpty()) Text(t("search.placeholder"), color = palette.textMuted, fontSize = 16.sp)
                        field()
                    }
                }
            )
            LazyVerticalGrid(columns = GridCells.Fixed(COLUMNS), state = grid, modifier = Modifier.weight(1f).fillMaxWidth()) {
                if (query.isNotBlank()) {
                    items(found, key = { it.id }) { EmojiCell(it.id, it.glyph, it.id in mine, pick) }
                } else {
                    sections.forEach { (id, name, emojis) ->
                        item(key = "header:$id", span = { GridItemSpan(maxLineSpan) }) {
                            Box(Modifier.height(34.dp), contentAlignment = Alignment.CenterStart) {
                                Text(
                                    name.uppercase(),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    letterSpacing = 0.6.sp,
                                    color = palette.textMuted
                                )
                            }
                        }
                        items(emojis, key = { "$id:${it.id}" }) { EmojiCell(it.id, it.glyph, it.id in mine, pick) }
                    }
                }
            }
            if (query.isBlank()) {
                HorizontalDivider(color = palette.border, thickness = 0.5.dp)
                Row(
                    Modifier.fillMaxWidth().padding(vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    sections.forEachIndexed { index, (id, name, _) ->
                        Box(
                            Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(if (index == current) palette.surfaceSecondary else Color.Transparent)
                                .clickable(onClickLabel = name) { scope.launch { grid.scrollToItem(headerIndexes[index]) } },
                            contentAlignment = Alignment.Center
                        ) { Text(CATEGORY_ICONS[id].orEmpty(), fontSize = 18.sp, maxLines = 1) }
                    }
                }
            }
        }
    }
}

@Composable
private fun EmojiCell(id: String, glyph: String, selected: Boolean, onClick: (String) -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(46.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) chatPalette().surfaceHighlight else Color.Transparent)
            .clickable(onClickLabel = id) { onClick(id) },
        contentAlignment = Alignment.Center
    ) {
        Text(text = glyph, fontSize = 28.sp, maxLines = 1)
    }
}
