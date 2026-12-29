package com.ethora.chat.core.networking

import com.google.gson.JsonParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AccountParsingTest {
    @Test
    fun filesAcceptBothListNamesAndFieldSpellings() {
        val files = AccountService.parseFiles(
            """{"results":[{"location":"https://h/a.png","originalname":"A.png","mimetype":"image/png"},
               {"locations":["https://h/b.pdf?x=1"],"mimetype":"application/pdf"},{"mimetype":"text/plain"}]}"""
        )
        assertEquals(listOf("A.png", "b.pdf"), files.map { it.name })
        assertTrue(files[0].isMedia)
        assertFalse(files[1].isMedia)
        assertEquals(1, AccountService.parseFiles("""{"items":[{"url":"u"}]}""").size)
        assertTrue(AccountService.parseFiles("oops").isEmpty())
    }

    @Test
    fun memberPageReadsRowsAndTotal() {
        val (rows, _) = memberPage(JsonParser.parseString("""{"items":[{"xmppUsername":"a"}],"total":7}"""))
        assertEquals(1, rows.size)
        assertTrue(memberPage(null).first.isEmpty())
    }
}
