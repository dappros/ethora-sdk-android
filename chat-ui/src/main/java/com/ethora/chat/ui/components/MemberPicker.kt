package com.ethora.chat.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ethora.chat.core.models.Room
import com.ethora.chat.core.models.RoomMember
import com.ethora.chat.core.store.RoomManagementLogic
import com.ethora.chat.ui.i18n.rememberChatTranslator
import com.ethora.chat.ui.styling.ChatIcons
import com.ethora.chat.ui.styling.chatPalette

internal const val MAX_PICKED_MEMBERS = 20

/** Everyone the app has seen in the user's rooms, by name; without me and without [exclude]. */
internal fun knownPeople(rooms: List<Room>, selfXmppUsername: String?, exclude: Set<String> = emptySet()): List<RoomMember> {
    val self = selfXmppUsername.orEmpty().substringBefore('@')
    return rooms.flatMap { it.members.orEmpty() }
        .filter { member ->
            val local = member.xmppUsername.orEmpty().substringBefore('@')
            local.isNotEmpty() && local != self && local !in exclude
        }
        .distinctBy { it.xmppUsername?.substringBefore('@') }
        .sortedBy { RoomManagementLogic.memberName(it)?.lowercase() ?: "\uFFFF" }
}

/** Searchable list of people with check marks, at most [MAX_PICKED_MEMBERS] picked. */
@Composable
internal fun MemberPicker(
    people: List<RoomMember>,
    selected: Set<String>,
    onToggle: (xmppUsername: String) -> Unit,
    modifier: Modifier = Modifier,
    maxListHeight: Dp = 300.dp
) {
    val palette = chatPalette()
    val t = rememberChatTranslator()
    var query by remember { mutableStateOf("") }
    val visible = remember(people, query) {
        val needle = query.trim().lowercase()
        if (needle.isEmpty()) people
        else people.filter { (RoomManagementLogic.memberName(it) ?: it.xmppUsername.orEmpty()).lowercase().contains(needle) }
    }
    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        ChatSearchField(value = query, onValueChange = { query = it }, placeholder = t("modal.selectUsers.searchPlaceholder"))
        if (visible.isEmpty()) {
            Text(
                t("modal.selectUsers.empty"),
                color = palette.textSecondary,
                fontSize = 14.sp,
                modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp)
            )
        }
        LazyColumn(Modifier.fillMaxWidth().heightIn(max = maxListHeight)) {
            items(visible, key = { it.xmppUsername.orEmpty() }) { person ->
                val username = person.xmppUsername.orEmpty()
                val checked = username in selected
                val name = RoomManagementLogic.memberName(person) ?: username
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .toggleable(
                            value = checked,
                            enabled = checked || selected.size < MAX_PICKED_MEMBERS,
                            role = Role.Checkbox,
                            onValueChange = { onToggle(username) }
                        )
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ChatAvatar(name = name, imageUrl = person.profileImage, size = 40.dp)
                    Text(
                        name,
                        color = palette.text,
                        fontSize = 16.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    CheckMark(checked)
                }
            }
        }
    }
}

/** Round check mark, filled while [checked]. */
@Composable
internal fun CheckMark(checked: Boolean, modifier: Modifier = Modifier) {
    val palette = chatPalette()
    Box(
        modifier = modifier
            .size(22.dp)
            .clip(CircleShape)
            .then(
                if (checked) Modifier.background(palette.primary)
                else Modifier.border(1.5.dp, palette.textMuted, CircleShape)
            ),
        contentAlignment = Alignment.Center
    ) {
        if (checked) Icon(ChatIcons.SingleTick, null, Modifier.size(14.dp), tint = palette.textOnPrimary)
    }
}
