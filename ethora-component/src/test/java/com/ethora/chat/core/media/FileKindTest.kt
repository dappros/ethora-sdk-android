package com.ethora.chat.core.media

import org.junit.Assert.assertEquals
import org.junit.Test

class FileKindTest {
    @Test
    fun byMimetype() {
        assertEquals(FileKind.IMAGE, FileKind.of("image/png"))
        assertEquals(FileKind.VIDEO, FileKind.of("video/mp4"))
        assertEquals(FileKind.AUDIO, FileKind.of("audio/mpeg"))
        assertEquals(FileKind.AUDIO, FileKind.of("application/octet-stream"))
        assertEquals(FileKind.FILE, FileKind.of("application/pdf", name = "report.pdf"))
    }

    @Test
    fun voiceMessagesWithoutAudioMimetype() {
        assertEquals(FileKind.AUDIO, FileKind.of(null, duration = "3.2"))
        assertEquals(FileKind.AUDIO, FileKind.of("text/plain", waveForm = "1,2,3"))
        assertEquals(FileKind.AUDIO, FileKind.of("", name = "note.M4A"))
        assertEquals(FileKind.AUDIO, FileKind.of("", url = "https://cdn.io/voicemail/abc?ft=1"))
        assertEquals(FileKind.FILE, FileKind.of("", name = "invoice.zip", duration = "0"))
    }

    @Test
    fun displayNamePrefersOriginalAndAddsExtension() {
        assertEquals("test1.pdf", FileKind.displayName("test1.pdf", "3f9a.pdf", null, "application/pdf"))
        assertEquals("3f9a.pdf", FileKind.displayName(null, "3f9a", null, "application/pdf"))
        assertEquals("my file.png", FileKind.displayName(null, "", "https://c.io/my%20file.png?x=1", null))
        assertEquals("file.bin", FileKind.displayName(null, null, null, null))
    }

    @Test
    fun safeNameCannotLeaveTheFolder() {
        assertEquals(".._.._etc", FileKind.safeFileName("../../etc"))
        assertEquals("file", FileKind.safeFileName(".."))
    }

    @Test
    fun `a document named like a recording stays a document`() {
        assertEquals(FileKind.FILE, FileKind.of("application/pdf", "audio-guide.pdf"))
        assertEquals(FileKind.FILE, FileKind.of("application/pdf", "file", "https://host/voice/1"))
        assertEquals(FileKind.FILE, FileKind.of("application/octet-stream", "Recording.docx"))
        assertEquals(FileKind.FILE, FileKind.of(null, "voice-note.pdf"))
        assertEquals(FileKind.AUDIO, FileKind.of("application/octet-stream", "voicemail-1.bin"))
        assertEquals(FileKind.AUDIO, FileKind.of(null, "voicemail-1"))
        assertEquals(FileKind.AUDIO, FileKind.of("application/octet-stream", "clip.m4a"))
    }
}
