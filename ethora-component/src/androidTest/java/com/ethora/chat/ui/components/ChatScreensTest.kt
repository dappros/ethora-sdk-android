package com.ethora.chat.ui.components

import android.graphics.Bitmap
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.ethora.chat.core.config.ChatConfig
import com.ethora.chat.core.models.Message
import com.ethora.chat.core.models.Room
import com.ethora.chat.core.models.RoomMember
import com.ethora.chat.core.models.RoomType
import com.ethora.chat.core.models.User
import com.ethora.chat.core.store.ChatStore
import com.ethora.chat.core.store.MessageStore
import com.ethora.chat.core.store.PendingMediaSendQueue
import com.ethora.chat.core.store.RoomStore
import com.ethora.chat.core.store.UserStore
import com.ethora.chat.ui.styling.ChatTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.util.Date

/**
 * Renders the real room list and conversation from made-up data, with no server. Each step leaves
 * a screenshot in the test app's `files/screens`, for comparing with the React Native component.
 */
@RunWith(AndroidJUnit4::class)
class ChatScreensTest {
    @get:Rule
    val rule = createComposeRule()

    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val me = User(id = "me", firstName = "Mia", lastName = "Stone", xmppUsername = "me", userJID = "me@host")
    private val ann = User(id = "ann", firstName = "Ann", lastName = "Reed", xmppUsername = "ann", userJID = "ann@host")
    private val now = System.currentTimeMillis()
    private val room = Room(
        id = "team", jid = "team@conference.host", name = "Design team", title = "Design team", usersCnt = 2,
        type = RoomType.GROUP,
        members = listOf(
            RoomMember(id = "me", firstName = "Mia", lastName = "Stone", xmppUsername = "me"),
            RoomMember(id = "ann", firstName = "Ann", lastName = "Reed", xmppUsername = "ann")
        )
    )

    private fun message(id: String, from: User, body: String, minutesAgo: Int) = (now - minutesAgo * 60_000L).let {
        Message(id = id, user = from, date = Date(it), timestamp = it, body = body, roomJid = room.jid, xmppId = id)
    }

    @Before
    fun seed() {
        PendingMediaSendQueue.initialize(instrumentation.targetContext)
        ChatStore.setConfig(ChatConfig(enableAudio = true))
        UserStore.setUser(me)
        val other = room.copy(id = "news", jid = "news@conference.host", name = "News", title = "News", type = RoomType.PUBLIC)
        // Read markers outlive a test in the stores.
        RoomStore.clear()
        RoomStore.setRooms(listOf(room, other))
        MessageStore.setMessagesForRoom(
            room.jid,
            listOf(
                message("1", ann, "Hi! Are the new screens ready?", 1500),
                message("2", me, "Almost. I will send them today", 1490),
                message("3", ann, "Great, *thank you*. Look at https://ethora.com too", 12),
                message("4", me, "Here is the voice note", 9),
                message("5", ann, "media", 8).copy(
                    isMediafile = "true", mimetype = "audio/m4a", location = "https://host/voice.m4a",
                    originalName = "voice.m4a", fileName = "voice.m4a", duration = "7",
                    waveForm = (0 until 64).joinToString(",") { (20 + (it * 37) % 80).toString() }
                ),
                message("6", me, "Not delivered", 1).copy(sendFailed = true)
            )
        )
    }

    private fun show(dark: Boolean = false, content: @Composable () -> Unit) {
        rule.setContent {
            ChatTheme(darkTheme = dark) { Surface(Modifier.fillMaxSize()) { content() } }
        }
    }

    private fun shot(name: String) {
        rule.waitForIdle()
        Thread.sleep(700)
        val folder = File(instrumentation.targetContext.filesDir, "screens").apply { mkdirs() }
        instrumentation.uiAutomation.takeScreenshot()?.let { picture ->
            File(folder, "$name.png").outputStream().use { picture.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }
    }

    @Test
    fun roomList() {
        show { RoomListView(onRoomSelected = {}) }
        rule.onNodeWithText("Design team").assertIsDisplayed()
        shot("rooms")
    }

    @Test
    fun conversationComposerAndAttachSheet() {
        show { ChatRoomView(room = room, xmppClient = null, onBack = {}) }
        rule.onNodeWithText("Not delivered", substring = true).assertIsDisplayed()
        rule.onNodeWithTag(ChatInputTestTags.RECORD_BUTTON).assertIsDisplayed()
        shot("chat")
        rule.onNodeWithTag(ChatInputTestTags.ATTACH_BUTTON).performClick()
        rule.onNodeWithTag(AttachSheetTestTags.CAMERA).assertIsDisplayed()
        rule.onNodeWithTag(AttachSheetTestTags.LIBRARY).assertIsDisplayed()
        rule.onNodeWithTag(AttachSheetTestTags.DOCUMENT).assertIsDisplayed()
        shot("attach")
    }

    /** Needs the microphone permission (install the test APK with `-g`). */
    @Test
    fun voiceMessageIsRecordedAndHandedOver() {
        val clips = mutableListOf<VoiceClip>()
        show { ChatInput(onSendMessage = { _, _ -> }, onSendVoice = { clips += it }) }
        // Shorter than a second: thrown away.
        rule.onNodeWithTag(ChatInputTestTags.RECORD_BUTTON).performClick()
        rule.onNodeWithTag(ChatInputTestTags.SEND_BUTTON).performClick()
        rule.waitForIdle()
        assertEquals(0, clips.size)

        rule.onNodeWithTag(ChatInputTestTags.RECORD_BUTTON).performClick()
        shot("recording")
        Thread.sleep(1500)
        rule.onNodeWithTag(ChatInputTestTags.SEND_BUTTON).performClick()
        rule.waitForIdle()
        val clip = clips.single()
        assertTrue(clip.file.length() > 0 && clip.durationSeconds >= 1)
        clip.file.delete()
    }

    @Test
    fun conversationInDark() {
        show(dark = true) { ChatRoomView(room = room, xmppClient = null, onBack = {}) }
        rule.onNodeWithTag(ChatInputTestTags.INPUT_FIELD).performTextInput("Hello")
        rule.onNodeWithTag(ChatInputTestTags.SEND_BUTTON).assertIsDisplayed()
        shot("chat_dark")
        rule.onNodeWithTag(ChatInputTestTags.ATTACH_BUTTON).performClick()
        shot("attach_dark")
    }
}
