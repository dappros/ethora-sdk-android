package com.ethora.chat.core.call

import org.junit.Assert.assertEquals
import org.junit.Test

class GroupCallTilesTest {
    private fun tile(
        id: String,
        local: Boolean = false,
        speaking: Boolean = false,
        video: Boolean = false,
        muted: Boolean = false
    ) = GroupTileInput(id, id, local, speaking, video, muted)

    @Test
    fun `we are first, the others keep their join order`() {
        val people = GroupCallTiles.ordered(listOf(tile("a"), tile("me", local = true), tile("b")))
        assertEquals(listOf("me", "a", "b"), people.map { it.id })
    }

    @Test
    fun `at most nine videos, speakers first, then us, then the others`() {
        val others = (1..12).map { tile("p$it", video = true, speaking = it == 12) }
        val ids = GroupCallTiles.pickVideoTiles(listOf(tile("me", local = true, video = true)) + others)
        assertEquals(setOf("p12", "me") + (1..7).map { "p$it" }, ids)
        assertEquals(setOf("p12", "me"), GroupCallTiles.pickVideoTiles(listOf(tile("me", local = true, video = true)) + others, max = 2))
    }

    @Test
    fun `somebody without a camera never takes a video place`() {
        assertEquals(setOf("b"), GroupCallTiles.pickVideoTiles(listOf(tile("a", speaking = true), tile("b", video = true))))
    }

    @Test
    fun `grid columns follow the people and the orientation`() {
        assertEquals(listOf(1, 1, 2, 2, 3, 3), listOf(0, 1, 2, 4, 5, 20).map { GroupCallTiles.columns(it) })
        assertEquals(listOf(1, 2, 3, 4, 4, 4), listOf(1, 2, 3, 4, 5, 20).map { GroupCallTiles.columns(it, landscape = true) })
        assertEquals(0.75f, GroupCallTiles.heightRatio(1, isVideo = true), 0f)
        assertEquals(1.15f, GroupCallTiles.heightRatio(2, isVideo = true), 0f)
        assertEquals(0.85f, GroupCallTiles.heightRatio(3, isVideo = false), 0f)
    }

    @Test
    fun `the speaking line names us in the reader's language`() {
        val people = listOf(tile("me", local = true, speaking = true), tile("Ann", speaking = true), tile("Bob"))
        assertEquals(listOf("You", "Ann"), GroupCallTiles.speakingNames(people, "You"))
    }
}
