package com.ethora.chat.core.store

import com.ethora.chat.core.call.CallStanzas
import com.ethora.chat.core.models.Room
import com.ethora.chat.core.models.RoomMember
import com.ethora.chat.core.models.User
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/**
 * Names and pictures by XMPP username, from the members of every loaded room (RN `usersSet`).
 * People who are in none of them get their name from [UserDirectory], on the message itself.
 */
object SenderDirectory {
    data class Person(val name: String, val photo: String?)

    private const val DELETED_USER = "Deleted User"
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    val people: StateFlow<Map<String, Person>> =
        RoomStore.rooms.map(::membersOf).stateIn(scope, SharingStarted.Eagerly, emptyMap())

    internal fun membersOf(rooms: List<Room>): Map<String, Person> {
        val out = HashMap<String, Person>()
        rooms.forEach { room ->
            room.members?.forEach { member ->
                val key = keyOf(member.xmppUsername) ?: return@forEach
                val person = personOf(member) ?: return@forEach
                val known = out[key]
                if (known == null || known.photo == null) out[key] = person
            }
        }
        return out
    }

    private fun personOf(member: RoomMember): Person? =
        (readable("${member.firstName.orEmpty()} ${member.lastName.orEmpty()}") ?: readable(member.name))
            ?.let { Person(it, member.profileImage) }

    fun keyOf(xmppUsername: String?): String? =
        xmppUsername?.substringBefore('@')?.lowercase()?.takeIf { it.isNotBlank() }

    /** [value] when it is a person's name and not an id or a tombstone. */
    private fun readable(value: String?): String? =
        value?.trim()?.takeIf { it.isNotEmpty() && it != DELETED_USER && !CallStanzas.looksLikeRawRoomName(it) }

    /** The name to show for a message's sender, or null while only an opaque id is known. */
    fun nameOf(user: User, people: Map<String, Person>): String? =
        keyOf(user.xmppUsername ?: user.id)?.let { people[it]?.name }
            ?: readable("${user.firstName.orEmpty()} ${user.lastName.orEmpty()}")
            ?: readable(user.name)
            ?: readable(user.username)
            ?: user.name?.takeIf { it == DELETED_USER }
            ?: readable(user.id.substringBefore('@'))
}
