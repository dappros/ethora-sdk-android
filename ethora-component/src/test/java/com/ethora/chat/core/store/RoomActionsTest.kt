package com.ethora.chat.core.store

import com.ethora.chat.core.config.ChatColorScheme
import com.ethora.chat.core.config.ChatConfig
import com.ethora.chat.core.config.FeaturesConfig
import com.ethora.chat.core.models.Room
import com.ethora.chat.core.models.RoomMember
import com.ethora.chat.core.models.RoomType
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RoomActionsTest {
    private val room = Room(id = "a", jid = "a@conf", name = "a", title = "A")

    @After
    fun tearDown() {
        ChatStore.setConfig(null)
    }

    @Test
    fun showReportFollowsRoleAndFlag() {
        assertTrue(RoomManagementLogic.showReport(room, null))
        assertTrue(RoomManagementLogic.showReport(room, ChatConfig(features = FeaturesConfig())))
        assertFalse(RoomManagementLogic.showReport(room, ChatConfig(features = FeaturesConfig(report = false))))
        assertFalse(RoomManagementLogic.showReport(room.copy(role = "moderator"), null))
    }

    @Test
    fun unreadLabel() {
        assertNull(RoomManagementLogic.unreadLabel(room))
        assertEquals("3", RoomManagementLogic.unreadLabel(room.copy(unreadMessages = 3)))
        assertEquals("30+", RoomManagementLogic.unreadLabel(room.copy(unreadMessages = 30, unreadCapped = true)))
    }

    @Test
    fun privateRoomIsFoundWhateverTheUsernameForm() {
        val members = listOf(RoomMember(id = "1", xmppUsername = "app_1"), RoomMember(id = "2", xmppUsername = "app_2"))
        val private = room.copy(type = RoomType.PRIVATE, members = members)
        assertEquals(private, RoomManagementLogic.privateRoomWith(listOf(private), "2"))
        assertEquals(private, RoomManagementLogic.privateRoomWith(listOf(private), "app_2@host"))
        assertNull(RoomManagementLogic.privateRoomWith(listOf(private), "2", e2ee = true))
        assertNull(RoomManagementLogic.privateRoomWith(listOf(private.copy(type = RoomType.GROUP)), "2"))
    }

    @Test
    fun removingMembersIsForModeratorsAndNeverOneself() {
        val other = RoomMember(id = "2", xmppUsername = "app_2")
        val moderated = room.copy(role = "moderator", type = RoomType.PUBLIC)
        assertTrue(RoomManagementLogic.canRemoveMember(moderated, other, "app_1"))
        assertFalse(RoomManagementLogic.canRemoveMember(moderated, other, "app_2@host"))
        assertFalse(RoomManagementLogic.canRemoveMember(moderated.copy(type = RoomType.PRIVATE), other, "app_1"))
        assertFalse(RoomManagementLogic.canRemoveMember(room, other, "app_1"))
    }

    @Test
    fun privateChatNeverCountsMoreThanTwo() {
        assertEquals(2, RoomManagementLogic.memberCount(room.copy(type = RoomType.PRIVATE, usersCnt = 4)))
        assertEquals(40, RoomManagementLogic.memberCount(room.copy(usersCnt = 30), loaded = 40))
    }

    @Test
    fun pickedAppearanceWinsUnlessHidden() {
        val host = ChatConfig(colorScheme = ChatColorScheme.LIGHT)
        assertEquals(ChatColorScheme.LIGHT, ThemePreference.effective(host, null))
        assertEquals(ChatColorScheme.DARK, ThemePreference.effective(host, ChatColorScheme.DARK))
        assertEquals(ChatColorScheme.LIGHT, ThemePreference.effective(host.copy(hideAppearance = true), ChatColorScheme.DARK))
        assertEquals(ChatColorScheme.DARK, ThemePreference.effective(ChatConfig(forceDarkTheme = true), null))
    }

    @Test
    fun passwordRules() {
        assertEquals("settings.password.tooShort", PasswordRules("old", "short", "").nextError)
        assertEquals("settings.password.sameAsCurrent", PasswordRules("same-pass", "same-pass", "").nextError)
        assertEquals("settings.password.mismatch", PasswordRules("old", "long-enough", "x").againError)
        assertTrue(PasswordRules("old", "long-enough", "long-enough").ready)
        assertFalse(PasswordRules("", "long-enough", "long-enough").ready)
        assertEquals("settings.password.wrongCurrent", PasswordRules.failureKey(401))
        assertEquals("settings.password.failed", PasswordRules.failureKey(500))
    }
}
